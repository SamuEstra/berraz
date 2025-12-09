package api.scrapping.tiv_tecngest.property.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "properties")
@Data
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- IDENTIFICADORES ---
    @Column(name = "tiv_id", unique = true, nullable = false)
    private String tivId;

    private String code;

    @Column(name = "network_code")
    private String networkCode;

    // --- DATOS PRINCIPALES ---
    @Column(columnDefinition = "TEXT")
    private String title;

    private String type;

    @Column(columnDefinition = "TEXT")
    private String location;

    @Column(columnDefinition = "TEXT")
    private String description;

    // (Eliminados urlDetail y subtitle)

    // --- PRECIO Y OPERACIÓN ---
    @Column(name = "operation_type")
    private String operationType;

    private String currency;
    private BigDecimal price;

    // --- CARACTERÍSTICAS FIJAS ---
    private String antiquity;
    @Column(name = "condition_state")
    private String condition;
    private String orientation;
    private String expenses;
    private String zoning;

    // --- DIMENSIONES (String) ---
    @Column(name = "total_area")
    private String totalArea;

    @Column(name = "covered_area")
    private String coveredArea;

    @Column(name = "land_area")
    private String landArea;

    // --- HABITABILIDAD ---
    private Integer rooms;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer garages;
    private Integer pax;

    // --- DATOS VARIABLES (JSONB) ---
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> tags;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> amenities;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> details;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "other_areas", columnDefinition = "jsonb")
    private Map<String, String> otherAreas;

    // --- METADATA ---
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}