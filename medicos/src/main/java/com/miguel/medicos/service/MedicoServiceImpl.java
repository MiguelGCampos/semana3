package com.miguel.medicos.service;

import com.miguel.commons.dto.medicos.MedicoRequest;
import com.miguel.commons.dto.medicos.MedicoResponse;
import com.miguel.commons.enums.DisponibilidadMedico;
import com.miguel.commons.enums.EspecialidadMedico;
import com.miguel.commons.enums.EstadoRegistro;
import com.miguel.commons.exceptions.RecursoNoEncontradoException;
import com.miguel.medicos.entity.Medico;
import com.miguel.medicos.mapper.MedicoMapper;
import com.miguel.medicos.repository.MedicoRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@Slf4j
@Transactional
@AllArgsConstructor
public class MedicoServiceImpl implements MedicoService{
    private final MedicoMapper medicoMapper;
    private final MedicoRepository medicoRepository;

    @Override
    @Transactional(readOnly = true)
    public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {
        log.info("Buscando médico sin estado con id {}", id);

        return medicoMapper.entidadAResponse(medicoRepository.findById(id)
                .orElseThrow(()->new RecursoNoEncontradoException(
                        "Medico sin estado no encontrado con id: {}"+id)));
    }

    @Override
    public void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {
        Medico medico = obtenerMedicoActivoOException(idMedico);

        log.info("Actualizando la disponibilidad del medico con id: {}", idMedico);

        DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico
                .obtenerDisponibilidadPorCodigo(idDisponibilidad);

        DisponibilidadMedico anteriorDisponibilidad = medico.getDisponibilidad();

        medico.actualizarDisponibilidad(nuevaDisponibilidad);

        log.info("Disponibilidad del médico con id {} cambió de {} a {}",
                idMedico, anteriorDisponibilidad, nuevaDisponibilidad);
    }

    @Override
    public List<MedicoResponse> listar() {
        return medicoRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(medicoMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoResponse obtenerPorId(Long id) {
        return medicoMapper.entidadAResponse(obtenerMedicoActivoOException(id));
    }

    @Override
    public MedicoResponse registrar(MedicoRequest request) {
        log.info("Registrando nuevo médico");

        Medico medico = medicoMapper.requestAEntidad(request);

        validarDatosUnicos(request);

        medico.actualizarEspecialidad(EspecialidadMedico
                .obtenerEspecialidadPorCodigo(request.idEspecialidad())
        );

        medicoRepository.save(medico);

        log.info("Nuevo médico {} registrado", medico.getNombre());

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public MedicoResponse actualizar(MedicoRequest request, Long id) {
        Medico medico=obtenerMedicoActivoOException(id);

        log.info("Actualizando medico con id: {}", id);

        validarCambiosUnicos(request, id);

        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad())
        );

        log.info("Medico con id {} actualizado", id);

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public void eliminar(Long id) {
        Medico medico = obtenerMedicoActivoOException(id);

        log.info("Eliminando medico con id: {}", id);

        medico.eliminar();

        log.info("Medico con id {} eliminado", id);
    }

    private Medico obtenerMedicoActivoOException(Long id){
        return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(()->new RecursoNoEncontradoException(
                        "Medico activo no encontrado con id: "+id));
    }

    public void validarDatosUnicos(MedicoRequest request){
        log.info("Validando email único...");
        if(medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO
        )){
            throw new IllegalArgumentException("Ya existe un médico activo registrado con el email: "+request.email());
        }
        log.info("Validando teléfono único...");
        if(medicoRepository.existsByTelefonoIgnoreCaseAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO
        )){
            throw new IllegalArgumentException("Ya existe un médico activo registrado con el teléfono: "+request.telefono());
        }
        log.info("Validando cédula profesional única...");
        if(medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistro(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO
        )){
            throw new IllegalArgumentException("Ya existe un médico activo registrado con la cédula profesional: "+request.cedulaProfesional());
        }
    }

    public void validarCambiosUnicos(MedicoRequest request, Long id){
        log.info("Validando cambio en email único...");
        if(medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id
        )){
            throw new IllegalArgumentException("Ya existe un médico activo registrado con el email: "+request.email());
        }
        log.info("Validando cambio en teléfono único...");
        if(medicoRepository.existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id
        )){
            throw new IllegalArgumentException("Ya existe un médico activo registrado con el teléfono: "+request.telefono());
        }
        log.info("Validando cambio en cédula profesional única...");
        if(medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistroAndIdNot(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO, id
        )){
            throw new IllegalArgumentException("Ya existe un médico activo registrado con la cédula profesional: "+request.cedulaProfesional());
        }
    }
}
