package org.jrae.carwashito.web.mapper;

import org.mapstruct.Named;
import org.jrae.carwashito.dominio.EstadoReserva;

public class EstadoReservaMapper {

    /**
     * Convierte un String a EstadoReserva enum
     * @param estado String con el estado
     * @return EstadoReserva enum correspondiente
     */
    @Named("generarEstadoReserva")
    public static EstadoReserva generarEstadoReserva(String estado){
        if (estado == null) return null;
        return switch (estado.toUpperCase().replace(" ", "_")){
            case "COMPLETADO" -> EstadoReserva.COMPLETADO;
            case "EN_PROCESO", "EN PROCESO" -> EstadoReserva.EN_PROCESO;
            case "CANCELADO" -> EstadoReserva.CANCELADO;
            case "LIMPIEZA_PREVIA", "LIMPIEZA PREVIA" -> EstadoReserva.LIMPIEZA_PREVIA;
            case "SERVICIO_INICIADO", "SERVICIO INICIADO" -> EstadoReserva.SERVICIO_INICIADO;
            case "ULTIMOS_DETALLES", "ULTIMOS DETALLES", "ÚLTIMOS_DETALLES" -> EstadoReserva.ULTIMOS_DETALLES;
            case "LISTO_RECOGER", "LISTO RECOGER", "LISTO_PARA_RECOGER", "LISTO PARA RECOGER" -> EstadoReserva.LISTO_RECOGER;
            default -> null;
        };
    }

    /**
     * Convierte EstadoReserva enum a String
     * @param estado EstadoReserva enum
     * @return String con el estado
     */
    @Named("generarEstadoString")
    public static String generarEstadoString(EstadoReserva estado){
        if (estado == null) return null;
        return switch (estado){
            case COMPLETADO -> "COMPLETADO";
            case EN_PROCESO -> "EN_PROCESO";
            case CANCELADO -> "CANCELADO";
            case LIMPIEZA_PREVIA -> "LIMPIEZA_PREVIA";
            case SERVICIO_INICIADO -> "SERVICIO_INICIADO";
            case ULTIMOS_DETALLES -> "ULTIMOS_DETALLES";
            case LISTO_RECOGER -> "LISTO_RECOGER";
        };
    }

    /**
     * Obtiene el mensaje descriptivo según el estado
     * @param estado EstadoReserva enum
     * @return Mensaje descriptivo del estado
     */
    public static String obtenerMensajePorEstado(EstadoReserva estado) {
        if (estado == null) return "Estado desconocido";
        return switch (estado) {
            case LIMPIEZA_PREVIA -> "Limpiando el auto antes del servicio";
            case SERVICIO_INICIADO -> "Empezando el servicio indicado";
            case ULTIMOS_DETALLES -> "Últimos detalles de su servicio";
            case LISTO_RECOGER -> "Terminado, pase al taller a recogerlo";
            case COMPLETADO -> "Servicio completado y entregado";
            case CANCELADO -> "Reserva cancelada";
            case EN_PROCESO -> "Reserva en proceso de preparación";
        };
    }

    /**
     * Obtiene el porcentaje de progreso según el estado
     * Cada estado representa 25% de progreso
     * @param estado EstadoReserva enum
     * @return Porcentaje de progreso (0-100)
     */
    public static int obtenerPorcentajePorEstado(EstadoReserva estado) {
        if (estado == null) return 0;
        return switch (estado) {
            case LIMPIEZA_PREVIA -> 25;      // 0-25%
            case SERVICIO_INICIADO -> 50;     // 25-50%
            case ULTIMOS_DETALLES -> 75;      // 50-75%
            case LISTO_RECOGER -> 100;        // 75-100%
            case COMPLETADO -> 100;           // 100%
            case EN_PROCESO -> 0;             // Sin iniciar
            case CANCELADO -> 0;              // Cancelado
        };
    }

    /**
     * Obtiene el color hexadecimal asociado al estado
     * @param estado EstadoReserva enum
     * @return Color en formato hexadecimal
     */
    public static String obtenerColorPorEstado(EstadoReserva estado) {
        if (estado == null) return "#6c757d";
        return switch (estado) {
            case LIMPIEZA_PREVIA -> "#ffc107";      // Amarillo
            case SERVICIO_INICIADO -> "#17a2b8";    // Cyan
            case ULTIMOS_DETALLES -> "#fd7e14";     // Naranja
            case LISTO_RECOGER -> "#28a745";        // Verde
            case COMPLETADO -> "#20c997";           // Verde claro
            case CANCELADO -> "#dc3545";            // Rojo
            case EN_PROCESO -> "#6c757d";           // Gris
        };
    }

    /**
     * Obtiene el icono de PrimeIcons asociado al estado
     * @param estado EstadoReserva enum
     * @return Clase de icono de PrimeIcons
     */
    public static String obtenerIconoPorEstado(EstadoReserva estado) {
        if (estado == null) return "pi pi-question-circle";
        return switch (estado) {
            case LIMPIEZA_PREVIA -> "pi pi-star";
            case SERVICIO_INICIADO -> "pi pi-cog";
            case ULTIMOS_DETALLES -> "pi pi-wrench";
            case LISTO_RECOGER -> "pi pi-check-circle";
            case COMPLETADO -> "pi pi-check";
            case CANCELADO -> "pi pi-times-circle";
            case EN_PROCESO -> "pi pi-clock";
        };
    }

    /**
     * Verifica si el estado es un estado activo (en progreso)
     * @param estado EstadoReserva enum
     * @return true si está activo, false si no
     */
    public static boolean esEstadoActivo(EstadoReserva estado) {
        if (estado == null) return false;
        return switch (estado) {
            case LIMPIEZA_PREVIA, SERVICIO_INICIADO, ULTIMOS_DETALLES, LISTO_RECOGER -> true;
            case COMPLETADO, CANCELADO, EN_PROCESO -> false;
        };
    }

    /**
     * Obtiene el siguiente estado en la secuencia
     * @param estado EstadoReserva actual
     * @return Siguiente EstadoReserva o null si ya está en el último
     */
    public static EstadoReserva obtenerSiguienteEstado(EstadoReserva estado) {
        if (estado == null) return EstadoReserva.LIMPIEZA_PREVIA;
        return switch (estado) {
            case EN_PROCESO -> EstadoReserva.LIMPIEZA_PREVIA;
            case LIMPIEZA_PREVIA -> EstadoReserva.SERVICIO_INICIADO;
            case SERVICIO_INICIADO -> EstadoReserva.ULTIMOS_DETALLES;
            case ULTIMOS_DETALLES -> EstadoReserva.LISTO_RECOGER;
            case LISTO_RECOGER -> EstadoReserva.COMPLETADO;
            case COMPLETADO, CANCELADO -> null; // Estados finales
        };
    }

    /**
     * Obtiene el tiempo estimado en minutos para cada estado
     * Total: 20 minutos (5 minutos por cada 25%)
     * @param estado EstadoReserva enum
     * @return Minutos estimados para ese estado
     */
    public static int obtenerMinutosPorEstado(EstadoReserva estado) {
        if (estado == null) return 0;
        return switch (estado) {
            case LIMPIEZA_PREVIA -> 5;        // 0-5 min
            case SERVICIO_INICIADO -> 5;      // 5-10 min
            case ULTIMOS_DETALLES -> 5;       // 10-15 min
            case LISTO_RECOGER -> 5;          // 15-20 min
            case COMPLETADO, CANCELADO, EN_PROCESO -> 0;
        };
    }
}