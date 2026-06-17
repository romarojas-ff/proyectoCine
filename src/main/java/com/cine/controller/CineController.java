package com.cine.controller;

import com.cine.model.Pelicula;
import com.cine.service.PeliculaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador de la capa de presentación que maneja el flujo de la aplicación web
 * e interactúa con el motor de plantillas Thymeleaf.
 */
@Controller
public class CineController {

    private final PeliculaService peliculaService;

    // Inyección por constructor
    public CineController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    /**
     * Muestra la página de inicio (Cartelera y Formulario de Alta).
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("peliculas", peliculaService.listarTodas());
        model.addAttribute("nuevaPelicula", new Pelicula());
        return "index";
    }

    /**
     * Procesa el formulario de alta de una nueva película.
     */
    @PostMapping("/pelicula")
    public String guardarPelicula(@ModelAttribute("nuevaPelicula") Pelicula nuevaPelicula, 
                                  RedirectAttributes redirectAttributes) {
        peliculaService.guardar(nuevaPelicula);
        redirectAttributes.addFlashAttribute("mensajeExito", "Película '" + nuevaPelicula.getTitulo() + "' agregada correctamente a la cartelera.");
        return "redirect:/";
    }

    /**
     * Procesa la compra de entradas para una película.
     */
    @PostMapping("/pelicula/comprar")
    public String comprarEntradas(@RequestParam("id") Long id, 
                                  @RequestParam("cantidad") int cantidad, 
                                  RedirectAttributes redirectAttributes) {
        boolean exito = peliculaService.venderEntrada(id, cantidad);
        if (exito) {
            redirectAttributes.addFlashAttribute("mensajeExito", "¡Compra realizada con éxito!");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo realizar la compra. Verifique los asientos disponibles.");
        }
        return "redirect:/";
    }

    /**
     * Procesa la eliminación de una película. Compatible nativamente con formularios HTML.
     */
    @PostMapping("/pelicula/eliminar/{id}")
    public String eliminarPelicula(@PathVariable("id") Long id, 
                                   RedirectAttributes redirectAttributes) {
        peliculaService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "La película ha sido retirada de la cartelera.");
        return "redirect:/";
    }
}
