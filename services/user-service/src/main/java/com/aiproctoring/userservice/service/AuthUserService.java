package com.aiproctoring.userservice.service;

import com.aiproctoring.userservice.entity.UserEntity;
import com.aiproctoring.userservice.entity.UserRole;
import com.aiproctoring.userservice.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthUserService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;

    @Value("${auth.admin.username:admin}")
    private String adminUsername;

    @Value("${auth.admin.password:admin123}")
    private String adminPassword;

    @PostConstruct
    public void initDefaultAdmin() {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }

        userRepository.save(UserEntity.builder()
                .username(adminUsername)
                .passwordHash(passwordService.hash(adminPassword))
                .role(UserRole.ADMIN)
                .build());
    }

    public UserAccount authenticate(String username, String password) {
        Optional<UserEntity> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            return null;
        }

        UserEntity account = user.get();
        if (!passwordService.matches(password, account.getPasswordHash())) {
            return null;
        }

        return new UserAccount(account.getUsername(), account.getRole().name());
    }

    public boolean register(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            return false;
        }

        userRepository.save(UserEntity.builder()
                .username(username)
                .passwordHash(passwordService.hash(password))
                .role(UserRole.INVIGILATOR)
                .build());
        return true;
    }

    public record UserAccount(String username, String role) {
    }
}
