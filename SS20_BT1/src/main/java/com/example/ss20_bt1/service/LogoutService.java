package com.example.ss20_bt1.service;

import com.example.ss20_bt1.repository.TokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {

    private final TokenRepository tokenRepository;

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        jwt = authHeader.substring(7);
        var storedToken = tokenRepository.findByTokenValue(jwt)
                .orElse(null);
        if (storedToken != null) {
            // Khi đăng xuất, tìm tất cả token hợp lệ của user đó và thu hồi (Stream API)
            var employeeId = storedToken.getEmployee().getId();
            var validTokens = tokenRepository.findAllValidTokensByEmployee(employeeId);
            
            validTokens.stream().forEach(t -> {
                t.setExpired(true);
                t.setRevoked(true);
            });
            tokenRepository.saveAll(validTokens);
            SecurityContextHolder.clearContext();
        }
    }
}
