package org.jrae.carwashito.web.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ReservaView implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long codigoReserva;
    private String metodoPago;
    private String estado;
    private LocalDate fecha;
    private Integer hora;
    private String descripcion;
    private LocalDateTime inicioServicio;  // NUEVO CAMPO

    private EmpleadoView empleado;
    private ClienteView cliente;
    private PrecioVehiculoView precioVehiculo;

    // Métodos helper para Empleado
    public Long getCodigoEmpleado() {
        return empleado != null ? empleado.getCodigo() : null;
    }

    public void setCodigoEmpleado(Long codigo) {
        if (empleado == null) {
            empleado = new EmpleadoView();
        }
        empleado.setCodigo(codigo);
    }

    // Métodos helper para Cliente
    public Long getCodigoCliente() {
        return cliente != null ? cliente.getCodigoCliente() : null;
    }

    public void setCodigoCliente(Long codigo) {
        if (cliente == null) {
            cliente = new ClienteView();
        }
        cliente.setCodigoCliente(codigo);
    }

    // Métodos helper para PrecioVehiculo
    public Long getCodigoVehiculo() {
        return precioVehiculo != null ? precioVehiculo.getCodigoVehiculo() : null;
    }

    public void setCodigoVehiculo(Long codigo) {
        if (precioVehiculo == null) {
            precioVehiculo = new PrecioVehiculoView();
        }
        precioVehiculo.setCodigoVehiculo(codigo);
    }
}