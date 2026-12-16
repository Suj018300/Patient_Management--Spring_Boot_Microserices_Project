package com.hm.auth_service.security;

import com.hm.auth_service.entities.Provider;
import com.hm.auth_service.entities.User;
import com.hm.auth_service.repositories.RefreshTokenRepository;
import com.hm.auth_service.repositories.UserRepository;
import com.hm.auth_service.services.Impl.CookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Oauth2SuccessHandlerTest {
    @Mock private UserRepository userRepository;
    @Mock private JwtService jwtService;
    @Mock private CookieService cookieService;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;

    @Test
    void newGoogleUserIsCreatedWithEmptyRoles() throws Exception {
        OAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("sub", "google-123", "email", "google@example.com",
                        "name", "Google User", "picture", "https://example.com/p.png"),
                "email");
        OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(
                principal, principal.getAuthorities(), "google");
        when(userRepository.findByEmail("google@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.getRefreshTtlSeconds()).thenReturn(604800);
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class), anyString())).thenReturn("refresh-token");
        StringWriter body = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(body));
        Oauth2SuccessHandler handler = new Oauth2SuccessHandler(
                userRepository, jwtService, cookieService, refreshTokenRepository);

        handler.onAuthenticationSuccess(request, response, authentication);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals(Provider.GOOGLE, saved.getProvider());
        assertEquals("google@example.com", saved.getEmail());
        assertTrue(saved.getRoles() == null || saved.getRoles().isEmpty());
        assertEquals("Login Successful", body.toString());
        verify(refreshTokenRepository).save(any());
        verify(cookieService).attachRefreshCookie(response, "refresh-token", 604800);
    }
}
