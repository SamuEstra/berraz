package api.scrapping.tiv_tecngest.property.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PropertySummaryDTO {
    private Long databaseId; // El ID autogenerado por Postgres (1, 2, 3...)
    private String code;     // El código visual (BER1820)
}