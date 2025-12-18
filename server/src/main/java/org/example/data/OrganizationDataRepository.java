package org.example.data;

import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;
import org.example.model.Address;
import org.example.model.Organization;

import java.util.List;

@Repository
public interface OrganizationDataRepository {
    Organization save(Organization o);
    Organization findById(Long id);
    void deleteById(Long id);
    List<Organization> findAll(int offset, int limit);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
    boolean existsByFullName(String fullName);
    List<Organization> findByFullNameContaining(String substr);

    // Domain-specific operations retained until provider-backed queries are enabled
    @Query("SELECT count_postal_zip_less_than(?1)")
    int countPostalZipLessThan(String zip);

    @Query("SELECT unique_ratings()")
    List<Double> uniqueRatings();

    @Query("SELECT avg_employees_top10()")
    Double avgEmployeesTop10();

    @Query("SELECT swap_addresses_top2()")
    void swapAddressesTop2();

    // Kept as custom impl for now due to composite parameter mapping
    List<Long> setAddressesTop2(Address a1, Address a2);
}
