package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Entity
@Cacheable(true)
@Table(name = "coordinates")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Coordinates {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "x", nullable = false)
    private Integer x;

    @NotNull
    @DecimalMin(value = "-25.9999")
    @Column(name = "y", nullable = false)
    private Double y;

    public Coordinates() {}

    public Coordinates(Integer x, Double y) {
        this.x = x;
        this.y = y;
    }

    public Long getId() { return id; }
    public Integer getX() { return x; }
    public void setX(Integer x) { this.x = x; }
    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }
}
