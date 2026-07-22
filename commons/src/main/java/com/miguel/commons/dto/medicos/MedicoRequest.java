package com.miguel.commons.dto.medicos;

import jakarta.validation.constraints.*;

public record MedicoRequest(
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

        @NotBlank(message = "El email es requerido")
        @Size(min = 1, max = 100, message = "El email es requerido y debe tener entre 3 y 50 caracteres")
        @Email(message = "El amail debe tener el formato correcto correo@dominio.com")
        String email,

        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}", message = "El telefono es requerido y debe tener maximo 100 caracteres")
        String telefono,

        @NotBlank(message = "La cedula profesional es requerida")
        @Size(min = 12, max = 12, message = "La cedula profesional es requerida y debe tener exactamente 12 caracteres")
        String cedulaProfesional,

        @NotNull(message = "La especialidad es requerida")
        @Positive(message = "La especialidad debe ser positiva")
        Long idEspecialidad
) {
}
