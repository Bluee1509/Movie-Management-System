package com.example.movie.controller;

import com.example.movie.model.User;
import com.example.movie.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder; // Thêm cái này để mã hóa

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if(userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Tên đăng nhập đã tồn tại!");
        }

        // MÃ HÓA MẬT KHẨU TRƯỚC KHI LƯU
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        user.setRole("USER"); // Để ADMIN cho em dễ test các chức năng Sửa/Xóa
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Đăng ký thành công!"));
    }
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Chưa đăng nhập");
        }
        // Trả về một JSON có chứa username
        return ResponseEntity.ok(Map.of("username", principal.getName()));
    }


}
