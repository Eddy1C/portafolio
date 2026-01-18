package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.dominio.dto.ReservaDto;
import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.dominio.exception.ReservaNoExisteException;
import org.jrae.carwashito.dominio.repository.ClienteRepository;
import org.jrae.carwashito.dominio.repository.ReservaRepository;
import org.jrae.carwashito.dominio.repository.ServicioRepository;
import org.jrae.carwashito.dominio.repository.ReservaServicioRepository;
import org.primefaces.PrimeFaces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ViewScoped
@Data

public class ReservaConServicioControllerWeb {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ReservaServicioRepository reservaServicioRepository;

    private List<ServicioDto> listaServicios;
    private ServicioDto servicioSeleccionado;
    private ClienteDto clienteActual;
    private ReservaDto reservaActual;

    @PostConstruct
    public void init() {
        cargarClienteYReserva();
        cargarServicios();
    }

    private void cargarServicios() {
        listaServicios = servicioRepository.obtenerTodo();
    }

    private void cargarClienteYReserva() {
        Object codigoReservaObj = FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("codigoReservaActual");

        if (codigoReservaObj != null) {
            Long codigoReserva = Long.valueOf(codigoReservaObj.toString());

            try {

                reservaActual = reservaRepository.obtenerReservaPorCodigo(codigoReserva);
            } catch (ReservaNoExisteException ex) {
                mostrarMensaje("El ID de reserva de la sesión no es válido.", FacesMessage.SEVERITY_ERROR);
                reservaActual = null;
            }

            if (reservaActual == null) {
                mostrarMensaje("No se detectó ninguna reserva activa.", FacesMessage.SEVERITY_ERROR);
            }
        } else {
            mostrarMensaje("No se detectó ninguna reserva activa en la sesión.", FacesMessage.SEVERITY_ERROR);
        }
    }

    public void realizarReserva() {
        if (servicioSeleccionado == null) {
            mostrarMensaje("Debe seleccionar un servicio.", FacesMessage.SEVERITY_WARN);
            return;
        }

        // NOTA: Con la corrección de cargarClienteYReserva(), este chequeo es más confiable.
        if (clienteActual == null || reservaActual == null) {
            mostrarMensaje("Error interno: cliente o reserva no detectados. Vuelva a intentar.", FacesMessage.SEVERITY_ERROR);
            return;
        }

        ReservaServicioDto nuevaReservaServicio = new ReservaServicioDto(
                null,
                reservaActual.codigo().intValue(),
                servicioSeleccionado.codigoServicio()
        );

        // --- CORRECCIÓN CLAVE AQUÍ ---

        try {

            reservaServicioRepository.guardarReservaServicio(nuevaReservaServicio);

            mostrarMensaje("¡Reserva completada exitosamente!", FacesMessage.SEVERITY_INFO);

            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("codigoReservaActual");
            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("reservaActual");

            PrimeFaces.current().executeScript(
                    "setTimeout(function(){ window.location.href = 'menuCliente.xhtml'; }, 5000);"
            );

        } catch (Exception e) {
            mostrarMensaje("Error al guardar la relación de servicio: " + e.getMessage(), FacesMessage.SEVERITY_ERROR);
        }
    }

    private void mostrarMensaje(String mensaje, FacesMessage.Severity severidad) {
        FacesMessage msg = new FacesMessage(severidad, mensaje, null);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
}
