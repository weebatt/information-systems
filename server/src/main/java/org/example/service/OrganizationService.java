package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.model.Organization;
import org.example.persistence.OrganizationRepository;
import org.example.model.Address;

import java.util.List;

@ApplicationScoped
public class OrganizationService {
    @Inject
    OrganizationRepository repo;


    public Organization create(Organization o) { return repo.save(o); }
    public Organization get(Long id) { return repo.find(id); }
    public Organization update(Organization o) { return repo.save(o); }
    public Organization updateExisting(Organization o) {
        if (o.getId() == null || repo.find(o.getId()) == null) {
            throw new jakarta.ws.rs.WebApplicationException("Not Found", 404);
        }
        return repo.save(o);
    }
    public void delete(Long id) { repo.delete(id); }

    public List<Organization> list(int page, int size) {
    int offset = page * size;
    return repo.findAll(offset, size);
    }

    public int countPostalZipLessThan(String zip) { return repo.countPostalZipLessThan(zip); }
    public List<Organization> findByFullNameSubstring(String substr) { return repo.findByFullNameSubstring(substr); }
    public List<Double> uniqueRatings() { return repo.uniqueRatings(); }
    public Double avgEmployeesTop10() { return repo.avgEmployeesTop10(); }
    public void swapAddressesTop2() { repo.swapAddressesTop2(); }
    public java.util.List<Long> setAddressesTop2(Address a1, Address a2) { return repo.setAddressesTop2(a1, a2); }
}
