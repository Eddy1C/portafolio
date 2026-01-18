package org.jrae.carwashito.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ReservaServicios")
@Data
public class ReservaServicioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigoReservaServicio;

    @OneToOne
    @JoinColumn(name = "codigo_reserva", nullable = false)
    private ReservaEntity reserva;

    @ManyToOne
    @JoinColumn(name = "codigo_servicio", nullable = false)
    private ServicioEntity servicio;
}
