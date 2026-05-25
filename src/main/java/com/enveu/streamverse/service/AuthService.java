package com.enveu.streamverse.service;

import com.enveu.streamverse.dto.AuthRequest;
import com.enveu.streamverse.dto.AuthResponse;
import com.enveu.streamverse.dto.RegisterRequest;
import com.enveu.streamverse.entity.UserEntity;
import com.enveu.streamverse.repository.UserRepository;
import com.enveu.streamverse.security.JwtTokenProvider;
import com.enveu.streamverse.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("username already exists");
        }
        String role = request.getRole();
        // Ensure role has ROLE_ prefix for Spring Security compatibility
        if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
        UserEntity user = new UserEntity(request.getUsername(), passwordEncoder.encode(request.getPassword()), role);
        userRepository.save(user);
        var principal = new UserPrincipal(user);
        var authentication = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        return new AuthResponse(jwtTokenProvider.generateToken(authentication));
    }

    public AuthResponse login(AuthRequest request) {
        var authenticationToken = new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());
        var authentication = authenticationManager.authenticate(authenticationToken);
        return new AuthResponse(jwtTokenProvider.generateToken(authentication));
    }
}
