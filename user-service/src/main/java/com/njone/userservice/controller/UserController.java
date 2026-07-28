package com.njone.userservice.controller;

import com.njone.userservice.dto.LoginRequest;
import com.njone.userservice.dto.SignUpRequest;
import com.njone.userservice.dto.UserResponse;
import com.njone.userservice.model.User;
import com.njone.userservice.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("이미 존재하는 이메일입니다.");
        }
        User user = new User(UUID.randomUUID().toString(), request.getEmail(),
                request.getPassword(), request.getName());
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserResponse(user.getUserId(), user.getEmail(), user.getName()));
    }

    // 로그인 (간단한 토큰 발급 - 데모용)
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null || !user.getPassword().equals(request.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        String fakeToken = "demo-token-" + UUID.randomUUID();
        return ResponseEntity.ok().body(
                new LoginResponse(fakeToken, new UserResponse(user.getUserId(), user.getEmail(), user.getName()))
        );
    }

    // 사용자 목록
    @GetMapping
    public ResponseEntity<List<UserResponse>> list() {
        List<UserResponse> result = userRepository.findAll().stream()
                .map(u -> new UserResponse(u.getUserId(), u.getEmail(), u.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    record LoginResponse(String token, UserResponse user) {}
}
