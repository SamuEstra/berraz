package api.scrapping.tiv_tecngest.property.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class ScrapeResponse {
    private String message;
    private boolean success;
    private List<PropertySummaryDTO> processedProperties; // Solo ID y Code
    private String error;
}