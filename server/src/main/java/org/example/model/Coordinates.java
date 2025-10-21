package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

@Embeddable
public class Coordinates {
    @NotNull
    @Column(name = "coord_x", nullable = false)
    private Integer x;

    @NotNull
    @DecimalMin(value = "-25.9999")
    @Column(name = "coord_y", nullable = false)
    private Double y;

    public Coordinates() {}

    public Coordinates(Integer x, Double y) {
        this.x = x;
        this.y = y;
    }

    public Integer getX() { return x; }
    public void setX(Integer x) { this.x = x; }
    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }
}
