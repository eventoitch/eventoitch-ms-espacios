package itch.lopez.espacios.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import itch.lopez.espacios.model.Espacio;

public interface EspacioRepository extends JpaRepository<Espacio, Long> {
    @EntityGraph(attributePaths = {"tipo", "estado"})
    List<Espacio> findByEstatusOrderByIdAsc(Integer estatus);

    @EntityGraph(attributePaths = {"tipo", "estado"})
    Optional<Espacio> findByIdAndEstatus(Long id, Integer estatus);

    @Query("""
            select e from Espacio e join fetch e.tipo t join fetch e.estado s
            where e.estatus = 1 and t.estatus = 1 and s.estatus = 1
              and s.permiteReservas = true order by e.id
            """)
    List<Espacio> buscarDisponibles();

    Optional<Espacio> findByNombreIgnoreCaseAndUbicacionFisicaIgnoreCase(
            String nombre, String ubicacionFisica);

    // Si se reciben ambos filtros, deben coincidir ambos (AND).
    // Los parámetros se enlazan, no se concatenan como SQL.
    @Query("""
            select e from Espacio e join fetch e.tipo t join fetch e.estado s
            where e.estatus = :estatus
              and (:nombre is null or lower(e.nombre) like :nombre escape '!')
              and (:tipo is null or lower(t.nombre) = :tipo)
              and (:idTipo is null or t.id = :idTipo)
            order by e.id
            """)
    List<Espacio> buscar(@Param("nombre") String nombre,
            @Param("tipo") String tipo, @Param("idTipo") Long idTipo,
            @Param("estatus") Integer estatus);

    boolean existsByTipo_IdAndEstatus(Long idTipo, Integer estatus);
    boolean existsByEstado_IdAndEstatus(Long idEstado, Integer estatus);
}
