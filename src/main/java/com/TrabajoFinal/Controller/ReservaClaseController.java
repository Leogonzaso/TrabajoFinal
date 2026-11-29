package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.ClaseCurso;
import com.TrabajoFinal.Domain.ReservaClase;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.UsuarioRepository;
import com.TrabajoFinal.Service.ReservaClaseService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente/reservas")
public class ReservaClaseController {

    private final ReservaClaseService reservaClaseService;
    private final UsuarioRepository usuarioRepository;

    //Este método muestra las próximas clases de la empresa y las reservas del cliente.
    @GetMapping
    public String listado(Model model, Authentication auth) {
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName());
        LocalDateTime ahora = LocalDateTime.now();
        List<ClaseCurso> clases = reservaClaseService.listarClases(usuario, ahora);
        List<ReservaClase> reservas = reservaClaseService.listarReservas(usuario, ahora);
        Map<Long, Integer> cuposDisponibles = new HashMap<>();
        List<Long> clasesReservadas = new ArrayList<>();
        for (ClaseCurso clase : clases) {
            cuposDisponibles.put(clase.getIdClase(), reservaClaseService.cuposDisponibles(clase));
        }
        for (ReservaClase reserva : reservas) {
            clasesReservadas.add(reserva.getClase().getIdClase());
        }
        model.addAttribute("clases", clases);
        model.addAttribute("reservas", reservas);
        model.addAttribute("cuposDisponibles", cuposDisponibles);
        model.addAttribute("clasesReservadas", clasesReservadas);
        model.addAttribute("activePage", "reservas");
        return "cliente/reservas";
    }

    //Este método reserva la clase elegida para el cliente autenticado.
    @PostMapping("/guardar")
    public String guardar(@RequestParam Long idClase, Authentication auth, RedirectAttributes redirect) {
        try {
            reservaClaseService.reservar(idClase, auth.getName());
            redirect.addFlashAttribute("exito", "Clase reservada correctamente.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cliente/reservas";
    }

    //Este método cancela una reserva del cliente autenticado.
    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Long idReserva, Authentication auth, RedirectAttributes redirect) {
        try {
            reservaClaseService.cancelar(idReserva, auth.getName());
            redirect.addFlashAttribute("exito", "Reserva cancelada correctamente.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cliente/reservas";
    }
}
