package com.library.api.service;

import com.library.api.dto.LoginRequest;
import com.library.api.dto.LoginResponse;
import com.library.api.dto.RegisterRequest;
import com.library.api.entity.User;
import com.library.api.exception.LibraryException;
import com.library.api.repository.UserRepository;
import com.library.api.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository        userRepository;
    private final JwtUtils              jwtUtils;
    private final PasswordEncoder       passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtUtils jwtUtils,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository        = userRepository;
        this.jwtUtils              = jwtUtils;
        this.passwordEncoder       = passwordEncoder;
    }

    /**
     * Authenticates credentials via Spring Security, then issues a JWT.
     * Throws BadCredentialsException (→ 401) if credentials are wrong.
     */
    public LoginResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getUsername(), req.getPassword()));

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> LibraryException.notFound("User not found"));

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getUsername(), user.getRole());
    }

    /**
     * Registers a new user, saves to MySQL, and returns a JWT so the user
     * is automatically logged in after sign-up.
     */
    public LoginResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw LibraryException.conflict("Username '" + req.getUsername() + "' is already taken");
        }

        User user = new User(
                req.getUsername(),
                passwordEncoder.encode(req.getPassword()),
                "LIBRARIAN"   // default role for self-registered users
        );
        userRepository.save(user);

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getUsername(), user.getRole());
    }
}
