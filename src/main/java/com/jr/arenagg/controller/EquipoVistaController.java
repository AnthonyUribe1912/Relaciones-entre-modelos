package com.jr.arenagg.controller;

import com.jr.arenagg.model.Equipo;
import com.jr.arenagg.service.EquipoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/equipos")
public class EquipoVistaController {

    private EquipoService equipoService;

    public EquipoVistaController(EquipoService equipoService){
        this.equipoService = equipoService;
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
        return "equipos/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return equipoService.traerUno(id)
                .map(equipo -> {
                    model.addAttribute("equipo", equipo);
                    return "equipos/formulario";
                })
                .orElse("redirect:/equipos");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Equipo equipo){
        equipoService.guardar(equipo);
        return "redirect:/equipos";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id){
        equipoService.eliminar(id);
        return "redirect:/equipos";
    }
}
