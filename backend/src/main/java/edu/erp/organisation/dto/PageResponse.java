package edu.erp.organisation.dto;
import java.util.List;
import org.springframework.data.domain.Page;
public record PageResponse(List<OrganisationResponse> items,int page,int size,long totalElements,int totalPages) {
    public static PageResponse from(Page<OrganisationResponse> p) {return new PageResponse(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages());}
}
