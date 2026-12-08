package edu.erp.organisation;
import edu.erp.organisation.dto.*;
import edu.erp.organisation.exception.ApiException;
import edu.erp.organisation.repository.OrganisationRepository;
import edu.erp.organisation.service.OrganisationService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:erp-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.flyway.enabled=false","spring.jpa.hibernate.ddl-auto=create-drop","spring.security.oauth2.client.registration.google.client-id=test-client","spring.security.oauth2.client.registration.google.client-secret=test-secret","app.admin-email=admin@example.org","app.normal-email=normal@example.org"})
class OrganisationIntegrationTest {
    @Autowired OrganisationService service; @Autowired OrganisationRepository repository;
    @BeforeEach void clean(){repository.deleteAll();}
    @Test @WithMockUser(roles="ADMIN") void crudAndSearch(){
        var created=service.create(OrganisationServiceTest.input("Aster Demo",null));assertNotNull(created.id());assertEquals(0L,created.version().longValue());
        assertEquals(1,service.list("aSTER",0,10).totalElements());assertEquals(1,service.list("Bengaluru",0,10).totalElements());assertEquals(0,service.list("%",0,10).totalElements());
        var changed=service.update(created.id(),OrganisationServiceTest.input("Aster Updated",created.version()));assertEquals("Aster Updated",service.get(created.id()).name());assertTrue(changed.version()>created.version());
        assertEquals(HttpStatus.CONFLICT,assertThrows(ApiException.class,()->service.delete(created.id(),created.version())).status());service.delete(changed.id(),changed.version());assertEquals(0,service.list("",0,10).totalElements());
    }
    @Test @WithMockUser(roles="ADMIN") void caseInsensitiveDuplicate(){service.create(OrganisationServiceTest.input("Aster",null));assertEquals(HttpStatus.CONFLICT,assertThrows(ApiException.class,()->service.create(OrganisationServiceTest.input("aster",null))).status());}
    @Test @WithMockUser(roles="NORMAL_USER") void serviceWriteForbidden(){assertThrows(AccessDeniedException.class,()->service.create(OrganisationServiceTest.input("Example",null)));assertEquals(0,service.list("",0,10).totalElements());}
}
