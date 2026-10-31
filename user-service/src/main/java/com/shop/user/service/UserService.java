package com.shop.user.service;

import com.shop.user.dto.UserRequestDto;
import com.shop.user.dto.UserResponseDto;
import com.shop.user.dto.security.LoginRequestDto;
import com.shop.user.dto.security.LoginResponseDto;
import com.shop.user.entity.UserEntity;
import com.shop.user.exception.EmailAlreadyExistsException;
import com.shop.user.exception.InvalidCredentialsException;
import com.shop.user.exception.UserNotFoundException;
import com.shop.user.repository.UserRepository;
import com.shop.user.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserResponseDto createUser(UserRequestDto request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email already exists: " + request.getEmail()
            );
        }

        UserEntity user = UserEntity.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();

        UserEntity savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    public UserResponseDto getUserById(Long id) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + id
                        )
                );

        return mapToResponse(user);
    }

    private UserResponseDto mapToResponse(UserEntity user) {

        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    //security

    /**
     * Authenticates a user and generates a JWT access token.
     *
     * @param request login credentials
     * @return JWT access token details
     * @throws InvalidCredentialsException when credentials are invalid
     */
    public LoginResponseDto login(LoginRequestDto request) {

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid email or password")
                );

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);

        return LoginResponseDto.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(900)
                .build();
    }
}