package com.hm.patient_service.config;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HeaderTrustFilterTest {
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private FilterChain filterChain;
    @InjectMocks private HeaderTrustFilter filter;

    @AfterEach void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test void headersBuildAuthorities() throws Exception {
        when(request.getHeader("X-User-Id")).thenReturn("patient-user");
        when(request.getHeader("X-User-Roles")).thenReturn("ADMIN,DOCTOR");

        filter.doFilterInternal(request, response, filterChain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("patient-user", auth.getPrincipal());
        assertEquals(java.util.List.of("ROLE_ADMIN", "ROLE_DOCTOR"),
                auth.getAuthorities().stream().map(Object::toString).toList());
        verify(filterChain).doFilter(request, response);
    }

    @Test void absentHeadersLeaveContextEmpty() throws Exception {
        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
