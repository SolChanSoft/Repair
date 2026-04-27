package javastart.repair.login;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class InitialDataLoader implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-admin.email:}")
    private String initialAdminEmail;

    @Value("${app.initial-admin.password:}")
    private String initialAdminPassword;

    @Value("${app.initial-admin.name:관리자}")
    private String initialAdminName;

    public InitialDataLoader(EmployeeRepository employeeRepository,
                             PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (initialAdminEmail == null || initialAdminEmail.isBlank()) {
            return;
        }

        if (initialAdminPassword == null || initialAdminPassword.isBlank()) {
            return;
        }

        String email = initialAdminEmail.trim().toLowerCase();

        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            return;
        }

        Employee employee = new Employee();
        employee.setName(initialAdminName.trim());
        employee.setEmail(email);
        employee.setPassword(passwordEncoder.encode(initialAdminPassword));
        employee.setActive(true);
        employee.setCreatedAt(LocalDateTime.now());

        employeeRepository.save(employee);
    }
}
