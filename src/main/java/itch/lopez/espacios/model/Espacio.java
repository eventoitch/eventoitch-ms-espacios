package itch.lopez.espacios.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "espacios", uniqueConstraints = @UniqueConstraint(
        name = "uk_espacios_nombre_ubicacion", columnNames = {"nombre", "ubicacion_fisica"}))
@Getter
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
public class Espacio {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 120)
    private String nombre;
    
    @Column(name = "foto_lugar", length = 255)
    private String fotoLugar;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo", nullable = false,
            foreignKey = @ForeignKey(name = "fk_espacios_tipo"))
    private TipoEspacio tipo;
    
    @Column(nullable = false)
    private Integer capacidad;
    
    @Column(name = "es_al_aire_libre", nullable = false)
    private Boolean esAlAireLibre = false;
    
    @Column(name = "ubicacion_fisica", nullable = false, length = 255)
    private String ubicacionFisica;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_estado", nullable = false,
            foreignKey = @ForeignKey(name = "fk_espacios_estado"))
    private EstadoEspacio estado;
    
    @Column(nullable = false)
    private Integer estatus = 1;
}
