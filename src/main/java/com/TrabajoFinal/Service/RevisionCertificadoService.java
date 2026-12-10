package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.AprobacionCertificado;
import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.HistorialCertificado;
import com.TrabajoFinal.Domain.Medicion;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.AprobacionCertificadoRepository;
import com.TrabajoFinal.Repository.CertificadoRepository;
import com.TrabajoFinal.Repository.HistorialCertificadoRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-011: flujo de aprobación de certificados de buen funcionamiento.
 */
@Service
public class RevisionCertificadoService {

    @Autowired
    private MessageSource mensajes;

    // Usa el idioma elegido en la sesión para los textos del certificado.
    private String mensaje(String clave, Object... argumentos) {
        return mensajes.getMessage(clave, argumentos, LocaleContextHolder.getLocale());
    }

    /* Rangos de referencia para resaltar valores en la revisión.
       Son referenciales: ajustarlos según la normativa que use el equipo. */
    public static final BigDecimal KVP_MIN = new BigDecimal("25");
    public static final BigDecimal KVP_MAX = new BigDecimal("150");
    public static final BigDecimal MA_MIN = new BigDecimal("1");
    public static final BigDecimal MA_MAX = new BigDecimal("1000");
    public static final BigDecimal TIEMPO_MIN = new BigDecimal("0.001");
    public static final BigDecimal TIEMPO_MAX = new BigDecimal("5");
    public static final BigDecimal DOSIS_MAX = new BigDecimal("0.5");

    @Autowired
    private CertificadoRepository certificadoRepository;

    @Autowired
    private AprobacionCertificadoRepository aprobacionRepository;

    @Autowired
    private HistorialCertificadoRepository historialRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<Certificado> listar(String estado, Long idEmpresa) {
        // Si no viene estado se traen todos, si viene se filtra en la consulta
        List<Certificado> lista = (estado == null || estado.isBlank())
                ? certificadoRepository.findAllByOrderByIdCertificadoDesc()
                : certificadoRepository.findByEstadoOrderByIdCertificadoDesc(estado);

        if (idEmpresa == null) {
            return lista;
        }
        // El filtro por empresa se hace en memoria con stream porque son pocos registros
        return lista.stream()
                .filter(c -> c.getEmpresa() != null
                        && idEmpresa.equals(c.getEmpresa().getIdEmpresa()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Certificado buscar(Long idCertificado) {
        // findById devuelve un Optional, si viene vacío se lanza la excepción
        return certificadoRepository.findById(idCertificado)
                .orElseThrow(() -> new IllegalArgumentException(
                        mensaje("supervisor.revision.noExiste")));
    }

    @Transactional(readOnly = true)
    public List<Certificado> ultimosPendientes() {
        return certificadoRepository.findTop5ByEstadoOrderByIdCertificadoDesc(Certificado.PENDIENTE);
    }

    @Transactional(readOnly = true)
    public long contar(String estado) {
        return certificadoRepository.countByEstado(estado);
    }

    @Transactional(readOnly = true)
    public List<AprobacionCertificado> aprobaciones(Long idCertificado) {
        return aprobacionRepository
                .findByCertificadoIdCertificadoOrderByFechaAprobacionDesc(idCertificado);
    }

    @Transactional(readOnly = true)
    public List<HistorialCertificado> historial(Long idCertificado) {
        return historialRepository
                .findByCertificadoIdCertificadoOrderByFechaCambioDesc(idCertificado);
    }

    // Aprobar: el comentario es opcional
    @Transactional
    public Certificado aprobar(Long idCertificado, String comentario, String correoSupervisor) {
        return decidir(idCertificado, Certificado.APROBADO, comentario, correoSupervisor);
    }

    // Rechazar: aquí sí es obligatorio decir el motivo, para que el técnico sepa qué corregir
    @Transactional
    public Certificado rechazar(Long idCertificado, String comentario, String correoSupervisor) {
        if (comentario == null || comentario.isBlank()) {
            throw new IllegalStateException(
                    mensaje("supervisor.modal.validacionRechazo"));
        }
        return decidir(idCertificado, Certificado.RECHAZADO, comentario, correoSupervisor);
    }

    /**
     * Cambia el estado del certificado y deja la trazabilidad en
     * aprobacion_certificado e historial_certificado (todo en una transacción).
     */
    private Certificado decidir(Long idCertificado, String nuevoEstado,
            String comentario, String correoSupervisor) {

        Certificado certificado = buscar(idCertificado);

        // Solo se puede decidir sobre certificados pendientes,
        // así se evita aprobar dos veces o cambiar uno ya rechazado
        if (!certificado.isPendiente()) {
            String estado = certificado.getEstado();
            String etiqueta = mensajes.getMessage("certificados." + estado.toLowerCase(java.util.Locale.ROOT),
                    null, estado, LocaleContextHolder.getLocale());
            throw new IllegalStateException(mensaje("supervisor.revision.yaRevisado",
                    certificado.getCodigoCertificado(), etiqueta));
        }

        Usuario supervisor = usuarioRepository.findByCorreo(correoSupervisor);
        // Se guarda el estado anterior antes de cambiarlo, para el historial
        String estadoAnterior = certificado.getEstado();
        LocalDateTime ahora = LocalDateTime.now();

        // 1) Se cambia el estado del certificado
        certificado.setEstado(nuevoEstado);
        certificadoRepository.save(certificado);

        // 2) Se registra quién lo revisó y su comentario

        AprobacionCertificado aprobacion = new AprobacionCertificado();
        aprobacion.setCertificado(certificado);
        aprobacion.setUsuario(supervisor);
        aprobacion.setEstado(nuevoEstado);
        aprobacion.setFechaAprobacion(ahora);
        // Si el comentario viene vacío se guarda null en vez de un texto en blanco
        aprobacion.setComentario(
                comentario == null || comentario.isBlank() ? null : comentario.trim());
        aprobacionRepository.save(aprobacion);

        // 3) Se guarda el cambio de estado en el historial (auditoría).
        // Como el método es @Transactional, si algo de esto falla no se guarda nada

        HistorialCertificado historial = new HistorialCertificado();
        historial.setCertificado(certificado);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(nuevoEstado);
        historial.setFechaCambio(ahora);
        historial.setUsuarioResponsable(correoSupervisor);
        historialRepository.save(historial);

        return certificado;
    }

    /**
     * Devuelve las alertas de los valores técnicos fuera del rango de referencia,
     * para resaltarlas en la pantalla de revisión.
     */
    public List<String> alertasMedicion(Medicion m) {
        List<String> alertas = new ArrayList<>();
        if (m == null) {
            return alertas;
        }
        // Se revisa cada valor contra su rango y se arma un mensaje por cada uno que falle
        if (fuera(m.getKvp(), KVP_MIN, KVP_MAX)) {
            alertas.add(mensaje("supervisor.revision.rango", "kVp", KVP_MIN, KVP_MAX));
        }
        if (fuera(m.getMa(), MA_MIN, MA_MAX)) {
            alertas.add(mensaje("supervisor.revision.rango", "mA", MA_MIN, MA_MAX));
        }
        if (fuera(m.getTiempoExposicion(), TIEMPO_MIN, TIEMPO_MAX)) {
            alertas.add(mensaje("supervisor.revision.rangoTiempo", TIEMPO_MIN, TIEMPO_MAX));
        }
        if (m.getDosis() != null && m.getDosis().compareTo(DOSIS_MAX) > 0) {
            alertas.add(mensaje("supervisor.revision.rangoDosis", DOSIS_MAX));
        }
        return alertas;
    }

    /** Nombres de los campos fuera de rango: kvp, ma, tiempo, dosis. */
    public Set<String> camposFueraDeRango(Medicion m) {
        Set<String> campos = new HashSet<>();
        if (m == null) {
            return campos;
        }
        if (fuera(m.getKvp(), KVP_MIN, KVP_MAX)) {
            campos.add("kvp");
        }
        if (fuera(m.getMa(), MA_MIN, MA_MAX)) {
            campos.add("ma");
        }
        if (fuera(m.getTiempoExposicion(), TIEMPO_MIN, TIEMPO_MAX)) {
            campos.add("tiempo");
        }
        if (m.getDosis() != null && m.getDosis().compareTo(DOSIS_MAX) > 0) {
            campos.add("dosis");
        }
        return campos;
    }

    // compareTo se usa porque con BigDecimal no se puede usar < ni >
    private boolean fuera(BigDecimal valor, BigDecimal min, BigDecimal max) {
        return valor != null && (valor.compareTo(min) < 0 || valor.compareTo(max) > 0);
    }
}
