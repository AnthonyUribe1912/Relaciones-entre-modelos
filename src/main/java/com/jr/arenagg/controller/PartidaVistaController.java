package com.jr.arenagg.controller;

import com.jr.arenagg.model.Partida;
import com.jr.arenagg.service.EquipoService;
import com.jr.arenagg.service.PartidaService;
import com.jr.arenagg.service.TorneoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/partidas")
public class PartidaVistaController {

    private final PartidaService partidaService;
    private final TorneoService torneoService;
    private final EquipoService equipoService;

    public PartidaVistaController(
            PartidaService partidaService,
            TorneoService torneoService,
            EquipoService equipoService
    ) {
        this.partidaService = partidaService;
        this.torneoService = torneoService;
        this.equipoService = equipoService;
    }

    //LISTA
    @GetMapping
    public String lista(Model model){
        model.addAttribute("partidas", partidaService.traerTodos());
        return "partidas/lista";
    }

    //FORMULARIO VACÍO
    @GetMapping("/nuevo")
    public String nuevo(Model model){
        model.addAttribute("partida", new Partida());
        cargarOpciones(model);
        return "partidas/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return partidaService.traerUno(id)
                .map(partida -> {
                    model.addAttribute("partida", partida);
                    cargarOpciones(model);
                    return "partidas/formulario";
                })
                .orElse("redirect:/partidas");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Partida partida,
            @RequestParam Integer torneoId,
            @RequestParam Integer equipoLocalId,
            @RequestParam Integer equipoVisitanteId,
            Model model
    ) {
        partida.setTorneo(torneoService.traerUno(torneoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el torneo seleccionado"
                )));
        partida.setEquipoLocal(equipoService.traerUno(equipoLocalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el equipo local seleccionado"
                )));
        partida.setEquipoVisitante(equipoService.traerUno(equipoVisitanteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el equipo visitante seleccionado"
                )));

        if (equipoLocalId.equals(equipoVisitanteId)) {
            model.addAttribute("error", "El equipo local y visitante deben ser distintos.");
            cargarOpciones(model);
            return "partidas/formulario";
        }

        partidaService.guardar(partida);
        return "redirect:/partidas";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id){
        partidaService.eliminar(id);
        return "redirect:/partidas";
    }

    private void cargarOpciones(Model model) {
        model.addAttribute("torneos", torneoService.traerTodos());
        model.addAttribute("equipos", equipoService.traerTodos());
    }
}
