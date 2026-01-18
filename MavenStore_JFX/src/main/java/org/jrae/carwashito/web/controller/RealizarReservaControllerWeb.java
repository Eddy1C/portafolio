package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.dominio.repository.*;
import org.jrae.carwashito.persistence.crud.CrudClienteEntity;
import org.jrae.carwashito.persistence.crud.CrudPrecioVehiculoEntity;
import org.jrae.carwashito.persistence.crud.CrudReservaEntity;
import org.jrae.carwashito.persistence.entity.ClienteEntity;
import org.jrae.carwashito.persistence.entity.ReservaEntity;
import org.jrae.carwashito.web.mapper.ReservaServicioViewMapper;
import org.jrae.carwashito.web.mapper.ReservaViewMapper;
import org.jrae.carwashito.web.view.*;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@Data
public class RealizarReservaControllerWeb implements Serializable{
    @Autowired
    private CrudReservaEntity crudReserva;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private PrecioVehiculoRepository precioVehiculoRepository;
    @Autowired
    private ReservaServicioRepository reservaServicioRepository;

    @Autowired
    private ReservaViewMapper reservaViewMapper;

    @Autowired
    private ReservaServicioViewMapper reservaServicioViewMapper;

    private static final Logger logger = LoggerFactory.getLogger(RealizarReservaControllerWeb.class);

    // -------- Vistas --------
    private ReservaView reservaSeleccionada;
    private ServicioView servicioSeleccionado;
    private List<PrecioVehiculoView> listaVehiculos;
    private List<ServicioView> listaServicios;


    private ClienteView clienteSeleccionado;

    private boolean mostrarFormularioReserva = true;
    private boolean mostrarSeleccionServicio = false;
    private String mensajeExito;
    private String mensajeError;
    private final String sl = System.lineSeparator();

    private LocalDate fechaMin;
    private LocalDate fechaMax;
    @Autowired
    private CrudPrecioVehiculoEntity crudPrecioVehiculoEntity;
    @Autowired
    private CrudClienteEntity crudClienteEntity;

    @PostConstruct
    public void init() {
        try {
            // Inicializamos reserva vacía
            reservaSeleccionada = new ReservaView();
            servicioSeleccionado = new ServicioView();
            listaServicios = new ArrayList<>();
            fechaMin = LocalDate.now();
            fechaMax = fechaMin.plusMonths(6);
            cargarServicios();
            cargarVehiculos();
            cargarClienteActual();
        } catch (Exception ex) {
            logger.error("Error en init(): {}", ex.getMessage(), ex);
        }
    }

    // ----------------------- CLIENTE -----------------------
    private void cargarClienteActual() {
        try {
            logger.info("=== INICIO cargarClienteActual ===");

            // Verificar si hay sesión
            Object sessionMap = FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap();
            logger.info("SessionMap existe: {}", sessionMap != null);

            // Intentar obtener el cliente
            ClienteDto clienteLogueado = (ClienteDto) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("clienteLogueado");

            logger.info("ClienteLogueado obtenido: {}", clienteLogueado != null);

            if (clienteLogueado != null) {
                clienteSeleccionado = new ClienteView();
                clienteSeleccionado.setCodigoCliente(clienteLogueado.codigoCliente());
                clienteSeleccionado.setName(clienteLogueado.name());
                clienteSeleccionado.setLastName(clienteLogueado.lastName());

                logger.info("Cliente cargado desde sesión: {} {}",
                        clienteLogueado.name(), clienteLogueado.lastName());
            } else {
               /* logger.warn("No se encontró clienteLogueado en la sesión");

                // DEBUG: Ver qué hay en la sesión
                var sesion = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
                logger.warn("Contenido de la sesión: {}", sesion.keySet());

                mostrarMensaje("No se detectó sesión de cliente. Por favor inicia sesión.",
                        FacesMessage.SEVERITY_ERROR);*/
            }
            logger.info("=== FIN cargarClienteActual ===");
        } catch (Exception ex) {
            logger.error("Error al cargar cliente desde sesión: {}", ex.getMessage(), ex);
            mostrarMensaje("Error al cargar información del cliente.",
                    FacesMessage.SEVERITY_ERROR);
        }

        // Si no se encontró por apodo, intentamos con el correo
        /*String correoLogueado = (String) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("correo");
        if (correoLogueado != null) {
            ClienteDto c = clienteRepository.obtenerClientesPorCorreo(correoLogueado);
            if (c != null) {
                clienteSeleccionado = new ClienteView();
                clienteSeleccionado.setCodigoCliente(c.codigoCliente());
                clienteSeleccionado.setName(c.name());
                clienteSeleccionado.setLastName(c.lastName());
            }
        }*/

       /*String nicknameLogueado = (String) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("nickname");
        if (nicknameLogueado != null) {
            ClienteDto c = (ClienteDto) clienteRepository.obtenerClientesPorNickname(nicknameLogueado);
            if (c != null) {
                clienteSeleccionado = new ClienteView();
                clienteSeleccionado.setCodigoCliente(c.codigoCliente());
                clienteSeleccionado.setName(c.name());
                clienteSeleccionado.setLastName(c.lastName());
            }
        }*/
    }


    public void guardarReservaYContinuar() {
        if (!validarFormularioReserva()) return;

        try {
            // Obtener nickname del cliente logueado desde sesión
            String nicknameLogueado = (String) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("nickname");

            if (nicknameLogueado == null || nicknameLogueado.isEmpty()) {
                mostrarMensaje("No se encontró información del cliente en la sesión.", FacesMessage.SEVERITY_ERROR);
                return;
            }

            // Obtener cliente desde el repositorio (ClienteDto)
            ClienteDto clienteDto = clienteRepository.obtenerClientesPorNickname(nicknameLogueado);
            if (clienteDto == null) {
                mostrarMensaje("No se encontró el cliente logueado.", FacesMessage.SEVERITY_ERROR);
                return;
            }

            // Obtener la entidad persistente del cliente
            ClienteEntity clienteEntity = crudClienteEntity.findById(clienteDto.codigoCliente())
                    .orElseThrow(() -> new RuntimeException("No se encontró el cliente persistido"));

            // Crear la entidad Reserva
            ReservaEntity reservaEntity = new ReservaEntity();
            reservaEntity.setFecha(reservaSeleccionada.getFecha());
            reservaEntity.setHora(reservaSeleccionada.getHora());
            reservaEntity.setDescripcion(reservaSeleccionada.getDescripcion());
            reservaEntity.setEstado("EN_PROCESO"); // Estado por defecto
            reservaEntity.setClientes(clienteEntity); // Asociamos cliente persistido

            // Guardar reserva
            ReservaEntity reservaGuardada = crudReserva.save(reservaEntity);

            if (reservaGuardada != null && reservaGuardada.getCodigoReserva() != null) {
                FacesContext.getCurrentInstance().getExternalContext()
                        .getSessionMap().put("codigoReservaActual", reservaGuardada.getCodigoReserva());
                logger.info("✓ Reserva creada con ID: {}", reservaGuardada.getCodigoReserva());

                reservaSeleccionada.setCodigoReserva(reservaGuardada.getCodigoReserva());
                mostrarFormularioReserva = false;
                mostrarSeleccionServicio = true;

                mostrarMensaje(
                        "Reserva registrada exitosamente. Ahora selecciona un servicio.",
                        FacesMessage.SEVERITY_INFO
                );
                PrimeFaces.current().executeScript(
                        "setTimeout(function(){ window.location.href = 'reservaConServicio.xhtml'; }, 2000);");

            } else {
                mostrarMensaje("Error al guardar la reserva.", FacesMessage.SEVERITY_ERROR);
            }

        } catch (Exception ex) {
            logger.error("Error al guardar la reserva: {}", ex.getMessage(), ex);
            mostrarMensaje("Error al guardar la reserva.", FacesMessage.SEVERITY_ERROR);
        }
    }

    private boolean validarFormularioReserva() {
        if (reservaSeleccionada.getFecha() == null) {
            mostrarMensaje("Debes seleccionar una fecha.", FacesMessage.SEVERITY_WARN);
            return false;
        }

        if (reservaSeleccionada.getHora() == null || reservaSeleccionada.getHora() < 6 || reservaSeleccionada.getHora() > 20) {
            mostrarMensaje("La hora de la reserva debe estar entre 6 AM y 8 PM.", FacesMessage.SEVERITY_WARN);
            return false;
        }

        return true;
    }

    // ----------------------- SERVICIOS -----------------------
    private void cargarServicios() {
        var listaDto = servicioRepository.obtenerTodo();
        listaServicios = listaDto.stream()
                .map(dto -> {
                    ServicioView view = new ServicioView();
                    view.setCodigoServicio(dto.codigoServicio());
                    view.setName(dto.name());
                    view.setDescription(dto.description());
                    view.setPrice(dto.price());
                    return view;
                }).collect(Collectors.toList());
    }


    private void cargarVehiculos() {
        var listaDto = precioVehiculoRepository.obtenerTodos();
        listaVehiculos = listaDto.stream().map(dto -> {
            PrecioVehiculoView view = new PrecioVehiculoView();
            view.setCodigoVehiculo(dto.codigo());
            view.setTipoVehiculo(dto.typeVehicle());
            view.setValor(dto.value());
            return view;
        }).collect(Collectors.toList());
    }

    public void guardarReservaServicio() {
        if (reservaSeleccionada.getCodigoReserva() == null) {
            mostrarMensaje("No hay reserva registrada.", FacesMessage.SEVERITY_ERROR);
            return;
        }
        if (servicioSeleccionado == null || servicioSeleccionado.getCodigoServicio() == null) {
            mostrarMensaje("Debes seleccionar un servicio.", FacesMessage.SEVERITY_WARN);
            return;
        }

        try {
            // Creamos DTO de ReservaServicio
            ReservaServicioDto dto = new ReservaServicioDto(
                    null,
                    Math.toIntExact(reservaSeleccionada.getCodigoReserva()),
                    servicioSeleccionado.getCodigoServicio()
            );

            reservaServicioRepository.guardarReservaServicio(dto);
            mostrarMensaje("Reserva completada exitosamente.", FacesMessage.SEVERITY_INFO);

            // Redirigimos automáticamente al menú cliente
            PrimeFaces.current().executeScript(
                    "setTimeout(function(){ window.location.href='menuCliente.xhtml'; }, 5000);"
            );

        } catch (Exception ex) {
            logger.error("Error al guardar reserva-servicio: {}", ex.getMessage(), ex);
            mostrarMensaje("Error al completar la reserva.", FacesMessage.SEVERITY_ERROR);
        }
    }

    // ----------------------- MENSAJES -----------------------
    private void mostrarMensaje(String texto, FacesMessage.Severity severidad) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severidad, texto, null));
    }

    private void mostrarExito(String mensaje) {
        this.mensajeExito = mensaje;
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
        PrimeFaces.current().executeScript("PF('modalExito').show()");
    }

    private void mostrarError(String mensaje) {
        this.mensajeError = mensaje;
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
        PrimeFaces.current().executeScript("PF('modalError').show()");
    }
}