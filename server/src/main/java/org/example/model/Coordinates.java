package org.example.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

@Entity
@Table(name = "coordinates")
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
