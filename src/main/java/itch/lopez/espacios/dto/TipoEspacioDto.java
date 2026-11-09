package itch.lopez.espacios.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TipoEspacioDto {
    private Long id;
    private String nombre;
    private String descripcion;
    private Integer estatus;
}
