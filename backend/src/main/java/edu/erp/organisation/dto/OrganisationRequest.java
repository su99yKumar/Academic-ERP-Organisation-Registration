package edu.erp.organisation.dto;
import jakarta.validation.constraints.*;
import java.net.URI;
public record OrganisationRequest(
    @NotBlank @Size(max=150) String name,
    @Size(max=100) String industry,
    @Size(max=255) String website,
    @NotBlank @Size(max=120) String hrName,
    @NotBlank @Email @Size(max=254) String hrEmail,
    @NotBlank @Size(max=25) @Pattern(regexp="\\+?[0-9() .-]{7,24}", message="Use 7–24 phone characters; optional leading +") String hrPhone,
    @NotBlank @Size(max=250) String addressLine,
    @NotBlank @Size(max=100) String city,
    @Size(max=100) String state,
    @Size(max=20) String postalCode,
    @NotBlank @Size(max=100) String country,
    @PositiveOrZero Long version
) {
    public OrganisationRequest {
        name=trim(name); industry=trim(industry); website=trim(website); hrName=trim(hrName);
        hrEmail=trim(hrEmail); hrPhone=trim(hrPhone); addressLine=trim(addressLine); city=trim(city);
        state=trim(state); postalCode=trim(postalCode); country=trim(country);
        if(name!=null) name=name.replaceAll("(?U)\\s+", " ");
    }
    private static String trim(String value) { return value == null || value.strip().isEmpty() ? null : value.strip(); }
    @AssertTrue(message="Website must be an HTTP or HTTPS URL with a hostname and no credentials")
    public boolean isWebsiteValid() {
        if(website==null) return true;
        try { URI uri=URI.create(website); return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) && uri.getHost()!=null && uri.getUserInfo()==null; }
        catch(IllegalArgumentException ex) { return false; }
    }
    @AssertTrue(message="Phone must contain 7–15 digits")
    public boolean isPhoneDigitsValid() { if(hrPhone==null) return true; int n=hrPhone.replaceAll("[^0-9]", "").length(); return n>=7 && n<=15; }
}
