# TecnoRenta — Gestión de Arriendo de Equipos Audiovisuales y Cómputo

Aplicación de escritorio desarrollada en **Java** y **JavaFX** para administrar el inventario y el arriendo de equipos audiovisuales y de cómputo asociados a clientes, respaldada por una base de datos relacional.

## Integrantes
* Bastián Sandoval
* Ignacio Elgueta

## Descripción General
**TecnoRenta** permite al equipo administrativo registrar, consultar, actualizar y eliminar equipos disponibles para arriendo (`Equipo Audiovisual` y `Equipo de Cómputo`) y gestionarlos en relación con los `Clientes` (relación 1 a N). Toda la información se centraliza en una base de datos relacional para controlar costos de alquiler, disponibilidad, descuentos y reglas de integridad del inventario.

## Arquitectura del Proyecto
El proyecto sigue una organización por capas inspirada en MVC con repositorios y DAOs:
* `model`: entidades del dominio (`Equipo` abstracta, `EquipoAudiovisual`, `EquipoComputo`, `Cliente`, `EstadoEquipo` y la interfaz `GarantiaExtendida`).
* `dao`: interfaces y clases de acceso a datos (`EquipoDao`, `EquipoDaoBD`, `ClienteDao`, `ClienteDaoBD`, mappers y `PersistenciaException`).
* `repository`: reglas de negocio, validaciones y consultas combinadas (`EquipoRepository`, `ClienteRepository`).
* `controller`: controladores de las vistas JavaFX (`MainController`, `ClienteController`).
* `database`: gestión de conexión a la base de datos (`DatabaseConnection`).
* `resources/view`: interfaces FXML (`main.fxml` y `clientes.fxml`).
* `App` y `Launcher`: punto de entrada y arranque de la aplicación JavaFX.

## Modelo y Reglas de Negocio
* **Identificador único (`codigo`):** formato `EQ-0000` (por ejemplo, `EQ-1001` y `EQ-2045`), único y no modificable una vez registrado.
* **Datos comunes de `Equipo`:** `id` (inicia en `0` antes de persistir), `codigo`, `diasArriendo` (`1` a `30` días) y `valorBaseDiario` (mayor que `0`).
* **Estados del equipo:** `Disponible` (por defecto al registrar) → `Arrendado` → `En Mantención`.
* **Garantía extendida (`GarantiaExtendida`):** compartida por `EquipoAudiovisual` y `EquipoComputo` mediante `isGarantiaActiva()` y `setGarantiaActiva(boolean)`.
* **Tipos de equipo y cálculo de arriendo (`calcularCostoArriendo()`):**
  * **Equipo Audiovisual (`EquipoAudiovisual`):** `resolucion` (`HD`, `Full HD`, `4K`) e `incluyeTripode` (Sí/No). Si incluye trípode, aplica un **15% de recargo** sobre el costo base (`valorBaseDiario * diasArriendo`).
  * **Equipo de Cómputo (`EquipoComputo`):** `memoriaRamGb` (`8` a `128` GB) y `tarjetaDedicada` (Sí/No). Si tiene **32 GB o más** de RAM, aplica un **25% de recargo** sobre el costo base (`valorBaseDiario * diasArriendo`).
* **Clientes (`Cliente`):** `idCliente`, `rut` (único y obligatorio), `nombreCompleto` (obligatorio) y `telefono` (9 dígitos).
* **Límites y descuentos:**
  * Máximo **3 equipos arrendados** de forma simultánea por cliente.
  * Capacidad máxima del inventario: **25 equipos audiovisuales** y **40 equipos de cómputo**.
  * **10% de descuento** en el valor calculado de cada equipo asociado cuando un cliente tiene **3 o más equipos asociados** (actualizado al cambiar la cantidad).

## Funcionalidades de Interfaz
* **Vista de Equipos (`main.fxml`):** visualización de capacidad actual, filtro por tipo (`Todos`, `Audiovisual`, `Cómputo`) combinado con búsqueda por código o cliente, formulario dinámico según tipo de equipo, resumen de costos y CRUD.
* **Vista de Clientes (`cliente.fxml`):** búsqueda por RUT o nombre, tabla con equipos arrendados, estado de descuento y conteo de arriendos, formulario CRUD y lista de equipos asociados al cliente seleccionado.
* **Navegación:** cambio directo entre las vistas de **Equipos** y **Clientes** desde el menú lateral.

## Requisitos y Ejecución
1. Tener instalado **JDK** compatible con el proyecto y **JavaFX**, además del motor de base de datos configurado en `DatabaseConnection`.
2. Crear/verificar las tablas de clientes y equipos en la base de datos.
3. Abrir el proyecto en el IDE (por ejemplo, IntelliJ IDEA), resolver dependencias y ejecutar `cl.duoc.Launcher`.
