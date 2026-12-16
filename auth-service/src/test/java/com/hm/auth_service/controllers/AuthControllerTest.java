package com.hm.auth_service.controllers;

import com.hm.auth_service.dtos.CreateHospitalRequest;
import com.hm.auth_service.dtos.InviteCodeRequest;
import com.hm.auth_service.entities.InviteCode;
import com.hm.auth_service.entities.Role;
import com.hm.auth_service.entities.User;
import com.hm.auth_service.repositories.InviteCodeRepository;
import com.hm.auth_service.repositories.RoleRepository;
import com.hm.auth_service.repositories.UserRepository;
import com.hm.auth_service.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock private com.hm.auth_service.services.AuthService authService;
    @Mock private org.springframework.security.authentication.AuthenticationManager authenticationManager;
    @Mock private UserRepository userRepository;
    @Mock private org.modelmapper.ModelMapper modelMapper;
    @Mock private JwtService jwtService;
    @Mock private com.hm.auth_service.repositories.RefreshTokenRepository refreshTokenRepository;
    @Mock private com.hm.auth_service.services.Impl.CookieService cookieService;
    @Mock private RoleRepository roleRepository;
    @Mock private InviteCodeRepository inviteCodeRepository;
    @Mock private RestTemplate restTemplate;
    @InjectMocks private AuthController controller;

    @Test
    void createHospitalSuccessAssignsAdminRole() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("admin@example.com");
        Authentication authentication = authentication("admin@example.com", "ROLE_ADMIN");
        Role adminRole = Role.builder().name("ROLE_ADMIN").build();
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(user));
        when(restTemplate.postForEntity(anyString(), any(), eq(Object.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminRole));
        ReflectionTestUtils.setField(controller, "hospitalServiceUrl", "http://hospital");

        var response = controller.createHospital(
                new CreateHospitalRequest("General", "Main St"), authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(user.getRoles().contains(adminRole));
        verify(userRepository).save(user);
    }

    @Test
    void createHospital409DoesNotAssignRoleAndReturnsConflictMessage() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("admin@example.com");
        Authentication authentication = authentication("admin@example.com", "ROLE_ADMIN");
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(user));
        when(restTemplate.postForEntity(anyString(), any(), eq(Object.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.CONFLICT));
        ReflectionTestUtils.setField(controller, "hospitalServiceUrl", "http://hospital");

        var response = controller.createHospital(
                new CreateHospitalRequest("General", "Main St"), authentication);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertTrue(response.getBody().contains("join with an invite code"));
        assertTrue(user.getRoles().isEmpty());
        verify(roleRepository, never()).findByName("ROLE_ADMIN");
        verify(userRepository, never()).save(user);
    }

    @Test
    void createHospitalTransportFailureReturnsBadGatewayAndDoesNotAssignRole() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("admin@example.com");
        Authentication authentication = authentication("admin@example.com", "ROLE_ADMIN");
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(user));
        when(restTemplate.postForEntity(anyString(), any(), eq(Object.class)))
                .thenThrow(new RuntimeException("connection refused"));
        ReflectionTestUtils.setField(controller, "hospitalServiceUrl", "http://hospital");

        var response = controller.createHospital(
                new CreateHospitalRequest("General", "Main St"), authentication);

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals("Hospital service is unavailable", response.getBody());
        assertTrue(user.getRoles().isEmpty());
        verify(userRepository, never()).save(user);
    }

    @Test
    void validActiveInviteCodeAssignsStaffRole() {
        User user = new User();
        user.setEmail("staff@example.com");
        InviteCode code = InviteCode.builder()
                .code("VALID")
                .expiresAt(Instant.now().plusSeconds(3600))
                .active(true)
                .build();
        Role staffRole = Role.builder().name("ROLE_STAFF").build();
        Authentication authentication = authentication("staff@example.com");
        when(inviteCodeRepository.findByCodeAndActiveTrue("VALID")).thenReturn(Optional.of(code));
        when(userRepository.findByEmail("staff@example.com")).thenReturn(Optional.of(user));
        when(roleRepository.findByName("ROLE_STAFF")).thenReturn(Optional.of(staffRole));

        var response = controller.joinWithCode(new InviteCodeRequest("VALID"), authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(user.getRoles().contains(staffRole));
        verify(userRepository).save(user);
    }

    @Test
    void expiredInviteCodeIsRejected() {
        InviteCode code = InviteCode.builder()
                .code("EXPIRED")
                .expiresAt(Instant.now().minusSeconds(60))
                .active(true)
                .build();
        when(inviteCodeRepository.findByCodeAndActiveTrue("EXPIRED")).thenReturn(Optional.of(code));

        var response = controller.joinWithCode(
                new InviteCodeRequest("EXPIRED"), authentication("staff@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(userRepository, roleRepository);
    }

    @Test
    void alreadyInactiveCodeIsRejectedAsMissing() {
        when(inviteCodeRepository.findByCodeAndActiveTrue("INACTIVE")).thenReturn(Optional.empty());

        var response = controller.joinWithCode(
                new InviteCodeRequest("INACTIVE"), authentication("staff@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(userRepository, roleRepository);
    }

    @Test
    void nonexistentCodeIsRejected() {
        when(inviteCodeRepository.findByCodeAndActiveTrue("NONE")).thenReturn(Optional.empty());

        var response = controller.joinWithCode(
                new InviteCodeRequest("NONE"), authentication("staff@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    private Authentication authentication(String name, String... authorities) {
        Collection<? extends GrantedAuthority> grantedAuthorities =
                java.util.Arrays.stream(authorities).map(SimpleGrantedAuthority::new).toList();
        return new UsernamePasswordAuthenticationToken(name, null, grantedAuthorities);
    }
}
