package notes_sharing_application.backend.auth.service;

import jakarta.transaction.Transactional;
import notes_sharing_application.backend.auth.dto.request.LoginRequest;
import notes_sharing_application.backend.auth.dto.request.LogoutRequest;
import notes_sharing_application.backend.auth.dto.request.RefreshTokenRequest;
import notes_sharing_application.backend.auth.dto.request.RegisterRequest;
import notes_sharing_application.backend.auth.dto.response.AuthResponse;
import notes_sharing_application.backend.auth.entity.RefreshToken;
import notes_sharing_application.backend.exception.EmailAlreadyExistsException;
import notes_sharing_application.backend.security.jwt.JwtService;
import notes_sharing_application.backend.security.service.CustomUserDetailsService;
import notes_sharing_application.backend.user.entity.Role;
import notes_sharing_application.backend.user.entity.RoleType;
import notes_sharing_application.backend.user.entity.User;
import notes_sharing_application.backend.user.repository.RoleRepository;
import notes_sharing_application.backend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email Already Exists");
        }

        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("System Error: ROLE_USER was not initialized in the database."));

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .roles(Set.of(userRole))
                .enabled(true)
                .build();

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()
                )
        );

        User user = userRepository.findByEmail(
                loginRequest.email()
        ).orElseThrow();

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(
                        user.getRoles()
                                .stream()
                                .map(role -> role.getName().name())
                                .toArray(String[]::new)
                ).build();

        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    public AuthResponse refresh(RefreshTokenRequest refreshTokenRequest) {
        RefreshToken refreshToken = refreshTokenService.rotateRefreshToken(refreshTokenRequest.refreshToken());
        User user = refreshToken.getUser();

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateToken(userDetails);

        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    public void logout(LogoutRequest logoutRequest) {
        refreshTokenService.revokeRefreshToken(
                logoutRequest.refreshToken()
        );
    }
}
