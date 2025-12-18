package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.model.Organization;
import org.example.data.OrganizationDataRepository;
import org.example.model.Address;
import org.example.cache.LogCacheStats;

import java.util.List;

@ApplicationScoped
@LogCacheStats
public class OrganizationService {
    @Inject
    OrganizationDataRepository repo;

    @Transactional
    public Organization create(Organization o) {
        if (o.getName() != null && repo.existsByName(o.getName())) {
            Response r = Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(java.util.Map.of("name", "must be unique"))
                    .build();
            throw new WebApplicationException(r);
        }
        return repo.save(o);
    }
    public Organization get(Long id) { return repo.findById(id); }
    @Transactional
    public Organization update(Organization o) {
        if (o.getId() == null) {
            Response r = Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(java.util.Map.of("id", "required"))
                    .build();
            throw new WebApplicationException(r);
        }
        if (o.getName() != null && repo.existsByNameAndIdNot(o.getName(), o.getId())) {
            Response r = Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(java.util.Map.of("name", "must be unique"))
                    .build();
            throw new WebApplicationException(r);
        }
        return repo.save(o);
    }
    @Transactional
    public Organization updateExisting(Organization o) {
        if (o.getId() == null || repo.findById(o.getId()) == null) {
            throw new WebApplicationException("Not Found", 404);
        }
        if (o.getName() != null && repo.existsByNameAndIdNot(o.getName(), o.getId())) {
            Response r = Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(java.util.Map.of("name", "must be unique"))
                    .build();
            throw new WebApplicationException(r);
        }
        return repo.save(o);
    }
    @Transactional
    public void delete(Long id) { repo.deleteById(id); }

    public List<Organization> list(int page, int size) {
    int offset = page * size;
    return repo.findAll(offset, size);
    }

    public int countPostalZipLessThan(String zip) { return repo.countPostalZipLessThan(zip); }
    public List<Organization> findByFullNameSubstring(String substr) { return repo.findByFullNameContaining(substr); }
    public List<Double> uniqueRatings() { return repo.uniqueRatings(); }
    public Double avgEmployeesTop10() { return repo.avgEmployeesTop10(); }
    @Transactional
    public void swapAddressesTop2() { repo.swapAddressesTop2(); }
    @Transactional
    public java.util.List<Long> setAddressesTop2(Address a1, Address a2) { return repo.setAddressesTop2(a1, a2); }
}
