package com.jr.arenagg.service;

import com.jr.arenagg.model.Equipo;
import com.jr.arenagg.model.Entrenador;
import com.jr.arenagg.repository.EquipoRepository;
import com.jr.arenagg.repository.EntrenadorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final EntrenadorRepository entrenadorRepository;

    public EquipoService(EquipoRepository equipoRepository, EntrenadorRepository entrenadorRepository) {
        this.equipoRepository = equipoRepository;
        this.entrenadorRepository = entrenadorRepository;
    }

    //TRAER TODOS
    public List <Equipo> traerTodos(){
        return equipoRepository.findAll();
    }

    //TRAER UNO
    public Optional <Equipo> traerUno(int id){
        return equipoRepository.findById(id);
    }

    public List<Entrenador> entrenadoresDisponibles(int equipoId) {
        Set<Integer> entrenadoresOcupados = equipoRepository.findAll().stream()
                .filter(equipo -> equipo.getId() != equipoId)
                .map(Equipo::getEntrenador)
                .filter(entrenador -> entrenador != null)
                .map(Entrenador::getId)
                .collect(Collectors.toSet());

        return entrenadorRepository.findAll().stream()
                .filter(entrenador -> !entrenadoresOcupados.contains(entrenador.getId()))
                .toList();
    }

    public boolean entrenadorDisponible(Integer entrenadorId, int equipoId) {
        return equipoRepository.findAll().stream()
                .filter(equipo -> equipo.getId() != equipoId)
                .map(Equipo::getEntrenador)
                .filter(entrenador -> entrenador != null)
                .noneMatch(entrenador -> entrenador.getId() == entrenadorId);
    }

    //GUARDAR
    public Equipo guardar(Equipo equipo){
        return equipoRepository.save(equipo);
    }

    //ELIMINAR
    public boolean eliminar (int id){
        if ( equipoRepository.existsById(id)){
            equipoRepository.deleteById(id);
            return true;
        }else{
            return false;
        }
    }
}
