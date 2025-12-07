package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.example.model.ImportJob;
import org.example.model.ImportStatus;
import org.example.model.Organization;
import org.example.repository.ImportRepository;
import org.example.repository.OrganizationRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.logging.Logger;

@ApplicationScoped
public class ImportService {
    private static final Logger LOG = Logger.getLogger(ImportService.class.getName());
    @Inject EntityManager em;
    @Inject OrganizationRepository orgRepo;
    @Inject ImportRepository importRepo;
    @Inject Validator validator;

    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ImportJob importOrganizations(InputStream jsonStream, String username) {
        ImportJob job = new ImportJob();
        job.setUsername(username);
        job.setStatus(ImportStatus.PENDING);
        job.setCreatedAt(new Date());
        importRepo.save(job);

        // Parse JSON first; if invalid, mark job failed and return 400
        final List<Organization> items;
        try {
            items = mapper.readValue(jsonStream, new TypeReference<>() {});
        } catch (IOException io) {
            job.setStatus(ImportStatus.FAILED);
            job.setItemsAdded(0);
            job.setFinishedAt(new Date());
            job.setErrorMessage("Invalid JSON: " + io.getMessage());
            importRepo.save(job);
            Map<String, Object> body = new HashMap<>();
            body.put("error", "Invalid JSON");
            body.put("detail", io.getMessage());
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(body)
                    .build());
        }

        // Validate items and uniqueness before starting a transaction
        Map<Integer, List<String>> errors = new HashMap<>();
        for (int i = 0; i < items.size(); i++) {
            Organization o = items.get(i);
            List<String> es = new ArrayList<>();
            Set<ConstraintViolation<Organization>> vs = validator.validate(o);
            if (!vs.isEmpty()) {
                for (ConstraintViolation<Organization> v : vs) {
                    es.add(v.getPropertyPath() + ": " + v.getMessage());
                }
            }
            if (o.getName() != null && orgRepo.existsByName(o.getName())) {
                es.add("name must be unique");
            }
            if (!es.isEmpty()) {
                errors.put(i, es);
            }
        }
        if (!errors.isEmpty()) {
            try {
                job.setStatus(ImportStatus.FAILED);
                job.setItemsAdded(0);
                job.setFinishedAt(new Date());
                job.setErrorMessage("Validation failed");
                job.setErrorsJson(mapper.writeValueAsString(errors));
                importRepo.save(job);
            } catch (RuntimeException | JsonProcessingException e) {
                LOG.warning("Failed saving import job error details: " + e.getMessage());
            }
            Map<String, Object> body = new HashMap<>();
            body.put("error", "Validation failed");
            body.put("errors", errors);
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(body)
                    .build());
        }

        // Proceed with transactional import
        try {
            em.getTransaction().begin();
            int created = 0;
            for (Organization o : items) {
                em.persist(o);
                em.flush();
                created++;
            }
            em.getTransaction().commit();
            em.clear();

            job.setStatus(ImportStatus.SUCCESS);
            job.setItemsAdded(created);
            job.setFinishedAt(new Date());
            importRepo.save(job);
            return job;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            job.setStatus(ImportStatus.FAILED);
            job.setItemsAdded(0);
            job.setFinishedAt(new Date());
            job.setErrorMessage(ex.getMessage());
            importRepo.save(job);
            throw ex;
        }
    }
}
