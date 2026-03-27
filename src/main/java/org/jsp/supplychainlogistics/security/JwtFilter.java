package org.jsp.supplychainlogistics.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService service;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Look at the HTTP request header named "Authorization"
        String authorizationHeader = request.getHeader("Authorization");

        String token = null;
        String userName = null;

        // 2. Industry standard: JWTs are sent with the prefix "Bearer "
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7); // Strip off the "Bearer " part
            userName = jwtUtil.extractUsername(token); // Use your machine to read the name
        }

        // 3. If we found a username, and they aren't already logged in to this current session...
        if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 4. Fetch the user from the database using the Bridge we just built
            UserDetails userDetails = service.loadUserByUsername(userName);

            // 5. Validate the token mathematically
            if (jwtUtil.validateToken(token, userDetails.getUsername())) {

                // 6. Token is valid! Create an access pass and hand it to Spring Security
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                
                usernamePasswordAuthenticationToken
                        .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
        }
        
        // 7. Pass the request down the chain to the next filter (or to the Controller!)
        filterChain.doFilter(request, response);
    }
}
