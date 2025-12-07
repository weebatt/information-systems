package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.model.Organization;
import org.example.model.Address;

import java.util.List;

@ApplicationScoped
public class OrganizationRepository {
    @Inject
    EntityManager em;

    public Organization save(Organization o) {
        try {
            em.getTransaction().begin();
            if (o.getId() == null) em.persist(o);
            else o = em.merge(o);
            em.getTransaction().commit();
            em.clear();
            return o;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        }
    }

    public Organization find(Long id) {
        em.clear();
        return em.find(Organization.class, id);
    }

    public void delete(Long id) {
        try {
            em.getTransaction().begin();
            Organization o = em.find(Organization.class, id);
            if (o != null) em.remove(o);
            em.getTransaction().commit();
            em.clear();
        } catch (jakarta.persistence.PersistenceException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        }
    }

    public List<Organization> findAll(int offset, int limit) {
        em.clear();
        return em.createQuery("from Organization", Organization.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public boolean existsByName(String name) {
        Long cnt = em.createQuery("select count(o) from Organization o where o.name = :n", Long.class)
                .setParameter("n", name)
                .getSingleResult();
        return cnt != null && cnt > 0L;
    }

    public boolean existsByNameExceptId(String name, Long id) {
        Long cnt = em.createQuery("select count(o) from Organization o where o.name = :n and o.id <> :i", Long.class)
                .setParameter("n", name)
                .setParameter("i", id)
                .getSingleResult();
        return cnt != null && cnt > 0L;
    }

    public int countPostalZipLessThan(String zip) {
        Object r = em.createNativeQuery("SELECT count_postal_zip_less_than(?)").setParameter(1, zip).getSingleResult();
        return ((Number) r).intValue();
    }

    public List<Organization> findByFullNameSubstring(String substr) {
        return em.createNativeQuery("SELECT * FROM find_by_fullname_substring(?)", Organization.class)
                .setParameter(1, substr)
                .getResultList();
    }

    public List<Double> uniqueRatings() {
        List<Double> nums = em.createNativeQuery("SELECT val FROM unique_ratings()").getResultList();
        return nums.stream().map(Number::doubleValue).toList();
    }

    public Double avgEmployeesTop10() {
        Object r = em.createNativeQuery("SELECT avg_employees_top10()").getSingleResult();
        return r == null ? null : ((Number) r).doubleValue();
    }

    public void swapAddressesTop2() {
        em.getTransaction().begin();
        em.createNativeQuery("SELECT swap_addresses_top2()").getSingleResult();
        em.getTransaction().commit();
        em.clear();
    }

    private java.util.List<Long> getTop2Ids() {
        return em.createNativeQuery("SELECT id FROM organizations ORDER BY annual_turnover DESC LIMIT 2")
                .getResultList();
    }

    public java.util.List<Long> setAddressesTop2(Address a1, Address a2) {
        try {
            java.util.List<Long> ids = getTop2Ids();
            em.getTransaction().begin();
            em.createNativeQuery("SELECT swap_addresses_top2_with(?, ?, ?, ?)")
                    .setParameter(1, a1 == null ? null : a1.getStreet())
                    .setParameter(2, a1 == null ? null : a1.getZipCode())
                    .setParameter(3, a2 == null ? null : a2.getStreet())
                    .setParameter(4, a2 == null ? null : a2.getZipCode())
                    .getSingleResult();
            em.getTransaction().commit();
            em.clear();
            return ids;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        }
    }
}
