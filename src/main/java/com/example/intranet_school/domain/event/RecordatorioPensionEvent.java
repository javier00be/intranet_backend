package com.example.intranet_school.domain.event;

import java.util.List;

/** Recordatorio de pensión para las familias de un estudiante con cuotas pendientes o vencidas. */
public record RecordatorioPensionEvent(Long estudianteId, Double deuda, String mensaje, List<Long> usuariosPadres) {}
