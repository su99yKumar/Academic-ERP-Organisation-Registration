package edu.erp.organisation.service;
import edu.erp.organisation.dto.*;
import edu.erp.organisation.entity.Organisation;
import edu.erp.organisation.exception.ApiException;
import edu.erp.organisation.repository.OrganisationRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
@Service
@PreAuthorize("hasAnyRole('ADMIN','NORMAL_USER')")
@Transactional(readOnly=true)
public class OrganisationService {
    private final OrganisationRepository repository;
    public OrganisationService(OrganisationRepository repository){this.repository=repository;}
    public PageResponse list(String q,int page,int size){return PageResponse.from(repository.search(q.strip(),PageRequest.of(page,size,Sort.by("name","id"))).map(OrganisationResponse::from));}
    public OrganisationResponse get(long id){return OrganisationResponse.from(find(id));}
    @Transactional @PreAuthorize("hasRole('ADMIN')")
    public OrganisationResponse create(OrganisationRequest input){
        if(input.version()!=null) throw new ApiException(HttpStatus.BAD_REQUEST,"Do not supply a version when creating an organisation.");
        if(repository.existsByNameIgnoreCase(input.name())) throw duplicate();
        return OrganisationResponse.from(repository.saveAndFlush(new Organisation(input)));
    }
    @Transactional @PreAuthorize("hasRole('ADMIN')")
    public OrganisationResponse update(long id,OrganisationRequest input){
        if(input.version()==null) throw new ApiException(HttpStatus.BAD_REQUEST,"A version is required for editing.");
        Organisation o=find(id); checkVersion(o,input.version());
        if(repository.existsByNameIgnoreCaseAndIdNot(input.name(),id)) throw duplicate();
        o.apply(input); return OrganisationResponse.from(repository.saveAndFlush(o));
    }
    @Transactional @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id,long version){Organisation o=find(id);checkVersion(o,version);repository.delete(o);repository.flush();}
    private Organisation find(long id){return repository.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Organisation not found."));}
    private static void checkVersion(Organisation o,long version){if(o.getVersion()!=version)throw new ApiException(HttpStatus.CONFLICT,"This record has changed. Reload it and try again.");}
    private static ApiException duplicate(){return new ApiException(HttpStatus.CONFLICT,"An organisation with this name already exists.");}
}
