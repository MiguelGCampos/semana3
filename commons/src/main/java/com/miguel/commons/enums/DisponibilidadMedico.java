package com.miguel.commons.enums;

import com.miguel.commons.exceptions.RecursoNoEncontradoException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

@Getter
@AllArgsConstructor
public enum DisponibilidadMedico {

    DISPONIBLE(1L, "Disponible para atender pacientes", true, true) {
        @Override
        public Set<DisponibilidadMedico> puedeCambiar() {
            return EnumSet.of(EN_CONSULTA, FUERA_DE_TURNO, DE_GUARDIA, NO_DISPONIBLE);
        }
    },
    EN_CONSULTA(2L, "Atendiendo a un paciente actualmente", false, false) {
        @Override
        public Set<DisponibilidadMedico> puedeCambiar() {
            return EnumSet.of(DISPONIBLE);
        }
    },
    FUERA_DE_TURNO(3L, "No se encuentra en turno", false, true) {
        @Override
        public Set<DisponibilidadMedico> puedeCambiar() {
            return EnumSet.of(DISPONIBLE);
        }
    },
    DE_GUARDIA(4L, "Disponible bajo guardia", false, false) {
        @Override
        public Set<DisponibilidadMedico> puedeCambiar() {
            return EnumSet.of(EN_CONSULTA, NO_DISPONIBLE);
        }
    },
    NO_DISPONIBLE(5L, "No disponible por el momento", false, false) {
        @Override
        public Set<DisponibilidadMedico> puedeCambiar() {
            return EnumSet.of(DISPONIBLE, EN_CONSULTA);
        }
    };

    private final Long codigo;

    private final String descripcion;

    private final boolean actualizable;

    private final boolean eliminable;

    public abstract Set<DisponibilidadMedico> puedeCambiar();

    public boolean puedeAsignarseACita() {
        return this == DISPONIBLE || this == DE_GUARDIA;}

    public boolean estaOcupadoPorCitaActiva() {
        return this == EN_CONSULTA || this == NO_DISPONIBLE;
    }

    public boolean puedeCambiarA(DisponibilidadMedico nuevaDisponibilidad){
        return this.puedeCambiar().contains(nuevaDisponibilidad);
    }

    public static DisponibilidadMedico obtenerDisponibilidadPorCodigo(Long codigo) {
        for (DisponibilidadMedico d : values()) {
            if (Objects.equals(d.codigo, codigo)) {
                return d;
            }
        }
        throw new RecursoNoEncontradoException("Código de disponibilidad no válido: " + codigo);
    }
}