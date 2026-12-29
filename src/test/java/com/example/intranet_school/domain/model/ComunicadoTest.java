package com.example.intranet_school.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComunicadoTest {

    private final Estudiante tercerA = Estudiante.builder().nivel(Estudiante.NivelEducativo.PRIMARIA).grado(3).seccion("A").build();

    @Test
    void sinSegmentoLlegaATodos() {
        Comunicado c = Comunicado.builder().audiencia(Comunicado.Audiencia.PADRES).build();
        assertFalse(c.tieneSegmento());
        assertTrue(c.aplicaA(tercerA));
    }

    @Test
    void conSegmentoSoloLlegaAEseGrupo() {
        Comunicado c = Comunicado.builder().audiencia(Comunicado.Audiencia.PADRES)
                .nivel(Estudiante.NivelEducativo.PRIMARIA).grado(3).seccion("a").build();
        assertTrue(c.aplicaA(tercerA));
        assertFalse(c.aplicaA(Estudiante.builder().nivel(Estudiante.NivelEducativo.PRIMARIA).grado(3).seccion("B").build()));
        assertFalse(c.aplicaA(Estudiante.builder().nivel(Estudiante.NivelEducativo.SECUNDARIA).grado(3).seccion("A").build()));
    }

    @Test
    void soloLosAvisosParaTodosOParaPadresLeLleganALasFamilias() {
        assertTrue(Comunicado.builder().audiencia(Comunicado.Audiencia.TODOS).build().esParaPadres());
        assertFalse(Comunicado.builder().audiencia(Comunicado.Audiencia.PROFESORES).build().esParaPadres());
    }
}
