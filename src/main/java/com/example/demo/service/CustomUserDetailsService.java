package com.example.demo.service;

import com.example.demo.entity.student;
import com.example.demo.entity.studentDTO;
import com.example.demo.repo.studentRepo;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final studentRepo studentRepository;

    public CustomUserDetailsService(studentRepo studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        student user = studentRepository
                .findByEmail(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Student not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("USER")
                .build();
    }
}
