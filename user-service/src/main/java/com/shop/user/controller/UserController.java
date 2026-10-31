package com.shop.user.controller;

import com.shop.user.dto.UserRequestDto;
import com.shop.user.dto.UserResponseDto;
import com.shop.user.dto.security.LoginRequestDto;
import com.shop.user.dto.security.LoginResponseDto;
import com.shop.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto request) {

        UserResponseDto response = userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable("id") Long id) {

        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    //security

    /**
     * Authenticates a user and returns a JWT access token.
     *
     * @param request login credentials
     * @return generated access token
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request
    ) {
        return ResponseEntity.ok(userService.login(request));
    }
}