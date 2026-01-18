package org.jrae.carwashito.persistence.crud;

import org.jrae.carwashito.persistence.entity.ReservaServicioEntity;
import org.springframework.data.repository.CrudRepository;

public interface CrudReservaServicioEntity extends CrudRepository<ReservaServicioEntity, Long> {
    ReservaServicioEntity findFirstByReserva_CodigoReserva(Long codigoReserva);
}
