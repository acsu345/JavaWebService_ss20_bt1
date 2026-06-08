package com.example.ss20_bt1.service;

import com.example.ss20_bt1.dto.AuthenticationResponse;
import com.example.ss20_bt1.dto.LoginRequest;
import com.example.ss20_bt1.dto.RefreshRequest;
import com.example.ss20_bt1.model.Employee;
import com.example.ss20_bt1.model.Token;
import com.example.ss20_bt1.repository.EmployeeRepository;
import com.example.ss20_bt1.repository.TokenRepository;
import com.example.ss20_bt1.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        var employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        var accessToken = jwtService.generateToken(employee);
        var refreshToken = jwtService.generateRefreshToken(employee);
        
        // Thu hồi các token cũ của user trước khi lưu token mới (tùy chọn nhưng khuyến khích)
        revokeAllUserTokens(employee);
        
        saveUserToken(employee, accessToken);
        saveUserToken(employee, refreshToken);
        
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthenticationResponse refresh(RefreshRequest request) {
        final String refreshToken = request.getRefreshToken();
        final String username = jwtService.extractUsername(refreshToken);
        if (username != null) {
            var employee = this.employeeRepository.findByUsername(username)
                    .orElseThrow();
            
            // Kiểm tra token trong DB
            var isTokenValid = tokenRepository.findByTokenValue(refreshToken)
                    .map(t -> !t.isExpired() && !t.isRevoked())
                    .orElse(false);

            if (jwtService.isTokenValid(refreshToken, employee) && isTokenValid) {
                var accessToken = jwtService.generateToken(employee);
                
                // Thu hồi access token cũ nếu cần, ở đây ta chỉ cần cấp mới
                saveUserToken(employee, accessToken);
                
                return AuthenticationResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .build();
            }
        }
        throw new RuntimeException("Invalid Refresh Token");
    }

    private void saveUserToken(Employee employee, String jwtToken) {
        var token = Token.builder()
                .employee(employee)
                .tokenValue(jwtToken)
                .tokenType(Token.TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(Employee employee) {
        var validUserTokens = tokenRepository.findAllValidTokensByEmployee(employee.getId());
        if (validUserTokens.isEmpty())
            return;
        
        // Sử dụng Stream API để cập nhật trạng thái các token
        validUserTokens.stream().forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }
}
