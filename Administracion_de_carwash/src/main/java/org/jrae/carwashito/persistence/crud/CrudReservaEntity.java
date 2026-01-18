package org.jrae.carwashito.persistence.crud;

import org.jrae.carwashito.persistence.entity.ReservaEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface CrudReservaEntity extends CrudRepository<ReservaEntity, Long> {

    List<ReservaEntity> findByClientes_CodigoCliente(Long clienteId);
    /**
     * ⭐ NUEVO MÉTODO OPTIMIZADO ⭐
     * Busca la reserva activa más reciente del cliente ordenando por inicio_servicio.
     * Este es el correcto porque busca por cuándo INICIÓ el servicio, no por fecha de reserva.
     *
     * @param codigoCliente ID del cliente
     * @param estados Lista de estados activos
     * @return Optional con la reserva activa más reciente, o vacío si no hay
     */
    Optional<ReservaEntity> findTopByClientes_CodigoClienteAndEstadoInAndInicioServicioIsNotNullOrderByInicioServicioDesc(
            Long codigoCliente,
            List<String> estados
    );

    // MÉTODO ANTIGUO (puedes eliminarlo o dejarlo como respaldo)
    // Optional<ReservaEntity> findTopByClientes_CodigoClienteAndEstadoInOrderByFechaDescHoraDesc(
    //         Long codigoCliente,
    //         List<String> estados
    // );




}