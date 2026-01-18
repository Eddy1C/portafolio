package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.repository.ClienteRepository;
import org.jrae.carwashito.dominio.repository.ReservaRepository;
import org.jrae.carwashito.dominio.repository.ReservaServicioRepository;
import org.jrae.carwashito.dominio.repository.ServicioRepository;
import org.jrae.carwashito.web.mapper.ReservaServicioViewMapper;
import org.jrae.carwashito.web.view.*;
import org.primefaces.PrimeFaces;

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
public class ReservaServicioControllerWeb implements Serializable {
    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReservaServicioRepository reservaServicioRepository;

    @Autowired
    private ReservaServicioViewMapper reservaServicioViewMapper;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    private static final Logger logger = LoggerFactory.getLogger(ReservaServicioControllerWeb.class);

    private List<ReservaServicioView> reservaServicios;
    private ReservaServicioView reservaServicioSeleccionado;

    private List<ServicioView> listaServicios;
    private List<ReservaView> listaReservas;

    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        agregarReservaServicio(); // Inicializa el seleccionado vacío
        cargarServicios();
        cargarReservas();
        reservaServicios = new ArrayList<>();
        cargarDatos();
    }

    public void cargarDatos() {
        var listaDto = reservaServicioRepository.obtenerTodo();
        this.reservaServicios = listaDto.stream()
                .map(dto -> {
                    ServicioView servicioView = listaServicios.stream()
                            .filter(s -> s.getCodigoServicio().equals(dto.codigoServicio()))
                            .findFirst().orElse(null);

                    ReservaView reservaView = listaReservas.stream()
                            .filter(r -> r.getCodigoReserva().equals(dto.codigoReserva()))
                            .findFirst().orElse(null);

                    return reservaServicioViewMapper.fromDto(dto, reservaView, servicioView);
                })
                .collect(Collectors.toList());

        this.reservaServicios.forEach(rs -> logger.info(rs.toString() + sl));
    }

    public void agregarReservaServicio() {
        this.reservaServicioSeleccionado = new ReservaServicioView();
        this.reservaServicioSeleccionado.setServicio(new ServicioView());
        this.reservaServicioSeleccionado.setReserva(new ReservaView());
    }

    public void editarReservaServicio(ReservaServicioView seleccion) {
        if (seleccion == null) return;

        this.reservaServicioSeleccionado = new ReservaServicioView();
        this.reservaServicioSeleccionado.setCodigoReservaServicio(seleccion.getCodigoReservaServicio());

        // Asignar objetos completos, no solo códigos
        this.reservaServicioSeleccionado.setReserva(
                listaReservas.stream()
                        .filter(r -> r.getCodigoReserva().equals(seleccion.getCodigoReserva()))
                        .findFirst().orElse(new ReservaView())
        );
        this.reservaServicioSeleccionado.setServicio(
                listaServicios.stream()
                        .filter(s -> s.getCodigoServicio().equals(seleccion.getCodigoServicio()))
                        .findFirst().orElse(new ServicioView())
        );

        this.reservaServicioSeleccionado.setCodigoReserva(seleccion.getCodigoReserva());
        this.reservaServicioSeleccionado.setCodigoServicio(seleccion.getCodigoServicio());
    }

    public void cargarServicios() {
        this.listaServicios = servicioRepository.obtenerTodo().stream()
                .map(dto -> {
                    ServicioView view = new ServicioView();
                    view.setCodigoServicio(dto.codigoServicio());
                    view.setName(dto.name());
                    view.setDescription(dto.description());
                    view.setPrice(dto.price());
                    return view;
                })
                .collect(Collectors.toList());
    }

    public void cargarReservas() {
        this.listaReservas = reservaRepository.obtenerTodo().stream()
                .map(dto -> {
                    ReservaView view = new ReservaView();
                    view.setCodigoReserva(dto.codigo());
                    view.setFecha(dto.date());

                    if (dto.clientId() != null) {
                        var c = clienteRepository.obtenerClientesPorCodigo(dto.clientId());
                        if (c != null) {
                            ClienteView cliente = new ClienteView();
                            cliente.setCodigoCliente(c.codigoCliente());
                            cliente.setName(c.name());
                            cliente.setLastName(c.lastName());
                            view.setCliente(cliente);
                        }
                    }
                    return view;
                })
                .collect(Collectors.toList());
    }

    public void guardarReservaServicio() {
        if (reservaServicioSeleccionado == null) return;

        var dto = reservaServicioViewMapper.toDto(reservaServicioSeleccionado);

        if(dto.codigoReservaServicio() == null) {
            reservaServicioRepository.guardarReservaServicio(dto);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage("Reserva de servicio guardada"));
        } else {
            reservaServicioRepository.modificarReservaServicio(
                    dto.codigoReservaServicio(),
                    new ModReservaServicioDto(dto.codigoReserva().longValue(), dto.codigoServicio())
            );
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage("Reserva de servicio actualizada"));
        }

        cargarDatos();

        // Actualizar tabla y growl correctamente
        PrimeFaces.current().ajax().update("formulario-reservaservicios:tabla-reservaservicio",
                "formulario-reservaservicios:mensaje_emergente");
        PrimeFaces.current().executeScript("PF('ventanaModalReservaServicio').hide()");

        // Limpiar selección
        agregarReservaServicio();
    }

    public void eliminarReservaServicio() {
        if (reservaServicioSeleccionado == null) return;

        var dto = reservaServicioViewMapper.toDto(reservaServicioSeleccionado);
        logger.info("ReservaServicio a eliminar: " + dto + sl);

        reservaServicioRepository.eliminarReservaServicio(dto.codigoReservaServicio());
        this.reservaServicios.remove(reservaServicioSeleccionado);

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage("Reserva de servicio eliminada"));
        PrimeFaces.current().ajax().update(
                "formulario-reservaservicios:mensaje_emergente",
                "formulario-reservaservicios:tabla-reservaservicio"
        );

        agregarReservaServicio(); // Reinicia el seleccionado
    }
}