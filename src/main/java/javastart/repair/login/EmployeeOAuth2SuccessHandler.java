package javastart.repair.login;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class EmployeeOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final EmployeeService employeeService;

    public EmployeeOAuth2SuccessHandler(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();

        OAuth2User oauth2User = oauthToken.getPrincipal();
        String email = normalizeEmail(extractEmail(registrationId, oauth2User.getAttributes()));

        System.out.println("OAuth provider = " + registrationId);
        System.out.println("OAuth email = " + email);

        if (!employeeService.isActiveEmployee(email)) {
            request.getSession().invalidate();
            response.sendRedirect("/login?denied");
            return;
        }

        request.getSession().setAttribute("employeeEmail", email);
        request.getSession().setAttribute("loginProvider", toProviderName(registrationId));

        response.sendRedirect("/repair");
    }

    private String extractEmail(String registrationId, Map<String, Object> attributes) {
        if ("naver".equals(registrationId)) {
            Object response = attributes.get("response");

            if (response instanceof Map<?, ?> responseMap) {
                Object email = responseMap.get("email");
                return email == null ? null : email.toString();
            }
        }

        return null;
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }

        return email.trim().toLowerCase();
    }

    private String toProviderName(String registrationId) {
        if ("naver".equals(registrationId)) {
            return "네이버";
        }

        return registrationId;
    }
}