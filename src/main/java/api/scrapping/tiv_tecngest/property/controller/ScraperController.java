package api.scrapping.tiv_tecngest.property.controller;

import api.scrapping.tiv_tecngest.property.model.dto.PropertyDTO;
import api.scrapping.tiv_tecngest.property.model.dto.PropertySummaryDTO;
import api.scrapping.tiv_tecngest.property.model.dto.ScrapeRequest;
import api.scrapping.tiv_tecngest.property.model.dto.ScrapeResponse;
import api.scrapping.tiv_tecngest.property.model.entity.Property;
import api.scrapping.tiv_tecngest.property.service.TivScraperSaveService;
import api.scrapping.tiv_tecngest.property.service.TivScraperWebService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tiv")
public class ScraperController {

    @Autowired
    private TivScraperWebService scraperWebService;

    @Autowired
    private TivScraperSaveService scraperSaveService;

    @PostMapping("/property")
    public ResponseEntity<ScrapeResponse> scrapeProperties(@RequestBody ScrapeRequest request) {
        ScrapeResponse response = new ScrapeResponse();
        
        try {
            // 1. Extraer (Web)
            Integer filter = request.getFilterType() != null ? request.getFilterType() : 1; // Default Activo
            System.out.println("🚀 Iniciando Scraping TIV | Filtro: " + filter);
            
            List<PropertyDTO> extractedData = scraperWebService.executeScraping(filter);

            // 2. Guardar (BD)
            System.out.println("💾 Guardando " + extractedData.size() + " propiedades...");
            List<Property> savedEntities = scraperSaveService.saveProperties(extractedData);

            // 3. Mapear Respuesta Resumida
            List<PropertySummaryDTO> summaries = new ArrayList<>();
            for (Property p : savedEntities) {
                summaries.add(new PropertySummaryDTO(p.getId(), p.getCode()));
            }

            response.setSuccess(true);
            response.setMessage("Proceso finalizado. Registros nuevos: " + savedEntities.size());
            response.setProcessedProperties(summaries);
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.setSuccess(false);
            response.setError(e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(response);
        }
    }
}