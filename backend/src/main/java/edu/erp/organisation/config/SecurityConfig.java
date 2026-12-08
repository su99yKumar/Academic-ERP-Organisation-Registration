package edu.erp.organisation.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import java.io.IOException;
import java.util.*;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final String admin, normal, origin;
    public SecurityConfig(@Value("${app.admin-email}") String admin,
                          @Value("${app.normal-email}") String normal,
                          @Value("${app.frontend-origin}") String origin) {
        this.admin = admin.strip().toLowerCase(Locale.ROOT);
        this.normal = normal.strip().toLowerCase(Locale.ROOT);
        this.origin = origin;
        if (!this.admin.contains("@") || !this.normal.contains("@") || this.admin.equals(this.normal))
            throw new IllegalArgumentException("Configure two distinct outreach email addresses.");
    }

    // Trust only the email in Google's verified OIDC ID token, never a browser-supplied role.
    @Bean GrantedAuthoritiesMapper roles() {
        return authorities -> {
            Set<GrantedAuthority> result = new HashSet<>();
            for (GrantedAuthority authority : authorities) {
                if (authority instanceof OidcUserAuthority oidc) {
                    var id = oidc.getIdToken();
                    String issuer = id.getClaimAsString("iss");
                    if (!("https://accounts.google.com".equals(issuer) || "accounts.google.com".equals(issuer))) continue;
                    String email = id.getEmail();
                    if (email == null || !Boolean.TRUE.equals(id.getEmailVerified())) continue;
                    if (admin.equalsIgnoreCase(email)) result.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    else if (normal.equalsIgnoreCase(email)) result.add(new SimpleGrantedAuthority("ROLE_NORMAL_USER"));
                }
            }
            return result;
        };
    }

    @Bean SecurityFilterChain filter(HttpSecurity http, ClientRegistrationRepository clients,
                                     GrantedAuthoritiesMapper roles, ObjectMapper mapper) throws Exception {
        var resolver = new DefaultOAuth2AuthorizationRequestResolver(clients, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce()
                .andThen(builder -> builder.additionalParameters(p -> p.put("prompt", "select_account"))));
        http.cors(c -> c.configurationSource(cors()))
            // Session cookies are sent automatically: retain Spring's CSRF protection.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .requestCache(c -> c.disable())
            .authorizeHttpRequests(a -> a
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/oauth2/authorization/google", "/login/oauth2/code/google").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/csrf").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/me", "/api/organisations", "/api/organisations/**").hasAnyRole("ADMIN", "NORMAL_USER")
                .requestMatchers(HttpMethod.POST, "/api/organisations").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/organisations/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/organisations/**").hasRole("ADMIN")
                .requestMatchers("/api/organisations", "/api/organisations/**", "/api/me").hasAnyRole("ADMIN", "NORMAL_USER")
                .anyRequest().denyAll())
            .oauth2Login(o -> o
                .authorizationEndpoint(e -> e.authorizationRequestResolver(resolver))
                .authorizedClientRepository(new HttpSessionOAuth2AuthorizedClientRepository())
                .userInfoEndpoint(u -> u.userAuthoritiesMapper(roles))
                .defaultSuccessUrl(origin + "/", true)
                .failureHandler((req,res,e) -> res.sendRedirect(origin + "/?login_error=1")))
            .logout(l -> l.logoutUrl("/api/logout").invalidateHttpSession(true)
                .clearAuthentication(true).deleteCookies("ERPSESSION")
                .logoutSuccessHandler((req,res,auth) -> res.setStatus(204)))
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req,res,ex) -> write(res,mapper,401,"Authentication required. Sign in with Google."))
                .accessDeniedHandler((req,res,ex) -> write(res,mapper,403,"Access denied or missing CSRF token.")));
        return http.build();
    }

    private static void write(HttpServletResponse res, ObjectMapper mapper, int status, String message) throws IOException {
        res.setStatus(status); res.setContentType("application/json");
        mapper.writeValue(res.getOutputStream(), Map.of("status",status,"message",message,"fieldErrors",Map.of()));
    }
    @Bean CorsConfigurationSource cors() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of(origin));
        c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        c.setAllowedHeaders(List.of("Content-Type","X-CSRF-TOKEN"));
        c.setExposedHeaders(List.of("Location")); c.setAllowCredentials(true); c.setMaxAge(600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**",c); return source;
    }
}
