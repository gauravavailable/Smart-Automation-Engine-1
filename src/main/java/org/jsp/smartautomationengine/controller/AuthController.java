package org.jsp.smartautomationengine.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.LoginRequest;
import org.jsp.smartautomationengine.dto.LoginResponse;
import org.jsp.smartautomationengine.exception.ErrorResponse;
import org.jsp.smartautomationengine.security.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "APIs for user authentication and authorization")
public class AuthController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Authenticate user credentials and return JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentication successful",
                content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoginResponse> authenticateUser(
            @Valid @RequestBody LoginRequest loginRequest) {

        LOGGER.info("Authentication attempt for user: {}", loginRequest.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtTokenUtil.generateToken(userDetails);

            LoginResponse loginResponse = LoginResponse.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .expiresIn(86400L) // 24 hours
                    .username(userDetails.getUsername())
                    .build();

            LOGGER.info("User {} authenticated successfully", loginRequest.getUsername());
            return ResponseEntity.ok(loginResponse);

        } catch (BadCredentialsException e) {
            LOGGER.warn("Authentication failed for user: {}", loginRequest.getUsername());
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate JWT token", description = "Validate the provided JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token is valid",
                content = @Content(schema = @Schema(implementation = AppResponseDto.class))),
        @ApiResponse(responseCode = "401", description = "Token is invalid or expired",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<AppResponseDto> validateToken(
            @RequestHeader("Authorization") String token) {

        LOGGER.debug("Token validation request");

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        boolean isValid = jwtTokenUtil.validateToken(token);

        if (isValid) {
            String username = jwtTokenUtil.getUsernameFromToken(token);
            LOGGER.debug("Token validated successfully for user: {}", username);
            
            return ResponseEntity.ok(new AppResponseDto("200", null, 
                    "Token is valid", username));
        } else {
            LOGGER.warn("Token validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AppResponseDto("401", "Token is invalid or expired", 
                            "Token validation failed", null));
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT token", description = "Refresh an existing JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token refreshed successfully",
                content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "401", description = "Token is invalid or expired",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoginResponse> refreshToken(
            @RequestHeader("Authorization") String token) {

        LOGGER.debug("Token refresh request");

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!jwtTokenUtil.validateToken(token)) {
            LOGGER.warn("Token refresh failed - invalid token");
            throw new BadCredentialsException("Invalid or expired token");
        }

        String username = jwtTokenUtil.getUsernameFromToken(token);
        String newToken = jwtTokenUtil.refreshToken(token);

        LoginResponse loginResponse = LoginResponse.builder()
                .token(newToken)
                .tokenType("Bearer")
                .expiresIn(86400L) // 24 hours
                .username(username)
                .build();

        LOGGER.debug("Token refreshed successfully for user: {}", username);
        return ResponseEntity.ok(loginResponse);
    }
}
