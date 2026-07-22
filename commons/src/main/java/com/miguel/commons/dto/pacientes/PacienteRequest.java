package com.miguel.commons.dto.pacientes;

import jakarta.validation.constraints.*;

public record PacienteRequest(
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre es requerido y debe tener entre 3 y 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 1, max = 50, message = "El apellido paterno es requerido y debe tener entre 3 y 50 caracteres")
        String apellidoPaterno,

        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 1, max = 50, message = "El apellido materno es requerido y debe tener entre 3 y 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "La edad es requerida")
        @Min(value = 18, message = "La edad minima es de 18 años")
        @Max(value = 100, message = "La edad maxima es de 100 años")
        Short edad,

        @NotNull(message = "El peso es requerida")
        @DecimalMin(value = "1.0", message = "El peso minima es de 18 años")
        @DecimalMax(value = "200", message = "El peso maxima es de 100 años")
        Double peso,

        @NotNull(message = "La estatura es requerida")
        @DecimalMin(value = "1.0", message = "La estatura minima es de 18 años")
        @DecimalMax(value = "2.0", message = "La estatura maxima es de 100 años")
        Double estatura,

        @NotBlank(message = "El email es requerido")
        @Size(min = 1, max = 100, message = "El email es requerido y debe tener entre 3 y 50 caracteres")
        @Email(message = "El amail debe tener el formato correcto correo@dominio.com")
        String email,

        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}", message = "El telefono es requerido y debe tener maximo 100 caracteres")
        String telefono,

        @NotBlank(message = "La direccion es requerida")
        @Size(min=1, max=250, message = "La direccion debe estar entre 1 y 150 caracteres")
        String direccion
) {
}
