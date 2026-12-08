package edu.erp.organisation;
import edu.erp.organisation.dto.*;
import edu.erp.organisation.entity.Organisation;
import edu.erp.organisation.exception.ApiException;
import edu.erp.organisation.repository.OrganisationRepository;
import edu.erp.organisation.service.OrganisationService;
import org.junit.jupiter.api.*;
import org.springframework.http.HttpStatus;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class OrganisationServiceTest {
    OrganisationRepository repository; OrganisationService service;
    static OrganisationRequest input(String name,Long version){return new OrganisationRequest(name,"Software",null,"HR Person","hr@example.org","+91 99999 99999","Demo street","Bengaluru",null,null,"India",version);}
    @BeforeEach void setup(){repository=mock(OrganisationRepository.class);service=new OrganisationService(repository);}
    @Test void duplicateRejected(){when(repository.existsByNameIgnoreCase("Example Ltd")).thenReturn(true);assertEquals(HttpStatus.CONFLICT,assertThrows(ApiException.class,()->service.create(input("  Example   Ltd  ",null))).status());verify(repository,never()).saveAndFlush(any());}
    @Test void missingRecord(){when(repository.findById(10L)).thenReturn(Optional.empty());assertEquals(HttpStatus.NOT_FOUND,assertThrows(ApiException.class,()->service.get(10)).status());}
    @Test void versionRequiredOnEdit(){assertEquals(HttpStatus.BAD_REQUEST,assertThrows(ApiException.class,()->service.update(10,input("Demo",null))).status());verifyNoInteractions(repository);}
    @Test void versionNotAllowedOnCreate(){assertEquals(HttpStatus.BAD_REQUEST,assertThrows(ApiException.class,()->service.create(input("Demo",0L))).status());verifyNoInteractions(repository);}
    @Test void staleDelete(){Organisation org=mock(Organisation.class);when(org.getVersion()).thenReturn(2L);when(repository.findById(10L)).thenReturn(Optional.of(org));assertEquals(HttpStatus.CONFLICT,assertThrows(ApiException.class,()->service.delete(10,1)).status());verify(repository,never()).delete(any());}
    @Test void staleUpdate(){Organisation org=mock(Organisation.class);when(org.getVersion()).thenReturn(2L);when(repository.findById(10L)).thenReturn(Optional.of(org));assertEquals(HttpStatus.CONFLICT,assertThrows(ApiException.class,()->service.update(10,input("Demo",1L))).status());verify(org,never()).apply(any());}
    @Test void createMapsRecord(){when(repository.saveAndFlush(any(Organisation.class))).thenAnswer(i->i.getArgument(0));assertEquals("Demo",service.create(input("Demo",null)).name());}
}
