package edu.erp.organisation.config;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
// Tests application role mapping after Spring Security validates the Google ID token.
class JwtClaimsTest {
    SecurityConfig config = new SecurityConfig("admin@example.org","normal@example.org","http://localhost:5173");
    List<String> roles(String email, boolean verified) {
        var now=Instant.now();
        var token=OidcIdToken.withTokenValue("test").subject("subject").claim("iss","https://accounts.google.com").issuedAt(now).expiresAt(now.plusSeconds(300))
            .claim("email",email).claim("email_verified",verified).build();
        return config.roles().mapAuthorities(List.of(new OidcUserAuthority(token))).stream().map(GrantedAuthority::getAuthority).toList();
    }
    @Test void verifiedAdmin(){assertEquals(List.of("ROLE_ADMIN"),roles("admin@example.org",true));}
    @Test void verifiedNormal(){assertEquals(List.of("ROLE_NORMAL_USER"),roles("normal@example.org",true));}
    @Test void outsider(){assertTrue(roles("other@example.org",true).isEmpty());}
    @Test void unverified(){assertTrue(roles("admin@example.org",false).isEmpty());}
}
