package com.hm.apigateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JwtValidationGatewayFilterFactoryTest {
    @Mock private WebClient.Builder webClientBuilder;
    @Mock private WebClient webClient;
    @Mock private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock private WebClient.RequestBodySpec requestBodySpec;
    @Mock private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;
    @Mock private GatewayFilterChain chain;

    private JwtValidationGatewayFilterFactory factory;

    @BeforeEach
    void setUp() {
        when(webClientBuilder.baseUrl("http://auth")).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        factory = new JwtValidationGatewayFilterFactory(webClientBuilder, "http://auth");
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/v1/validate")).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        doReturn(requestHeadersSpec).when(requestBodySpec).bodyValue(any());
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
    }

    @Test
    void spoofedHeadersAreStrippedBeforeValidationAndTrustedHeadersReachForwardedRequest() {
        UUID userId = UUID.randomUUID();
        when(responseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.just(
                validationResponse(userId, List.of("ADMIN", "ROLE_DOCTOR"))));
        when(chain.filter(any())).thenAnswer(invocation -> {
            ServerWebExchange forwarded = invocation.getArgument(0);
            assertEquals(userId.toString(),
                    forwarded.getRequest().getHeaders().getFirst("X-User-Id"));
            assertEquals("ADMIN,DOCTOR",
                    forwarded.getRequest().getHeaders().getFirst("X-User-Roles"));
            return Mono.empty();
        });

        MockServerWebExchange exchange = exchangeWithHeaders(
                "Bearer valid-token",
                Map.of("X-User-Id", "attacker", "X-User-Roles", "SUPERUSER"));

        GatewayFilter filter = factory.apply(new Object());
        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        verify(chain).filter(any());
    }

    @Test
    void unauthorizedValidateResponseRejectsAndDoesNotForward() {
        WebClientResponseException unauthorized = WebClientResponseException.create(
                HttpStatus.UNAUTHORIZED.value(), "Unauthorized", HttpHeaders.EMPTY,
                new byte[0], StandardCharsets.UTF_8);
        when(responseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.error(unauthorized));

        MockServerWebExchange exchange = exchangeWithHeaders(
                "Bearer invalid-token", Map.of());

        GatewayFilter filter = factory.apply(new Object());
        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(chain, never()).filter(any());
    }

    @Test
    void forbiddenValidateResponseRejectsAndDoesNotForward() {
        WebClientResponseException forbidden = WebClientResponseException.create(
                HttpStatus.FORBIDDEN.value(), "Forbidden", HttpHeaders.EMPTY,
                new byte[0], StandardCharsets.UTF_8);
        when(responseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.error(forbidden));

        MockServerWebExchange exchange = exchangeWithHeaders(
                "Bearer forbidden-token", Map.of());

        GatewayFilter filter = factory.apply(new Object());
        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
        verify(chain, never()).filter(any());
    }

    @Test
    void missingBearerTokenReturns401WithoutCallingAuthService() {
        MockServerWebExchange exchange = exchangeWithHeaders(null, Map.of());

        GatewayFilter filter = factory.apply(new Object());
        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(webClient, never()).post();
        verify(chain, never()).filter(any());
    }

    private MockServerWebExchange exchangeWithHeaders(String authorization,
                                                       Map<String, String> extraHeaders) {
        MockServerHttpRequest.BaseBuilder<?> builder =
                MockServerHttpRequest.get("/protected");
        for (Map.Entry<String, String> entry : extraHeaders.entrySet()) {
            builder = builder.header(entry.getKey(), entry.getValue());
        }
        if (authorization != null) {
            builder = builder.header(HttpHeaders.AUTHORIZATION, authorization);
        }
        return MockServerWebExchange.from(builder.build());
    }

    private Object validationResponse(UUID userId, List<String> roles) {
        try {
            Class<?> responseClass = JwtValidationGatewayFilterFactory.class
                    .getDeclaredClasses()[0];
            var constructor = responseClass.getDeclaredConstructor(UUID.class, List.class);
            constructor.setAccessible(true);
            return constructor.newInstance(userId, roles);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
