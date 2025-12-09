package api.scrapping.tiv_tecngest.property.model.dto;

import lombok.Data;

@Data
public class ScrapeRequest {
    private String username;      // Opcional si ya los tenemos en hardcode, pero bueno tenerlo
    private String password;
    private Integer filterType;   // 1=Activo, 2=Tasado, etc. (Default 1)
}