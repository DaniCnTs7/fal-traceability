package com.dev.fal_traceability.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.dev.fal_traceability.domain.Users;
import com.dev.fal_traceability.dto.LoginRequest;
import com.dev.fal_traceability.dto.LoginResponse;
import com.dev.fal_traceability.repository.UsersRepository;
import com.dev.fal_traceability.security.JwtService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UsersRepository usersRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthController(UsersRepository usersRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.usersRepository = usersRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @PostMapping("/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {
    Users user = usersRepository.findByUsername(request.username())
        .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

    return new LoginResponse(jwtService.generateToken(user), user.getUsername(), user.getRole().name());
  }
}
