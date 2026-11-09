package itch.lopez.espacios.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EstadoEspacioDto {
    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean permiteReservas;
    private Integer estatus;
}
