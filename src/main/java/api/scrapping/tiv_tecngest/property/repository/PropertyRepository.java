package api.scrapping.tiv_tecngest.property.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import api.scrapping.tiv_tecngest.property.model.entity.Property;

import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    
    // Método clave para no duplicar: Buscar por el ID de TecnoGestión
    boolean existsByTivId(String tivId);

    Optional<Property> findByTivId(String tivId);
}
