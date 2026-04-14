package kz.example.creditservice.init;

import kz.example.creditservice.entity.User;
import kz.example.creditservice.entity.UserRole;
import kz.example.creditservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.login}")
    private String adminLogin;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByBin(adminLogin)) {
            log.debug("Администратор уже существует, инициализация пропущена.");
            return;
        }

        User admin = User.builder()
                .bin(adminLogin)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(UserRole.ROLE_ADMIN)
                .build();

        userRepository.save(admin);
        log.info("══════════════════════════════════════════════════");
        log.info("  Администратор создан.");
        log.info("  Логин   : {}", adminLogin);
        log.info("  Пароль  : {}", adminPassword);
        log.info("  (задаётся в application.yml → app.admin.password)");
        log.info("══════════════════════════════════════════════════");
    }
}
