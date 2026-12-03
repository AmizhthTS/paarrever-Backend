package com.paarr.config;


import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paarr.dto.ApiResponse;
import com.paarr.dto.AuthUserDTO;
import com.paarr.dto.LoginRequestDTO;
import com.paarr.dto.LoginResponseDTO;
import com.paarr.entity.UserModel;
import com.paarr.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody LoginRequestDTO request) {

        UserModel user = userService.register(
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        200,
                        "User registered successfully",
                        user.getEmail()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @RequestBody LoginRequestDTO request) {

        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        UserModel user = userService.findByEmail(
                userDetails.getUsername()
        );

        String token = jwtUtil.generateToken(
                userDetails.getUsername()
        );

        // Temporary opaque refresh token.
        // Persist it and validate it through a refresh endpoint
        // before treating it as a functional refresh token.
        String refreshToken = UUID.randomUUID().toString();

        AuthUserDTO authUserDTO = new AuthUserDTO();

        authUserDTO.setId(user.getId());
        authUserDTO.setName(user.getEmail());
        authUserDTO.setEmail(user.getEmail());
        authUserDTO.setRole(user.getRole());
        authUserDTO.setPermissions(
                userService.getPermissions(user.getRole())
        );

        LoginResponseDTO response = new LoginResponseDTO();

        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setUser(authUserDTO);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        200,
                        "Login successful",
                        response
                )
        );
    }
}
