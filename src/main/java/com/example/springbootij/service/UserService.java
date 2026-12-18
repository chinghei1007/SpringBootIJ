package com.example.springbootij.service;


import com.example.springbootij.entity.User;
import com.example.springbootij.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//public interface UserRepository extends JpaRepository<User, Long> {
//    Optional<User> findByUsername(String username);
//    Optional<User> findByUserId(String userId);
//    List<User> findByUserLabel(String userLabel);
//    List<User> findByRole(User.UserRole role);
//    boolean existsByUsername(String username);
//    boolean existsByUserId(String userId);
//}

@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    Optional<User> findUsername(String username) {
        return userRepository.findByUsername(username);
    }

    Optional<User> findByUserId(String userId) {
        return userRepository.findByUserId(userId);
    }

    List<User> findByUserLabel(String userLabel) {
        return userRepository.findByUserLabel(userLabel);
    }

    List<User> findByRole(String role) {
        return userRepository.findByRole(User.UserRole.valueOf(role));
    }

    boolean checkIfUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    boolean checkIfUserIdExists(String userId) {
        return userRepository.existsByUserId(userId);
    }
}
