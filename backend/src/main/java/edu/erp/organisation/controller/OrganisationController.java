package edu.erp.organisation.controller;
import edu.erp.organisation.dto.*;
import edu.erp.organisation.service.OrganisationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
@RestController @RequestMapping("/api/organisations")
public class OrganisationController {
    private final OrganisationService service;
    public OrganisationController(OrganisationService service){this.service=service;}
    @GetMapping public PageResponse list(@RequestParam(defaultValue="") @Size(max=100) String q,@RequestParam(defaultValue="0") @Min(0) @Max(100000) int page,@RequestParam(defaultValue="10") @Min(1) @Max(50) int size){return service.list(q,page,size);}
    @GetMapping("/{id}") public OrganisationResponse get(@PathVariable @Positive long id){return service.get(id);}
    @PostMapping public ResponseEntity<OrganisationResponse> create(@Valid @RequestBody OrganisationRequest input){var result=service.create(input);return ResponseEntity.created(URI.create("/api/organisations/"+result.id())).body(result);}
    @PutMapping("/{id}") public OrganisationResponse update(@PathVariable @Positive long id,@Valid @RequestBody OrganisationRequest input){return service.update(id,input);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable @Positive long id,@RequestParam @PositiveOrZero long version){service.delete(id,version);return ResponseEntity.noContent().build();}
}
