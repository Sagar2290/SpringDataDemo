package com.example.SpringDataDemo.service;

import com.example.SpringDataDemo.dto.CreateUserDto;
import com.example.SpringDataDemo.dto.LoginDto;
import com.example.SpringDataDemo.dto.LoginResponseDto;
import com.example.SpringDataDemo.dto.RegisterUserResponseDto;
import com.example.SpringDataDemo.entities.Role;
import com.example.SpringDataDemo.entities.User;
import com.example.SpringDataDemo.repository.UserRepository;
import com.example.SpringDataDemo.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public RegisterUserResponseDto registerUser(CreateUserDto createUserDto) {
        User user = new User();
        user.setName(createUserDto.getName());
        user.setEmail(createUserDto.getEmail());
        user.setPassword(passwordEncoder.encode(createUserDto.getPassword()));
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);

        return new RegisterUserResponseDto(savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }

    public LoginResponseDto login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );

        String jwtToken = jwtService.generateJwtToken((UserDetails) Objects.requireNonNull(authentication.getPrincipal()));

        return new LoginResponseDto(jwtToken);
    }
}
