package itch.lopez.espacios.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.lopez.espacios.model.EstadoEspacio;

public interface EstadoEspacioRepository extends JpaRepository<EstadoEspacio, Long> {
    Optional<EstadoEspacio> findByNombreIgnoreCase(String nombre);
    Optional<EstadoEspacio> findByIdAndEstatus(Long id, Integer estatus);
    List<EstadoEspacio> findByEstatusOrderByNombreAsc(Integer estatus);
}
