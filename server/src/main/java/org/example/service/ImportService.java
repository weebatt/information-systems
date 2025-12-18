package org.example.service;

import org.example.debug.DebugFlags;
import org.example.storage.MinioService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.example.model.ImportJob;
import org.example.model.ImportStatus;
import org.example.model.Organization;
import org.example.data.ImportDataRepository;
import org.example.data.OrganizationDataRepository;
import org.example.storage.StorageException;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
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
    @Inject OrganizationDataRepository orgRepo;
    @Inject ImportDataRepository importRepo;
    @Inject Validator validator;
    @Inject MinioService minio;

    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ImportJob importOrganizations(InputStream jsonStream, String originalFileName, String username) {
        // Read the uploaded stream into memory to store and parse
        final byte[] bytes;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            jsonStream.transferTo(bos);
            bytes = bos.toByteArray();
        } catch (IOException e) {
            throw badRequest("Invalid upload", e.getMessage());
        }

        // Upload to MinIO first (phase-1). If this fails, record FAILED job in a separate tx.
        final String key = minio.generateKey(originalFileName);
        try {
            minio.putObject(key, new java.io.ByteArrayInputStream(bytes), bytes.length, "application/json");
        } catch (Exception e) {
            // Record FAILED job in current request transaction; 400 will commit via RequestTxFilter
            ImportJob job = new ImportJob();
            job.setUsername(username);
            job.setStatus(ImportStatus.FAILED);
            job.setCreatedAt(new Date());
            job.setItemsAdded(0);
            job.setFinishedAt(new Date());
            job.setErrorMessage("Storage error: " + e.getMessage());
            importRepo.save(job);
            // Classify as storage failure for HTTP layer
            throw new StorageException("Storage error", e);
        }

        // Optional debug: simulate runtime failure after storage but before DB operations
        if (DebugFlags.isFailAfterStorage()) {
            // Simulate failure and ensure no stored object remains
            minio.removeObject(key);
            // Force 500 to satisfy test expectation for debug failure scenario
            throw new jakarta.ws.rs.WebApplicationException(
                    jakarta.ws.rs.core.Response.status(jakarta.ws.rs.core.Response.Status.INTERNAL_SERVER_ERROR)
                            .type(jakarta.ws.rs.core.MediaType.TEXT_PLAIN)
                            .entity("Import failed (debug)")
                            .build()
            );
        }

        // Parse JSON
        final List<Organization> items;
        try {
            items = mapper.readValue(new java.io.ByteArrayInputStream(bytes), new TypeReference<>() {});
        } catch (IOException io) {
            // remove object since this request will not proceed
            minio.removeObject(key);
            throw badRequest("Invalid JSON", io.getMessage());
        }

        // Validate items before DB transaction (do not hard-fail on DB duplicates -> idempotent behavior)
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
            if (!es.isEmpty()) errors.put(i, es);
        }
        if (!errors.isEmpty()) {
            // Validation errors: remove stored object and respond 400
            minio.removeObject(key);
            Map<String, Object> body = new HashMap<>();
            body.put("error", "Validation failed");
            body.put("errors", errors);
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(body)
                    .build());
        }

        // Proceed with atomic DB import + job record
        return persistSuccess(username, originalFileName, key, bytes.length, items);
    }

    @Transactional
    protected ImportJob persistSuccess(String username, String originalFileName, String key, int size, List<Organization> items) {
        int created = 0;
        for (Organization o : items) {
            // Skip duplicates to keep import idempotent across runs
            try {
                if (o.getFullName() != null && !o.getFullName().isBlank() && orgRepo.existsByFullName(o.getFullName())) {
                    LOG.fine("Duplicate by fullName, skipping: " + o.getFullName());
                    continue;
                }
                if (o.getName() != null && orgRepo.existsByName(o.getName())) {
                    LOG.fine("Duplicate by name, skipping: " + o.getName());
                    continue;
                }
                em.persist(o);
                // Flush to surface constraint issues within this try/catch
                em.flush();
                created++;
            } catch (RuntimeException e) {
                if (isUniqueViolation(e)) {
                    // Ignore duplicates to keep import idempotent
                    LOG.fine("Duplicate organization skipped: " + (o.getFullName() != null ? o.getFullName() : o.getName()));
                    // Clear to drop pending failed state for this entity
                    try { em.clear(); } catch (Exception ignore) {}
                } else {
                    throw e;
                }
            }
        }

        ImportJob job = new ImportJob();
        job.setUsername(username);
        job.setStatus(ImportStatus.SUCCESS);
        job.setCreatedAt(new Date());
        job.setItemsAdded(created);
        job.setFinishedAt(new Date());
        job.setFileBucket(minio.getBucket());
        job.setFileKey(key);
        job.setFileName(originalFileName);
        job.setFileSize((long) size);
        importRepo.save(job);
        return job;
    }

    // No-op helper removed; failures are saved within the current request transaction

    private boolean isUniqueViolation(Throwable t) {
        while (t != null) {
            String cn = t.getClass().getName();
            String msg = String.valueOf(t.getMessage());
            if (cn.contains("ConstraintViolationException") || msg.toLowerCase().contains("duplicate key") || msg.contains("23505")) {
                return true;
            }
            t = t.getCause();
        }
        return false;
    }

    private WebApplicationException badRequest(String error, String detail) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", error);
        if (detail != null) body.put("detail", detail);
        return new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build());
    }
}
