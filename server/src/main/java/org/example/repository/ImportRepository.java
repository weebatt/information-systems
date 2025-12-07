package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.model.ImportJob;
import java.util.List;

@ApplicationScoped
public class ImportRepository {
    @Inject
    EntityManager em;

    public ImportJob save(ImportJob job) {
        try {
            em.getTransaction().begin();
            if (job.getId() == null) em.persist(job); else job = em.merge(job);
            em.getTransaction().commit();
            em.clear();
            return job;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        }
    }

    public ImportJob find(Long id) { em.clear(); return em.find(ImportJob.class, id); }

    public List<ImportJob> listAll() {
        em.clear();
        return em.createQuery("from ImportJob order by createdAt desc", ImportJob.class).getResultList();
    }

    public List<ImportJob> listByUser(String username) {
        em.clear();
        return em.createQuery("from ImportJob where username = :u order by createdAt desc", ImportJob.class)
                .setParameter("u", username)
                .getResultList();
    }
}
