package com.miguel.citas.repository;

import com.miguel.citas.entity.Cita;
import com.miguel.citas.enums.EstadoCita;
import com.miguel.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
            Long idPaciente,
            EstadoRegistro estadoRegistro,
            List<EstadoCita> estados
    );

    Optional<Cita> findByIdAndEstadoRegistro(
            Long id,
            EstadoRegistro estadoRegistro
    );

    boolean existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
            Long idMedico,
            EstadoRegistro estadoRegistro,
            List<EstadoCita> estados);

}
