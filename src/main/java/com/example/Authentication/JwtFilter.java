package com.example.Authentication;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("PATH = " + request.getRequestURI());

        String path = request.getRequestURI();

        // ✅ VERY IMPORTANT: Allow PUBLIC + OAUTH endpoints
        if (path.startsWith("/Auth/login") ||

                path.startsWith("/Auth/Register") ||
                path.startsWith("/oauth2") ||
                path.startsWith("/login") ||
                path.equals("/favicon.ico")) {

            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        // ✅ If NO TOKEN → just continue (DON'T BLOCK HERE)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        // ❌ Invalid token → block
        if (!jwtUtil.validateJwtToken(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid Token");
            return;
        }

        // ✅ Valid token → set authentication
        String email = jwtUtil.extractEmail(token);

        var auth = new UsernamePasswordAuthenticationToken(
                email,
                null,
                Collections.emptyList()
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
        System.out.println("AUTH HEADER = " + authHeader);
        System.out.println("TOKEN = " + token);
        System.out.println("VALID = " + jwtUtil.validateJwtToken(token));


        // ✅ Continue request
        filterChain.doFilter(request, response);
    }
}