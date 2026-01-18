
# VetFXApp - Sistema de Gestión para Veterinaria

**VetFXApp** es una aplicación de escritorio construida con JavaFX y SceneBuilder, diseñada para la gestión integral de una clínica veterinaria. Permite administrar clientes, mascotas, empleados, citas, recetas, tratamientos, facturación y más. Toda la información se almacena y gestiona a través de una base de datos MySQL.

## 🛠 Tecnologías Utilizadas

- **JavaFX**: Framework principal para la interfaz gráfica de usuario (GUI).
- **SceneBuilder**: Herramienta visual para diseñar interfaces FXML.
- **MySQL**: Base de datos relacional utilizada para almacenar toda la información.
- **NetBeans**: Entorno de desarrollo principal utilizado para este proyecto.

## 📁 Estructura del Proyecto

- `src/org/eddytucubal/controller`: Controladores para cada vista, manejan la lógica de la interfaz.
- `src/org/eddytucubal/view`: Archivos FXML para las interfaces gráficas.
- `src/org/eddytucubal/model`: Clases modelo que representan las entidades del sistema.
- `src/org/eddytucubal/database`: Clase de conexión a la base de datos y consultas SQL.
- `src/org/eddytucubal/system`: Clase principal que lanza la aplicación.
- `src/org/eddytucubal/resource`: Imágenes, íconos y recursos visuales.

## ⚙️ Funcionalidades

- **Gestión de Clientes**: Agregar, editar, eliminar y buscar clientes.
- **Registro de Mascotas**: Asociadas a clientes, con historial médico.
- **Citas y Consultas**: Planificación y manejo de consultas veterinarias.
- **Empleados y Veterinarios**: Control de personal.
- **Recetas y Medicamentos**: Prescripción médica y administración de insumos.
- **Facturación y Compras**: Registro de compras, proveedores y facturas.
- **Vacunación y Tratamientos**: Gestión de planes de salud animal.

## 🐾 Base de Datos

La aplicación se conecta a una base de datos MySQL. Asegúrate de tener configurada correctamente la base de datos antes de ejecutar la aplicación.

### Ejemplo de configuración de conexión:

```java
private final String URL = "jdbc:mysql://localhost:3306/veterinaria";
private final String USER = "root";
private final String PASSWORD = "tu_contraseña";
