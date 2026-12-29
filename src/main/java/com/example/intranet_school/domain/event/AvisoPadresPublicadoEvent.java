package com.example.intranet_school.domain.event;

import com.example.intranet_school.domain.model.Comunicado;

/** Se publicó un aviso que deben recibir las familias (todas o las de un nivel, grado o sección). */
public record AvisoPadresPublicadoEvent(Comunicado comunicado) {}
