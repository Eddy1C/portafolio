package org.jrae.carwashito.persistence.crud;

import org.jrae.carwashito.persistence.entity.ServicioEntity;
import org.springframework.data.repository.CrudRepository;

public interface CrudServicioEntity extends CrudRepository<ServicioEntity, Long> {
        ServicioEntity findFirstByNombre(String nombre);
}