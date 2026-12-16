package com.hm.notification_service.config;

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

import java.util.List;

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

    @AfterEach void clearContext() { SecurityContextHolder.clearContext(); }

    @Test void headersBuildAuthorities() throws Exception {
        when(request.getHeader("X-User-Id")).thenReturn("notification-user");
        when(request.getHeader("X-User-Roles")).thenReturn("ADMIN,NOTIFIER");

        filter.doFilterInternal(request, response, filterChain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("notification-user", auth.getPrincipal());
        assertEquals(List.of("ROLE_ADMIN", "ROLE_NOTIFIER"),
                auth.getAuthorities().stream().map(Object::toString).toList());
        verify(filterChain).doFilter(request, response);
    }

    @Test void absentHeadersLeaveContextEmpty() throws Exception {
        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
