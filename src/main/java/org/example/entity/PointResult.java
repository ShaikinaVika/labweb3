package org.example.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "point_results")
@NamedQuery(name = "PointResult.findAll",
        query = "SELECT p FROM PointResult p ORDER BY p.timestamp DESC")
public class PointResult implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "x_value", nullable = false)
    private Double x;

    @Column(name = "y_value", nullable = false)
    private Double y;

    @Column(name = "r_value", nullable = false)
    private Double r;

    @Column(name = "result", nullable = false)
    private Boolean result;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    // Добавьте это поле для отображения
    @Transient
    private String formattedTimestamp;

    public PointResult() {}

    public PointResult(Double x, Double y, Double r, Boolean result) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.result = result;
        this.timestamp = LocalDateTime.now();
        this.formattedTimestamp = formatTimestamp();
    }

    private String formatTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        return timestamp.format(formatter);
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }

    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }

    public Double getR() { return r; }
    public void setR(Double r) { this.r = r; }

    public Boolean getResult() { return result; }
    public void setResult(Boolean result) { this.result = result; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        this.formattedTimestamp = formatTimestamp();
    }

    public String getFormattedTimestamp() {
        if (formattedTimestamp == null && timestamp != null) {
            return formatTimestamp();
        }
        return formattedTimestamp;
    }
}