package org.jrae.carwashito.dominio;

public enum EstadoReserva {
    COMPLETADO,
    EN_PROCESO,
    CANCELADO,
    // NUEVOS ESTADOS:
    LIMPIEZA_PREVIA,      // 0-25%
    SERVICIO_INICIADO,     // 25-50%
    ULTIMOS_DETALLES,      // 50-75%
    LISTO_RECOGER          // 75-100%
}