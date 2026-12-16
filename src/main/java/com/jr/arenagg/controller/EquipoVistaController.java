package com.jr.arenagg.controller;

import com.jr.arenagg.model.Equipo;
import com.jr.arenagg.model.Entrenador;
import com.jr.arenagg.service.EquipoService;
import com.jr.arenagg.service.EntrenadorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/equipos")
public class EquipoVistaController {

    private final EquipoService equipoService;
    private final EntrenadorService entrenadorService;

    public EquipoVistaController(EquipoService equipoService, EntrenadorService entrenadorService) {
        this.equipoService = equipoService;
        this.entrenadorService = entrenadorService;
    }

    //LISTA
    @GetMapping
    public String lista(Model model){
        model.addAttribute("equipos", equipoService.traerTodos());
        return "equipos/lista";
    }

    //FORMULARIO VACÍO
    @GetMapping("/nuevo")
    public String nuevo(Model model){
        model.addAttribute("equipo", new Equipo());
        cargarEntrenadores(model, 0);
        return "equipos/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return equipoService.traerUno(id)
                .map(equipo -> {
                    model.addAttribute("equipo", equipo);
                    cargarEntrenadores(model, equipo.getId());
                    return "equipos/formulario";
                })
                .orElse("redirect:/equipos");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Equipo equipo,
            @RequestParam Integer entrenadorId,
            Model model
    ) {
        Entrenador entrenador = entrenadorService.traerUno(entrenadorId).orElse(null);
        if (entrenador == null) {
            model.addAttribute("error", "Selecciona un entrenador válido.");
            cargarEntrenadores(model, equipo.getId());
            return "equipos/formulario";
        }

        equipo.setEntrenador(entrenador);
        if (!equipoService.entrenadorDisponible(entrenadorId, equipo.getId())) {
            model.addAttribute("error", "Ese entrenador ya está asignado a otro equipo.");
            cargarEntrenadores(model, equipo.getId());
            return "equipos/formulario";
        }

        equipoService.guardar(equipo);
        return "redirect:/equipos";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id){
        equipoService.eliminar(id);
        return "redirect:/equipos";
    }

    private void cargarEntrenadores(Model model, int equipoId) {
        model.addAttribute("entrenadores", equipoService.entrenadoresDisponibles(equipoId));
    }
}
