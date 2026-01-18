package org.jrae.carwashito.web.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jrae.carwashito.dominio.EstadoServicio;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ServicioView {
    Long codigoServicio;
    String name;
    String description;
    Double price;
    EstadoServicio status;
}