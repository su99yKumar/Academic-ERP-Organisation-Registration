package edu.erp.organisation.repository;
import edu.erp.organisation.entity.Organisation;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface OrganisationRepository extends JpaRepository<Organisation,Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name,Long id);
    @Query("""
        select o from Organisation o where :q = '' or
        locate(lower(:q),lower(o.name)) > 0 or
        locate(lower(:q),lower(coalesce(o.industry,''))) > 0 or
        locate(lower(:q),lower(o.hrName)) > 0 or
        locate(lower(:q),lower(o.hrEmail)) > 0 or
        locate(lower(:q),lower(o.hrPhone)) > 0 or
        locate(lower(:q),lower(o.addressLine)) > 0 or
        locate(lower(:q),lower(o.city)) > 0 or
        locate(lower(:q),lower(coalesce(o.state,''))) > 0 or
        locate(lower(:q),lower(coalesce(o.postalCode,''))) > 0 or
        locate(lower(:q),lower(o.country)) > 0
        """)
    Page<Organisation> search(@Param("q") String query, Pageable pageable);
}
