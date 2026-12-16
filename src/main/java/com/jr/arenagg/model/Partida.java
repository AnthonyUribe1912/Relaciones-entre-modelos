package com.jr.arenagg.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String fase;
    private String resultado;

    // ACTIVIDAD: la partida pertenece a un torneo (muchos a uno)
    // ACTIVIDAD: equipo local y equipo visitante (dos FK a la tabla equipo)
}
