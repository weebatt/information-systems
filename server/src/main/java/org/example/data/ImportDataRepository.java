package org.example.data;

import jakarta.data.repository.Repository;
import org.example.model.ImportJob;

import java.util.List;

@Repository
public interface ImportDataRepository {
    ImportJob save(ImportJob job);
    ImportJob findById(Long id);
    List<ImportJob> listAll();
    List<ImportJob> listByUser(String username);
}
