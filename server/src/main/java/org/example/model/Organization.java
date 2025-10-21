package org.example.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Date;

@Entity
@Table(name = "organizations", uniqueConstraints = {@UniqueConstraint(columnNames = {"full_name"})})
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @NotEmpty
    @Column(nullable = false)
    private String name;

    @NotNull
    @Embedded
    private Coordinates coordinates;

    @NotNull
    @Column(name = "creation_date", nullable = false)
    private Date creationDate;

    @NotNull
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "official_street")),
        @AttributeOverride(name = "zipCode", column = @Column(name = "official_zip_code", length = 30, nullable = false))
    })
    private Address officialAddress;

    @Min(1)
    @Column(name = "annual_turnover", nullable = false)
    private long annualTurnover;

    @Min(1)
    @Column(name = "employees_count", nullable = false)
    private long employeesCount;

    @DecimalMin(value = "0.0001")
    private Double rating;

    @Size(max = 1040)
    @Column(name = "full_name", length = 1040, unique = true)
    private String fullName;

    @Enumerated(EnumType.STRING)
    private OrganizationType type;

    @NotNull
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "postal_street")),
        @AttributeOverride(name = "zipCode", column = @Column(name = "postal_zip_code", length = 30, nullable = false))
    })
    private Address postalAddress;

    public Organization() {
        this.creationDate = new Date();
    }

    @PrePersist
    public void prePersist() {
        if (creationDate == null) creationDate = new Date();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    public Date getCreationDate() { return creationDate; }
    public Address getOfficialAddress() { return officialAddress; }
    public void setOfficialAddress(Address officialAddress) { this.officialAddress = officialAddress; }
    public long getAnnualTurnover() { return annualTurnover; }
    public void setAnnualTurnover(long annualTurnover) { this.annualTurnover = annualTurnover; }
    public long getEmployeesCount() { return employeesCount; }
    public void setEmployeesCount(long employeesCount) { this.employeesCount = employeesCount; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public OrganizationType getType() { return type; }
    public void setType(OrganizationType type) { this.type = type; }
    public Address getPostalAddress() { return postalAddress; }
    public void setPostalAddress(Address postalAddress) { this.postalAddress = postalAddress; }
}
