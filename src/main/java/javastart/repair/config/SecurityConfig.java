package javastart.repair.config;

import javastart.repair.login.EmployeeFormLoginSuccessHandler;
import javastart.repair.login.EmployeeOAuth2SuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final EmployeeOAuth2SuccessHandler employeeOAuth2SuccessHandler;
    private final EmployeeFormLoginSuccessHandler employeeFormLoginSuccessHandler;

    public SecurityConfig(EmployeeOAuth2SuccessHandler employeeOAuth2SuccessHandler,
                          EmployeeFormLoginSuccessHandler employeeFormLoginSuccessHandler) {
        this.employeeOAuth2SuccessHandler = employeeOAuth2SuccessHandler;
        this.employeeFormLoginSuccessHandler = employeeFormLoginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                "/",
                                "/login",
                                "/oauth2/**",
                                "/login/oauth2/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(employeeFormLoginSuccessHandler)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .successHandler(employeeOAuth2SuccessHandler)
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                );

        return http.build();
    }
}
