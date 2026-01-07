package com.example.oauthdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;


import java.util.*;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
//@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {


        //Basic Auth
//        http.csrf(csrf -> csrf.disable()).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth.requestMatchers("/api/public/**").permitAll().anyRequest().authenticated())
//                .httpBasic(Customizer.withDefaults());



            http
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/api/public/**").permitAll()
                            .requestMatchers("/api/admin/**").hasRole("ADMIN")
                            .anyRequest().authenticated()
                    )
                    .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
                    //.oauth2ResourceServer(oauth2 -> oauth2.jwt());   // WITHOUT CONVERTER


        return http.build();

    }



    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extractAuthorities);
        return converter;
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {

        Set<GrantedAuthority> authorities = new HashSet<>();

        // 1️⃣ Realm roles
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
            roles.forEach(role ->
                    authorities.add(new SimpleGrantedAuthority(role.toString()))
            );
        }

        // 2️⃣ Scopes
        Collection<String> scopes = jwt.getClaimAsStringList("scope");
        if (scopes != null) {
            scopes.forEach(scope ->
                    authorities.add(new SimpleGrantedAuthority("SCOPE_" + scope))
            );
        }

        return authorities;
    }


}
//        // -----------------------------
//        // Security Filter Chain
//        // -----------------------------
//
//
//            http
//                    .csrf(csrf -> csrf.disable())
//                    .authorizeHttpRequests(auth -> auth
//                            .requestMatchers("/public/**").permitAll()
//                            .requestMatchers("/api/users/me").authenticated()
//                            .requestMatchers("/admin/**").hasRole("ADMIN")
//                            .anyRequest().authenticated()
//                    )
//                    .oauth2ResourceServer(oauth ->
//                            oauth.jwt(jwt ->
//                                    jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
//                            )
//                    );
//
//            return http.build();
//        }
//
//        // -----------------------------
//        // JWT Authentication Converter
//        // -----------------------------
//        @Bean
//        public JwtAuthenticationConverter jwtAuthenticationConverter() {
//
//            JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
//            converter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter());
//
//            return converter;
//        }
//
//        // -----------------------------
//        // Custom Authorities Converter
//        // -----------------------------
//        private Converter<Jwt, Collection<GrantedAuthority>> jwtGrantedAuthoritiesConverter() {
//
//            return jwt -> {
//                Set<GrantedAuthority> authorities = new HashSet<>();
//
//                // 1️⃣ Extract scopes (SCOPE_xxx)
//                Collection<String> scopes = jwt.getClaimAsStringList("scope");
//                if (scopes != null) {
//                    scopes.forEach(scope ->
//                            authorities.add(new SimpleGrantedAuthority("SCOPE_" + scope))
//                    );
//                }
//
//                // 2️⃣ Extract realm roles (ROLE_xxx)
//                Map<String, Object> realmAccess = jwt.getClaim("realm_access");
//                if (realmAccess != null) {
//                    @SuppressWarnings("unchecked")
//                    Collection<String> roles =
//                            (Collection<String>) realmAccess.get("roles");
//
//                    if (roles != null) {
//                        roles.forEach(role ->
//                                authorities.add(new SimpleGrantedAuthority("ROLE_" + role))
//                        );
//                    }
//                }
//
//                return authorities;
//            };
//        }
//
//    }

