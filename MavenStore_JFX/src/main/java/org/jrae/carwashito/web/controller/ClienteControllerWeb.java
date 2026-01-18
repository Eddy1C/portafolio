package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.dominio.repository.ClienteRepository;
import org.jrae.carwashito.web.mapper.ClienteViewMapper;
import org.jrae.carwashito.web.view.ClienteView;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

@Component
@Data
@ViewScoped
public class ClienteControllerWeb implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ClienteViewMapper clienteViewMapper;

    private static final Logger logger = LoggerFactory.getLogger(ClienteControllerWeb.class);

    private List<ClienteView> clientes;
    private ClienteView clienteSeleccionado;
    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        cargarDatos();
    }

    public void cargarDatos() {
        this.clientes = clienteViewMapper.fromDto(clienteRepository.obtenerTodo());
        this.clientes.forEach(cli -> logger.info(cli.toString() + sl));
    }

    public void agregarCliente() {
        this.clienteSeleccionado = new ClienteView();
        logger.info("Preparando nuevo cliente");
    }

    public void setClienteSeleccionado(ClienteView cliente) {
        logger.info("========== SETTER CLIENTE SELECCIONADO ==========");
        logger.info("Cliente recibido: " + (cliente != null ? cliente : "NULL"));

        if (cliente == null) {
            logger.warn("Cliente es null, inicializando uno vacío");
            this.clienteSeleccionado = new ClienteView();
            return;
        }

        // Crear una copia profunda
        this.clienteSeleccionado = new ClienteView();
        this.clienteSeleccionado.setCodigoCliente(cliente.getCodigoCliente());
        this.clienteSeleccionado.setName(cliente.getName());
        this.clienteSeleccionado.setLastName(cliente.getLastName());
        this.clienteSeleccionado.setNickname(cliente.getNickname());
        this.clienteSeleccionado.setPassword(cliente.getPassword());
        this.clienteSeleccionado.setEmail(cliente.getEmail());
        this.clienteSeleccionado.setPhoneNumber(cliente.getPhoneNumber());
        this.clienteSeleccionado.setAddress(cliente.getAddress());
        this.clienteSeleccionado.setEstado(cliente.getEstado());

        logger.info("Cliente seleccionado FINAL:");
        logger.info("  ID: " + this.clienteSeleccionado.getCodigoCliente());
        logger.info("  Nombre: " + this.clienteSeleccionado.getName());
        logger.info("  Estado: " + this.clienteSeleccionado.getEstado());
        logger.info("========== FIN SETTER ==========");
    }

    public void guardarCliente() {
        logger.info("========== INICIANDO GUARDADO ==========");

        if (this.clienteSeleccionado == null) {
            logger.error("ERROR: clienteSeleccionado es NULL");
            return;
        }

        logger.info("Cliente a guardar ANTES de mapper:");
        logger.info("  ID: " + this.clienteSeleccionado.getCodigoCliente());
        logger.info("  Nombre: " + this.clienteSeleccionado.getName());
        logger.info("  Estado: " + this.clienteSeleccionado.getEstado());

        try {
            var dto = clienteViewMapper.toDto(this.clienteSeleccionado);
            logger.info("DTO generado: " + dto);

            if (dto.codigoCliente() == null) {
                // CREAR nuevo cliente
                ClienteDto guardado = clienteRepository.guardarClientes(dto);
                this.clienteSeleccionado.setCodigoCliente(guardado.codigoCliente());
                logger.info("Nuevo cliente agregado con ID: " + guardado.codigoCliente());
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Cliente agregado"));
            } else {
                // ACTUALIZAR cliente existente usando modificarClientes
                var modDto = convertirAModClienteDto(dto);
                clienteRepository.modificarClientes(dto.codigoCliente(), modDto);
                logger.info("Cliente actualizado con ID: " + dto.codigoCliente());
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Cliente actualizado"));
            }

            this.cargarDatos();
            logger.info("Datos recargados desde BD");

            PrimeFaces.current().executeScript("PF('ventanaModalCliente').hide()");
            PrimeFaces.current().ajax().update(
                    "formulario-clientes:mensaje_emergente",
                    "formulario-clientes:tabla-cliente"
            );

            this.clienteSeleccionado = null;
            logger.info("clienteSeleccionado establecido a NULL");
            logger.info("========== GUARDADO EXITOSO ==========");

        } catch (Exception e) {
            logger.error("Error al guardar cliente: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ocurrió un error al guardar el cliente: " + e.getMessage()));
        }
    }

    private org.jrae.carwashito.dominio.dto.ModClienteDto convertirAModClienteDto(ClienteDto dto) {
        return new org.jrae.carwashito.dominio.dto.ModClienteDto(
                dto.name(),
                dto.lastName(),
                dto.nickname(),
                dto.password(),
                dto.email(),
                dto.phoneNumber(),
                dto.address(),
                dto.status()
        );
    }

    public void eliminarCliente() {
        if (this.clienteSeleccionado == null) return;

        var dto = clienteViewMapper.toDto(this.clienteSeleccionado);

        logger.info("Cliente a eliminar: " + dto + sl);

        try {
            clienteRepository.eliminarClientes(dto.codigoCliente());
            this.clientes.remove(this.clienteSeleccionado);

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Cliente eliminado correctamente"));

            PrimeFaces.current().ajax().update(
                    "formulario-clientes:mensaje_emergente",
                    "formulario-clientes:tabla-cliente"
            );

            this.clienteSeleccionado = null;

        } catch (Exception e) {
            logger.error("Error al eliminar cliente: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }
}