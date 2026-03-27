package org.jsp.supplychainlogistics.controller;

import org.jsp.supplychainlogistics.dto.AuthRequest;
import org.jsp.supplychainlogistics.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")	
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    // URL: POST http://localhost:8080/api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> generateToken(@RequestBody AuthRequest authRequest) throws Exception {
        try {
            // 1. Tell Spring Security to verify the username and password against the database
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (Exception ex) {
            // If the password is wrong, kick them out
            return ResponseEntity.status(401).body("Invalid Username or Password!");
        }

        // 2. If the code reaches here, the user is legit. Print the keycard!
        String token = jwtUtil.generateToken(authRequest.getUsername());
        
        // 3. Hand the token back to the user
        return ResponseEntity.ok(token);
    }
}