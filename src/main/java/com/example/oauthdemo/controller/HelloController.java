package com.example.oauthdemo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api")
public class HelloController {

    @GetMapping("/public/hello")
    public String publicHello() {
        return "Hello Public API";
    }

//    @GetMapping("/users/me")
//    public String userMe() {
//        return "User Profile API (not secured yet)";
//    }

//    @GetMapping("/users/me")
//    public String userMe(Principal principal) {
//        return "Logged in user: " + principal.getName();
//    }

    @GetMapping("/users/me")
    public String userMe() {
//        Authentication auth =
//                SecurityContextHolder.getContext().getAuthentication();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        Principal p = (Principal) auth.getPrincipal();
//        System.out.println(p.getName());






        return """
                        Principal: %s
                        Authorities: %s
                        Authenticated: %s
                """

        .formatted(
                auth.getName(),
                auth.getAuthorities(),
                auth.isAuthenticated()
        );
    }

        @GetMapping("/admin/user")
        //@PreAuthorize("hasRole('ADMIN')")
    public String userAdmin() {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

          return """
                        Principal: %s
                        Authorities: %s
                        Authenticated: %s
                """

                    .formatted(
                            auth.getName(),
                            auth.getAuthorities(),
                            auth.isAuthenticated()
                    );
    }

}
