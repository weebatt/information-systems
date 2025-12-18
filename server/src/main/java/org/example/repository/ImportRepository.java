package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.data.ImportDataRepository;
import org.example.model.ImportJob;
import java.util.List;

@ApplicationScoped
public class ImportRepository implements ImportDataRepository {
    @Inject
    EntityManager em;

    public ImportJob save(ImportJob job) {
        if (job.getId() == null) em.persist(job); else job = em.merge(job);
        return job;
    }

    public ImportJob findById(Long id) { em.clear(); return em.find(ImportJob.class, id); }

    public List<ImportJob> listAll() {
        em.clear();
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(ImportJob.class);
        var root = cq.from(ImportJob.class);
        cq.select(root).orderBy(cb.desc(root.get("createdAt")));
        return em.createQuery(cq).getResultList();
    }

    public List<ImportJob> listByUser(String username) {
        em.clear();
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(ImportJob.class);
        var root = cq.from(ImportJob.class);
        cq.select(root)
                .where(cb.equal(root.get("username"), username))
                .orderBy(cb.desc(root.get("createdAt")));
        return em.createQuery(cq).getResultList();
    }
}
