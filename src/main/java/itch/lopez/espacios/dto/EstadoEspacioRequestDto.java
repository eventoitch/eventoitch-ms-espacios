package itch.lopez.espacios.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class EstadoEspacioRequestDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre debe tener máximo 120 caracteres")
    private String nombre;
    @Size(max = 255, message = "La descripción debe tener máximo 255 caracteres")
    private String descripcion = "";

    @NotNull(message = "Debes indicar si el estado permite reservas")
    private Boolean permiteReservas;
}
