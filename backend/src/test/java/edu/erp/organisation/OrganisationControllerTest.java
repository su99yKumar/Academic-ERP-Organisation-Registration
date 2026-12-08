package edu.erp.organisation;
import edu.erp.organisation.config.*;
import edu.erp.organisation.controller.*;
import edu.erp.organisation.dto.*;
import edu.erp.organisation.exception.ApiException;
import edu.erp.organisation.service.OrganisationService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.OidcLoginRequestPostProcessor;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(controllers={OrganisationController.class,SessionController.class},properties={"app.admin-email=admin@example.org","app.normal-email=normal@example.org","spring.security.oauth2.client.registration.google.client-id=test-client","spring.security.oauth2.client.registration.google.client-secret=test-secret","app.frontend-origin=http://localhost:5173"})
@Import({SecurityConfig.class,JsonConfig.class})
class OrganisationControllerTest {
    @Autowired MockMvc mvc; @MockitoBean OrganisationService service;
    static final String URL="/api/organisations";
    static final String VALID="""
        {"name":"Demo Ltd","hrName":"HR Person","hrEmail":"hr@example.org","hrPhone":"+91 99999 99999","addressLine":"Demo road","city":"Bengaluru","country":"India"}
        """;
    static OidcLoginRequestPostProcessor account(String role){
        String email=role.equals("ADMIN")?"admin@example.org":role.equals("NORMAL_USER")?"normal@example.org":"other@example.org";
        return oidcLogin().idToken(t->t.claim("email",email).claim("email_verified",true))
            .authorities(new SimpleGrantedAuthority(role.equals("OUTSIDER")?"OIDC_USER":"ROLE_"+role));
    }
    @BeforeEach void setup(){when(service.list(anyString(),anyInt(),anyInt())).thenReturn(new PageResponse(List.of(),0,10,0,0));}
    @Test void noSession401()throws Exception{mvc.perform(get(URL)).andExpect(status().isUnauthorized());}
    @Test void bearerAloneCannotAuthenticate()throws Exception{mvc.perform(get(URL).header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());}
    @Test void outsider403()throws Exception{mvc.perform(get(URL).with(account("OUTSIDER")).with(csrf())).andExpect(status().isForbidden());}
    @Test void normalCanRead()throws Exception{mvc.perform(get(URL).with(account("NORMAL_USER")).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.items").isArray());}
    @Test void normalCannotMutate()throws Exception{mvc.perform(post(URL).with(account("NORMAL_USER")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isForbidden());mvc.perform(put(URL+"/1").with(account("NORMAL_USER")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isForbidden());mvc.perform(delete(URL+"/1?version=0").with(account("NORMAL_USER")).with(csrf())).andExpect(status().isForbidden());verifyNoInteractions(service);}
    @Test void meRole()throws Exception{mvc.perform(get("/api/me").with(account("ADMIN")).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));}
    @Test void adminCreate()throws Exception{when(service.create(any())).thenReturn(new OrganisationResponse(1L,"Demo Ltd",null,null,"HR Person","hr@example.org","+91 99999 99999","Demo road","Bengaluru",null,null,"India",0L,Instant.now(),Instant.now()));mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated()).andExpect(header().string("Location",URL+"/1"));}
    @Test void emptyObject400()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.name").exists());}
    @Test void malformed400()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{")).andExpect(status().isBadRequest());}
    @Test void wrongTypes400()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("\"Demo Ltd\"","123"))).andExpect(status().isBadRequest());}
    @Test void unknownField400()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("\"name\"","\"unexpected\""))).andExpect(status().isBadRequest());}
    @Test void invalidEmail400()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("hr@example.org","bad email"))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.hrEmail").exists());}
    @Test void badPhone400()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("+91 99999 99999","-------"))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.hrPhone").exists());}
    @Test void invalidPage400()throws Exception{mvc.perform(get(URL+"?size=51").with(account("ADMIN")).with(csrf())).andExpect(status().isBadRequest());}
    @Test void invalidId400()throws Exception{mvc.perform(get(URL+"/-1").with(account("ADMIN")).with(csrf())).andExpect(status().isBadRequest());}
    @Test void missingVersion400()throws Exception{mvc.perform(delete(URL+"/1").with(account("ADMIN")).with(csrf())).andExpect(status().isBadRequest());}
    @Test void media415()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.TEXT_PLAIN).content("bad")).andExpect(status().isUnsupportedMediaType());}
    @Test void method405()throws Exception{mvc.perform(patch(URL+"/1").with(account("ADMIN")).with(csrf())).andExpect(status().isMethodNotAllowed());}
    @Test void missingRecord404()throws Exception{when(service.get(99)).thenThrow(new ApiException(HttpStatus.NOT_FOUND,"Organisation not found."));mvc.perform(get(URL+"/99").with(account("ADMIN")).with(csrf())).andExpect(status().isNotFound());}
    @Test void duplicate409()throws Exception{when(service.create(any())).thenThrow(new ApiException(HttpStatus.CONFLICT,"Duplicate organisation."));mvc.perform(post(URL).with(account("ADMIN")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isConflict());}
    @Test void adminDelete204()throws Exception{mvc.perform(delete(URL+"/1?version=0").with(account("ADMIN")).with(csrf())).andExpect(status().isNoContent());verify(service).delete(1,0);}
    @Test void adminWriteWithoutCsrf403()throws Exception{mvc.perform(post(URL).with(account("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isForbidden());verifyNoInteractions(service);}
    @Test void csrfAvailable()throws Exception{mvc.perform(get("/api/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());}
    @Test void logoutRequiresCsrf()throws Exception{mvc.perform(post("/api/logout").with(account("ADMIN"))).andExpect(status().isForbidden());mvc.perform(post("/api/logout").with(account("ADMIN")).with(csrf())).andExpect(status().isNoContent());}
    @Test void allowedCors()throws Exception{mvc.perform(options(URL).header("Origin","http://localhost:5173").header("Access-Control-Request-Method","POST").header("Access-Control-Request-Headers","x-csrf-token,content-type")).andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://localhost:5173"));}
}
