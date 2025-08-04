package com.mycare.usermanagement.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompositeUserDetailsService implements UserDetailsService {
    
    private final CustomUserDetailsService customUserDetailsService;
    private final UserDetailsService inMemoryUserDetailsService;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // First try in-memory admin user
        if ("admin".equals(username)) {
            try {
                return inMemoryUserDetailsService.loadUserByUsername(username);
            } catch (UsernameNotFoundException e) {
                // Fall through to database lookup
            }
        }
        
        // Then try database users
        try {
            return customUserDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            // If admin was requested but not found in memory, try database
            if ("admin".equals(username)) {
                try {
                    return inMemoryUserDetailsService.loadUserByUsername(username);
                } catch (UsernameNotFoundException ex) {
                    throw new UsernameNotFoundException("User not found: " + username);
                }
            }
            throw e;
        }
    }
}