package com.miguel.pacientes.repository;

import com.miguel.commons.enums.EstadoRegistro;
import com.miguel.pacientes.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    List<Paciente> findByEstadoRegistro(EstadoRegistro estadoRegistro);
    Optional<Paciente> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    boolean existsByEmailIgnoreCaseAndEstadoRegistro(String email, EstadoRegistro estadoRegistro);
    boolean existsByTelefonoIgnoreCaseAndEstadoRegistro(String telefono, EstadoRegistro estadoRegistro);
    boolean existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(String email, EstadoRegistro estadoRegistro, Long id);
    boolean existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(String telefono, EstadoRegistro estadoRegistro, Long id);
}
