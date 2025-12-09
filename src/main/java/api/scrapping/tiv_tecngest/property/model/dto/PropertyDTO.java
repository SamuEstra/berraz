package api.scrapping.tiv_tecngest.property.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class PropertyDTO {

    // --- IDENTIFICADORES ---
    private String tivId;
    private String code;
    private String networkCode;

    // --- DATOS BÁSICOS ---
    private String title;
    // Eliminado subtitle
    private String type;
    private String location;
    private String description;
    // Eliminado urlDetail

    // --- OPERACIÓN Y PRECIO ---
    private String operationType;
    private String currency;
    private BigDecimal price;

    // --- ATRIBUTOS DINÁMICOS ---
    private String antiquity;
    private String condition;
    private String orientation;
    private String expenses;
    private String zoning;

    // --- DIMENSIONES ---
    private String totalArea;
    private String coveredArea;
    private String landArea;
    private Map<String, String> otherAreas;

    // --- HABITABILIDAD ---
    private Integer rooms;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer garages;
    private Integer pax;

    // --- LISTAS Y DETALLES ---
    private List<String> tags;
    private List<String> amenities;
    private Map<String, String> details;
}