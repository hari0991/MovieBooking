package com.example.MovieBokkingProject.config;

import com.example.MovieBokkingProject.entity.Role;
import com.example.MovieBokkingProject.entity.User;
import com.example.MovieBokkingProject.repositery.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    private static final String ADMIN_EMAIL = "admin@gmail.com";
    // bcrypt for "admin" (generate with BCryptPasswordEncoder)
    private static final String ADMIN_PASSWORD = "$2y$10$sAK7SHWJqPaSuDkD/POekuLzluNootiWRIj3vqgfD7JoivKTTOiOi";

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (ADMIN_EMAIL.equals(email)) {
            return org.springframework.security.core.userdetails.User.builder()
                    .username(ADMIN_EMAIL)
                    .password(ADMIN_PASSWORD)
                    .roles("ADMIN")
                    .build();
        }
        User user = userRepository.findByEmail(email);
        if (user == null) throw new UsernameNotFoundException("User not found");

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
