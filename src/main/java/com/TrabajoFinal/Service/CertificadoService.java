package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Repository.CertificadoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CertificadoService {

    private final CertificadoRepository certificadoRepository;

    @Transactional(readOnly = true)
    public List<Certificado> getCertificados(Empresa empresa) {
        return certificadoRepository.findByEmpresaAndEstadoOrderByFechaEmisionDesc(empresa, Certificado.APROBADO);
    }
}