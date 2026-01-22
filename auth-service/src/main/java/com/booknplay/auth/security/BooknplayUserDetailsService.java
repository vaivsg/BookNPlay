package com.booknplay.auth.security;

import com.booknplay.auth.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class BooknplayUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public BooknplayUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userAccountRepository.findByEmail(username)
                .map(BooknplayUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}

