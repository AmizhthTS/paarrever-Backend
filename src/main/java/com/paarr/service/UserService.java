
package com.paarr.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.paarr.entity.UserModel;
import com.paarr.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserModel register(String email, String password) {

        UserModel user = UserModel.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .role("USER")
                .build();

        return userRepository.save(user);
    }

    public UserModel findByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));
    }

    public List<String> getPermissions(String role) {

        return switch (role.toUpperCase()) {

            case "ADMIN" -> List.of(
                    "CMS_MANAGE",
                    "LEASING_VIEW",
                    "PROCUREMENT_ALL"
            );

            case "MANAGER" -> List.of(
                    "CMS_MANAGE",
                    "LEASING_VIEW"
            );

            default -> List.of();
        };
    }
}
