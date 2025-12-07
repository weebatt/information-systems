package org.example.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "import_jobs")
public class ImportJob {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImportStatus status;

    @Column(name = "created_at", nullable = false)
    private Date createdAt = new Date();

    @Column(name = "finished_at")
    private Date finishedAt;

    @Column(name = "items_added")
    private Integer itemsAdded;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "errors_json")
    private String errorsJson;

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public ImportStatus getStatus() { return status; }
    public void setStatus(ImportStatus status) { this.status = status; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Date finishedAt) { this.finishedAt = finishedAt; }
    public Integer getItemsAdded() { return itemsAdded; }
    public void setItemsAdded(Integer itemsAdded) { this.itemsAdded = itemsAdded; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getErrorsJson() { return errorsJson; }
    public void setErrorsJson(String errorsJson) { this.errorsJson = errorsJson; }
}
