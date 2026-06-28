package com.example.Authentication;

import com.example.Authentication.Repository.AuthRepository;
import com.example.Authentication.models.Auth;
import com.example.Authentication.models.GenerateEmpid;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Optional;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Autowired
    private JwtUtils jwtUtil;

    @Autowired
    private GenerateEmpid generateEmpid;

    @Autowired
    private AuthRepository authRepository;

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public AuthenticationSuccessHandler oAuthSuccessHandler() {
        return (request, response, authentication) -> {

            // ✅ Get full OAuth user
            var oauthUser = (org.springframework.security.oauth2.core.user.OAuth2User) authentication.getPrincipal();

            // ✅ Extract REAL email
            String email = oauthUser.getAttribute("email");

            // 🔍 Debug (optional - remove later)
            System.out.println("Google Email: " + email);

            // 🔥 1. check user exists
            Optional<Auth> existingUser = authRepository.findByEmail(email);

            if (existingUser.isEmpty()) {
                // 🔥 2. create new user
                Auth newUser = new Auth();
                newUser.setEmail(email);
                newUser.setPassword("GOOGLE_USER");
                newUser.setEmployeeid(generateEmpid.getid());// or null later

                authRepository.save(newUser);

                System.out.println("New Google user saved");
            } else {
                System.out.println("User already exists");
            }

            // 🔥 3. generate JWT
            String token = jwtUtil.generateToken(email);

            // 🔥 4. redirect
            response.sendRedirect("https://ems-e7lu.vercel.app/oauth?token=" + token);
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/Auth/login",
                                "/Auth/Register",
                                "/oauth2/**",
                                "/login/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth -> oauth
                        .successHandler(oAuthSuccessHandler())
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                        })
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of("http://localhost:5173"
                , "http://192.168.1.2:5173" , "https://ems-six-livid.vercel.app/"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}

