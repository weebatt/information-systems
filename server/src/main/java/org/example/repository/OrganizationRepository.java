package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.data.OrganizationDataRepository;
import org.example.model.Organization;
import org.example.model.Address;

import java.util.List;

@ApplicationScoped
public class OrganizationRepository implements OrganizationDataRepository {
    @Inject
    EntityManager em;

    public Organization save(Organization o) {
        if (o.getId() == null) em.persist(o);
        else o = em.merge(o);
        return o;
    }

    public Organization findById(Long id) {
        em.clear();
        return em.find(Organization.class, id);
    }

    public void deleteById(Long id) {
        Organization o = em.find(Organization.class, id);
        if (o != null) em.remove(o);
    }

    public List<Organization> findAll(int offset, int limit) {
        em.clear();
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Organization.class);
        var root = cq.from(Organization.class);
        cq.select(root);
        return em.createQuery(cq)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .setHint("org.hibernate.cacheable", true)
                .getResultList();
    }

    public boolean existsByName(String name) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Long.class);
        var root = cq.from(Organization.class);
        cq.select(cb.count(root)).where(cb.equal(root.get("name"), name));
        Long cnt = em.createQuery(cq).getSingleResult();
        return cnt != null && cnt > 0L;
    }

    public boolean existsByNameAndIdNot(String name, Long id) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Long.class);
        var root = cq.from(Organization.class);
        cq.select(cb.count(root)).where(
                cb.and(
                        cb.equal(root.get("name"), name),
                        cb.notEqual(root.get("id"), id)
                )
        );
        Long cnt = em.createQuery(cq).getSingleResult();
        return cnt != null && cnt > 0L;
    }

    public boolean existsByFullName(String fullName) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Long.class);
        var root = cq.from(Organization.class);
        cq.select(cb.count(root)).where(cb.equal(root.get("fullName"), fullName));
        Long cnt = em.createQuery(cq).getSingleResult();
        return cnt != null && cnt > 0L;
    }

    public int countPostalZipLessThan(String zip) {
        Object r = em.createNativeQuery("SELECT count_postal_zip_less_than(?)").setParameter(1, zip).getSingleResult();
        return ((Number) r).intValue();
    }

    public List<Organization> findByFullNameContaining(String substr) {
        return em.createNativeQuery("SELECT * FROM find_by_fullname_substring(?)", Organization.class)
                .setParameter(1, substr)
                .getResultList();
    }

    public List<Double> uniqueRatings() {
        List<Double> nums = em.createNativeQuery("SELECT val FROM unique_ratings()")
                .setHint("org.hibernate.cacheable", true)
                .getResultList();
        return nums.stream().map(Number::doubleValue).toList();
    }

    public Double avgEmployeesTop10() {
        Object r = em.createNativeQuery("SELECT avg_employees_top10()")
                .setHint("org.hibernate.cacheable", true)
                .getSingleResult();
        return r == null ? null : ((Number) r).doubleValue();
    }

    public void swapAddressesTop2() {
        em.createNativeQuery("SELECT swap_addresses_top2()").getSingleResult();
    }

    private java.util.List<Long> getTop2Ids() {
        return em.createNativeQuery("SELECT id FROM organizations ORDER BY annual_turnover DESC LIMIT 2")
                .getResultList();
    }

    public java.util.List<Long> setAddressesTop2(Address a1, Address a2) {
        java.util.List<Long> ids = getTop2Ids();
        em.createNativeQuery("SELECT swap_addresses_top2_with(?, ?, ?, ?)")
                .setParameter(1, a1 == null ? null : a1.getStreet())
                .setParameter(2, a1 == null ? null : a1.getZipCode())
                .setParameter(3, a2 == null ? null : a2.getStreet())
                .setParameter(4, a2 == null ? null : a2.getZipCode())
                .getSingleResult();
        return ids;
    }
}
