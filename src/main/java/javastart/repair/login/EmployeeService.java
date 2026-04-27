package javastart.repair.login;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        return employeeRepository.findAllByOrderByIdDesc();
    }

    public void save(EmployeeForm form) {
        String email = normalizeEmail(form.getEmail());

        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("이미 등록된 이메일입니다.");
        }

        Employee employee = new Employee();
        employee.setName(form.getName().trim());
        employee.setEmail(email);
        employee.setPassword(passwordEncoder.encode(form.getPassword()));
        employee.setActive(true);
        employee.setCreatedAt(LocalDateTime.now());

        employeeRepository.save(employee);
    }

    public void toggleActive(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("직원을 찾을 수 없습니다."));

        employee.setActive(!employee.isActive());
    }

    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new IllegalArgumentException("직원을 찾을 수 없습니다.");
        }

        employeeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean isActiveEmployee(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        return employeeRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .map(Employee::isActive)
                .orElse(false);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}