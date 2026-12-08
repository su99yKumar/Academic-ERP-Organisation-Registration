package edu.erp.organisation.controller;

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SessionController {
    @GetMapping("/me")
    public ResponseEntity<Map<String,String>> me(@AuthenticationPrincipal OidcUser user, Authentication auth) {
        String role = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ? "ADMIN" : "NORMAL_USER";
        String email = user.getIdToken().getEmail();
        String name = user.getFullName();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("email",email,"name",name == null ? email : name,"role",role));
    }
    @GetMapping("/csrf")
    public ResponseEntity<Map<String,String>> csrf(CsrfToken csrf) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(Map.of("headerName",csrf.getHeaderName(),"token",csrf.getToken()));
    }
}
