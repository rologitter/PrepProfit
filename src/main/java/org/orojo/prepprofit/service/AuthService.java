package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.orojo.prepprofit.dto.request.LoginRequest;
import org.orojo.prepprofit.dto.request.RegisterRequest;
import org.orojo.prepprofit.dto.response.AuthResponse;
import org.orojo.prepprofit.entity.Role;
import org.orojo.prepprofit.entity.User;
import org.orojo.prepprofit.entity.enums.RoleName;
import org.orojo.prepprofit.exception.DuplicateResourceException;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.RoleRepository;
import org.orojo.prepprofit.repository.UserRepository;
import org.orojo.prepprofit.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username already taken: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }

        Role staffRole = roleRepository.findByName(RoleName.ROLE_STAFF)
            .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ROLE_STAFF).build()));

        User user = User.builder()
            .username(request.username())
            .email(request.email())
            .passwordHash(passwordEncoder.encode(request.password()))
            .roles(Set.of(staffRole))
            .build();

        User saved = userRepository.save(user);

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
            saved.getUsername(), saved.getPasswordHash(),
            saved.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName().name())).toList()
        );

        String token = jwtUtil.generateToken(userDetails);
        Set<String> roles = saved.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet());
        log.info("Registered new user: {}", saved.getUsername());
        return AuthResponse.of(token, saved.getId(), saved.getUsername(), saved.getEmail(), roles);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByUsernameOrEmail(request.username(), request.username())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtUtil.generateToken(userDetails);
        Set<String> roles = user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet());
        return AuthResponse.of(token, user.getId(), user.getUsername(), user.getEmail(), roles);
    }
}
