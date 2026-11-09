package itch.lopez.espacios.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipos_espacio", uniqueConstraints = @UniqueConstraint(
        name = "uk_tipos_espacio_nombre", columnNames = "nombre"))
@Getter @Setter @NoArgsConstructor
public class TipoEspacio {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 120)
    private String nombre;
    
    @Column(length = 255)
    private String descripcion = "";

    @Column(nullable = false)
    private Integer estatus = 1;
}
