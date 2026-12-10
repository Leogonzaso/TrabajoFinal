package com.TrabajoFinal.controller;

import com.TrabajoFinal.Domain.ItemCarrito;
import com.TrabajoFinal.Repository.UsuarioRepository;
import com.TrabajoFinal.Service.CarritoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.TrabajoFinal.Domain.Cotizacion;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/cliente/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    public CarritoController(CarritoService carritoService, UsuarioRepository usuarioRepository) {
        this.carritoService = carritoService;
        this.usuarioRepository = usuarioRepository;
    }

    //MOSTRAR CARRITO
    @GetMapping
    public String listado(HttpSession session, Model model) {
        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);

        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));
        model.addAttribute("unidades", carritoService.contarUnidades(carrito));
        model.addAttribute("activePage", "carrito");

        return "cliente/carrito";
    }
    // --- 2. AGREGAR SERVICIO AL CARRITO ---

    @PostMapping("/agregar")
    public ModelAndView agregar(
            @RequestParam("idItem") Long idItem,
            HttpSession session,
            Model model) {
        try {
            System.out.println("Entro al carrito");
            // 1. Obtener el carrito de la sesión
            List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);

            // 2. Ejecutar la lógica de negocio (el Service asume cantidad = 1)
            carritoService.agregarItem(carrito, idItem);

            // 3. Guardar el carrito actualizado en la sesión
            carritoService.guardarCarrito(session, carrito);

            // 4. Recalcular y actualizar el Model con los datos necesarios
            model.addAttribute("carritoTotal", carritoService.calcularTotal(carrito));
            model.addAttribute("listaItems", carrito);
            model.addAttribute("unidades", carritoService.contarUnidades(carrito));

        } catch (IllegalArgumentException e) {
            // 5. Manejo de errores (p. ej., el servicio no existe)
            model.addAttribute("errorMensaje", e.getMessage());
        } catch (RuntimeException e) {
            model.addAttribute("errorMensaje", "cliente.carrito.errorAgregar");
        }

        // 6. Retornar el fragmento HTML
        return new ModelAndView("cliente/carrito-fragmentos :: verCarrito", model.asMap());
    }
    // ELIMINAR SERVICIO DEL CARRITO 

    @PostMapping("/eliminar/{idItem}")
    public String eliminarItem(
            @PathVariable("idItem") Long idItem,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
        carritoService.eliminarItem(carrito, idItem);
        carritoService.guardarCarrito(session, carrito);

        redirectAttributes.addFlashAttribute("exito", "cliente.carrito.eliminado");
        return "redirect:/cliente/carrito";
    }

    // MOSTRAR PANTALLA PARA MODIFICAR
    @GetMapping("/modificar/{idItem}")
    public String modificar(
            @PathVariable("idItem") Long idItem,
            HttpSession session,
            Model model) {

        // 1. Obtener la lista del carrito de la sesión
        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);

        // 2. Buscar el servicio en la lista del carrito
        ItemCarrito itemCarrito = carritoService.buscarItem(carrito, idItem);

        if (itemCarrito == null) {
            // Manejar el caso de que el servicio no esté en el carrito
            System.out.println("Hubo problemas");
            return "redirect:/cliente/carrito";
        }

        // 3. Pasar el servicio encontrado (con su cantidad actual) al modelo
        model.addAttribute("itemCarrito", itemCarrito);
        model.addAttribute("activePage", "carrito");

        // 4. Retornar la vista
        return "cliente/carrito-modifica";
    }

    //ACTUALIZAR CANTIDAD DESDE LA VISTA 
    @PostMapping("/actualizar")
    public String actualizarCantidad(
            @RequestParam("item.idItem") Long idItem,
            @RequestParam("cantidad") int nuevaCantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
            carritoService.actualizarCantidad(carrito, idItem, nuevaCantidad);
            carritoService.guardarCarrito(session, carrito);

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "cliente.carrito.errorActualizar");
        }

        return "redirect:/cliente/carrito";
    }
    // ENVIAR SOLICITUD

    @PostMapping("/enviar")
    public String enviarSolicitud(HttpSession session, Authentication auth,
            RedirectAttributes redirectAttributes) {
        System.out.println("Va a enviar la solicitud");

        try {
            List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);

            // Obtención del usuario autenticado (igual que en ClienteController)
            var usuario = usuarioRepository.findByCorreo(auth.getName());

            // 1. La lógica transaccional ocurre en el servicio
            Cotizacion cotizacion = carritoService.procesarSolicitud(carrito, usuario.getEmpresa());

            // 2. Limpiar el carrito de la sesión después de un envío exitoso
            carritoService.limpiarCarrito(session);

            // 3. Mensaje de éxito con la referencia de la cotización
            redirectAttributes.addFlashAttribute("exito", "cliente.carrito.solicitudEnviada");
            redirectAttributes.addFlashAttribute("referencia", "COT-" + cotizacion.getIdCotizacion());

            // 4. Redirigir a Mis cotizaciones
            return "redirect:/cliente/cotizaciones";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/carrito";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "cliente.carrito.errorEnvio");
            return "redirect:/cliente/carrito";
        }
    }
}
