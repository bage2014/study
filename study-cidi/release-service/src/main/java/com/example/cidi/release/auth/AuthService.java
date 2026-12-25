package com.example.cidi.release.auth;

import com.example.cidi.release.config.ReleaseConfig;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class AuthService {

    private final UserAccountRepository userRepository;
    private final ReleaseConfig config;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserAccountRepository userRepository, ReleaseConfig config) {
        this.userRepository = userRepository;
        this.config = config;
    }

    /**
     * 首次启动且没有任何用户时，按配置创建初始管理员。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initAdmin() {
        if (userRepository.count() > 0) {
            return;
        }
        UserAccount admin = new UserAccount();
        admin.setUsername(config.getAdminUsername());
        admin.setPasswordHash(passwordEncoder.encode(config.getAdminPassword()));
        admin.setDisplayName("平台管理员");
        admin.setCreatedAt(Instant.now());
        userRepository.save(admin);
    }

    public Optional<UserAccount> authenticate(String username, String rawPassword) {
        return userRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()));
    }
}
