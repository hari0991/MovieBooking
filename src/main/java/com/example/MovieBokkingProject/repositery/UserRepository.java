package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);
}

