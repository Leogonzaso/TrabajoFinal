package com.TrabajoFinal.Dto;

import com.TrabajoFinal.Domain.ParticipanteCurso;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Participante de un curso con el estado de vigencia calculado
 * (VIGENTE, POR_VENCER, VENCIDO o SIN_FECHA).
 */
@Getter
@AllArgsConstructor
public class VigenciaParticipante {

    private final ParticipanteCurso participante;

    private final LocalDate vencimiento;

    private final String estadoVigencia;

    private final long diasRestantes;

    public String getEstadoTexto() {
        switch (estadoVigencia) {
            case "VENCIDO":
                return "Vencido";
            case "POR_VENCER":
                return "Por vencer";
            case "VIGENTE":
                return "Vigente";
            default:
                return "Sin fecha";
        }
    }

    public String getEstadoColor() {
        switch (estadoVigencia) {
            case "VENCIDO":
                return "danger";
            case "POR_VENCER":
                return "warning";
            case "VIGENTE":
                return "success";
            default:
                return "secondary";
        }
    }
}
