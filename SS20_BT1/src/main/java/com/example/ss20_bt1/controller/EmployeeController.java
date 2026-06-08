package com.example.ss20_bt1.controller;

import com.example.ss20_bt1.model.Employee;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@AuthenticationPrincipal Employee employee) {
        return ResponseEntity.ok("Xin chào " + employee.getUsername() + ". Hồ sơ của bạn đang hoạt động.");
    }

    @GetMapping("/admin-only")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> adminOnly() {
        return ResponseEntity.ok("Đây là nội dung chỉ dành cho Quản trị viên.");
    }

    @GetMapping("/user-only")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<?> userOnly() {
        return ResponseEntity.ok("Đây là nội dung dành cho Nhân viên.");
    }
}
