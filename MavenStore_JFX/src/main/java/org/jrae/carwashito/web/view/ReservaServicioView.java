package org.jrae.carwashito.web.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class ReservaServicioView {
    Long codigoReservaServicio;

    ReservaView reserva;

    ServicioView servicio;

    public Long getCodigoReserva() {
        return reserva != null ? reserva.getCodigoReserva() : null;
    }

    public void setCodigoReserva(Long codigoReserva) {
        if (reserva == null) {
            reserva = new ReservaView();
        }
        reserva.setCodigoReserva(codigoReserva);
    }

    public Long getCodigoServicio() {
        return servicio != null ? servicio.getCodigoServicio() : null;
    }

    public void setCodigoServicio(Long codigo) {
        if (servicio == null) {
            servicio = new ServicioView();
        }
        servicio.setCodigoServicio(codigo);
    }
}
