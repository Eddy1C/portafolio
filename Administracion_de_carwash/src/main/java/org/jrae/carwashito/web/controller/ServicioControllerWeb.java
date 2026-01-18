package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.EstadoServicio;
import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.dominio.exception.ServicioNoExisteException;
import org.jrae.carwashito.dominio.exception.ServicioYaExisteException;
import org.jrae.carwashito.dominio.repository.ServicioRepository;
import org.jrae.carwashito.web.mapper.ServicioViewMapper;
import org.jrae.carwashito.web.view.ServicioView;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ViewScoped
@Data
public class ServicioControllerWeb {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ServicioViewMapper servicioViewMapper;

    private static final Logger logger = LoggerFactory.getLogger(ServicioControllerWeb.class);

    private List<ServicioView> servicios;
    private ServicioView servicioSeleccionado;
    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        cargarDatos();
    }

    public void cargarDatos() {
        this.servicios = servicioViewMapper.fromDto(servicioRepository.obtenerTodo());
        this.servicios.forEach(srv -> logger.info(srv.toString() + sl));
    }

    public void agregarServicio() {
        this.servicioSeleccionado = new ServicioView();
        // Establecer estado por defecto
        this.servicioSeleccionado.setStatus(EstadoServicio.DISPONIBLE);
    }

    public void guardarServicio() {
        if (this.servicioSeleccionado == null) return;

        var dto = servicioViewMapper.toDto(this.servicioSeleccionado);

        logger.info("Servicio a guardar: " + dto + sl);

        if (dto.codigoServicio() == null) {
            ServicioDto guardado = servicioRepository.guardarServicio(dto);
            this.servicioSeleccionado.setCodigoServicio(guardado.codigoServicio());
            this.servicios.add(this.servicioSeleccionado);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Servicio agregado"));
        } else {
            servicioRepository.guardarServicio(dto);
            this.cargarDatos();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Servicio actualizado"));
        }

        PrimeFaces.current().executeScript("PF('ventanaModalServicio').hide()");
        PrimeFaces.current().ajax().update(
                "formulario-servicios:mensaje_emergente",
                "formulario-servicios:tabla-servicio"
        );

        this.servicioSeleccionado = null;
    }

    public void eliminarServicio() {
        if (this.servicioSeleccionado == null) return;

        var dto = servicioViewMapper.toDto(this.servicioSeleccionado);

        logger.info("Servicio a eliminar: " + dto + sl);

        servicioRepository.eliminarServicio(dto.codigoServicio());
        this.servicios.remove(this.servicioSeleccionado);

        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Servicio eliminado"));

        PrimeFaces.current().ajax().update(
                "formulario-servicios:mensaje_emergente",
                "formulario-servicios:tabla-servicio"
        );

        this.servicioSeleccionado = null;
    }
}