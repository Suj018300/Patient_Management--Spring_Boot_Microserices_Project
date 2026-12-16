package com.hm.auth_service.controllers;


//import com.example.auth_service.dtos.*;
import com.hm.auth_service.dtos.*;
import com.hm.auth_service.entities.RefreshToken;
import com.hm.auth_service.entities.Role;
import com.hm.auth_service.entities.User;
import com.hm.auth_service.repositories.RefreshTokenRepository;
import com.hm.auth_service.repositories.RoleRepository;
import com.hm.auth_service.entities.InviteCode;
import com.hm.auth_service.repositories.InviteCodeRepository;
import com.hm.auth_service.repositories.UserRepository;
import com.hm.auth_service.security.JwtService;
import com.hm.auth_service.services.AuthService;
import com.hm.auth_service.services.Impl.CookieService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.security.SecureRandom;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CookieService cookieService;
    private final RoleRepository roleRepository;
    private final InviteCodeRepository inviteCodeRepository;
    private final RestTemplate restTemplate;

    @Value("${hospital.service.url}")
    private String hospitalServiceUrl;


    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(
            @RequestBody(required = false) RefreshTokenRequest body,
            HttpServletResponse response,
            HttpServletRequest request
    ) {
        String refreshToken = readRefreshTokenFromRequest(body, request).orElseThrow(()-> new BadCredentialsException("Refresh token is missing"));

        if(!jwtService.isRefreshToken(refreshToken)){
            throw new BadCredentialsException("Invalid refresh token type");
        }

        String jti = jwtService.getJti(refreshToken);
        UUID userId = jwtService.getUserId(refreshToken);
        RefreshToken storedRefreshToken = refreshTokenRepository.findByJti(jti).orElseThrow(() -> new BadCredentialsException("Refresh token not recognized"));

//      This is are the exceptions for the tokens
        if(storedRefreshToken.isRevoked()){
            throw new BadCredentialsException("Refresh token expired or revoked");
        }

        if(storedRefreshToken.getExpiresAt().isBefore(Instant.now())){
            throw new BadCredentialsException("Refresh token expired");
        }

        if(!storedRefreshToken.getUser().getId().equals(userId)){
            throw new BadCredentialsException("Refresh token does not belong to this user");
        }

//      refresh token ko replace karna hai
        storedRefreshToken.setRevoked(true);
        String newJti = UUID.randomUUID().toString();
        storedRefreshToken.setReplacedByToken(newJti);
        refreshTokenRepository.save(storedRefreshToken);

        User user = storedRefreshToken.getUser();
        var newRefreshTokenOb = RefreshToken.builder()
                .jti(newJti)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSeconds()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(newRefreshTokenOb);
        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user, newRefreshTokenOb.getJti());

        cookieService.attachRefreshCookie(response, newRefreshToken, (int) jwtService.getRefreshTtlSeconds());
        cookieService.addNoStoreHeaders(response);
        return ResponseEntity.ok(TokenResponse.of(newAccessToken, newRefreshToken, jwtService.getAccessTtlSeconds(), modelMapper.map(user, UserDto.class)));

    };

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(
            @RequestBody(required = true) AccessTokenRequest body
    ) {

        String token = body.accessToken();
        log.info("Authorization header : {}", token);
        if (token != null) {
            try {

                if (!jwtService.isAccessToken(token)) {
                    //message pass kar hai---

                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token type");
                };

                UUID userId = jwtService.getUserId(token);
                List<String> roles = jwtService.getRoles(token) == null ? List.of() : jwtService.getRoles(token).stream()
                        .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role)
                        .toList();
                return ResponseEntity.ok(new ValidateResponse(userId, roles));

            } catch (ExpiredJwtException e) {
                throw new  BadCredentialsException("Token expired");

            }

        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/invite-code")
    public ResponseEntity<InviteCodeResponse> generateInviteCode(Authentication authentication) {
        User admin = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        List<InviteCode> activeCodes = inviteCodeRepository.findByActiveTrue();
        activeCodes.forEach(code -> code.setActive(false));
        inviteCodeRepository.saveAll(activeCodes);

        String code = randomInviteCode();
        Instant expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);
        InviteCode inviteCode = InviteCode.builder()
                .code(code)
                .createdByAdminId(admin.getId())
                .expiresAt(expiresAt)
                .active(true)
                .build();
        inviteCodeRepository.save(inviteCode);

        return ResponseEntity.ok(new InviteCodeResponse(code, expiresAt));
    }

    @PostMapping("/join-with-code")
    public ResponseEntity<String> joinWithCode(@RequestBody InviteCodeRequest request, Authentication authentication) {
        if (request == null || request.code() == null || request.code().isBlank()) {
            return ResponseEntity.badRequest().body("Invalid or expired invite code");
        }

        InviteCode inviteCode = inviteCodeRepository.findByCodeAndActiveTrue(request.code().trim())
                .orElse(null);
        if (inviteCode == null || inviteCode.getExpiresAt().isBefore(Instant.now())) {
            return ResponseEntity.badRequest().body("Invalid or expired invite code");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        Role staffRole = roleRepository.findByName("ROLE_STAFF")
                .orElseThrow(() -> new RuntimeException("ROLE_STAFF not initialized in database"));
        user.getRoles().add(staffRole);
        userRepository.save(user);
        return ResponseEntity.ok("Joined with invite code successfully");
    }

    @PostMapping("/create-hospital")
    public ResponseEntity<String> createHospital(@RequestBody CreateHospitalRequest request, Authentication authentication) {
        if (request == null || request.name() == null || request.name().isBlank()
                || request.address() == null || request.address().isBlank()) {
            return ResponseEntity.badRequest().body("Hospital name and address are required");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        HospitalRequest hospitalRequest = new HospitalRequest(request.name(), request.address(), user.getId());
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-User-Id", user.getId().toString());
            String roles = authentication.getAuthorities().stream()
                    .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                    .collect(java.util.stream.Collectors.joining(","));
            headers.set("X-User-Roles", roles);
            restTemplate.postForEntity(hospitalServiceUrl + "/hospitals",
                    new HttpEntity<>(hospitalRequest, headers), Object.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 409) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("A hospital is already registered. Please join with an invite code instead.");
            }
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Unable to create hospital: " + e.getStatusText());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Hospital service is unavailable");
        }

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not initialized in database"));
        user.getRoles().add(adminRole);
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("Hospital created and user assigned ROLE_ADMIN");
    }

    private String randomInviteCode() {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder(12);
        do {
            code.setLength(0);
            for (int i = 0; i < 12; i++) {
                code.append(alphabet.charAt(random.nextInt(alphabet.length())));
            }
        } while (inviteCodeRepository.existsByCode(code.toString()));
        return code.toString();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        readRefreshTokenFromRequest(null, request).ifPresent(token -> {
            try {
                if (jwtService.isRefreshToken(token)) {
                    String jti = jwtService.getJti(token);
                    refreshTokenRepository.findByJti(jti).ifPresent(rt -> {
                        rt.setRevoked(true);
                        refreshTokenRepository.save(rt);
                    });
                }
            } catch (JwtException ignored) {
            }
        });

        // Use CookieUtil (same behavior)
        cookieService.clearRefreshCookie(response);
        cookieService.addNoStoreHeaders(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    private Optional<String> readRefreshTokenFromRequest(RefreshTokenRequest body, HttpServletRequest request) {
//            1. prefer reading refresh token from cookie
        if (request.getCookies() != null) {

            Optional<String> fromCookie = Arrays.stream(
                    request.getCookies()
                    )
                    .filter(c -> cookieService.getRefreshTokenCookieName().equals(c.getName()))
                    .map(Cookie::getValue)
                    .filter(v -> !v.isBlank())
                    .findFirst();

            if (fromCookie.isPresent()) {
                return fromCookie;
            }


        }

        // 2 body:
        if (body != null && body.refreshToken() != null && !body.refreshToken().isBlank()) {
            return Optional.of(body.refreshToken());
        }

        //3. custom header
        String refreshHeader = request.getHeader("X-Refresh-Token");
        if (refreshHeader != null && !refreshHeader.isBlank()) {
            return Optional.of(refreshHeader.trim());
        }

        //Authorization = Bearer <token>
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            String candidate = authHeader.substring(7).trim();
            if (!candidate.isEmpty()) {
                try {
                    if (jwtService.isRefreshToken(candidate)) {
                        return Optional.of(candidate);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        return Optional.empty();


    }


    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @RequestBody LoginRequest loginRequest,
            HttpServletResponse response
    ) {
        Authentication authenticate = authenticate(loginRequest);
        User user = userRepository.findByEmail(loginRequest.email()).orElseThrow(() -> new BadCredentialsException("Invalid Username or password"));

        if(!user.isEnable()) {
          throw new DisabledException("User is disable");
        }

        String jti = UUID.randomUUID().toString();
        var refreshTokenOb = RefreshToken.builder()
                .jti(jti)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSeconds()))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshTokenOb);

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user, refreshTokenOb.getJti());

//      Call Cookie Service to send refresh token
        cookieService.attachRefreshCookie(response, refreshToken, (int)jwtService.getRefreshTtlSeconds());
        cookieService.addNoStoreHeaders(response);

        TokenResponse tokenResponse = TokenResponse.of(accessToken, refreshToken, jwtService.getAccessTtlSeconds(), modelMapper.map(user, UserDto.class));
        return ResponseEntity.ok(tokenResponse);
    };


    private Authentication authenticate(LoginRequest loginRequest){
        try {

            return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password()));

        } catch (Exception e) {
            throw new BadCredentialsException("Invalid Username or Password");
        }
    };


    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser (@RequestBody UserDto userDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerUser(userDto));
    }

}
