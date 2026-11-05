package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.ParticipanteCurso;
import com.TrabajoFinal.Dto.VigenciaParticipante;
import com.TrabajoFinal.Repository.ParticipanteCursoRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta (solo lectura) de cursos y vencimientos para el supervisor.
 * Un curso está "por vencer" cuando faltan 6 meses o menos (HU-014).
 */
@Service
public class CursoConsultaService {

    public static final int MESES_ALERTA = 6;

    @Autowired
    private ParticipanteCursoRepository participanteRepository;

    @Transactional(readOnly = true)
    public List<VigenciaParticipante> listar(Long idEmpresa, Long idCurso, String estado) {
        List<VigenciaParticipante> lista = new ArrayList<>();

        // Se recorren todos los participantes ordenados por fecha de vencimiento
        // y se van descartando los que no cumplen los filtros
        for (ParticipanteCurso p : participanteRepository.findAllByOrderByFechaVencimientoAsc()) {
            if (p.getCurso() == null) {
                continue;
            }
            if (idCurso != null && !idCurso.equals(p.getCurso().getIdCurso())) {
                continue;
            }
            if (idEmpresa != null && (p.getCurso().getEmpresa() == null
                    || !idEmpresa.equals(p.getCurso().getEmpresa().getIdEmpresa()))) {
                continue;
            }
            // El estado se calcula antes de filtrar por estado
            VigenciaParticipante v = calcular(p);
            if (estado != null && !estado.isBlank() && !estado.equals(v.getEstadoVigencia())) {
                continue;
            }
            lista.add(v);
        }
        return lista;
    }

    public long contar(List<VigenciaParticipante> lista, String estado) {
        return lista.stream().filter(v -> estado.equals(v.getEstadoVigencia())).count();
    }

    /** Calcula vencimiento y estado. Si no hay fecha de vencimiento, usa emisión + vigencia del curso. */
    public VigenciaParticipante calcular(ParticipanteCurso p) {
        LocalDate hoy = LocalDate.now();
        LocalDate vence = p.getFechaVencimiento();

        if (vence == null && p.getFechaEmision() != null
                && p.getCurso().getVigenciaMeses() != null) {
            vence = p.getFechaEmision().plusMonths(p.getCurso().getVigenciaMeses());
        }
        if (vence == null) {
            return new VigenciaParticipante(p, null, "SIN_FECHA", 0);
        }

        // Días que faltan (si ya venció el número sale negativo)
        long dias = ChronoUnit.DAYS.between(hoy, vence);
        String estado;
        if (vence.isBefore(hoy)) {
            estado = "VENCIDO";
        } else if (!vence.isAfter(hoy.plusMonths(MESES_ALERTA))) {
            // Vence dentro de los próximos 6 meses
            estado = "POR_VENCER";
        } else {
            estado = "VIGENTE";
        }
        return new VigenciaParticipante(p, vence, estado, dias);
    }
}
