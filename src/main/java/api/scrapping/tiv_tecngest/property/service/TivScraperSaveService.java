package api.scrapping.tiv_tecngest.property.service;

import api.scrapping.tiv_tecngest.property.model.dto.PropertyDTO;
import api.scrapping.tiv_tecngest.property.model.entity.Property;
import api.scrapping.tiv_tecngest.property.repository.PropertyRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class TivScraperSaveService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Transactional
    public List<Property> saveProperties(List<PropertyDTO> dtos) {
        List<Property> savedEntities = new ArrayList<>();

        for (PropertyDTO dto : dtos) {
            // Verificación doble (aunque el scraper ya filtra)
            if (propertyRepository.existsByTivId(dto.getTivId())) {
                System.out.println("⏭️ Omitiendo guardado duplicado: " + dto.getCode());
                continue;
            }

            Property entity = new Property();
            
            // Mapeo directo DTO -> Entity
            entity.setTivId(dto.getTivId());
            entity.setCode(dto.getCode());
            entity.setNetworkCode(dto.getNetworkCode());
            entity.setTitle(dto.getTitle());
            entity.setType(dto.getType());
            entity.setLocation(dto.getLocation());
            entity.setDescription(dto.getDescription());
            entity.setOperationType(dto.getOperationType());
            entity.setCurrency(dto.getCurrency());
            entity.setPrice(dto.getPrice());
            
            entity.setAntiquity(dto.getAntiquity());
            entity.setCondition(dto.getCondition());
            entity.setOrientation(dto.getOrientation());
            entity.setExpenses(dto.getExpenses());
            entity.setZoning(dto.getZoning());
            
            entity.setTotalArea(dto.getTotalArea());
            entity.setCoveredArea(dto.getCoveredArea());
            entity.setLandArea(dto.getLandArea());
            
            entity.setRooms(dto.getRooms());
            entity.setBedrooms(dto.getBedrooms());
            entity.setBathrooms(dto.getBathrooms());
            entity.setGarages(dto.getGarages());
            entity.setPax(dto.getPax());
            
            // JSONBs
            entity.setTags(dto.getTags());
            entity.setAmenities(dto.getAmenities());
            entity.setDetails(dto.getDetails());
            entity.setOtherAreas(dto.getOtherAreas());

            // Guardar y agregar a la lista de retorno
            savedEntities.add(propertyRepository.save(entity));
            System.out.println("💾 Guardado en BD: " + entity.getCode());
        }
        return savedEntities;
    }
}