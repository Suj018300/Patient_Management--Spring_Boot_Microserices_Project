package com.hm.hospital_service.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HeaderTrustFilterTest {
    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private HeaderTrustFilter filter;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void headersBuildAuthenticatedPrincipalAndAuthorities() throws Exception {
        when(request.getHeader("X-User-Id")).thenReturn("user-123");
        when(request.getHeader("X-User-Roles")).thenReturn("ADMIN, ROLE_DOCTOR, ");

        filter.doFilterInternal(request, response, filterChain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("user-123", authentication.getPrincipal());
        assertEquals(java.util.List.of("ROLE_ADMIN", "ROLE_DOCTOR"),
                authentication.getAuthorities().stream().map(Object::toString).toList());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void missingHeadersLeaveSecurityContextEmpty() throws IOException, jakarta.servlet.ServletException {
        SecurityContextHolder.clearContext();

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
