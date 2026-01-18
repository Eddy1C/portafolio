package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.dominio.repository.ReservaRepository;
import org.jrae.carwashito.web.mapper.ReservaViewMapper;
import org.jrae.carwashito.web.view.ClienteView;
import org.jrae.carwashito.web.view.EmpleadoView;
import org.jrae.carwashito.web.view.PrecioVehiculoView;
import org.jrae.carwashito.web.view.ReservaView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Data
@ViewScoped
public class HistorialReservasControllerWeb implements Serializable{

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(HistorialReservasControllerWeb.class);
    private final String sl = System.lineSeparator();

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

    private List<ReservaView> historialReservas;
    private ClienteDto clienteLogueadoDto;
    private ReservaView reservaSeleccionada;

    @PostConstruct
    public void init() {
        this.clienteLogueadoDto = getClienteLogueadoDto();

        if (this.clienteLogueadoDto == null) {
            logger.error("No se pudo obtener el cliente logueado de la sesión.");
            this.historialReservas = new ArrayList<>();
            return;
        }

        cargarListasAuxiliares();
        cargarHistorial();
    }

    private ClienteDto getClienteLogueadoDto() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);

        if (session != null) {
            Object clienteObj = session.getAttribute("clienteLogueado");
            if (clienteObj instanceof ClienteDto) {
                return (ClienteDto) clienteObj;
            }
        }
        return null;
    }

    private void cargarListasAuxiliares() {
        empleadoControllerWeb.cargarDatos();
        clienteControllerWeb.cargarDatos();
        precioVehiculoControllerWeb.cargarDatos();
    }

    public void cargarHistorial() {
        if (this.clienteLogueadoDto == null) {
            this.historialReservas = new ArrayList<>();
            return;
        }

        Long clientId = this.clienteLogueadoDto.codigoCliente();
        logger.info("Cargando historial de reservas para Cliente ID: " + clientId);

        var listaDto = reservaRepository.obtenerPorCliente(clientId);

        this.historialReservas = listaDto.stream()
                .map(dto -> {
                    EmpleadoView empleadoView = empleadoControllerWeb.getEmpleados().stream()
                            .filter(e -> e.getCodigo().equals(dto.employeeId()))
                            .findFirst().orElse(null);

                    ClienteView clienteView = clienteControllerWeb.getClientes().stream()
                            .filter(c -> c.getCodigoCliente().equals(dto.clientId()))
                            .findFirst().orElse(null);

                    PrecioVehiculoView precioVehiculoView = precioVehiculoControllerWeb.getPreciosVehiculos().stream()
                            .filter(p -> p.getCodigoVehiculo().equals(dto.vehicleId()))
                            .findFirst().orElse(null);

                    return reservaViewMapper.fromDto(dto, empleadoView, clienteView, precioVehiculoView);
                })
                .collect(Collectors.toCollection(ArrayList::new));

        logger.info("Historial cargado. Total de reservas encontradas: " + this.historialReservas.size());
    }

    public void verDetallesReserva(ReservaView reserva) {
        this.reservaSeleccionada = reserva;
        logger.info("Mostrando detalles de reserva: " + reserva.getCodigoReserva());
    }
}
