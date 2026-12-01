package com.hm.apigateway.filter;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;


@Component
public class JwtValidationGatewayFilterFactory extends
        AbstractGatewayFilterFactory<Object> {

    private final WebClient webClient;

    public JwtValidationGatewayFilterFactory(WebClient.Builder webClientBuilder,
                                             @Value("${auth.service.url}") String authServiceUrl) {
//        System.out.println(authServiceUrl);
        this.webClient = webClientBuilder.baseUrl(authServiceUrl).build();
    }

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            org.springframework.web.server.ServerWebExchange sanitizedExchange = exchange.mutate()
                    .request(request -> request.headers(headers -> {
                        headers.remove("X-User-Id");
                        headers.remove("X-User-Roles");
                    }))
                    .build();

            String token =
                    sanitizedExchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if(token == null || !token.startsWith("Bearer ")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String accessToken = token.substring("Bearer ".length()).trim();

            return webClient.post()
                    .uri("/v1/validate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("accessToken", accessToken))
                    .retrieve()
                    .bodyToMono(ValidateResponse.class)
                    .flatMap(identity -> {
                        String roles = identity.roles() == null ? "" : identity.roles().stream()
                                .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role)
                                .reduce((left, right) -> left + "," + right)
                                .orElse("");
                        org.springframework.web.server.ServerWebExchange trustedExchange = sanitizedExchange.mutate()
                                .request(request -> request.headers(headers -> {
                                    headers.set("X-User-Id", identity.userId().toString());
                                    headers.set("X-User-Roles", roles);
                                }))
                                .build();
                        return chain.filter(trustedExchange);
                    })
                    .onErrorResume(WebClientResponseException.Forbidden.class, error -> {
                        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                        return exchange.getResponse().setComplete();
                    })
                    .onErrorResume(WebClientResponseException.Unauthorized.class, error -> {
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return exchange.getResponse().setComplete();
                    });
        };
    }

    private record ValidateResponse(UUID userId, List<String> roles) {}
}

