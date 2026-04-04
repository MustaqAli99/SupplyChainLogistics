package org.jsp.supplychainlogistics.security;

import org.jsp.supplychainlogistics.entity.User;
import org.jsp.supplychainlogistics.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Fetch the user from YOUR MySQL database
        User user = userRepository.findByUsername(username);
        
        // 2. If they don't exist, throw Spring's official exception
        if (user == null) {
            throw new UsernameNotFoundException("User not found in the database!");
        }

        // 3. Translate your User into Spring Security's official User object
     // THE UPGRADE: We wrap the database role into a Spring Security Authority
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), // (Change to user.getEmail() if your DB uses emails)
                user.getPassword(),
                java.util.Collections.singletonList(
                    new org.springframework.security.core.authority.SimpleGrantedAuthority(user.getRole())
                )
        );
        
    }
}
