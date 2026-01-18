drop database if exists VeterinariaDB; 
Create database VeterinariaDB; 
use VeterinariaDB;

create table Veterinarios (
	codigoVeterinario int auto_increment, 
    nombre varchar(50) not null, 
    apellido varchar(50) not null, 
    especialidad varchar(100) not null,
    telefono varchar(80) not null, 
    correo varchar (100) not null,
    fechaIngreso date not null, 
    estado enum('activo', 'inactivo') not null,    
    constraint pk_veterinario primary key(codigoVeterinario)
); 

create table Empleados (
	codigoEmpleado int auto_increment, 
    nombreEmpleado varchar(50) not null, 
    apellidoEmpleado varchar(50) not null, 
    cargoEmpleado varchar(50) not null, 
    telefonoEmpleado varchar(20) not null, 
    correoEmpleado varchar(100) not null, 
    constraint pk_empleado primary key(codigoEmpleado)
); 

create table Clientes(
	codigoCliente int auto_increment, 
    nombreCliente varchar(50) not null, 
    apellidoCliente varchar(50) not null, 
    telefonoCliente varchar(20) not null,
    direccionCliente varchar(255) not null, 
    emailCliente varchar(100) not null,
    fechaRegistroCliente date not null, 
    constraint pk_cliente primary key(codigoCliente)
); 

create table Proveedores(
	codigoProveedor int auto_increment, 
    nombreProveedor varchar(100) not null,
    direccionProveedor varchar(255) not null, 
    telefonoProveedor varchar(20) not null, 
    correoProveedor varchar(100) not null, 
    constraint pk_proveedor primary key(codigoProveedor)
); 

create table Vacunas ( 
	codigoVacuna int auto_increment, 
    nombreVacuna varchar(100) not null,
    descripcionVacuna varchar(255) not null, 
    dosisVacuna varchar (100) not null ,
    frecuenciaMesesVacuna int not null, 
    constraint pk_vacuna primary key (codigoVacuna)
); 

create table Mascotas (
	codigoMascota int auto_increment, 
    nombreMascota varchar(50) not null,
    especie varchar(30) not null, 
    raza varchar(50) not null, 
    sexo enum('Macho','hembra') not null,
    fechaNacimiento date not null, 
    color varchar(30) not null, 
    pesoActualKg decimal(5,2) not null, 
    codigoCliente int not null, 
    constraint pk_mascota primary key(codigoMascota), 
    
    constraint fk_Mascotas_Clientes foreign key(codigoCliente)
		references Clientes (codigoCliente)
); 

create table Citas (
	codigoCita int auto_increment, 
    fechaCita date not null, 
    horaCita time not null, 
    motivoCita varchar(255) not null, 
    estadoCita enum('Activa','Cancelada','Finalizada') not null, 
    codigoMascota int not null, 
    codigoVeterinario int not null, 
    constraint pk_cita primary key(codigoCita), 
    
    constraint fk_Citas_Mascotas foreign key (codigoMascota)
		references Mascotas (codigoMascota), 	
	constraint fk_Citas_Veterinarios foreign key (codigoVeterinario)
		references Veterinarios (codigoVeterinario)
); 

create table Consultas (
	codigoConsulta int auto_increment, 
    fechaConsulta datetime not null,
    motivoConsulta varchar(255) not null,
    diagnosticoConsulta varchar(255) not null, 
    observacionesConsulta varchar(255) not null,
    codigoMascota int not null, 
    codigoVeterinario int not null,
    constraint pk_consulta primary key (codigoConsulta), 
    
    constraint fk_Consultas_Mascotas foreign key (codigoMascota)
		references Mascotas (codigoMascota), 
	constraint fk_Consultas_Veterinarios foreign key (codigoVeterinario)
		references Veterinarios (codigoVeterinario)
); 

create table Tratamientos (
	codigoTratamiento int auto_increment, 
    descripcionTratamiento varchar(255) not null, 
    FechaInicioTratamiento date not null, 
    MedicamentosIndicaddos varchar(255) not null, 
    codigoConsulta int not null, 
    constraint pk_tratamiento primary key (codigoTratamiento), 
    
    constraint fk_Tratamientos_Consultas foreign key (codigoConsulta)
		references Consultas (codigoConsulta)
); 

create table Vacunaciones (
	codigoVacunacion int auto_increment, 
    fechaAplicacionVacuna date not null, 
    observacionesVacuna varchar(255) not null, 
    codigoMascota int not null, 
    codigoVacuna int not null, 
    codigoVeterinario int not null,
    constraint pk_vacunacion primary key (codigoVacunacion), 
    
    constraint fk_Vacunaciones_Mascotas foreign key (codigoMascota)
		references Mascotas (codigoMascota), 
	constraint fk_Vacunaciones_Vacunas foreign key (codigoVacuna)
		references Vacunas (codigoVacuna),
	constraint fk_Vacunaciones_Veterinarios foreign key (codigoVeterinario)
		references Veterinarios (codigoVeterinario)
); 

create table Compras (
	codigoCompra int auto_increment, 
    fechaCompra date not null, 
    totalCompra decimal not null, 
    detalleCompra varchar(255) not null, 
    codigoProveedor int not null, 
	constraint pk_compra primary key (codigoCompra), 
    
    constraint fk_Compras_Proveedores foreign key (codigoProveedor)
		references Proveedores (codigoProveedor)
); 

create table Medicamentos (
	codigoMedicamento int auto_increment, 
    nombreMedicamento varchar (100) not null, 
    descripcionMedicamento varchar(255) not null,
    stock int not null,
    precioUnitarioMedicamento decimal(5,2) not null, 
    fechaVencimientoMedicamento date not null, 
    codigoProveedor int not null, 
    constraint pk_medicamento primary key (codigoMedicamento), 
    
    constraint fk_Medicamentos_Proveedores foreign key (codigoProveedor)
		references Proveedores (codigoProveedor)
); 

create table Recetas (
	CodigoReceta int auto_increment, 
    dosisRecesta varchar(100) not null, 
    frecuenciaReceta varchar(100) not null,
    duracionDiasReceta int not null, 
    indicacionesReceta varchar(255) not null, 
    codigoConsulta int not null, 
    codigoMedicamento int not null, 
    constraint pk_receta primary key (CodigoReceta), 
    
    constraint fk_Recetas_Consultas foreign key (codigoConsulta)
		references Consultas (codigoConsulta), 
	constraint fk_Recetas_Medicamentos foreign key (codigoMedicamento)
		references Medicamentos (codigoMedicamento)
); 

create table Facturas (
	codigoFactura int auto_increment, 
    fechaEmisionFactura date not null, 
    total decimal(5,2), 
    metodoPago enum('Tarjeta', 'Efectivo', 'Transferencia', 'Cheque'), 
	codigoCliente int not null, 
    codigoEmpleado int not null, 
    constraint pk_factura primary key (codigoFactura), 
    
    constraint fk_Facturas_Clientes foreign key (codigoCliente)
		references Clientes (codigoCliente), 
	constraint fk_Facturas_Empleados foreign key (codigoEmpleado)
		references Empleados (codigoEmpleado)
); 

-- CRUD para Veterinarios 
delimiter $$
	create procedure sp_agregarVeterinarios(
		in p_nombre varchar(50), 
		in p_apellido varchar(50), 
		in p_especialidad varchar(100),
		in p_telefono varchar(80), 
		in p_correo varchar (100),
		in p_fechaIngreso date, 
		in p_estado varchar(50))
		begin
			insert into Veterinarios (nombre, apellido, especialidad, telefono, correo, fechaIngreso, estado)
			values (p_nombre, p_apellido, p_especialidad, p_telefono, p_correo, p_fechaIngreso, p_estado);
		end $$
delimiter ;

delimiter $$
	create procedure sp_listarVeterinarios()
		begin
		select 
			V.codigoVeterinario as ID, 
            V.nombre as NOMBRE, 
            V.apellido as APELLIDO, 
            V.especialidad as ESPECIALIDAD, 
            V.telefono as TELEFONO, 
            V.correo as CORREO, 
            V.fechaIngreso as 'FECHA DE INGRESO', 
            V.estado as ESTADO
			from Veterinarios V;
		end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarVeterinarios(
		in p_id int, 
		in p_nombre varchar(50), 
		in p_apellido varchar(50), 
		in p_especialidad varchar(100),
		in p_telefono varchar(80), 
		in p_correo varchar (100),
		in p_ingreso date, 
		in p_estado varchar(50))
		begin
			update Veterinarios
            set nombre = p_nombre, apellido = p_apellido, especialidad = p_especialidad, 
            telefono = p_telefono, correo = p_correo, fechaIngreso = p_ingreso, estado = p_estado
            where codigoVeterinario = p_id;
		end $$
delimiter ;


delimiter $$
	create procedure sp_eliminarVeterinarios(in p_id int)
		begin
			delete from Veterinarios where codigoVeterinario = p_id;
		end $$
delimiter ;

-- CRUUD para Empleados
delimiter $$
	create procedure sp_agregarEmpleado(
		in p_nombreEmpleado varchar(50), 
		in p_apellidoEmpleado varchar(50), 
		in p_cargoEmpleado varchar(50), 
		in p_telefonoEmpleado varchar(20), 
		in p_correoEmpleado varchar(100))
	begin
		insert into Empleados (nombreEmpleado, apellidoEmpleado, cargoEmpleado, telefonoEmpleado, correoEmpleado)
		values (p_nombreEmpleado, p_apellidoEmpleado, p_cargoEmpleado, p_telefonoEmpleado, p_correoEmpleado);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarEmpleados()
	begin
		select 
			E.codigoEmpleado as ID, 
			E.nombreEmpleado as NOMBRE, 
			E.apellidoEmpleado as APELLIDO, 
			E.cargoEmpleado as CARGO, 
			E.telefonoEmpleado as TELEFONO, 
			E.correoEmpleado as CORREO
		from Empleados E;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarEmpleado(
		in p_id int, 
		in p_nombreEmpleado varchar(50), 
		in p_apellidoEmpleado varchar(50), 
		in p_cargoEmpleado varchar(50), 
		in p_telefonoEmpleado varchar(20), 
		in p_correoEmpleado varchar(100))
	begin
		update Empleados
		set nombreEmpleado = p_nombreEmpleado, 
			apellidoEmpleado = p_apellidoEmpleado, 
			cargoEmpleado = p_cargoEmpleado, 
			telefonoEmpleado = p_telefonoEmpleado, 
			correoEmpleado = p_correoEmpleado
		where codigoEmpleado = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarEmpleado(in p_id int)
	begin
		delete from Empleados where codigoEmpleado = p_id;
	end $$
delimiter ;

-- CRUD para Clientes 
delimiter $$
	create procedure sp_agregarCliente(
		in p_nombreCliente varchar(50), 
		in p_apellidoCliente varchar(50), 
		in p_telefonoCliente varchar(20), 
		in p_direccionCliente varchar(255), 
		in p_emailCliente varchar(100), 
		in p_fechaRegistroCliente date)
	begin
		insert into Clientes (nombreCliente, apellidoCliente, telefonoCliente, 
        direccionCliente, emailCliente, fechaRegistroCliente)
		values (p_nombreCliente, p_apellidoCliente, p_telefonoCliente, 
        p_direccionCliente, p_emailCliente, p_fechaRegistroCliente);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarClientes()
	begin
		select 
			C.codigoCliente as ID, 
			C.nombreCliente as NOMBRE, 
			C.apellidoCliente as APELLIDO, 
			C.telefonoCliente as TELEFONO, 
			C.direccionCliente as DIRECCION, 
			C.emailCliente as CORREO, 
			C.fechaRegistroCliente as 'FECHA DE REGISTRO'
		from Clientes C;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarCliente(
		in p_id int, 
		in p_nombreCliente varchar(50), 
		in p_apellidoCliente varchar(50), 
		in p_telefonoCliente varchar(20), 
		in p_direccionCliente varchar(255), 
		in p_emailCliente varchar(100), 
		in p_fechaRegistroCliente date)
	begin
		update Clientes
		set nombreCliente = p_nombreCliente, 
			apellidoCliente = p_apellidoCliente, 
			telefonoCliente = p_telefonoCliente, 
			direccionCliente = p_direccionCliente, 
			emailCliente = p_emailCliente, 
			fechaRegistroCliente = p_fechaRegistroCliente
		where codigoCliente = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarCliente(in p_id int)
	begin
		delete from Clientes where codigoCliente = p_id;
	end $$
delimiter ;

-- CRUD para Proveedores 
delimiter $$
	create procedure sp_agregarProveedor(
		in p_nombreProveedor varchar(100), 
		in p_direccionProveedor varchar(255), 
		in p_telefonoProveedor varchar(20), 
		in p_correoProveedor varchar(100))
	begin
		insert into Proveedores (nombreProveedor, direccionProveedor, telefonoProveedor, correoProveedor)
		values (p_nombreProveedor, p_direccionProveedor, p_telefonoProveedor, p_correoProveedor);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarProveedores()
	begin
		select 
			P.codigoProveedor as ID, 
			P.nombreProveedor as NOMBRE, 
			P.direccionProveedor as DIRECCION, 
			P.telefonoProveedor as TELEFONO, 
			P.correoProveedor as CORREO
		from Proveedores P;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarProveedor(
		in p_id int, 
		in p_nombreProveedor varchar(100), 
		in p_direccionProveedor varchar(255), 
		in p_telefonoProveedor varchar(20), 
		in p_correoProveedor varchar(100))
	begin
		update Proveedores
		set nombreProveedor = p_nombreProveedor, 
			direccionProveedor = p_direccionProveedor, 
			telefonoProveedor = p_telefonoProveedor, 
			correoProveedor = p_correoProveedor
		where codigoProveedor = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarProveedor(in p_id int)
	begin
		delete from Proveedores where codigoProveedor = p_id;
	end $$
delimiter ;

-- CRUD para Vacuna 
delimiter $$
	create procedure sp_agregarVacuna(
		in p_nombreVacuna varchar(100), 
		in p_descripcionVacuna varchar(255), 
		in p_dosisVacuna varchar(100), 
		in p_frecuenciaMesesVacuna int)
	begin
		insert into Vacunas (nombreVacuna, descripcionVacuna, dosisVacuna, frecuenciaMesesVacuna)
		values (p_nombreVacuna, p_descripcionVacuna, p_dosisVacuna, p_frecuenciaMesesVacuna);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarVacunas()
	begin
		select 
			V.codigoVacuna as ID, 
			V.nombreVacuna as NOMBRE, 
			V.descripcionVacuna as DESCRIPCION, 
			V.dosisVacuna as DOSIS, 
			V.frecuenciaMesesVacuna as FRECUENCIA
		from Vacunas V;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarVacuna(
		in p_id int, 
		in p_nombreVacuna varchar(100), 
		in p_descripcionVacuna varchar(255), 
		in p_dosisVacuna varchar(100), 
		in p_frecuenciaMesesVacuna int)
	begin
		update Vacunas
		set nombreVacuna = p_nombreVacuna, 
			descripcionVacuna = p_descripcionVacuna, 
			dosisVacuna = p_dosisVacuna, 
			frecuenciaMesesVacuna = p_frecuenciaMesesVacuna
		where codigoVacuna = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarVacuna(in p_id int)
	begin
		delete from Vacunas where codigoVacuna = p_id;
	end $$
delimiter ;

-- CRUD para Mascotas
delimiter $$
	create procedure sp_agregarMascota(
		in p_nombreMascota varchar(50), 
		in p_especie varchar(30), 
		in p_raza varchar(50), 
		in p_sexo varchar(10), 
		in p_fechaNacimiento date, 
		in p_color varchar(30), 
		in p_pesoActualKg decimal(5,2), 
		in p_codigoCliente int)
	begin
		insert into Mascotas (nombreMascota, especie, raza, sexo, fechaNacimiento, color, pesoActualKg, codigoCliente)
		values (p_nombreMascota, p_especie, p_raza, p_sexo, p_fechaNacimiento, p_color, p_pesoActualKg, p_codigoCliente);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarMascotas()
	begin
		select 
			M.codigoMascota as ID, 
			M.nombreMascota as NOMBRE, 
			M.especie as ESPECIE, 
			M.raza as RAZA, 
			M.sexo as SEXO, 
			M.fechaNacimiento as 'FECHA DE NACIMIENTO', 
			M.color as COLOR, 
			M.pesoActualKg as 'PESO ACTUAL (KG)', 
			M.codigoCliente as IdCliente,
            C.nombreCliente as CLIENTE
		from Mascotas M
        join Clientes C on M.codigoCliente = C.codigoCliente;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarMascota(
		in p_id int, 
		in p_nombreMascota varchar(50), 
		in p_especie varchar(30), 
		in p_raza varchar(50), 
		in p_sexo varchar(10), 
		in p_fechaNacimiento date, 
		in p_color varchar(30), 
		in p_pesoActualKg decimal(5,2), 
		in p_codigoCliente int)
	begin
		update Mascotas
		set nombreMascota = p_nombreMascota, 
			especie = p_especie, 
			raza = p_raza, 
			sexo = p_sexo, 
			fechaNacimiento = p_fechaNacimiento, 
			color = p_color, 
			pesoActualKg = p_pesoActualKg, 
			codigoCliente = p_codigoCliente
		where codigoMascota = p_id;
end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarMascota(in p_id int)
	begin
		delete from Mascotas where codigoMascota = p_id;
	end $$
delimiter ;

-- CRUD para Citas 
delimiter $$
	create procedure sp_agregarCita(
		in p_fechaCita date, 
		in p_horaCita time, 
		in p_motivoCita varchar(255), 
		in p_estadoCita varchar(50), 
		in p_codigoMascota int, 
		in p_codigoVeterinario int)
	begin
		insert into Citas (fechaCita, horaCita, motivoCita, estadoCita, codigoMascota, codigoVeterinario)
		values (p_fechaCita, p_horaCita, p_motivoCita, p_estadoCita, p_codigoMascota, p_codigoVeterinario);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarCitas()
	begin
		select 
			C.codigoCita as ID, 
			C.fechaCita as 'FECHA CITA', 
			C.horaCita as 'HORA CITA', 
			C.motivoCita as 'MOTIVO', 
			C.estadoCita as 'ESTADO', 
            C.codigoMascota as IdMascota,
			M.nombreMascota as MASCOTA, 
            C.codigoVeterinario as IdVeterinario,
			V.nombre as VETERINARIO
		from Citas C
		join Mascotas M on C.codigoMascota = M.codigoMascota
		join Veterinarios V on C.codigoVeterinario = V.codigoVeterinario;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarCita(
		in p_id int, 
		in p_fechaCita date, 
		in p_horaCita time, 
		in p_motivoCita varchar(255), 
		in p_estadoCita varchar(50), 
		in p_codigoMascota int, 
		in p_codigoVeterinario int)
	begin
		update Citas
		set fechaCita = p_fechaCita, 
			horaCita = p_horaCita, 
			motivoCita = p_motivoCita, 
			estadoCita = p_estadoCita, 
			codigoMascota = p_codigoMascota, 
			codigoVeterinario = p_codigoVeterinario
		where codigoCita = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarCita(in p_id int)
	begin
		delete from Citas where codigoCita = p_id;
	end $$
delimiter ;

-- CRUD para Consultas 
delimiter $$
	create procedure sp_agregarConsulta(
		in p_fechaConsulta datetime, 
		in p_motivoConsulta varchar(255), 
		in p_diagnosticoConsulta varchar(255), 
		in p_observacionesConsulta varchar(255), 
		in p_codigoMascota int, 
		in p_codigoVeterinario int)
	begin
		insert into Consultas (fechaConsulta, motivoConsulta, diagnosticoConsulta, observacionesConsulta, codigoMascota, codigoVeterinario)
		values (p_fechaConsulta, p_motivoConsulta, p_diagnosticoConsulta, p_observacionesConsulta, p_codigoMascota, p_codigoVeterinario);
	end $$
delimiter ;


delimiter $$
	create procedure sp_listarConsultas()
	begin
		select 
			C.codigoConsulta as ID, 
			C.fechaConsulta as 'FECHA CONSULTA', 
			C.motivoConsulta as MOTIVO, 
			C.diagnosticoConsulta as DIAGNOSTICO, 
			C.observacionesConsulta as OBSERVACIONES, 
            C.codigoMascota as IdMascota,
			M.nombreMascota as MASCOTA, 
            C.codigoVeterinario as IdVeterinario,
			V.nombre as VETERINARIO
		from Consultas C
		join Mascotas M on C.codigoMascota = M.codigoMascota
		join Veterinarios V on C.codigoVeterinario = V.codigoVeterinario;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarConsulta(
		in p_id int, 
		in p_fechaConsulta datetime, 
		in p_motivoConsulta varchar(255), 
		in p_diagnosticoConsulta varchar(255), 
		in p_observacionesConsulta varchar(255), 
		in p_codigoMascota int, 
		in p_codigoVeterinario int)
	begin
		update Consultas
		set fechaConsulta = p_fechaConsulta, 
			motivoConsulta = p_motivoConsulta, 
			diagnosticoConsulta = p_diagnosticoConsulta, 
			observacionesConsulta = p_observacionesConsulta, 
			codigoMascota = p_codigoMascota, 
			codigoVeterinario = p_codigoVeterinario
		where codigoConsulta = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarConsulta(in p_id int)
	begin
		delete from Consultas where codigoConsulta = p_id;
	end $$
delimiter ;

-- CRUD para Tratamientos 
delimiter $$
	create procedure sp_agregarTratamiento(
		in p_descripcionTratamiento varchar(255), 
		in p_FechaInicioTratamiento date, 
		in p_MedicamentosIndicaddos varchar(255), 
		in p_codigoConsulta int)
	begin
		insert into Tratamientos (descripcionTratamiento, FechaInicioTratamiento, MedicamentosIndicaddos, codigoConsulta)
		values (p_descripcionTratamiento, p_FechaInicioTratamiento, p_MedicamentosIndicaddos, p_codigoConsulta);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarTratamientos()
	begin
		select 
			T.codigoTratamiento as ID, 
			T.descripcionTratamiento as DESCRIPCION, 
			T.FechaInicioTratamiento as 'FECHA DE INICIO', 
			T.MedicamentosIndicaddos as MEDICAMENTOS, 
			T.codigoConsulta as CONSULTA
		from Tratamientos T;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarTratamiento(
		in p_id int, 
		in p_descripcionTratamiento varchar(255), 
		in p_FechaInicioTratamiento date, 
		in p_MedicamentosIndicaddos varchar(255), 
		in p_codigoConsulta int)
	begin
		update Tratamientos
		set descripcionTratamiento = p_descripcionTratamiento, 
			FechaInicioTratamiento = p_FechaInicioTratamiento, 
			MedicamentosIndicaddos = p_MedicamentosIndicaddos, 
			codigoConsulta = p_codigoConsulta
		where codigoTratamiento = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarTratamiento(in p_id int)
	begin
		delete from Tratamientos where codigoTratamiento = p_id;
	end $$
delimiter ;

-- CRUD para Vacunaciones 
delimiter $$
	create procedure sp_agregarVacunacion(
		in p_fechaAplicacionVacuna date, 
		in p_observacionesVacuna varchar(255), 
		in p_codigoMascota int, 
		in p_codigoVacuna int, 
		in p_codigoVeterinario int)
	begin
		insert into Vacunaciones (fechaAplicacionVacuna, observacionesVacuna, codigoMascota, codigoVacuna, codigoVeterinario)
		values (p_fechaAplicacionVacuna, p_observacionesVacuna, p_codigoMascota, p_codigoVacuna, p_codigoVeterinario);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarVacunaciones()
	begin
		select 
			V.codigoVacunacion as ID, 
			V.fechaAplicacionVacuna as FECHA, 
			V.observacionesVacuna as OBSERVACIONES,
            V.codigoMascota as MASCOTA,
            V.codigoVacuna as VACUNA, 
            V.codigoVeterinario as VETERINARIO,
			M.nombreMascota as MASCOTA, 
			VC.nombreVacuna as VACUNA, 
			VT.nombre as VETERINARIO
		from Vacunaciones V
		join Mascotas M 
			on V.codigoMascota = M.codigoMascota
		join Vacunas VC 
			on V.codigoVacuna = VC.codigoVacuna
		join Veterinarios VT 
			on V.codigoVeterinario = VT.codigoVeterinario;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarVacunacion(
		in p_id int, 
		in p_fechaAplicacionVacuna date, 
		in p_observacionesVacuna varchar(255), 
		in p_codigoMascota int, 
		in p_codigoVacuna int, 
		in p_codigoVeterinario int)
	begin
		update Vacunaciones
		set fechaAplicacionVacuna = p_fechaAplicacionVacuna, 
			observacionesVacuna = p_observacionesVacuna, 
			codigoMascota = p_codigoMascota, 
			codigoVacuna = p_codigoVacuna, 
			codigoVeterinario = p_codigoVeterinario
		where codigoVacunacion = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarVacunacion(in p_id int)
	begin
		delete from Vacunaciones where codigoVacunacion = p_id;
	end $$
delimiter ;

-- CRUD para Compras 
delimiter $$
	create procedure sp_agregarCompra(
		in p_fechaCompra date, 
		in p_totalCompra decimal(10, 2), 
		in p_detalleCompra varchar(255), 
		in p_codigoProveedor int)
	begin
		insert into Compras (fechaCompra, totalCompra, detalleCompra, codigoProveedor)
		values (p_fechaCompra, p_totalCompra, p_detalleCompra, p_codigoProveedor);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarCompras()
	begin
		select 
			C.codigoCompra as ID, 
			C.fechaCompra as FECHA, 
			C.totalCompra as TOTAL, 
			C.detalleCompra as DETALLE, 
            C.codigoProveedor as PROVEEDOR,
			P.nombreProveedor as NOMBRE
		from Compras C
		join Proveedores P on C.codigoProveedor = P.codigoProveedor;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarCompra(
		in p_id int, 
		in p_fechaCompra date, 
		in p_totalCompra decimal(10, 2), 
		in p_detalleCompra varchar(255), 
		in p_codigoProveedor int)
	begin
		update Compras
		set fechaCompra = p_fechaCompra, 
			totalCompra = p_totalCompra, 
			detalleCompra = p_detalleCompra, 
			codigoProveedor = p_codigoProveedor
		where codigoCompra = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarCompra(in p_id int)
	begin
		delete from Compras where codigoCompra = p_id;
	end $$
delimiter ;

-- CRUD para Medicamentos 
delimiter $$
	create procedure sp_agregarMedicamento(
		in p_nombreMedicamento varchar(100), 
		in p_descripcionMedicamento varchar(255), 
		in p_stock int, 
		in p_precioUnitario decimal(5,2), 
		in p_fechaVencimiento date, 
		in p_codigoProveedor int)
	begin
		insert into Medicamentos (nombreMedicamento, descripcionMedicamento, 
			stock, precioUnitarioMedicamento, fechaVencimientoMedicamento, codigoProveedor)
		values (p_nombreMedicamento, p_descripcionMedicamento, p_stock, p_precioUnitario, 
			p_fechaVencimiento, p_codigoProveedor);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarMedicamentos()
	begin
		select 
			M.codigoMedicamento as ID, 
			M.nombreMedicamento as NOMBRE, 
			M.descripcionMedicamento as DESCRIPCION, 
			M.stock as STOCK, 
			M.precioUnitarioMedicamento as PRECIO, 
			M.fechaVencimientoMedicamento as VENCIMIENTO, 
            M.codigoProveedor as  PROVEEDOR,
			P.nombreProveedor as NOMBREP
		from Medicamentos M
		join Proveedores P on M.codigoProveedor = P.codigoProveedor;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarMedicamento(
		in p_id int, 
		in p_nombreMedicamento varchar(100), 
		in p_descripcionMedicamento varchar(255), 
		in p_stock int, 
		in p_precioUnitario decimal(5,2), 
		in p_fechaVencimiento date, 
		in p_codigoProveedor int)
	begin
		update Medicamentos
		set nombreMedicamento = p_nombreMedicamento, 
			descripcionMedicamento = p_descripcionMedicamento, 
			stock = p_stock, 
			precioUnitarioMedicamento = p_precioUnitario, 
			fechaVencimientoMedicamento = p_fechaVencimiento, 
			codigoProveedor = p_codigoProveedor
		where codigoMedicamento = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarMedicamento(in p_id int)
	begin
		delete from Medicamentos where codigoMedicamento = p_id;
	end $$
delimiter ;

-- CRUD para Recetas 
delimiter $$
	create procedure sp_agregarReceta(
		in p_dosisReceta varchar(100), 
		in p_frecuenciaReceta varchar(100), 
		in p_duracionDias int, 
		in p_indicaciones varchar(255), 
		in p_codigoConsulta int, 
		in p_codigoMedicamento int)
	begin
		insert into Recetas (dosisRecesta, frecuenciaReceta, duracionDiasReceta, indicacionesReceta, codigoConsulta, codigoMedicamento)
		values (p_dosisReceta, p_frecuenciaReceta, p_duracionDias, p_indicaciones, p_codigoConsulta, p_codigoMedicamento);
	end $$
delimiter ;
 
delimiter $$
	create procedure sp_listarRecetas()
	begin
		select 
			R.CodigoReceta as ID, 
			R.dosisRecesta as DOSIS, 
			R.frecuenciaReceta as FRECUENCIA, 
			R.duracionDiasReceta as DURACION, 
			R.indicacionesReceta as INDICACIONES, 
			R.codigoConsulta as CONSULTA, 
            R.codigoMedicamento as MEDICAMENTO,
			M.nombreMedicamento as NOMBREM
		from Recetas R
		join Medicamentos M on R.codigoMedicamento = M.codigoMedicamento;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarReceta(
		in p_id int, 
		in p_dosisReceta varchar(100), 
		in p_frecuenciaReceta varchar(100), 
		in p_duracionDias int, 
		in p_indicaciones varchar(255), 
		in p_codigoConsulta int, 
		in p_codigoMedicamento int)
	begin
		update Recetas
		set dosisRecesta = p_dosisReceta, 
			frecuenciaReceta = p_frecuenciaReceta, 
			duracionDiasReceta = p_duracionDias, 
			indicacionesReceta = p_indicaciones, 
			codigoConsulta = p_codigoConsulta, 
			codigoMedicamento = p_codigoMedicamento
		where CodigoReceta = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarReceta(in p_id int)
	begin
		delete from Recetas where CodigoReceta = p_id;
	end $$
delimiter ;

-- CRUD para Facturas 
delimiter $$
	create procedure sp_agregarFactura(
		in p_fechaEmision date, 
		in p_total decimal(10,2), 
		in p_metodoPago varchar(20), 
		in p_codigoCliente int, 
		in p_codigoEmpleado int)
	begin
		insert into Facturas (fechaEmisionFactura, total, metodoPago, codigoCliente, codigoEmpleado)
		values (p_fechaEmision, p_total, p_metodoPago, p_codigoCliente, p_codigoEmpleado);
	end $$
delimiter ;

delimiter $$
	create procedure sp_listarFacturas()
	begin
		select 
			F.codigoFactura as ID, 
			F.fechaEmisionFactura as FECHA, 
			F.total as TOTAL, 
			F.metodoPago as 'METODO DE PAGO', 
            F.codigoCliente as CLIENTE,
            F.codigoEmpleado as EMPLEADO,
			C.nombreCliente as NOMBREC, 
			E.nombreEmpleado as NOMBREE
		from Facturas F
		join Clientes C on F.codigoCliente = C.codigoCliente
		join Empleados E on F.codigoEmpleado = E.codigoEmpleado;
	end $$
delimiter ;

delimiter $$
	create procedure sp_actualizarFactura(
		in p_id int, 
		in p_fechaEmision date, 
		in p_total decimal(10,2), 
		in p_metodoPago varchar(20), 
		in p_codigoCliente int, 
		in p_codigoEmpleado int)
	begin
		update Facturas
		set fechaEmisionFactura = p_fechaEmision, 
			total = p_total, 
			metodoPago = p_metodoPago, 
			codigoCliente = p_codigoCliente, 
			codigoEmpleado = p_codigoEmpleado
		where codigoFactura = p_id;
	end $$
delimiter ;

delimiter $$
	create procedure sp_eliminarFactura(in p_id int)
	begin
		delete from Facturas where codigoFactura = p_id;
	end $$
delimiter ;

call sp_agregarVacuna ('Rcf', 'Corona Virus', '3 docis', 2);
call sp_agregarVeterinarios ('Dex', 'Torres', 'Inyecciones', '2030-5054', 'DX@gmail.com', '2024/02/27', 'activo' ); 
call sp_agregarEmpleado ('Angel', 'Reyes', 'Conserje', '2058-6052', 'AR@gmail.com'); 
call sp_agregarProveedor ('VcunasYes','3 av. 9-22','36958402','VY@gmail.com');
call sp_agregarCliente ('Emma','Perez','9872544','4 av. 9-15','ep@gmail.com','2024/11/23');
Call sp_agregarMascota ('Max','Perro','Golden','Macho','2023/06/16','cafe',22.5,'1');
Call sp_agregarCita ('2024/03/26','08:30:22','Gripe','Activa', 1, 1);
Call sp_agregarConsulta ('2025/05/21','Dolor de pata','Safadura de hueso','Mantener bajo cuidado',1, 1);
Call sp_agregarTratamiento ('Anti pulgas','25/05/23','RDPulgas',1);
Call sp_agregarVacunacion ('2025/07/20','Efectos secundarios', 1,1,1);
Call sp_agregarCompra ('2025/03/15', 105.50 ,'Audifonos Alambricos',1);
Call sp_agregarMedicamento ('ACF','Para el dolor',600,642.50,'2027/06/25',1);
Call sp_agregarReceta ('3 al dia','regular',5, 'No tocar luego de aplicar',1,1);
call sp_agregarFactura ('2025/06/16',560.80,'Tarjeta',1,1); 
call sp_agregarVacuna('VAC001', 'Nobivac DHPPi', '2 dosis', 1);
call sp_agregarVacuna('VAC002', 'Vanguard Plus 5', '2 dosis', 2);
call sp_agregarVacuna('VAC003', 'Duramune Max 5', '2 dosis', 3);
call sp_agregarVacuna('VAC004', 'Canigen', '1 dosis', 4);
call sp_agregarVacuna('VAC005', 'Felocell', '3 dosis', 5);
call sp_agregarVacuna('VAC006', 'Purevax', '3 dosis', 6);
call sp_agregarVacuna('VAC007', 'Rabvac 3', '1 dosis', 7);
call sp_agregarVacuna('VAC008', 'Nobivac Rabia', '3 dosis', 8);
call sp_agregarVacuna('VAC009', 'Leucofeligen', '1 dosis', 9);
call sp_agregarVacuna('VAC010', 'Versifel', '2 dosis', 10);
call sp_agregarVacuna('VAC011', 'Eurican', '3 dosis', 11);
call sp_agregarVacuna('VAC012', 'Feligen', '1 dosis', 12);
call sp_agregarVacuna('VAC013', 'Protech', '1 dosis', 13);
call sp_agregarVacuna('VAC014', 'Fel-O-Vax', '3 dosis', 14);
call sp_agregarVacuna('VAC015', 'Ultravac', '2 dosis', 15);
call sp_agregarVacuna('VAC016', 'Zoetis Vanguard', '2 dosis', 16);
call sp_agregarVacuna('VAC017', 'Boehringer Ingelheim', '2 dosis', 17);
call sp_agregarVacuna('VAC018', 'Parvac', '1 dosis', 18);
call sp_agregarVacuna('VAC019', 'Guardizen', '3 dosis', 19);
call sp_agregarVacuna('VAC020', 'Pneumodog', '1 dosis', 20);
call sp_agregarVeterinarios('Fernanda', 'Pérez', 'Urgencias', '2000-5000', 'fernanda0@gmail.com', '2024/01/01', 'activo');
call sp_agregarVeterinarios('Carlos', 'López', 'Odontología', '2000-5001', 'carlos1@gmail.com', '2024/01/02', 'activo');
call sp_agregarVeterinarios('David', 'Díaz', 'Inyecciones', '2000-5002', 'david2@gmail.com', '2024/01/03', 'activo');
call sp_agregarVeterinarios('Pedro', 'Ramírez', 'Dermatología', '2000-5003', 'pedro3@gmail.com', '2024/01/04', 'activo');
call sp_agregarVeterinarios('Elena', 'López', 'Dermatología', '2000-5004', 'elena4@gmail.com', '2024/01/05', 'activo');
call sp_agregarVeterinarios('Raúl', 'Hernández', 'Cirugía', '2000-5005', 'raúl5@gmail.com', '2024/01/06', 'activo');
call sp_agregarVeterinarios('Ana', 'Pérez', 'Odontología', '2000-5006', 'ana6@gmail.com', '2024/01/07', 'activo');
call sp_agregarVeterinarios('Marco', 'Torres', 'Inyecciones', '2000-5007', 'marco7@gmail.com', '2024/01/08', 'activo');
call sp_agregarVeterinarios('Pedro', 'Gómez', 'Urgencias', '2000-5008', 'pedro8@gmail.com', '2024/01/09', 'activo');
call sp_agregarVeterinarios('David', 'López', 'Cirugía', '2000-5009', 'david9@gmail.com', '2024/01/10', 'activo');
call sp_agregarVeterinarios('Lucía', 'Gómez', 'Urgencias', '2000-5010', 'lucía10@gmail.com', '2024/01/11', 'activo');
call sp_agregarVeterinarios('Lucía', 'Cruz', 'Inyecciones', '2000-5011', 'lucía11@gmail.com', '2024/01/12', 'activo');
call sp_agregarVeterinarios('Lucía', 'Rodríguez', 'Urgencias', '2000-5012', 'lucía12@gmail.com', '2024/01/13', 'activo');
call sp_agregarVeterinarios('María', 'Gómez', 'Inyecciones', '2000-5013', 'maría13@gmail.com', '2024/01/14', 'activo');
call sp_agregarVeterinarios('Carlos', 'Díaz', 'Inyecciones', '2000-5014', 'carlos14@gmail.com', '2024/01/15', 'activo');
call sp_agregarVeterinarios('David', 'Díaz', 'Dermatología', '2000-5015', 'david15@gmail.com', '2024/01/16', 'activo');
call sp_agregarVeterinarios('Sofía', 'Rodríguez', 'Cirugía', '2000-5016', 'sofía16@gmail.com', '2024/01/17', 'activo');
call sp_agregarVeterinarios('Valeria', 'Ramírez', 'Cirugía', '2000-5017', 'valeria17@gmail.com', '2024/01/18', 'activo');
call sp_agregarVeterinarios('Lucía', 'Cruz', 'Inyecciones', '2000-5018', 'lucía18@gmail.com', '2024/01/19', 'activo');
call sp_agregarVeterinarios('Carlos', 'Ramírez', 'Dermatología', '2000-5019', 'carlos19@gmail.com', '2024/01/20', 'activo');
call sp_agregarEmpleado('Luis', 'López', 'Conserje', '3000-6000', 'luis0@gmail.com');
call sp_agregarEmpleado('Elena', 'Cruz', 'Administrador', '3000-6001', 'elena1@gmail.com');
call sp_agregarEmpleado('Raúl', 'Díaz', 'Administrador', '3000-6002', 'raúl2@gmail.com');
call sp_agregarEmpleado('Natalia', 'López', 'Auxiliar', '3000-6003', 'natalia3@gmail.com');
call sp_agregarEmpleado('Lucía', 'Martínez', 'Administrador', '3000-6004', 'lucía4@gmail.com');
call sp_agregarEmpleado('Elena', 'Pérez', 'Auxiliar', '3000-6005', 'elena5@gmail.com');
call sp_agregarEmpleado('Camila', 'Cruz', 'Limpieza', '3000-6006', 'camila6@gmail.com');
call sp_agregarEmpleado('Elena', 'Rodríguez', 'Conserje', '3000-6007', 'elena7@gmail.com');
call sp_agregarEmpleado('Elena', 'Cruz', 'Recepcionista', '3000-6008', 'elena8@gmail.com');
call sp_agregarEmpleado('Camila', 'Cruz', 'Recepcionista', '3000-6009', 'camila9@gmail.com');
call sp_agregarEmpleado('Elena', 'Martínez', 'Auxiliar', '3000-6010', 'elena10@gmail.com');
call sp_agregarEmpleado('Óscar', 'Gómez', 'Limpieza', '3000-6011', 'óscar11@gmail.com');
call sp_agregarEmpleado('Ana', 'Rodríguez', 'Administrador', '3000-6012', 'ana12@gmail.com');
call sp_agregarEmpleado('David', 'Díaz', 'Auxiliar', '3000-6013', 'david13@gmail.com');
call sp_agregarEmpleado('Andrés', 'Pérez', 'Recepcionista', '3000-6014', 'andrés14@gmail.com');
call sp_agregarEmpleado('Sofía', 'Torres', 'Recepcionista', '3000-6015', 'sofía15@gmail.com');
call sp_agregarEmpleado('Raúl', 'Gómez', 'Conserje', '3000-6016', 'raúl16@gmail.com');
call sp_agregarEmpleado('Marco', 'Pérez', 'Administrador', '3000-6017', 'marco17@gmail.com');
call sp_agregarEmpleado('Luis', 'Gómez', 'Administrador', '3000-6018', 'luis18@gmail.com');
call sp_agregarEmpleado('Andrés', 'Gómez', 'Auxiliar', '3000-6019', 'andrés19@gmail.com');
call sp_agregarProveedor('Proveedor1', '1 av. 1-21', '301020300', 'prov0@gmail.com');
call sp_agregarProveedor('Proveedor2', '2 av. 2-22', '301020301', 'prov1@gmail.com');
call sp_agregarProveedor('Proveedor3', '3 av. 3-23', '301020302', 'prov2@gmail.com');
call sp_agregarProveedor('Proveedor4', '4 av. 4-24', '301020303', 'prov3@gmail.com');
call sp_agregarProveedor('Proveedor5', '5 av. 5-25', '301020304', 'prov4@gmail.com');
call sp_agregarProveedor('Proveedor6', '6 av. 6-26', '301020305', 'prov5@gmail.com');
call sp_agregarProveedor('Proveedor7', '7 av. 7-27', '301020306', 'prov6@gmail.com');
call sp_agregarProveedor('Proveedor8', '8 av. 8-28', '301020307', 'prov7@gmail.com');
call sp_agregarProveedor('Proveedor9', '9 av. 9-29', '301020308', 'prov8@gmail.com');
call sp_agregarProveedor('Proveedor10', '10 av. 10-210', '301020309', 'prov9@gmail.com');
call sp_agregarProveedor('Proveedor11', '11 av. 11-211', '3010203010', 'prov10@gmail.com');
call sp_agregarProveedor('Proveedor12', '12 av. 12-212', '3010203011', 'prov11@gmail.com');
call sp_agregarProveedor('Proveedor13', '13 av. 13-213', '3010203012', 'prov12@gmail.com');
call sp_agregarProveedor('Proveedor14', '14 av. 14-214', '3010203013', 'prov13@gmail.com');
call sp_agregarProveedor('Proveedor15', '15 av. 15-215', '3010203014', 'prov14@gmail.com');
call sp_agregarProveedor('Proveedor16', '16 av. 16-216', '3010203015', 'prov15@gmail.com');
call sp_agregarProveedor('Proveedor17', '17 av. 17-217', '3010203016', 'prov16@gmail.com');
call sp_agregarProveedor('Proveedor18', '18 av. 18-218', '3010203017', 'prov17@gmail.com');
call sp_agregarProveedor('Proveedor19', '19 av. 19-219', '3010203018', 'prov18@gmail.com');
call sp_agregarProveedor('Proveedor20', '20 av. 20-220', '3010203019', 'prov19@gmail.com');
call sp_agregarCliente('Valeria', 'Martínez', '99887760', '1 av. 1-11', 'valeria0@gmail.com', '2024/10/01');
call sp_agregarCliente('Óscar', 'Pérez', '99887761', '2 av. 2-12', 'óscar1@gmail.com', '2024/10/02');
call sp_agregarCliente('Paola', 'Martínez', '99887762', '3 av. 3-13', 'paola2@gmail.com', '2024/10/03');
call sp_agregarCliente('Elena', 'Martínez', '99887763', '4 av. 4-14', 'elena3@gmail.com', '2024/10/04');
call sp_agregarCliente('Carlos', 'Ramírez', '99887764', '5 av. 5-15', 'carlos4@gmail.com', '2024/10/05');
call sp_agregarCliente('Carlos', 'Ramírez', '99887765', '6 av. 6-16', 'carlos5@gmail.com', '2024/10/06');
call sp_agregarCliente('Jorge', 'Ramírez', '99887766', '7 av. 7-17', 'jorge6@gmail.com', '2024/10/07');
call sp_agregarCliente('Natalia', 'López', '99887767', '8 av. 8-18', 'natalia7@gmail.com', '2024/10/08');
call sp_agregarCliente('Luis', 'Pérez', '99887768', '9 av. 9-19', 'luis8@gmail.com', '2024/10/09');
call sp_agregarCliente('Fernanda', 'Gómez', '99887769', '10 av. 10-110', 'fernanda9@gmail.com', '2024/10/10');
call sp_agregarCliente('Raúl', 'Díaz', '998877610', '11 av. 11-111', 'raúl10@gmail.com', '2024/10/11');
call sp_agregarCliente('Valeria', 'Pérez', '998877611', '12 av. 12-112', 'valeria11@gmail.com', '2024/10/12');
call sp_agregarCliente('Pedro', 'Gómez', '998877612', '13 av. 13-113', 'pedro12@gmail.com', '2024/10/13');
call sp_agregarCliente('Andrés', 'Cruz', '998877613', '14 av. 14-114', 'andrés13@gmail.com', '2024/10/14');
call sp_agregarCliente('Raúl', 'Martínez', '998877614', '15 av. 15-115', 'raúl14@gmail.com', '2024/10/15');
call sp_agregarCliente('Jorge', 'Díaz', '998877615', '16 av. 16-116', 'jorge15@gmail.com', '2024/10/16');
call sp_agregarCliente('Lucía', 'Martínez', '998877616', '17 av. 17-117', 'lucía16@gmail.com', '2024/10/17');
call sp_agregarCliente('Iván', 'Pérez', '998877617', '18 av. 18-118', 'iván17@gmail.com', '2024/10/18');
call sp_agregarCliente('Camila', 'Rodríguez', '998877618', '19 av. 19-119', 'camila18@gmail.com', '2024/10/19');
call sp_agregarCliente('Sofía', 'Rodríguez', '998877619', '20 av. 20-120', 'sofía19@gmail.com', '2024/10/20');
call sp_agregarMascota('Mascota1', 'Hámster', 'Chino', 'Macho', '2023/05/01', 'Blanco', 14.33, '1');
call sp_agregarMascota('Mascota2', 'Pájaro', 'Diamante mandarín', 'Macho', '2023/05/02', 'Marrón', 14.81, '2');
call sp_agregarMascota('Mascota3', 'Conejo', 'Angora', 'Macho', '2023/05/03', 'Blanco', 4.76, '3');
call sp_agregarMascota('Mascota4', 'Conejo', 'Enano', 'Macho', '2023/05/04', 'Tricolor', 8.37, '4');
call sp_agregarMascota('Mascota5', 'Pájaro', 'Diamante mandarín', 'Macho', '2023/05/05', 'Negro', 7.34, '5');
call sp_agregarMascota('Mascota6', 'Pájaro', 'Canario', 'Macho', '2023/05/06', 'Negro', 3.38, '6');
call sp_agregarMascota('Mascota7', 'Tortuga', 'Orejas rojas', 'Macho', '2023/05/07', 'Gris', 30.22, '7');
call sp_agregarMascota('Mascota8', 'Tortuga', 'Caja', 'Macho', '2023/05/08', 'Blanco', 23.52, '8');
call sp_agregarMascota('Mascota9', 'Hámster', 'Chino', 'Macho', '2023/05/09', 'Dorado', 10.61, '9');
call sp_agregarMascota('Mascota10', 'Tortuga', 'Orejas rojas', 'Macho', '2023/05/10', 'Blanco', 4.19, '10');
call sp_agregarMascota('Mascota11', 'Conejo', 'Rex', 'Macho', '2023/05/11', 'Negro', 22.7, '11');
call sp_agregarMascota('Mascota12', 'Gato', 'Persa', 'Macho', '2023/05/12', 'Negro', 3.85, '12');
call sp_agregarMascota('Mascota13', 'Perro', 'Golden', 'Macho', '2023/05/13', 'Blanco', 2.01, '13');
call sp_agregarMascota('Mascota14', 'Gato', 'Bengala', 'Macho', '2023/05/14', 'Blanco', 13.7, '14');
call sp_agregarMascota('Mascota15', 'Hámster', 'Chino', 'Macho', '2023/05/15', 'Tricolor', 26.49, '15');
call sp_agregarMascota('Mascota16', 'Pájaro', 'Diamante mandarín', 'Macho', '2023/05/16', 'Marrón', 28.34, '16');
call sp_agregarMascota('Mascota17', 'Pájaro', 'Perico', 'Macho', '2023/05/17', 'Blanco', 11.03, '17');
call sp_agregarMascota('Mascota18', 'Tortuga', 'Leopardo', 'Macho', '2023/05/18', 'Marrón', 3.62, '18');
call sp_agregarMascota('Mascota19', 'Conejo', 'Cabeza de León', 'Macho', '2023/05/19', 'Blanco', 19.44, '19');
call sp_agregarMascota('Mascota20', 'Perro', 'Bulldog', 'Macho', '2023/05/20', 'Gris', 23.91, '20');
call sp_agregarCita('2024/04/01', '08:00:00', 'Emergencia', 'Activa', 1, 1);
call sp_agregarCita('2024/04/02', '08:01:00', 'Vacunación', 'Activa', 2, 2);
call sp_agregarCita('2024/04/03', '08:02:00', 'Chequeo', 'Activa', 3, 3);
call sp_agregarCita('2024/04/04', '08:03:00', 'Control', 'Activa', 4, 4);
call sp_agregarCita('2024/04/05', '08:04:00', 'Chequeo', 'Activa', 5, 5);
call sp_agregarCita('2024/04/06', '08:05:00', 'Vacunación', 'Activa', 6, 6);
call sp_agregarCita('2024/04/07', '08:06:00', 'Cirugía', 'Activa', 7, 7);
call sp_agregarCita('2024/04/08', '08:07:00', 'Emergencia', 'Activa', 8, 8);
call sp_agregarCita('2024/04/09', '08:08:00', 'Control', 'Activa', 9, 9);
call sp_agregarCita('2024/04/10', '08:09:00', 'Cirugía', 'Activa', 10, 10);
call sp_agregarCita('2024/04/11', '08:10:00', 'Chequeo', 'Activa', 11, 11);
call sp_agregarCita('2024/04/12', '08:11:00', 'Emergencia', 'Activa', 12, 12);
call sp_agregarCita('2024/04/13', '08:12:00', 'Cirugía', 'Activa', 13, 13);
call sp_agregarCita('2024/04/14', '08:13:00', 'Emergencia', 'Activa', 14, 14);
call sp_agregarCita('2024/04/15', '08:14:00', 'Chequeo', 'Activa', 15, 15);
call sp_agregarCita('2024/04/16', '08:15:00', 'Control', 'Activa', 16, 16);
call sp_agregarCita('2024/04/17', '08:16:00', 'Vacunación', 'Activa', 17, 17);
call sp_agregarCita('2024/04/18', '08:17:00', 'Cirugía', 'Activa', 18, 18);
call sp_agregarCita('2024/04/19', '08:18:00', 'Vacunación', 'Activa', 19, 19);
call sp_agregarCita('2024/04/20', '08:19:00', 'Cirugía', 'Activa', 20, 20);
call sp_agregarConsulta('2025/05/01', 'Sangrado', 'Parásitos', 'Cirugía menor', 1, 1);
call sp_agregarConsulta('2025/05/02', 'Dolor', 'Resfriado', 'Desparasitación', 2, 2);
call sp_agregarConsulta('2025/05/03', 'Fiebre', 'Infección', 'Cirugía menor', 3, 3);
call sp_agregarConsulta('2025/05/04', 'Fiebre', 'Alergia', 'Antibióticos', 4, 4);
call sp_agregarConsulta('2025/05/05', 'Sangrado', 'Infección', 'Reposo', 5, 5);
call sp_agregarConsulta('2025/05/06', 'Fiebre', 'Infección', 'Desparasitación', 6, 6);
call sp_agregarConsulta('2025/05/07', 'Vómito', 'Resfriado', 'Analgésicos', 7, 7);
call sp_agregarConsulta('2025/05/08', 'Dolor', 'Resfriado', 'Analgésicos', 8, 8);
call sp_agregarConsulta('2025/05/09', 'Fiebre', 'Resfriado', 'Desparasitación', 9, 9);
call sp_agregarConsulta('2025/05/10', 'Sangrado', 'Infección', 'Cirugía menor', 10, 10);
call sp_agregarConsulta('2025/05/11', 'Vómito', 'Infección', 'Cirugía menor', 11, 11);
call sp_agregarConsulta('2025/05/12', 'Fiebre', 'Alergia', 'Cirugía menor', 12, 12);
call sp_agregarConsulta('2025/05/13', 'Sangrado', 'Fractura', 'Antibióticos', 13, 13);
call sp_agregarConsulta('2025/05/14', 'Dolor', 'Fractura', 'Analgésicos', 14, 14);
call sp_agregarConsulta('2025/05/15', 'Vómito', 'Parásitos', 'Desparasitación', 15, 15);
call sp_agregarConsulta('2025/05/16', 'Fiebre', 'Fractura', 'Antibióticos', 16, 16);
call sp_agregarConsulta('2025/05/17', 'Fiebre', 'Alergia', 'Cirugía menor', 17, 17);
call sp_agregarConsulta('2025/05/18', 'Sangrado', 'Resfriado', 'Cirugía menor', 18, 18);
call sp_agregarConsulta('2025/05/19', 'Fiebre', 'Resfriado', 'Desparasitación', 19, 19);
call sp_agregarConsulta('2025/05/20', 'Letargo', 'Alergia', 'Desparasitación', 20, 20);
call sp_agregarTratamiento('Reposo 1', '2025/05/01', 'Receta1', 1);
call sp_agregarTratamiento('Antibióticos 2', '2025/05/02', 'Receta2', 2);
call sp_agregarTratamiento('Cirugía menor 3', '2025/05/03', 'Receta3', 3);
call sp_agregarTratamiento('Desparasitación 4', '2025/05/04', 'Receta4', 4);
call sp_agregarTratamiento('Analgésicos 5', '2025/05/05', 'Receta5', 5);
call sp_agregarTratamiento('Reposo 6', '2025/05/06', 'Receta6', 6);
call sp_agregarTratamiento('Antibióticos 7', '2025/05/07', 'Receta7', 7);
call sp_agregarTratamiento('Cirugía menor 8', '2025/05/08', 'Receta8', 8);
call sp_agregarTratamiento('Desparasitación 9', '2025/05/09', 'Receta9', 9);
call sp_agregarTratamiento('Analgésicos 10', '2025/05/10', 'Receta10', 10);
call sp_agregarTratamiento('Reposo 11', '2025/05/11', 'Receta11', 11);
call sp_agregarTratamiento('Antibióticos 12', '2025/05/12', 'Receta12', 12);
call sp_agregarTratamiento('Cirugía menor 13', '2025/05/13', 'Receta13', 13);
call sp_agregarTratamiento('Desparasitación 14', '2025/05/14', 'Receta14', 14);
call sp_agregarTratamiento('Analgésicos 15', '2025/05/15', 'Receta15', 15);
call sp_agregarTratamiento('Reposo 16', '2025/05/16', 'Receta16', 16);
call sp_agregarTratamiento('Antibióticos 17', '2025/05/17', 'Receta17', 17);
call sp_agregarTratamiento('Cirugía menor 18', '2025/05/18', 'Receta18', 18);
call sp_agregarTratamiento('Desparasitación 19', '2025/05/19', 'Receta19', 19);
call sp_agregarTratamiento('Analgésicos 20', '2025/05/20', 'Receta20', 20);
call sp_agregarVacunacion('2025/07/01', 'Efecto1', 1, 1, 1);
call sp_agregarVacunacion('2025/07/02', 'Efecto2', 2, 2, 2);
call sp_agregarVacunacion('2025/07/03', 'Efecto3', 3, 3, 3);
call sp_agregarVacunacion('2025/07/04', 'Efecto4', 4, 4, 4);
call sp_agregarVacunacion('2025/07/05', 'Efecto5', 5, 5, 5);
call sp_agregarVacunacion('2025/07/06', 'Efecto6', 6, 6, 6);
call sp_agregarVacunacion('2025/07/07', 'Efecto7', 7, 7, 7);
call sp_agregarVacunacion('2025/07/08', 'Efecto8', 8, 8, 8);
call sp_agregarVacunacion('2025/07/09', 'Efecto9', 9, 9, 9);
call sp_agregarVacunacion('2025/07/10', 'Efecto10', 10, 10, 10);
call sp_agregarVacunacion('2025/07/11', 'Efecto11', 11, 11, 11);
call sp_agregarVacunacion('2025/07/12', 'Efecto12', 12, 12, 12);
call sp_agregarVacunacion('2025/07/13', 'Efecto13', 13, 13, 13);
call sp_agregarVacunacion('2025/07/14', 'Efecto14', 14, 14, 14);
call sp_agregarVacunacion('2025/07/15', 'Efecto15', 15, 15, 15);
call sp_agregarVacunacion('2025/07/16', 'Efecto16', 16, 16, 16);
call sp_agregarVacunacion('2025/07/17', 'Efecto17', 17, 17, 17);
call sp_agregarVacunacion('2025/07/18', 'Efecto18', 18, 18, 18);
call sp_agregarVacunacion('2025/07/19', 'Efecto19', 19, 19, 19);
call sp_agregarVacunacion('2025/07/20', 'Efecto20', 20, 20, 20);
call sp_agregarCompra('2025/03/01', 100.00, 'Alimento balanceado', 1);
call sp_agregarCompra('2025/03/02', 105.00, 'Alimento balanceado', 2);
call sp_agregarCompra('2025/03/03', 110.00, 'Collar antipulgas', 3);
call sp_agregarCompra('2025/03/04', 115.00, 'Shampoo', 4);
call sp_agregarCompra('2025/03/05', 120.00, 'Shampoo', 5);
call sp_agregarCompra('2025/03/06', 125.00, 'Alimento balanceado', 6);
call sp_agregarCompra('2025/03/07', 130.00, 'Collar antipulgas', 7);
call sp_agregarCompra('2025/03/08', 135.00, 'Juguete', 8);
call sp_agregarCompra('2025/03/09', 140.00, 'Collar antipulgas', 9);
call sp_agregarCompra('2025/03/10', 145.00, 'Collar antipulgas', 10);
call sp_agregarCompra('2025/03/11', 150.00, 'Juguete', 11);
call sp_agregarCompra('2025/03/12', 155.00, 'Shampoo', 12);
call sp_agregarCompra('2025/03/13', 160.00, 'Shampoo', 13);
call sp_agregarCompra('2025/03/14', 165.00, 'Caja transportadora', 14);
call sp_agregarCompra('2025/03/15', 170.00, 'Shampoo', 15);
call sp_agregarCompra('2025/03/16', 175.00, 'Collar antipulgas', 16);
call sp_agregarCompra('2025/03/17', 180.00, 'Caja transportadora', 17);
call sp_agregarCompra('2025/03/18', 185.00, 'Caja transportadora', 18);
call sp_agregarCompra('2025/03/19', 190.00, 'Collar antipulgas', 19);
call sp_agregarCompra('2025/03/20', 195.00, 'Collar antipulgas', 20);
call sp_agregarMedicamento('Med1', 'Antipulgas', 250, 38.17, '2027/06/01', 1);
call sp_agregarMedicamento('Med2', 'Antipulgas', 416, 123.26, '2027/06/02', 2);
call sp_agregarMedicamento('Med3', 'Multivitamínico', 368, 155.57, '2027/06/03', 3);
call sp_agregarMedicamento('Med4', 'Multivitamínico', 192, 7.55, '2027/06/04', 4);
call sp_agregarMedicamento('Med5', 'Desparasitante', 283, 193.46, '2027/06/05', 5);
call sp_agregarMedicamento('Med6', 'Analgésico', 205, 133.32, '2027/06/06', 6);
call sp_agregarMedicamento('Med7', 'Multivitamínico', 494, 97.19, '2027/06/07', 7);
call sp_agregarMedicamento('Med8', 'Analgésico', 263, 155.55, '2027/06/08', 8);
call sp_agregarMedicamento('Med9', 'Analgésico', 399, 49.23, '2027/06/09', 9);
call sp_agregarMedicamento('Med10', 'Desparasitante', 394, 131.61, '2027/06/10', 10);
call sp_agregarMedicamento('Med11', 'Desparasitante', 292, 50.46, '2027/06/11', 11);
call sp_agregarMedicamento('Med12', 'Antipulgas', 483, 165.19, '2027/06/12', 12);
call sp_agregarMedicamento('Med13', 'Desparasitante', 81, 123.65, '2027/06/13', 13);
call sp_agregarMedicamento('Med14', 'Desparasitante', 428, 133.86, '2027/06/14', 14);
call sp_agregarMedicamento('Med15', 'Antipulgas', 412, 11.15, '2027/06/15', 15);
call sp_agregarMedicamento('Med16', 'Antibiótico', 154, 130.22, '2027/06/16', 16);
call sp_agregarMedicamento('Med17', 'Multivitamínico', 452, 130.05, '2027/06/17', 17);
call sp_agregarMedicamento('Med18', 'Desparasitante', 95, 137.62, '2027/06/18', 18);
call sp_agregarMedicamento('Med19', 'Multivitamínico', 333, 129.14, '2027/06/19', 19);
call sp_agregarMedicamento('Med20', 'Multivitamínico', 76, 183.12, '2027/06/20', 20);
call sp_agregarReceta('1 al día', 'regular', 3, 'Nota1', 1, 1);
call sp_agregarReceta('3 al día', 'regular', 4, 'Nota2', 2, 2);
call sp_agregarReceta('2 al día', 'regular', 6, 'Nota3', 3, 3);
call sp_agregarReceta('2 al día', 'regular', 8, 'Nota4', 4, 4);
call sp_agregarReceta('1 al día', 'regular', 9, 'Nota5', 5, 5);
call sp_agregarReceta('3 al día', 'regular', 5, 'Nota6', 6, 6);
call sp_agregarReceta('1 al día', 'regular', 6, 'Nota7', 7, 7);
call sp_agregarReceta('1 al día', 'regular', 5, 'Nota8', 8, 8);
call sp_agregarReceta('3 al día', 'regular', 8, 'Nota9', 9, 9);
call sp_agregarReceta('1 al día', 'regular', 10, 'Nota10', 10, 10);
call sp_agregarReceta('1 al día', 'regular', 4, 'Nota11', 11, 11);
call sp_agregarReceta('2 al día', 'regular', 8, 'Nota12', 12, 12);
call sp_agregarReceta('1 al día', 'regular', 9, 'Nota13', 13, 13);
call sp_agregarReceta('2 al día', 'regular', 9, 'Nota14', 14, 14);
call sp_agregarReceta('2 al día', 'regular', 5, 'Nota15', 15, 15);
call sp_agregarReceta('3 al día', 'regular', 6, 'Nota16', 16, 16);
call sp_agregarReceta('2 al día', 'regular', 5, 'Nota17', 17, 17);
call sp_agregarReceta('2 al día', 'regular', 6, 'Nota18', 18, 18);
call sp_agregarReceta('2 al día', 'regular', 5, 'Nota19', 19, 19);
call sp_agregarReceta('2 al día', 'regular', 5, 'Nota20', 20, 20);
call sp_agregarFactura('2025/06/01', 300.0, 'Tarjeta', 1, 1);
call sp_agregarFactura('2025/06/02', 310.5, 'Tarjeta', 2, 2);
call sp_agregarFactura('2025/06/03', 321.0, 'Tarjeta', 3, 3);
call sp_agregarFactura('2025/06/04', 331.5, 'Tarjeta', 4, 4);
call sp_agregarFactura('2025/06/05', 342.0, 'Tarjeta', 5, 5);
call sp_agregarFactura('2025/06/06', 352.5, 'Tarjeta', 6, 6);
call sp_agregarFactura('2025/06/07', 363.0, 'Tarjeta', 7, 7);
call sp_agregarFactura('2025/06/08', 373.5, 'Tarjeta', 8, 8);
call sp_agregarFactura('2025/06/09', 384.0, 'Tarjeta', 9, 9);
call sp_agregarFactura('2025/06/10', 394.5, 'Tarjeta', 10, 10);
call sp_agregarFactura('2025/06/11', 405.0, 'Tarjeta', 11, 11);
call sp_agregarFactura('2025/06/12', 415.5, 'Tarjeta', 12, 12);
call sp_agregarFactura('2025/06/13', 426.0, 'Tarjeta', 13, 13);
call sp_agregarFactura('2025/06/14', 436.5, 'Tarjeta', 14, 14);
call sp_agregarFactura('2025/06/15', 447.0, 'Tarjeta', 15, 15);
call sp_agregarFactura('2025/06/16', 457.5, 'Tarjeta', 16, 16);
call sp_agregarFactura('2025/06/17', 468.0, 'Tarjeta', 17, 17);
call sp_agregarFactura('2025/06/18', 478.5, 'Tarjeta', 18, 18);
call sp_agregarFactura('2025/06/19', 489.0, 'Tarjeta', 19, 19);
call sp_agregarFactura('2025/06/20', 499.5, 'Tarjeta', 20, 20);
call sp_listarVeterinarios(); 
Call sp_listarVacunas();
call sp_listarEmpleados();
Call sp_listarProveedores();
Call sp_listarClientes();
Call sp_listarMascotas();
Call sp_listarCitas(); 
Call sp_listarConsultas();
Call sp_listarTratamientos(); 
Call sp_listarVacunaciones(); 
Call sp_listarCompras();
Call sp_listarMedicamentos();
Call sp_listarRecetas();
Call sp_listarFacturas();