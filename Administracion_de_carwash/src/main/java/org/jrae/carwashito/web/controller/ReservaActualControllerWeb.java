package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.EstadoReserva;
import org.jrae.carwashito.dominio.repository.ReservaRepository;
import org.jrae.carwashito.web.mapper.EstadoReservaMapper;
import org.jrae.carwashito.web.mapper.ReservaViewMapper;
import org.jrae.carwashito.web.view.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

@Component
@Data
@ViewScoped
public class ReservaActualControllerWeb implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private ReservaRepository reservaRepository;
    @Autowired
    private ReservaViewMapper reservaViewMapper;
    @Autowired
    private EmpleadoControllerWeb empleadoControllerWeb;
    @Autowired
    private ClienteControllerWeb clienteControllerWeb;
    @Autowired
    private PrecioVehiculoControllerWeb precioVehiculoControllerWeb;

    private static final Logger logger = LoggerFactory.getLogger(ReservaActualControllerWeb.class);

    private ReservaView reservaActual;
    private boolean tieneReservaActiva;
    private String mensajeEstado;
    private int porcentajeProgreso;
    private long segundosTranscurridos;
    private long segundosRestantes;

    // ⭐ ACTUALIZADO: 8 minutos (4 estados x 2 minutos cada uno)
    private static final long DURACION_TOTAL_SEGUNDOS = 8 * 60; // 8 minutos = 480 segundos

    @PostConstruct
    public void init() {
        logger.info("========== INICIALIZANDO ReservaActualControllerWeb ==========");
        cargarReservaActual();
    }

    public void cargarReservaActual() {
        logger.info("🔍 Cargando reserva actual del cliente...");

        Long codigoClienteLogueado = obtenerCodigoClienteLogueado();

        logger.info("Cliente logueado ID: " + codigoClienteLogueado);

        if (codigoClienteLogueado == null) {
            tieneReservaActiva = false;
            logger.warn("⚠️ No hay cliente logueado");
            return;
        }

        var dto = reservaRepository.obtenerReservaActivaPorCliente(codigoClienteLogueado);

        if (dto == null) {
            tieneReservaActiva = false;
            logger.info("ℹ️ No hay reservas activas para el cliente: " + codigoClienteLogueado);
            logger.info("Estados buscados: LIMPIEZA_PREVIA, SERVICIO_INICIADO, ULTIMOS_DETALLES, LISTO_RECOGER");
            return;
        }

        logger.info("✅ RESERVA ACTIVA ENCONTRADA:");
        logger.info("  - Código: " + dto.codigo());
        logger.info("  - Estado: " + dto.status());
        logger.info("  - Fecha: " + dto.date());
        logger.info("  - Inicio servicio: " + dto.inicioServicio());

        // Cargar las entidades relacionadas
        EmpleadoView empleadoView = empleadoControllerWeb.getEmpleados()
                .stream()
                .filter(e -> e.getCodigo().equals(dto.employeeId()))
                .findFirst()
                .orElse(null);

        ClienteView clienteView = clienteControllerWeb.getClientes()
                .stream()
                .filter(c -> c.getCodigoCliente().equals(dto.clientId()))
                .findFirst()
                .orElse(null);

        PrecioVehiculoView precioVehiculoView = precioVehiculoControllerWeb.getPreciosVehiculos()
                .stream()
                .filter(p -> p.getCodigoVehiculo().equals(dto.vehicleId()))
                .findFirst()
                .orElse(null);

        this.reservaActual = reservaViewMapper.fromDto(dto, empleadoView, clienteView, precioVehiculoView);
        this.tieneReservaActiva = true;

        actualizarDatosProgreso();

        logger.info("📊 Datos de progreso actualizados:");
        logger.info("  - Mensaje: " + mensajeEstado);
        logger.info("  - Porcentaje: " + porcentajeProgreso + "%");
        logger.info("  - Tiempo restante: " + segundosRestantes + "s");
    }

    private void actualizarDatosProgreso() {
        if (reservaActual == null || reservaActual.getInicioServicio() == null) {
            logger.warn("⚠️ No se puede actualizar progreso: reserva o inicio de servicio es null");
            return;
        }

        LocalDateTime inicio = reservaActual.getInicioServicio();
        LocalDateTime ahora = LocalDateTime.now();
        Duration duracion = Duration.between(inicio, ahora);

        this.segundosTranscurridos = duracion.getSeconds();
        this.segundosRestantes = Math.max(0, DURACION_TOTAL_SEGUNDOS - this.segundosTranscurridos);

        // ⭐ Si el tiempo ya venció, marcar como completado automáticamente
        if (this.segundosTranscurridos >= DURACION_TOTAL_SEGUNDOS) {
            logger.warn("⚠️ Reserva vencida. Tiempo transcurrido: " + segundosTranscurridos + "s");
            logger.warn("⚠️ Duración esperada: " + DURACION_TOTAL_SEGUNDOS + "s");

            // Forzar estado final
            this.mensajeEstado = "Terminado, pase al taller a recogerlo";
            this.porcentajeProgreso = 100;

            // Actualizar en BD como LISTO_RECOGER si aún no está
            try {
                if (!"LISTO_RECOGER".equals(reservaActual.getEstado()) &&
                        !"COMPLETADO".equals(reservaActual.getEstado())) {

                    reservaActual.setEstado("LISTO_RECOGER");
                    var dto = reservaViewMapper.toDto(reservaActual);
                    reservaRepository.guardarReserva(dto);
                    logger.info("✅ Reserva actualizada automáticamente a LISTO_RECOGER");
                }
            } catch (Exception e) {
                logger.error("❌ Error al actualizar reserva vencida: " + e.getMessage());
            }

        } else {
            // Comportamiento normal: usar el estado de la BD
            EstadoReserva estado = EstadoReservaMapper.generarEstadoReserva(reservaActual.getEstado());
            this.mensajeEstado = EstadoReservaMapper.obtenerMensajePorEstado(estado);
            this.porcentajeProgreso = EstadoReservaMapper.obtenerPorcentajePorEstado(estado);
        }

        logger.info("⏱️ Progreso calculado:");
        logger.info("  - Inicio: " + inicio);
        logger.info("  - Ahora: " + ahora);
        logger.info("  - Transcurridos: " + segundosTranscurridos + "s");
        logger.info("  - Restantes: " + segundosRestantes + "s");
    }

    public void cancelarReserva() {
        if (reservaActual == null) return;

        try {
            reservaActual.setEstado("CANCELADO");
            var dto = reservaViewMapper.toDto(reservaActual);
            reservaRepository.guardarReserva(dto);

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Reserva cancelada correctamente"));

            this.tieneReservaActiva = false;
            this.reservaActual = null;

            logger.info("✅ Reserva cancelada exitosamente");

        } catch (Exception e) {
            logger.error("❌ Error al cancelar reserva: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cancelar la reserva"));
        }
    }

    /**
     * Obtiene el código del cliente logueado desde la sesión JSF.
     * Este valor se guarda en LoginControllerWeb cuando el cliente inicia sesión.
     *
     * @return Long con el código del cliente logueado, o 1L como fallback para pruebas
     */
    private Long obtenerCodigoClienteLogueado() {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null && context.getExternalContext() != null) {
            Object codigoCliente = context.getExternalContext().getSessionMap().get("codigoCliente");
            if (codigoCliente != null) {
                logger.info("✅ Cliente obtenido de sesión JSF: " + codigoCliente);
                return (Long) codigoCliente;
            }
        }

        // FALLBACK: ID de prueba (remueve esto en producción)
        logger.warn("⚠️ Usando ID hardcodeado. Implementa la sesión real!");
        return 1L;
    }

    // Getters para la vista
    public String getTiempoFormateado() {
        long minutos = segundosRestantes / 60;
        long segundos = segundosRestantes % 60;
        return String.format("%02d:%02d", minutos, segundos);
    }

    public String getTiempoTranscurridoFormateado() {
        long minutos = segundosTranscurridos / 60;
        long segundos = segundosTranscurridos % 60;
        return String.format("%02d:%02d", minutos, segundos);
    }
}