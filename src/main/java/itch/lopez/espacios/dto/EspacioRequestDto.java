package itch.lopez.espacios.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class EspacioRequestDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre debe tener máximo 120 caracteres")
    private String nombre;
    @NotNull(message = "El identificador del tipo de espacio es obligatorio")
    @Positive(message = "El identificador del tipo debe ser mayor que cero")
    private Long idTipo;
    @NotNull(message = "La capacidad es obligatoria")
    @Positive(message = "La capacidad debe ser mayor que cero")
    private Integer capacidad;
    @NotNull(message = "Debes indicar si el espacio es al aire libre")
    private Boolean esAlAireLibre;
    @NotBlank(message = "La ubicación física es obligatoria")
    @Size(max = 255, message = "La ubicación debe tener máximo 255 caracteres")
    private String ubicacionFisica;
    @NotNull(message = "El identificador del estado del espacio es obligatorio")
    @Positive(message = "El identificador del estado debe ser mayor que cero")
    private Long idEstado;
}
