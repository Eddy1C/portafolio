package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.repository.InventarioRepository;
import org.jrae.carwashito.web.mapper.InventarioViewMapper;
import org.jrae.carwashito.web.view.AdministradorView;
import org.jrae.carwashito.web.view.InventarioView;
import org.jrae.carwashito.web.view.ProveedoresView;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Component
@Data
@ViewScoped
public class InventarioControllerWeb implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private InventarioRepository inventarioRepository;
    @Autowired
    private InventarioViewMapper inventarioViewMapper;
    @Autowired
    private AdministradorControllerWeb administradorControllerWeb;
    @Autowired
    private ProveedorControllerWeb proveedorControllerWeb;

    private static final Logger logger = LoggerFactory.getLogger(InventarioControllerWeb.class);

    private List<InventarioView> inventarios;
    private InventarioView inventarioSeleccionado;
    private List<AdministradorView> listaAdministradores;
    private List<ProveedoresView> listaProveedores;

    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        cargarAdministradores();
        cargarProveedores();
        inventarios = new ArrayList<>();
        cargarDatos();
        inicializarInventarioSeleccionado();
    }

    private void inicializarInventarioSeleccionado() {
        inventarioSeleccionado = new InventarioView();
        inventarioSeleccionado.setAdministrador(new AdministradorView());
        inventarioSeleccionado.setProveedor(new ProveedoresView());
    }

    public void cargarDatos() {
        var listaDto = inventarioRepository.obtenerTodo();
        this.inventarios = listaDto.stream()
                .map(dto -> {
                    AdministradorView adminView = administradorControllerWeb.getAdministradores()
                            .stream()
                            .filter(a -> a.getCodigoAdministrador().equals(dto.administratorId()))
                            .findFirst()
                            .orElse(null);

                    ProveedoresView proveedorView = proveedorControllerWeb.getProveedores()
                            .stream()
                            .filter(p -> p.getCodigoProveedor().equals(dto.providerId()))
                            .findFirst()
                            .orElse(null);

                    return inventarioViewMapper.fromDto(dto, adminView, proveedorView);
                })
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        this.inventarios.forEach(inventario -> logger.info(inventario.toString() + sl));
    }

    public void agregarInventario() {
        inicializarInventarioSeleccionado();
        logger.info("Preparando nuevo inventario");
    }

    // Método para manejar setPropertyActionListener
    public void setInventarioSeleccionado(InventarioView inventario) {
        logger.info("========== SETTER INVENTARIO SELECCIONADO ==========");
        logger.info("Inventario recibido: " + (inventario != null ? inventario : "NULL"));

        if (inventario == null) {
            logger.warn("Inventario es null, inicializando uno vacío");
            inicializarInventarioSeleccionado();
            return;
        }

        // Crear una copia profunda para evitar problemas de referencia
        this.inventarioSeleccionado = new InventarioView();
        this.inventarioSeleccionado.setInventoryId(inventario.getInventoryId());
        this.inventarioSeleccionado.setName(inventario.getName());
        this.inventarioSeleccionado.setCost(inventario.getCost());
        this.inventarioSeleccionado.setStock(inventario.getStock());
        this.inventarioSeleccionado.setExpirationDate(inventario.getExpirationDate());

        // Copiar administrador
        if (inventario.getAdministrador() != null) {
            AdministradorView admin = new AdministradorView();
            admin.setCodigoAdministrador(inventario.getAdministrador().getCodigoAdministrador());
            admin.setName(inventario.getAdministrador().getName());
            admin.setLastName(inventario.getAdministrador().getLastName());
            this.inventarioSeleccionado.setAdministrador(admin);
            logger.info("Administrador copiado: ID=" + admin.getCodigoAdministrador());
        } else {
            this.inventarioSeleccionado.setAdministrador(new AdministradorView());
            logger.warn("Administrador es null, inicializando vacío");
        }

        // Copiar proveedor
        if (inventario.getProveedor() != null) {
            ProveedoresView prov = new ProveedoresView();
            prov.setCodigoProveedor(inventario.getProveedor().getCodigoProveedor());
            prov.setName(inventario.getProveedor().getName());
            this.inventarioSeleccionado.setProveedor(prov);
            logger.info("Proveedor copiado: ID=" + prov.getCodigoProveedor());
        } else {
            this.inventarioSeleccionado.setProveedor(new ProveedoresView());
            logger.warn("Proveedor es null, inicializando vacío");
        }

        logger.info("Inventario seleccionado FINAL:");
        logger.info("  ID: " + this.inventarioSeleccionado.getInventoryId());
        logger.info("  Nombre: " + this.inventarioSeleccionado.getName());
        logger.info("  Costo: " + this.inventarioSeleccionado.getCost());
        logger.info("  Stock: " + this.inventarioSeleccionado.getStock());
        logger.info("  Admin ID: " + (this.inventarioSeleccionado.getAdministrador() != null ?
                this.inventarioSeleccionado.getAdministrador().getCodigoAdministrador() : "null"));
        logger.info("  Proveedor ID: " + (this.inventarioSeleccionado.getProveedor() != null ?
                this.inventarioSeleccionado.getProveedor().getCodigoProveedor() : "null"));
        logger.info("========== FIN SETTER ==========");
    }

    public void cargarAdministradores() {
        this.listaAdministradores = administradorControllerWeb.getAdministradores()
                .stream()
                .map(administrador -> {
                    AdministradorView administradorView = new AdministradorView();
                    administradorView.setCodigoAdministrador(administrador.getCodigoAdministrador());
                    administradorView.setName(administrador.getName());
                    administradorView.setLastName(administrador.getLastName());
                    return administradorView;
                })
                .toList();
    }

    public void cargarProveedores() {
        this.listaProveedores = proveedorControllerWeb.getProveedores()
                .stream()
                .map(proveedor -> {
                    ProveedoresView proveedorView = new ProveedoresView();
                    proveedorView.setCodigoProveedor(proveedor.getCodigoProveedor());
                    proveedorView.setName(proveedor.getName());
                    return proveedorView;
                })
                .toList();
    }

    public void guardarInventario() {
        logger.info("========== INICIANDO GUARDADO ==========");

        if (this.inventarioSeleccionado == null) {
            logger.error("ERROR: inventarioSeleccionado es NULL");
            return;
        }

        logger.info("Inventario a guardar ANTES de mapper:");
        logger.info("  ID: " + this.inventarioSeleccionado.getInventoryId());
        logger.info("  Nombre: " + this.inventarioSeleccionado.getName());
        logger.info("  Costo: " + this.inventarioSeleccionado.getCost());
        logger.info("  Stock: " + this.inventarioSeleccionado.getStock());
        logger.info("  Fecha: " + this.inventarioSeleccionado.getExpirationDate());
        logger.info("  Admin ID: " + (this.inventarioSeleccionado.getAdministrador() != null ?
                this.inventarioSeleccionado.getAdministrador().getCodigoAdministrador() : "null"));
        logger.info("  Proveedor ID: " + (this.inventarioSeleccionado.getProveedor() != null ?
                this.inventarioSeleccionado.getProveedor().getCodigoProveedor() : "null"));

        try {
            var dto = inventarioViewMapper.toDto(this.inventarioSeleccionado);
            logger.info("DTO generado: " + dto);

            inventarioRepository.guardarInventario(dto);
            logger.info("Inventario guardado en BD exitosamente");

            cargarDatos();
            logger.info("Datos recargados desde BD");

            if (dto.inventoryId() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Inventario agregado"));
                logger.info("Nuevo inventario agregado");
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Inventario actualizado"));
                logger.info("Inventario actualizado con ID: " + dto.inventoryId());
            }

            PrimeFaces.current().executeScript("PF('ventanaModalInventario').hide()");
            PrimeFaces.current().ajax().update("formulario-inventarios:tabla-inventario", "formulario-inventarios:mensaje_emergente");

            this.inventarioSeleccionado = null;
            logger.info("inventarioSeleccionado establecido a NULL");
            logger.info("========== GUARDADO EXITOSO ==========");

        } catch (org.jrae.carwashito.dominio.exception.InventarioYaExisteException e) {
            logger.error("Error: El inventario ya existe - " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ya existe un producto con el nombre '" + this.inventarioSeleccionado.getName() + "'"));
            PrimeFaces.current().ajax().update("formulario-modal:mensajes-modal");
        } catch (Exception e) {
            logger.error("Error al guardar inventario: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ocurrió un error al guardar el inventario: " + e.getMessage()));
            PrimeFaces.current().ajax().update("formulario-modal:mensajes-modal");
        }
    }

    public void eliminarInventario() {
        if (this.inventarioSeleccionado == null) return;

        var dto = inventarioViewMapper.toDto(this.inventarioSeleccionado);
        logger.info("Inventario a eliminar: " + dto + sl);

        inventarioRepository.eliminarInventario(dto.inventoryId());

        // Recargar datos frescos
        cargarDatos();

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Inventario eliminado correctamente"));

        this.inventarioSeleccionado = null;
    }
}