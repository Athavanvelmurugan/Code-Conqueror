package com.example.CodeConqueror.Controller;

import com.example.CodeConqueror.dto.*;
import com.example.CodeConqueror.Entity.*;
import com.example.CodeConqueror.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Base64;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request) {
        String username = request.getUsername() != null ? request.getUsername().trim() : null;
        String password = request.getPassword() != null ? request.getPassword().trim() : null;

        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Username and password cannot be empty"));
        }

        request.setUsername(username);
        request.setPassword(password);

        if (userService.register(request)) {
            return ResponseEntity.ok(new ApiResponse(true, "User registered successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse(false, "Username already exists"));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
        String username = request.getUsername() != null ? request.getUsername().trim() : "";
        String password = request.getPassword() != null ? request.getPassword().trim() : "";

        var user = userService.login(username, password);

        if (user.isPresent()) {
            Long userId = user.get().getId();

            // Create token: userId:username in base64
            String tokenData = userId + ":" + username;
            String token = Base64.getEncoder().encodeToString(tokenData.getBytes());

            System.out.println("LOGIN SUCCESS: " + username + " (ID: " + userId + ")");
            System.out.println("Token generated (length: " + token.length() + ")");

            return ResponseEntity.ok(new ApiResponse(true, "Login successful", token));
        } else {
            System.out.println("LOGIN FAILED: Invalid credentials for " + username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid username or password"));
        }
    }
}