package com.koda.kodadesk.auth.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;

@EnableMethodSecurity
@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {
        @Bean
        JwtAuthenticationConverter roleConverter() {
                var roles = new JwtGrantedAuthoritiesConverter();
                roles.setAuthoritiesClaimName("roles");
                roles.setAuthorityPrefix("ROLE_");

                var converter = new JwtAuthenticationConverter();
                converter.setJwtGrantedAuthoritiesConverter(roles);
                return converter;
        }

        @Bean
        SecurityFilterChain apiSecurity(HttpSecurity http, JwtAuthenticationConverter converter) throws Exception {
                return http.cors(withDefaults())
                                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(rules -> rules
                                                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                                                // Public auth endpoints
                                                .requestMatchers(HttpMethod.POST,
                                                                "/api/auth/register",
                                                                "/api/auth/login")
                                                .permitAll()
                                                // Check current user
                                                .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                                                // OpenAPI / scalar / health check
                                                .requestMatchers(
                                                                "/v3/api-docs/**",
                                                                "/scalar/**",
                                                                "/actuator/health")
                                                .permitAll()
                                                // report
                                                .requestMatchers("/api/tickets/export/**").authenticated()
                                                // Ticket
                                                .requestMatchers(HttpMethod.GET, "/api/tickets/**").authenticated()
                                                .requestMatchers(HttpMethod.POST, "/api/tickets")
                                                .hasRole("REQUESTER")
                                                .requestMatchers(HttpMethod.PATCH, "/api/tickets/{id:[0-9]+}/assign")
                                                .hasAnyRole("SUPERVISOR", "ADMIN")
                                                .requestMatchers(HttpMethod.PATCH,
                                                                "/api/tickets/{id:[0-9]+}/start",
                                                                "/api/tickets/{id:[0-9]+}/hold",
                                                                "/api/tickets/{id:[0-9]+}/continue",
                                                                "/api/tickets/{id:[0-9]+}/resolve")
                                                .hasRole("AGENT")
                                                .requestMatchers(HttpMethod.PATCH,
                                                                "/api/tickets/{id:[0-9]+}/reopen",
                                                                "/api/tickets/{id:[0-9]+}/confirm-resolution")
                                                .hasRole("REQUESTER")
                                                .requestMatchers(HttpMethod.PATCH, "/api/tickets/{id:[0-9]+}/cancel")
                                                .hasAnyRole("REQUESTER", "SUPERVISOR", "ADMIN")
                                                // Tickets: comment, histories
                                                .requestMatchers(
                                                                "/api/tickets/{ticketId:[0-9]+}/comments/**",
                                                                "/api/tickets/{ticketId:[0-9]+}/histories/**")
                                                .authenticated()
                                                .requestMatchers(HttpMethod.GET,
                                                                "/api/tickets/{ticketId:[0-9]+}/attachments/**")
                                                .authenticated()
                                                .requestMatchers(HttpMethod.POST,
                                                                "/api/tickets/{ticketId:[0-9]+}/attachments")
                                                .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR", "ADMIN")
                                                // Category
                                                .requestMatchers(HttpMethod.GET, "/api/categories/**").hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.POST, "/api/categories").hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.PUT, "/api/categories/{id:[0-9]+}")
                                                .hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.PATCH, "/api/categories/{id:[0-9]+}/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.DELETE, "/api/categories/{id:[0-9]+}")
                                                .hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.PATCH, "/api/tickets/{id:[0-9]+}/assign")
                                                .hasAnyRole("SUPERVISOR", "ADMIN")
                                                // Support Team & support team members
                                                .requestMatchers(HttpMethod.GET,
                                                                "/api/support-teams/**",
                                                                "/api/support-team-members/**")
                                                .authenticated()
                                                .requestMatchers(
                                                                "/api/support-teams/**",
                                                                "/api/support-team-members/**")
                                                .hasRole("ADMIN")
                                                // users
                                                .requestMatchers("/api/users/**").hasRole("ADMIN")
                                                .anyRequest().denyAll())
                                .exceptionHandling(errors -> errors
                                                .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint()))
                                .oauth2ResourceServer(resource -> resource
                                                .jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                                .build();
        }
}
