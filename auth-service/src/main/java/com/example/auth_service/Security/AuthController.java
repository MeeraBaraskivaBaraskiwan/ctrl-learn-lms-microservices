package com.example.auth_service.Security;


import jakarta.validation.Valid;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.auth_service.UserClient;
import com.example.auth_service.UserCreateDTO;
import com.example.auth_service.UserDTO;
import com.example.auth_service.Exceptions.AlreadyExistsException;
import com.example.auth_service.Exceptions.ResourceNotFoundException;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Endpoints for user authentication and token management")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

     private final UserClient userClient;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(UserClient userClient,
                          AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          CustomUserDetailsService userDetailsService,
                          RefreshTokenService refreshTokenService) {
        this.userClient = userClient;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
    }

    @Operation(summary = "Register a new user", description = "Registers a new user with the provided details")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "User already exists")
    })
    @PostMapping("/register")
     public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterRequest req) {
        logger.info("Registering user via user-service: {}", req.getEmail());

        // Build and send the Feign DTO
        UserCreateDTO dto = new UserCreateDTO();
        dto.setEmail(req.getEmail());
        dto.setFirstName(req.getFirstName());
        dto.setLastName(req.getLastName());
        dto.setPassword(req.getPassword());
        dto.setRoleName(req.getRole());

        UserDTO created = userClient.create(dto);
        logger.info("User created: id={} email={}", created.getId(), created.getEmail());

        return ResponseEntity.ok("User registered successfully");
    }

    @Operation(summary = "Login a user", description = "Authenticates a user and returns access and refresh tokens")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login successful"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
@PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest req) {
        logger.info("Attempting login for user: {}", req.getEmail());

        // authenticate via Spring Security (uses CustomUserDetailsService + PasswordEncoder)
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        // generate JWT
        UserDetails userDetails = userDetailsService.loadUserByUsername(req.getEmail());
        String accessToken = jwtUtil.generateToken(userDetails);
        logger.info("Access token generated for user: {}", req.getEmail());

        // lookup the user’s ID over Feign so we can create a refresh-token
        UserDTO userDto = userClient.findByEmail(req.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDto.getId());
        logger.info("Refresh token created for userId={}", userDto.getId());

        return ResponseEntity.ok(new AuthenticationResponse(accessToken, refreshToken.getToken()));
    }

    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Refresh tokens", description = "Generates new access and refresh tokens using an existing refresh token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tokens refreshed successfully"),
        @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
     @PostMapping("/refresh-token")
    public ResponseEntity<AuthenticationResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest req) {
        RefreshToken oldToken = refreshTokenService.verifyRefreshToken(req.getRefreshToken());

         // 2) Extract the userId
    Long userId = oldToken.getUserId();

    // 3) Lookup that user via Feign
    UserDTO userDto = userClient.findById(userId);
     UserDetails userDetails = userDetailsService.loadUserByUsername(userDto.getEmail());

            String newAccessToken = jwtUtil.generateToken(userDetails);

        RefreshToken newToken = refreshTokenService.rotateRefreshToken(oldToken);
        logger.info("Rotated refresh token for user: {}", userDetails.getUsername());

        return ResponseEntity.ok(new AuthenticationResponse(newAccessToken, newToken.getToken()));
    }

    @Operation(summary = "Logout a user", description = "Invalidates the user's refresh token and logs them out")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Logout successful"),
        @ApiResponse(responseCode = "400", description = "Missing or invalid Authorization header"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
   @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Missing or invalid Authorization header");
        }

        String jwt = authHeader.substring(7);
        String email = jwtUtil.extractUsername(jwt);
        UserDTO userDto = userClient.findByEmail(email);

        refreshTokenService.deleteByUserId(userDto.getId());
        logger.info("Invalidated refresh token for userId={}", userDto.getId());

        return ResponseEntity.ok("Logout successful");
    }
}


@Data
class RegisterRequest {
    private String email; 
    private String password;
    private String role;      
    private String firstName;
    private String lastName;
}

@Data
class AuthenticationRequest {
    private String email;
    private String password;
}

@Data
class AuthenticationResponse {
    private final String accessToken;
    private final String refreshToken;

    public AuthenticationResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}

@Data
class RefreshTokenRequest {
    private String refreshToken;
}