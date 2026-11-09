package itch.lopez.espacios.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EspacioDto {
    private Long id;
    private String nombre;
    private String fotoLugar;
    private Long idTipo;
    private String tipo;
    private Integer capacidad;
    private Boolean esAlAireLibre;
    private String ubicacionFisica;
    private Long idEstado;
    private String estado;
    private Boolean permiteReservas;
    private Integer estatus;
}
