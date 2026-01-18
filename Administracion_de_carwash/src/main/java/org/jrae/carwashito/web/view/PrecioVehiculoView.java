package org.jrae.carwashito.web.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PrecioVehiculoView implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long codigoVehiculo;
    private String tipoVehiculo;
    private Double valor;
}