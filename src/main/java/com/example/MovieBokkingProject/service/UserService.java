package com.example.MovieBokkingProject.service;

import com.example.MovieBokkingProject.entity.User;
import com.example.MovieBokkingProject.repositery.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public User save(User user) {
        return userRepository.save(user);
    }
}


