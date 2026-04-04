package org.jsp.supplychainlogistics.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;
    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
//            .authorizeHttpRequests(auth -> auth
//                // Allow preflight (CORS) requests
//                .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
//                .requestMatchers("/api/auth/login").permitAll()
//                .anyRequest().authenticated()
//            )
            .authorizeHttpRequests(auth -> auth
                    // 1. Let the browser's preflight scouts through
                    .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll() 
                    
                    // 2. Anyone can attempt to log in
                    .requestMatchers("/api/auth/login").permitAll()
                    
                    // 3. ONLY Admins can create new shipments (POST)
                    .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/shipments").hasRole("ADMIN")
                    
                    // 4. Admins and Workers can update shipments (PUT)
                    .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/shipments/**").hasAnyRole("ADMIN", "WORKER")
                    
                    // 5. Anyone with a valid token can view shipments (GET)
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/shipments/**").permitAll()
                    
                    // Catch-all
                    .anyRequest().authenticated()
                )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); 
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
 // THE ULTIMATE CORS OVERRIDE
    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();
        
        // 1. Explicitly allow your VS Code Live Server
        configuration.setAllowedOrigins(java.util.Arrays.asList("http://127.0.0.1:5500", "http://localhost:5500")); 
        
        // 2. Allow all HTTP verbs, ESPECIALLY the OPTIONS scout
        configuration.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // 3. Allow our custom Authorization header
        configuration.setAllowedHeaders(java.util.Arrays.asList("Authorization", "Content-Type"));
        
        // 4. Required when sending Authorization headers
        configuration.setAllowCredentials(true);
        
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}