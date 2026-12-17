package com.dev.fal_traceability.config;

import com.dev.fal_traceability.domain.Users;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.dev.fal_traceability.repository.UsersRepository;

@Configuration
public class DataInitializer {
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public CommandLineRunner initUsers(UsersRepository repository, PasswordEncoder passwordEncoder) {
    return args -> {
      if (!repository.existsByUsername("operator1")) {
        repository.save(new Users("operator1", passwordEncoder.encode("operator123"), Users.Role.OPERATOR));
      }

      if (!repository.existsByUsername("quality1")) {
        repository.save(new Users("quality1", passwordEncoder.encode("quality123"), Users.Role.QUALITY));
      }
    };
  }
}
