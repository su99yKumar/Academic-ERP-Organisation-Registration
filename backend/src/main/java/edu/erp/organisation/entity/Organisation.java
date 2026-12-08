package edu.erp.organisation.entity;
import edu.erp.organisation.dto.OrganisationRequest;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="organisation")
public class Organisation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=150) private String name;
    @Column(length=100) private String industry;
    @Column(length=255) private String website;
    @Column(name="hr_name",nullable=false,length=120) private String hrName;
    @Column(name="hr_email",nullable=false,length=254) private String hrEmail;
    @Column(name="hr_phone",nullable=false,length=25) private String hrPhone;
    @Column(name="address_line",nullable=false,length=250) private String addressLine;
    @Column(nullable=false,length=100) private String city;
    @Column(length=100) private String state;
    @Column(name="postal_code",length=20) private String postalCode;
    @Column(nullable=false,length=100) private String country;
    @Version @Column(nullable=false) private Long version;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Organisation() {}
    public Organisation(OrganisationRequest input) { apply(input); }
    public void apply(OrganisationRequest input) {
        name=input.name(); industry=input.industry(); website=input.website(); hrName=input.hrName(); hrEmail=input.hrEmail(); hrPhone=input.hrPhone();
        addressLine=input.addressLine(); city=input.city(); state=input.state(); postalCode=input.postalCode(); country=input.country();
    }
    @PrePersist void onCreate() { createdAt=updatedAt=Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt=Instant.now(); }
    public Long getId(){return id;} public String getName(){return name;} public String getIndustry(){return industry;}
    public String getWebsite(){return website;} public String getHrName(){return hrName;} public String getHrEmail(){return hrEmail;}
    public String getHrPhone(){return hrPhone;} public String getAddressLine(){return addressLine;} public String getCity(){return city;}
    public String getState(){return state;} public String getPostalCode(){return postalCode;} public String getCountry(){return country;}
    public Long getVersion(){return version;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
