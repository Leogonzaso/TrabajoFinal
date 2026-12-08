/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;

/**
 *
 * @author leogo
 */
import com.TrabajoFinal.Domain.Item;
import com.TrabajoFinal.Domain.Producto;
import com.TrabajoFinal.Repository.CertificadoRepository;
import com.TrabajoFinal.Repository.ProductoRepository;
import com.TrabajoFinal.Repository.ItemRepository;
import com.TrabajoFinal.Repository.MovInventarioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.TrabajoFinal.Repository.MedicionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/tecnico")
public class TecnicoController {

    @Autowired
    private MovInventarioRepository movInventarioRepository;
    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CertificadoRepository certificadoRepository;
    @Autowired
    private MedicionRepository medicionRepository;

    @GetMapping("/inicio")
    public String inicio(Model model) {

        model.addAttribute("activePage", "inicio");

        model.addAttribute(
                "totalMediciones",
                medicionRepository.findAll().size());

        model.addAttribute(
                "totalProductos",
                productoRepository.findAll().size());

        model.addAttribute(
                "alertas",
                productoRepository.findByStockActualLessThanEqual(5));

        model.addAttribute(
                "totalCertificados",
                certificadoRepository.findAll().size());
        
        model.addAttribute(
        "mediciones",
        medicionRepository.findAll());
        return "tecnico/inicio";
    }

    @GetMapping("/cursos")
    public String empresas(Model model) {

        model.addAttribute("activePage", "cursos");

        return "tecnico/cursos";
    }

    @GetMapping("/certificados")
    public String certificados(Model model) {

        model.addAttribute("activePage", "certificados");

        model.addAttribute(
                "mediciones",
                medicionRepository.findAll());

        model.addAttribute(
                "certificadoRepository",
                certificadoRepository);

        return "tecnico/certificados";
    }

    @GetMapping("/inventario")
    public String inventario(Model model) {

        model.addAttribute(
                "activePage",
                "inventario");

        model.addAttribute(
                "productos",
                productoRepository.findAllConItem());

        model.addAttribute(
                "alertas",
                productoRepository.findByStockActualLessThanEqual(5));

        model.addAttribute(
                "item",
                new Item());

        return "tecnico/inventario";
    }

    @GetMapping("/inventario/editar/{id}")
    public String editarInventario(
            @PathVariable Long id,
            Model model) {

        Item item
                = itemRepository.findById(id)
                        .orElseThrow();

        model.addAttribute(
                "activePage",
                "inventario");

        model.addAttribute(
                "item",
                item);

        model.addAttribute(
                "productos",
                productoRepository.findAllConItem());

        model.addAttribute(
                "alertas",
                productoRepository.findByStockActualLessThanEqual(5));

        return "tecnico/inventario";
    }

    @PostMapping("/inventario/guardar")
    public String guardarInventario(
            @ModelAttribute Item item) {

        if (item.getEstado() == null) {
            item.setEstado("ACTIVO");
        }

        itemRepository.save(item);

        return "redirect:/tecnico/inventario";
    }

    @PostMapping("/inventario/inactivar/{id}")
    public String inactivarInventario(
            @PathVariable Long id) {

        Item item
                = itemRepository.findById(id)
                        .orElseThrow();

        item.setEstado("INACTIVO");

        itemRepository.save(item);

        return "redirect:/tecnico/inventario";
    }

    @GetMapping("/inventario/stock/{id}")
    public String editarStock(
            @PathVariable Long id,
            Model model) {

        Producto producto
                = productoRepository.findById(id)
                        .orElseThrow();

        model.addAttribute(
                "activePage",
                "inventario");

        model.addAttribute(
                "producto",
                producto);

        return "tecnico/stockForm";
    }

    @PostMapping("/inventario/stock")
    public String actualizarStock(
            Long idProducto,
            Integer nuevoStock) {

        Producto producto
                = productoRepository.findById(idProducto)
                        .orElseThrow();

        producto.setStockActual(
                nuevoStock);

        productoRepository.save(producto);

        return "redirect:/tecnico/inventario";
    }

    @PostMapping("/inventario/estado/{id}")
    public String cambiarEstadoInventario(
            @PathVariable Long id) {

        Item item
                = itemRepository.findById(id)
                        .orElseThrow();

        if ("ACTIVO".equals(item.getEstado())) {

            item.setEstado("INACTIVO");

        } else {

            item.setEstado("ACTIVO");
        }

        itemRepository.save(item);

        return "redirect:/tecnico/inventario";
    }

    // "Mi cuenta" ahora es la página de perfil compartida por todos los roles
    @GetMapping("/cuenta")
    public String cuenta() {
        return "redirect:/perfil";
    }

}
