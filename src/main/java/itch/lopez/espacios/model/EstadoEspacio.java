package itch.lopez.espacios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "estados_espacio", uniqueConstraints = @UniqueConstraint(
        name = "uk_estados_espacio_nombre", columnNames = "nombre"))
public class EstadoEspacio {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String nombre;
    @Column(length = 255)
    private String descripcion = "";

    // El usuario decide si este estado habilita el uso del espacio.
    @Column(name = "permite_reservas", nullable = false)
    private Boolean permiteReservas = false;

    @Column(nullable = false)
    private Integer estatus = 1;
}
