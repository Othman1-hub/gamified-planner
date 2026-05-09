package com.example.identity_service.repository;

import com.example.identity_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// JpaRepository gives you built-in methods like save(), findAll(), deleteById()
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Spring is smart enough to write the SQL query for this method automatically just based on its name!
    Optional<User> findByUsername(String username);
}