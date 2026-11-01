package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Repository.EmpresaRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpresaService {

    @Autowired
    private EmpresaRepository empresaRepository;

    @Transactional(readOnly = true)
    public List<Empresa> listar() {
        return empresaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Empresa buscar(Long id) {
        return empresaRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException(
                        "Empresa no encontrada."));
    }

    @Transactional
    public void guardar(Empresa datos) {

        if (datos.getNombre() == null
                || datos.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la empresa es obligatorio.");
        }

        Empresa empresa = datos.getIdEmpresa() == null
                ? new Empresa()
                : buscar(datos.getIdEmpresa());

        empresa.setNombre(datos.getNombre().trim());
        empresa.setCedulaJuridica(datos.getCedulaJuridica());
        empresa.setDireccion(datos.getDireccion());
        empresa.setTelefono(datos.getTelefono());
        empresa.setCorreo(datos.getCorreo());

        empresa.setEstado(
                "INACTIVA".equals(datos.getEstado())
                ? "INACTIVA" : "ACTIVA");

        empresaRepository.save(empresa);
    }

    @Transactional
    public void cambiarEstado(Long id) {

        Empresa empresa = buscar(id);

        if ("ACTIVA".equals(empresa.getEstado())) {
            empresa.setEstado("INACTIVA");
        } else {
            empresa.setEstado("ACTIVA");
        }

        empresaRepository.save(empresa);
    }

}
