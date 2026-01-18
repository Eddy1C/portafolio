package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.repository.PrecioVehiculoRepository;
import org.jrae.carwashito.web.mapper.PrecioVehiculoViewMapper;
import org.jrae.carwashito.web.view.PrecioVehiculoView;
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
public class PrecioVehiculoControllerWeb implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private PrecioVehiculoRepository precioVehiculoRepository;
    @Autowired
    private PrecioVehiculoViewMapper precioVehiculoViewMapper;

    private static final Logger logger = LoggerFactory.getLogger(PrecioVehiculoControllerWeb.class);

    private List<PrecioVehiculoView> preciosVehiculos;
    private PrecioVehiculoView precioVehiculoSeleccionado;

    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        preciosVehiculos = new ArrayList<>();
        cargarDatos();
        inicializarPrecioVehiculoSeleccionado();
    }

    private void inicializarPrecioVehiculoSeleccionado() {
        precioVehiculoSeleccionado = new PrecioVehiculoView();
    }

    public void cargarDatos() {
        var listaDto = precioVehiculoRepository.obtenerTodos();
        this.preciosVehiculos = listaDto.stream()
                .map(precioVehiculoViewMapper::fromDto)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        this.preciosVehiculos.forEach(precio -> logger.info(precio.toString() + sl));
    }

    public void agregarPrecioVehiculo() {
        inicializarPrecioVehiculoSeleccionado();
        logger.info("Preparando nuevo precio de vehículo");
    }

    // Método para manejar setPropertyActionListener
    public void setPrecioVehiculoSeleccionado(PrecioVehiculoView precio) {
        logger.info("========== SETTER PRECIO VEHICULO SELECCIONADO ==========");
        logger.info("Precio recibido: " + (precio != null ? precio : "NULL"));

        if (precio == null) {
            logger.warn("Precio es null, inicializando uno vacío");
            inicializarPrecioVehiculoSeleccionado();
            return;
        }

        // Crear una copia profunda para evitar problemas de referencia
        this.precioVehiculoSeleccionado = new PrecioVehiculoView();
        this.precioVehiculoSeleccionado.setCodigoVehiculo(precio.getCodigoVehiculo());
        this.precioVehiculoSeleccionado.setTipoVehiculo(precio.getTipoVehiculo());
        this.precioVehiculoSeleccionado.setValor(precio.getValor());

        logger.info("Precio vehiculo seleccionado FINAL:");
        logger.info("  Código: " + this.precioVehiculoSeleccionado.getCodigoVehiculo());
        logger.info("  Tipo: " + this.precioVehiculoSeleccionado.getTipoVehiculo());
        logger.info("  Valor: " + this.precioVehiculoSeleccionado.getValor());
        logger.info("========== FIN SETTER ==========");
    }

    public void guardarPrecioVehiculo() {
        logger.info("========== INICIANDO GUARDADO ==========");

        if (this.precioVehiculoSeleccionado == null) {
            logger.error("ERROR: precioVehiculoSeleccionado es NULL");
            return;
        }

        logger.info("Precio vehículo a guardar ANTES de mapper:");
        logger.info("  Código: " + this.precioVehiculoSeleccionado.getCodigoVehiculo());
        logger.info("  Tipo: " + this.precioVehiculoSeleccionado.getTipoVehiculo());
        logger.info("  Valor: " + this.precioVehiculoSeleccionado.getValor());

        try {
            var dto = precioVehiculoViewMapper.toDto(this.precioVehiculoSeleccionado);
            logger.info("DTO generado: " + dto);

            precioVehiculoRepository.guardarPrecioVehiculo(dto);
            logger.info("Precio vehículo guardado en BD exitosamente");

            cargarDatos();
            logger.info("Datos recargados desde BD");

            if (dto.codigo() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Precio de vehículo agregado"));
                logger.info("Nuevo precio de vehículo agregado");
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Precio de vehículo actualizado"));
                logger.info("Precio vehículo actualizado con código: " + dto.codigo());
            }

            PrimeFaces.current().executeScript("PF('ventanaModalPrecioVehiculo').hide()");
            PrimeFaces.current().ajax().update("formulario-precios:tabla-precios", "formulario-precios:mensaje_emergente");

            this.precioVehiculoSeleccionado = null;
            logger.info("precioVehiculoSeleccionado establecido a NULL");
            logger.info("========== GUARDADO EXITOSO ==========");

        } catch (Exception e) {
            logger.error("Error al guardar precio vehículo: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ocurrió un error al guardar el precio: " + e.getMessage()));
            PrimeFaces.current().ajax().update("formulario-modal:mensajes-modal");
        }
    }

    public void eliminarPrecioVehiculo() {
        if (this.precioVehiculoSeleccionado == null) return;

        var dto = precioVehiculoViewMapper.toDto(this.precioVehiculoSeleccionado);
        logger.info("Precio vehículo a eliminar: " + dto + sl);

        precioVehiculoRepository.eliminarPrecioVehiculo(dto.codigo());

        // Recargar datos frescos
        cargarDatos();

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Precio de vehículo eliminado correctamente"));

        this.precioVehiculoSeleccionado = null;
    }
}