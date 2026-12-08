package edu.erp.organisation.dto;
import edu.erp.organisation.entity.Organisation;
import java.time.Instant;
public record OrganisationResponse(Long id,String name,String industry,String website,String hrName,String hrEmail,String hrPhone,String addressLine,String city,String state,String postalCode,String country,Long version,Instant createdAt,Instant updatedAt) {
    public static OrganisationResponse from(Organisation o) { return new OrganisationResponse(o.getId(),o.getName(),o.getIndustry(),o.getWebsite(),o.getHrName(),o.getHrEmail(),o.getHrPhone(),o.getAddressLine(),o.getCity(),o.getState(),o.getPostalCode(),o.getCountry(),o.getVersion(),o.getCreatedAt(),o.getUpdatedAt()); }
}
