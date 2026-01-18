package org.jrae.carwashito.persistence;

import org.jrae.carwashito.dominio.dto.ReservaDto;
import org.jrae.carwashito.dominio.exception.ReservaNoExisteException;
import org.jrae.carwashito.dominio.repository.ReservaRepository;
import org.jrae.carwashito.persistence.crud.CrudReservaEntity;
import org.jrae.carwashito.persistence.entity.ReservaEntity;
import org.jrae.carwashito.web.mapper.MetodoPagoMapper;
import org.jrae.carwashito.web.mapper.EstadoReservaMapper;
import org.jrae.carwashito.web.mapper.ReservaMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import org.jrae.carwashito.web.view.ReservaView;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ReservaEntityRepository implements ReservaRepository {

    private static final Logger logger = LoggerFactory.getLogger(ReservaEntityRepository.class);

    private CrudReservaEntity crudReservaEntity;
    private ReservaMapper reservaMapper;

    public ReservaEntityRepository(CrudReservaEntity crudReservaEntity, ReservaMapper reservaMapper){
        this.reservaMapper = reservaMapper;
        this.crudReservaEntity = crudReservaEntity;
    }


    @Override
    public List<ReservaDto> obtenerPorCliente(Long clientId) {
        List<ReservaEntity> reservasEntity = this.crudReservaEntity.findByClientes_CodigoCliente(clientId);
        return this.reservaMapper.toDto(reservasEntity);
    }


    @Override
    public List<ReservaDto> obtenerTodo() {
        logger.info("📋 Obteniendo todas las reservas");
        List<ReservaDto> reservas = this.reservaMapper.toDto(this.crudReservaEntity.findAll());
        logger.info("✅ Total de reservas obtenidas: " + reservas.size());
        return reservas;
    }

    @Override
    public ReservaDto obtenerReservaPorCodigo(Long codigo) {
        logger.info("🔍 Buscando reserva por código: " + codigo);
        ReservaEntity reservaEntity = this.crudReservaEntity.findById(codigo).orElse(null);
        if (reservaEntity == null) {
            logger.error("❌ Reserva no encontrada con código: " + codigo);
            throw new ReservaNoExisteException(codigo);
        } else {
            logger.info("✅ Reserva encontrada: " + reservaEntity.getCodigoReserva());
            return this.reservaMapper.toDto(reservaEntity);
        }
    }

    @Override
    public ReservaDto guardarReserva(ReservaDto reservaDto) {
        logger.info("========== GUARDANDO RESERVA EN BD ==========");
        logger.info("💾 Datos del DTO recibido:");
        logger.info("  - Código: " + reservaDto.codigo());
        logger.info("  - Cliente ID: " + reservaDto.clientId());
        logger.info("  - Empleado ID: " + reservaDto.employeeId());
        logger.info("  - Vehículo ID: " + reservaDto.vehicleId());
        logger.info("  - Estado: " + reservaDto.status());
        logger.info("  - Método Pago: " + reservaDto.payMethod());
        logger.info("  - Fecha: " + reservaDto.date());
        logger.info("  - Hora: " + reservaDto.hour());
        logger.info("  - InicioServicio DTO: " + reservaDto.inicioServicio());

        ReservaEntity reserva = this.reservaMapper.toEntity(reservaDto);

        logger.info("🔄 Entidad mapeada:");
        logger.info("  - Código Entity: " + reserva.getCodigoReserva());
        logger.info("  - Estado Entity: " + reserva.getEstado());
        logger.info("  - InicioServicio Entity (antes de mappers): " + reserva.getInicioServicio());

        // Mapear método de pago
        reserva.setMetodoPago(!MetodoPagoMapper.generarPayMethod(reservaDto.payMethod()).isEmpty()
                ? MetodoPagoMapper.generarPayMethod(reservaDto.payMethod())
                : reserva.getMetodoPago());

        // Mapear estado
        reserva.setEstado(!EstadoReservaMapper.generarEstadoString(reservaDto.status()).isEmpty()
                ? EstadoReservaMapper.generarEstadoString(reservaDto.status())
                : reserva.getEstado());

        logger.info("📝 Después de mappers:");
        logger.info("  - Método Pago final: " + reserva.getMetodoPago());
        logger.info("  - Estado final: " + reserva.getEstado());
        logger.info("  - InicioServicio final: " + reserva.getInicioServicio());

        // ⭐ CRÍTICO: Si el estado es LIMPIEZA_PREVIA y no tiene inicioServicio, establecerlo AHORA
        if ("LIMPIEZA_PREVIA".equals(reserva.getEstado()) && reserva.getInicioServicio() == null) {
            reserva.setInicioServicio(LocalDateTime.now());
            logger.info("🕐 ⭐ InicioServicio establecido automáticamente a: " + reserva.getInicioServicio());
        }

        // Guardar en la base de datos
        ReservaEntity guardada = this.crudReservaEntity.save(reserva);

        logger.info("✅ RESERVA GUARDADA EXITOSAMENTE EN BD:");
        logger.info("  - ID generado: " + guardada.getCodigoReserva());
        logger.info("  - Estado guardado: " + guardada.getEstado());
        logger.info("  - InicioServicio guardado: " + guardada.getInicioServicio());
        logger.info("  - Cliente ID: " + (guardada.getClientes() != null ? guardada.getClientes().getCodigoCliente() : "NULL"));
        logger.info("  - Empleado ID: " + (guardada.getEmpleados() != null ? guardada.getEmpleados().getCodigoEmpleado() : "NULL"));
        logger.info("  - Fecha: " + guardada.getFecha());
        logger.info("  - Hora: " + guardada.getHora());
        logger.info("========== FIN GUARDADO ==========");

        return this.reservaMapper.toDto(guardada);
    }

    @Override
    public ReservaDto modificarReserva(Long codigo, ReservaDto modReservaDto) {
        logger.info("🔄 Modificando reserva con código: " + codigo);
        ReservaEntity reservaEntity = this.crudReservaEntity.findById(codigo).orElse(null);
        if (reservaEntity == null) {
            logger.error("❌ Reserva no encontrada para modificar: " + codigo);
            throw new ReservaNoExisteException(codigo);
        } else {
            logger.info("✅ Reserva encontrada, actualizando...");
            this.reservaMapper.updateEntityFromDto(modReservaDto, reservaEntity);
            ReservaEntity actualizada = this.crudReservaEntity.save(reservaEntity);
            logger.info("✅ Reserva actualizada exitosamente: " + actualizada.getCodigoReserva());
            return this.reservaMapper.toDto(actualizada);
        }
    }

    @Override
    public void eliminarReserva(Long codigo) {
        logger.info("🗑️ Eliminando reserva con código: " + codigo);
        if (this.crudReservaEntity.findById(codigo).orElse(null) == null){
            logger.error("❌ Reserva no encontrada para eliminar: " + codigo);
            throw new ReservaNoExisteException(codigo);
        } else {
            this.crudReservaEntity.deleteById(codigo);
            logger.info("✅ Reserva eliminada exitosamente: " + codigo);
        }
    }

    /**
     * Obtiene la reserva activa más reciente de un cliente.
     * Busca reservas con estados activos y ordena por inicio_servicio descendente
     * para obtener la más nueva.
     */
    @Override
    public ReservaDto obtenerReservaActivaPorCliente(Long codigoCliente) {
        logger.info("========== BUSCANDO RESERVA ACTIVA ==========");
        logger.info("🔍 Cliente ID: " + codigoCliente);

        List<String> estadosActivos = List.of(
                "LIMPIEZA_PREVIA",
                "SERVICIO_INICIADO",
                "ULTIMOS_DETALLES",
                "LISTO_RECOGER"
        );

        logger.info("📋 Estados activos buscados: " + estadosActivos);

        // ⭐ CAMBIO CRÍTICO: Ordenar por inicio_servicio DESC en lugar de fecha/hora
        var reservaOpt = this.crudReservaEntity
                .findTopByClientes_CodigoClienteAndEstadoInAndInicioServicioIsNotNullOrderByInicioServicioDesc(
                        codigoCliente,
                        estadosActivos
                );

        if (reservaOpt.isEmpty()) {
            logger.info("ℹ️ No se encontró reserva activa para el cliente: " + codigoCliente);
            return null;
        }

        var reserva = reservaOpt.get();

        logger.info("========================================");
        logger.info("✅ ¡RESERVA ACTIVA ENCONTRADA!");
        logger.info("========================================");
        logger.info("📊 DETALLES DE LA RESERVA:");
        logger.info("  - Código reserva: " + reserva.getCodigoReserva());
        logger.info("  - Estado: '" + reserva.getEstado() + "'");
        logger.info("  - Fecha: " + reserva.getFecha());
        logger.info("  - Hora: " + reserva.getHora());
        logger.info("  - Inicio servicio: " + reserva.getInicioServicio());
        logger.info("");
        logger.info("👤 CLIENTE:");
        if (reserva.getClientes() != null) {
            logger.info("  - ID: " + reserva.getClientes().getCodigoCliente());
            logger.info("  - Nombre: " + reserva.getClientes().getNombre() + " " + reserva.getClientes().getApellido());
        } else {
            logger.warn("  - ⚠️ Cliente es NULL");
        }
        logger.info("");
        logger.info("👨‍🔧 EMPLEADO:");
        if (reserva.getEmpleados() != null) {
            logger.info("  - ID: " + reserva.getEmpleados().getCodigoEmpleado());
            logger.info("  - Nombre: " + reserva.getEmpleados().getNombre() + " " + reserva.getEmpleados().getApellido());
        } else {
            logger.warn("  - ⚠️ Empleado es NULL");
        }
        logger.info("");
        logger.info("🚗 VEHÍCULO:");
        if (reserva.getPrecioVehiculo() != null) {
            logger.info("  - ID: " + reserva.getPrecioVehiculo().getCodigoVehiculo());
            logger.info("  - Tipo: " + reserva.getPrecioVehiculo().getTipoVehiculo());
            logger.info("  - Precio: $" + reserva.getPrecioVehiculo().getValor());
        } else {
            logger.warn("  - ⚠️ Vehículo es NULL");
        }
        logger.info("");
        logger.info("🕐 TIEMPOS:");
        logger.info("  - Inicio servicio: " + reserva.getInicioServicio());
        if (reserva.getInicioServicio() != null) {
            long minutosTranscurridos = java.time.Duration.between(
                    reserva.getInicioServicio(),
                    LocalDateTime.now()
            ).toMinutes();
            logger.info("  - Minutos transcurridos: " + minutosTranscurridos);
        }
        logger.info("========================================");

        return this.reservaMapper.toDto(reserva);
    }

    @Override
    public void guardarReservaDesdeView(ReservaView reservaView) {

    }
    @Override
    public List<ReservaView> obtenerPorEmpleadoYFecha(Long codigo, LocalDate fecha) {
        return List.of();
    }

}