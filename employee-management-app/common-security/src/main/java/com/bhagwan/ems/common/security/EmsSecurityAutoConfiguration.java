package com.bhagwan.ems.common.security;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security setup shared by every business service. Adding the common-security
 * dependency is enough: Spring Boot loads this class automatically
 * (see META-INF/spring/...AutoConfiguration.imports).
 *
 * - Stateless: no HTTP session, no login form, no CSRF (no cookies are used).
 * - Who is calling comes from the gateway headers (GatewayHeaderAuthenticationFilter).
 * - Fine-grained rules live on controller methods with @PreAuthorize.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(EmsSecurityProperties.class)
public class EmsSecurityAutoConfiguration {

    @Bean
    SecurityFilterChain emsSecurityFilterChain(HttpSecurity http, EmsSecurityProperties properties) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    if (!properties.publicPaths().isEmpty()) {
                        auth.requestMatchers(properties.publicPaths().toArray(String[]::new)).permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                // Created here (not as a @Bean) so it only runs inside the security chain.
                .addFilterBefore(new GatewayHeaderAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(JsonErrorWriter.unauthorized())
                        .accessDeniedHandler(JsonErrorWriter.forbidden()));
        return http.build();
    }

    /** Available in @PreAuthorize as "@access". */
    @Bean("access")
    AccessChecks accessChecks() {
        return new AccessChecks();
    }
}
