package itch.lopez.espacios.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.lopez.espacios.model.TipoEspacio;

public interface TipoEspacioRepository extends JpaRepository<TipoEspacio, Long> {
    Optional<TipoEspacio> findByNombreIgnoreCase(String nombre);
    Optional<TipoEspacio> findByIdAndEstatus(Long id, Integer estatus);
    List<TipoEspacio> findByEstatusOrderByNombreAsc(Integer estatus);
}
