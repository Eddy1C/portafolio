package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.repository.ReservaRepository;
import org.jrae.carwashito.web.mapper.ReservaViewMapper;
import org.jrae.carwashito.web.view.*;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Data
@ViewScoped
public class ReservaControllerWeb implements Serializable {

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

    private static final Logger logger = LoggerFactory.getLogger(ReservaControllerWeb.class);

    private List<ReservaView> reservas;
    private ReservaView reservaSeleccionada;
    private List<EmpleadoView> listaEmpleados;
    private List<ClienteView> listaClientes;
    private List<PrecioVehiculoView> listaPreciosVehiculos;

    // Fecha mínima para el calendario
    private LocalDate fechaMinima;

    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        logger.info("========== INICIALIZANDO ReservaControllerWeb ==========");
        this.fechaMinima = LocalDate.now(); // Permitir desde HOY
        logger.info("Fecha mínima establecida: " + this.fechaMinima);
        cargarEmpleados();
        cargarClientes();
        cargarPreciosVehiculos();
        reservas = new ArrayList<>();
        cargarDatos();
        inicializarReservaSeleccionada();
        logger.info("========== INICIALIZACIÓN COMPLETA ==========");
    }

    private void inicializarReservaSeleccionada() {
        logger.info("🔧 Inicializando reserva seleccionada vacía");
        reservaSeleccionada = new ReservaView();
        reservaSeleccionada.setEmpleado(new EmpleadoView());
        reservaSeleccionada.setCliente(new ClienteView());
        reservaSeleccionada.setPrecioVehiculo(new PrecioVehiculoView());
        reservaSeleccionada.setFecha(LocalDate.now()); // Fecha por defecto HOY
        logger.info("✅ Reserva inicializada con fecha: " + reservaSeleccionada.getFecha());
    }

    public void cargarDatos() {
        logger.info("📋 Cargando todas las reservas...");
        var listaDto = reservaRepository.obtenerTodo();
        logger.info("Total de DTOs obtenidos: " + listaDto.size());

        this.reservas = listaDto.stream()
                .map(dto -> {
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

                    return reservaViewMapper.fromDto(dto, empleadoView, clienteView, precioVehiculoView);
                })
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        logger.info("✅ Reservas cargadas: " + this.reservas.size());
        this.reservas.forEach(reserva -> logger.info("  - " + reserva.toString()));
    }

    public void agregarReserva() {
        logger.info("➕ Preparando nueva reserva");
        inicializarReservaSeleccionada();
        logger.info("✅ Nueva reserva lista para editar");
    }

    public void setReservaSeleccionada(ReservaView reserva) {
        logger.info("========== SETTER RESERVA SELECCIONADA ==========");
        logger.info("Reserva recibida: " + (reserva != null ? reserva : "NULL"));

        if (reserva == null) {
            logger.warn("⚠️ Reserva es null, inicializando una vacía");
            inicializarReservaSeleccionada();
            return;
        }

        // Crear una copia profunda
        this.reservaSeleccionada = new ReservaView();
        this.reservaSeleccionada.setCodigoReserva(reserva.getCodigoReserva());
        this.reservaSeleccionada.setMetodoPago(reserva.getMetodoPago());
        this.reservaSeleccionada.setEstado(reserva.getEstado());
        this.reservaSeleccionada.setFecha(reserva.getFecha());
        this.reservaSeleccionada.setHora(reserva.getHora());
        this.reservaSeleccionada.setDescripcion(reserva.getDescripcion());
        this.reservaSeleccionada.setInicioServicio(reserva.getInicioServicio());

        // Copiar empleado
        if (reserva.getEmpleado() != null) {
            EmpleadoView emp = new EmpleadoView();
            emp.setCodigo(reserva.getEmpleado().getCodigo());
            emp.setName(reserva.getEmpleado().getName());
            emp.setLastName(reserva.getEmpleado().getLastName());
            this.reservaSeleccionada.setEmpleado(emp);
            logger.info("Empleado copiado: ID=" + emp.getCodigo());
        } else {
            this.reservaSeleccionada.setEmpleado(new EmpleadoView());
            logger.warn("Empleado es null, inicializando vacío");
        }

        // Copiar cliente
        if (reserva.getCliente() != null) {
            ClienteView cli = new ClienteView();
            cli.setCodigoCliente(reserva.getCliente().getCodigoCliente());
            cli.setName(reserva.getCliente().getName());
            cli.setLastName(reserva.getCliente().getLastName());
            this.reservaSeleccionada.setCliente(cli);
            logger.info("Cliente copiado: ID=" + cli.getCodigoCliente());
        } else {
            this.reservaSeleccionada.setCliente(new ClienteView());
            logger.warn("Cliente es null, inicializando vacío");
        }

        // Copiar precio vehículo
        if (reserva.getPrecioVehiculo() != null) {
            PrecioVehiculoView pv = new PrecioVehiculoView();
            pv.setCodigoVehiculo(reserva.getPrecioVehiculo().getCodigoVehiculo());
            pv.setTipoVehiculo(reserva.getPrecioVehiculo().getTipoVehiculo());
            pv.setValor(reserva.getPrecioVehiculo().getValor());
            this.reservaSeleccionada.setPrecioVehiculo(pv);
            logger.info("Precio vehículo copiado: ID=" + pv.getCodigoVehiculo());
        } else {
            this.reservaSeleccionada.setPrecioVehiculo(new PrecioVehiculoView());
            logger.warn("Precio vehículo es null, inicializando vacío");
        }

        logger.info("Reserva seleccionada FINAL:");
        logger.info("  ID: " + this.reservaSeleccionada.getCodigoReserva());
        logger.info("  Método Pago: " + this.reservaSeleccionada.getMetodoPago());
        logger.info("  Estado: " + this.reservaSeleccionada.getEstado());
        logger.info("  Fecha: " + this.reservaSeleccionada.getFecha());
        logger.info("  Hora: " + this.reservaSeleccionada.getHora());
        logger.info("========== FIN SETTER ==========");
    }

    public void cargarEmpleados() {
        logger.info("👨‍🔧 Cargando empleados disponibles...");
        this.listaEmpleados = empleadoControllerWeb.getEmpleados()
                .stream()
                .filter(EmpleadoView::isAvailability)
                .map(empleado -> {
                    EmpleadoView empleadoView = new EmpleadoView();
                    empleadoView.setCodigo(empleado.getCodigo());
                    empleadoView.setName(empleado.getName());
                    empleadoView.setLastName(empleado.getLastName());
                    return empleadoView;
                })
                .toList();
        logger.info("✅ Empleados disponibles: " + this.listaEmpleados.size());
    }

    public void cargarClientes() {
        logger.info("👤 Cargando clientes...");
        this.listaClientes = clienteControllerWeb.getClientes()
                .stream()
                .map(cliente -> {
                    ClienteView clienteView = new ClienteView();
                    clienteView.setCodigoCliente(cliente.getCodigoCliente());
                    clienteView.setName(cliente.getName());
                    clienteView.setLastName(cliente.getLastName());
                    return clienteView;
                })
                .toList();
        logger.info("✅ Clientes cargados: " + this.listaClientes.size());
    }

    public void cargarPreciosVehiculos() {
        logger.info("🚗 Cargando precios de vehículos...");
        this.listaPreciosVehiculos = precioVehiculoControllerWeb.getPreciosVehiculos()
                .stream()
                .map(precio -> {
                    PrecioVehiculoView precioView = new PrecioVehiculoView();
                    precioView.setCodigoVehiculo(precio.getCodigoVehiculo());
                    precioView.setTipoVehiculo(precio.getTipoVehiculo());
                    precioView.setValor(precio.getValor());
                    return precioView;
                })
                .toList();
        logger.info("✅ Precios de vehículos cargados: " + this.listaPreciosVehiculos.size());
    }

    public void guardarReserva() {
        logger.info("========== INICIANDO GUARDADO DE RESERVA ==========");

        if (this.reservaSeleccionada == null) {
            logger.error("❌ ERROR: reservaSeleccionada es NULL");
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No hay reserva seleccionada"));
            return;
        }

        logger.info("📋 Reserva a guardar ANTES de procesar:");
        logger.info("  - ID: " + this.reservaSeleccionada.getCodigoReserva());
        logger.info("  - Cliente ID: " + this.reservaSeleccionada.getCodigoCliente());
        logger.info("  - Empleado ID: " + this.reservaSeleccionada.getCodigoEmpleado());
        logger.info("  - Vehículo ID: " + this.reservaSeleccionada.getCodigoVehiculo());
        logger.info("  - Método Pago: " + this.reservaSeleccionada.getMetodoPago());
        logger.info("  - Estado ACTUAL: " + this.reservaSeleccionada.getEstado());
        logger.info("  - Fecha: " + this.reservaSeleccionada.getFecha());
        logger.info("  - Hora: " + this.reservaSeleccionada.getHora());
        logger.info("  - InicioServicio: " + this.reservaSeleccionada.getInicioServicio());

        try {
            boolean esNuevaReserva = this.reservaSeleccionada.getCodigoReserva() == null;
            LocalDate fechaReserva = this.reservaSeleccionada.getFecha();
            LocalDate hoy = LocalDate.now();

            logger.info("🔍 Validando fecha:");
            logger.info("  - Es nueva reserva: " + esNuevaReserva);
            logger.info("  - Fecha reserva: " + fechaReserva);
            logger.info("  - Fecha hoy: " + hoy);
            logger.info("  - Es HOY: " + fechaReserva.equals(hoy));
            logger.info("  - Es igual o después de hoy: " + !fechaReserva.isBefore(hoy));

            // ⭐ LÓGICA CRÍTICA: Iniciar automáticamente si es HOY o fecha futura
            if (esNuevaReserva && !fechaReserva.isBefore(hoy)) {
                String estadoAnterior = this.reservaSeleccionada.getEstado();
                this.reservaSeleccionada.setEstado("LIMPIEZA_PREVIA");

                // ⭐⭐⭐ CRÍTICO: Establecer inicioServicio a AHORA
                LocalDateTime ahora = LocalDateTime.now();
                this.reservaSeleccionada.setInicioServicio(ahora);

                logger.info("🔥 ⭐ ESTADO Y TIEMPO INICIADOS:");
                logger.info("  - Estado anterior: " + estadoAnterior);
                logger.info("  - Estado nuevo: LIMPIEZA_PREVIA");
                logger.info("  - InicioServicio establecido a: " + ahora);
                logger.info("  - Razón: Nueva reserva para " +
                        (fechaReserva.equals(hoy) ? "HOY" : "fecha futura: " + fechaReserva));
            } else if (!esNuevaReserva) {
                logger.info("ℹ️ Es una actualización de reserva existente, manteniendo estado y tiempo: " +
                        this.reservaSeleccionada.getEstado());
            } else {
                logger.warn("⚠️ Fecha es pasada o inválida, no se cambia el estado");
            }

            // Convertir a DTO
            var dto = reservaViewMapper.toDto(this.reservaSeleccionada);
            logger.info("========== DTO GENERADO ==========");
            logger.info("  - codigo: " + dto.codigo());
            logger.info("  - clientId: " + dto.clientId());
            logger.info("  - employeeId: " + dto.employeeId());
            logger.info("  - vehicleId: " + dto.vehicleId());
            logger.info("  - status: " + dto.status());
            logger.info("  - payMethod: " + dto.payMethod());
            logger.info("  - date: " + dto.date());
            logger.info("  - hour: " + dto.hour());
            logger.info("  - description: " + dto.description());
            logger.info("  - inicioServicio: " + dto.inicioServicio());
            logger.info("==================================");

            // Guardar en BD
            logger.info("💾 Enviando a repositorio...");
            var dtoGuardado = reservaRepository.guardarReserva(dto);
            logger.info("✅ Reserva guardada en BD exitosamente");
            logger.info("  - ID guardado: " + dtoGuardado.codigo());
            logger.info("  - Estado guardado: " + dtoGuardado.status());
            logger.info("  - InicioServicio guardado: " + dtoGuardado.inicioServicio());

            // Recargar datos
            cargarDatos();
            logger.info("🔄 Datos recargados desde BD");

            boolean esHoy = fechaReserva.equals(hoy);

            if (esNuevaReserva && esHoy) {
                // Si la reserva es para HOY, redirigir a la página de seguimiento
                String mensaje = "¡Reserva creada! El servicio ha iniciado. Redirigiendo...";

                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
                logger.info("✅ " + mensaje);

                PrimeFaces.current().executeScript("PF('ventanaModalReserva').hide()");
                PrimeFaces.current().ajax().update("formulario-reservas:tabla-reservas", "formulario-reservas:mensaje_emergente");


            } else if (esNuevaReserva) {
                // Reserva futura
                String mensaje = "Reserva creada exitosamente para el " + fechaReserva;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
                logger.info("✅ " + mensaje);

                PrimeFaces.current().executeScript("PF('ventanaModalReserva').hide()");
                PrimeFaces.current().ajax().update("formulario-reservas:tabla-reservas", "formulario-reservas:mensaje_emergente");

            } else {
                // Actualización de reserva existente
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Reserva actualizada correctamente"));
                logger.info("✅ Reserva actualizada con ID: " + dtoGuardado.codigo());

                PrimeFaces.current().executeScript("PF('ventanaModalReserva').hide()");
                PrimeFaces.current().ajax().update("formulario-reservas:tabla-reservas", "formulario-reservas:mensaje_emergente");
            }

            this.reservaSeleccionada = null;
            logger.info("🧹 reservaSeleccionada establecida a NULL");
            logger.info("========== GUARDADO EXITOSO ==========");

        } catch (Exception e) {
            logger.error("========== ERROR AL GUARDAR ==========");
            logger.error("❌ Mensaje: " + e.getMessage());
            logger.error("❌ Clase: " + e.getClass().getName());
            e.printStackTrace();
            logger.error("======================================");

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ocurrió un error al guardar la reserva: " + e.getMessage()));
            PrimeFaces.current().ajax().update("formulario-modal:mensajes-modal");
        }
    }

    public void eliminarReserva() {
        logger.info("🗑️ Iniciando eliminación de reserva");
        if (this.reservaSeleccionada == null) {
            logger.warn("⚠️ No hay reserva seleccionada para eliminar");
            return;
        }

        var dto = reservaViewMapper.toDto(this.reservaSeleccionada);
        logger.info("Reserva a eliminar: " + dto + sl);

        try {
            reservaRepository.eliminarReserva(dto.codigo());

            cargarDatos();

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Reserva eliminada correctamente"));

            this.reservaSeleccionada = null;
            logger.info("✅ Reserva eliminada exitosamente");

        } catch (Exception e) {
            logger.error("❌ Error al eliminar reserva: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            PrimeFaces.current().ajax().update("formulario-reservas:mensaje_emergente");
        }
    }

    // Getter para la fecha mínima
    public LocalDate getFechaMinima() {
        return this.fechaMinima;
    }
}