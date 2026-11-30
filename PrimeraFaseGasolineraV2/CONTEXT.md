# CONTEXT.md - Documento de Diseño y Contexto

**Estado:** APROBADO  
*(Aprobado por el usuario el 25/11/2026. El mentor puede proponer código respetando el protocolo de modificación de `AGENTS.md`.)*

---

## 1. El Objetivo (¿Qué queremos resolver?)

- **Propósito del proyecto:** Ampliar la aplicación actual de gasolinera (clientes y repostajes en CSV) para gestionar estaciones con configuración de facturación y surtidores, personal con funciones e historial, clientes con tarjetas de fidelización, catálogo de tienda con proveedores y campañas, ventas con líneas y pagos, devoluciones e incidencias; e incorporar MySQL como nueva alternativa de persistencia mediante JDBC sin perder CSV/JSON.
- **Resultado esperado de esta Fase 1:** esquema relacional documentado, scripts `01_esquema.sql`, `02_triggers.sql`, `03_datos.sql` y `04_comprobaciones.sql`, modelo Java del dominio con comportamiento y una demostración breve con las dos modalidades de producto. Proyecto compilable.
- **Alcance y límites:**
  - Incluye: tablas con PK de un único entero autoincremental en todas —incluidas asociaciones, líneas e históricos—, claves foráneas, unicidad de referencias de negocio, trigger MySQL del historial de precios, datos de ejemplo y comprobaciones; clases Java del dominio (más de 15 como referencia orientativa, no como meta rígida); conservación de las alternativas anteriores.
  - Excluye: métodos JDBC de inserción/consulta/actualización/borrado (Fase 2), historial de supervisión, gestiones de depósitos/mangueras/suministros/repostajes detallados, motor de descuentos, triggers opcionales de existencias y bloqueo de líneas, y diagrama entidad-relación (prohibido por el caso).
  - Precondiciones detectadas en el repositorio actual, no resueltas aún: los CSV tienen cabeceras mal formadas e IDs repetidos; no existe implementación JSON aunque el enunciado la da por presente; no existe clase `Pagos`, aunque el caso exige integrarla. No daremos por buena la frase «conservamos CSV y JSON» hasta decidir cómo se sanea esto, sin transformar registros antiguos silenciosamente.

---

## 2. El Enfoque (¿Cómo se puede realizar?)

- **Alternativas consideradas y decididas:**
  - *Funciones del personal:* herencia `Empleado` → `Cajero`, `Expendedor`... frente a composición `Empleado` + `AsignacionFuncion` con periodo y datos propios. Se elige la **composición**: una persona puede tener varias funciones a la vez, retirarlas y recuperarlas con otras condiciones, y el caso prevé nuevas funciones futuras.
  - *Condiciones de cada función:* clase única con campos opcionales frente a clase base más una subclase por función. Se elige la **subclase por función**: cada asignación nace con su condición obligatoria y el compilador impide mezclar campos de funciones distintas. Se acepta el coste de cuatro subclases y de un `switch` por tipo al cargar desde SQL en Fase 2.
  - *Modalidades de producto:* clase única `Producto` con `enum Modalidad` e `if/switch` frente a jerarquía `Producto` → `ProductoEnvasado` / `ProductoGranel`. Se elige la **jerarquía**: `validarCantidad` y `calcularImporte` quedan en la subclase y el gestor de ticket no repite decisiones de venta.
  - *Persistencia:* ampliar `ItfGestorArchivo` frente a mantenerlo para ficheros y crear `ItfRepositorio...` para MySQL. Se elige el **contrato separado**: `escribirArchivo(Path, String)` no tiene sentido en JDBC y mezclar responsabilidades obligaría a reescribir CSV/JSON. Consecuencia aceptada: pequeño refactor para que `GestorVentas` dependa de la interfaz y no de `GestorArchivoCSV`; se pedirá permiso antes de tocarlo.
  - *Tipos numéricos:* `double` con redondeo manual frente a `BigDecimal` con escala 2 y `DECIMAL(p,2)` en MySQL. Se elige **`BigDecimal`**: controla la precisión de pesada y hace explícito el redondeo (`HALF_UP`).
  - *Identificadores en Java:* `int` con `0` como centinela frente a `Integer` nullable. Se elige **`Integer` nullable**: `null` significa «aún no persistido» sin colisionar con IDs válidos.
- **Enfoque seleccionado:** capas `Dominio` / `Persistencia (Itf...)` / `Servicios` / `Presentación`. Dominio con objetos con comportamiento, MySQL como contrato nuevo de repositorio y CSV/JSON intactos salvo el refactor de dependencia autorizado.

---

## 3. Justificación de Decisiones (¿Por qué esta opción y no otra?)

- La composición evita el fallo de la herencia: un empleado puede ser cajero y expendedor simultáneamente y cambiar de rol sin cambiar de identidad ni de autoría de sus ventas.
- La jerarquía de producto cumple el requisito de «comportamiento, no getters/setters»: la validación y el cálculo de importe viven donde está la regla, no en la vista ni en el servicio.
- El contrato de persistencia separado protege las funcionalidades anteriores y respeta `STYLE.md`, que exige desacoplar la persistencia mediante interfaces `Itf...`.
- `BigDecimal` evita los errores binarios de `double`; la referencia de negocio (código de estación, número de tarjeta, referencia comercial, etc.) se mantiene única por separado del ID técnico autoincremental.
- `Integer` nullable distingue la identidad técnica pendiente de asignación de un registro ya guardado.
- La integridad se valida en la capa de entrada/servicio antes de instanciar, o mediante excepción comprobada propia si se decide; **prohibido lanzar `RuntimeException` genéricas en constructores de dominio**.
- Adecuación al nivel: código imperativo y explícito, sin streams, lambdas ni patrones avanzados. `BigDecimal` y el polimorfismo básico se explican antes de aplicarse.

---

## 4. Reglas de negocio: dónde quedan garantizadas

- **Base de datos:** unicidad de códigos de negocio; 1:1 exacto estación↔ficha de facturación; surtidor siempre adscrito a una estación; histórico de funciones; tarjeta 1:1 con cliente; acuerdos proveedor-producto no duplicados; inscripción única por cliente y campaña; orden de línea único por ticket; trigger de precios que registra solo cambios reales (no INSERT, no cambio de descripción) y cuyo historial desaparece con `ROLLBACK`.
- **Pendiente para Fase 2 / no resuelto solo con FK:** alta conjunta estación+ficha; baja del último surtidor; baja del último acuerdo de proveedor o producto; ciclos de supervisión; periodos solapados de una misma función; devoluciones acumuladas que no superen cantidad e importe originales; confirmación de venta cuando la suma de pagos alcanza el importe. Se documentarán como limitaciones explícitas, no como rechazos automáticos.

---

## 5. Criterios de aceptación y comprobaciones

- Scripts ejecutados en orden `01` → `02` → `03` sobre entorno vacío, sin desactivar claves foráneas.
- `04_comprobaciones.sql` separa sentencias que deben fallar de sentencias que deben funcionar, con el resultado esperado comentado.
- Datos de ejemplo: al menos cinco filas por tabla principal, diez líneas de venta repartidas en varios tickets y los casos mínimos del enunciado (varias estaciones con surtidores, tarjetas sin asignar, supervisor con varios subordinados, empleado sin funciones y otro que recupera una función, ambas modalidades, venta con varios pagos, devoluciones parciales sucesivas, cambio de precio con INSERT/UPDATE/ROLLBACK).
- Demostración Java: producto envasado y producto a granel tratados conjuntamente, validando cantidad y calculando importe, sin acceder a MySQL.
- Entregables: `README.md`, `AGENTS.md`, `AUDITORIA_IA.odt` y registro breve de tres intervenciones de IA.

---

## 6. Estado de aprobación

- Aprobado por el usuario el 25/11/2026. Se habilita la propuesta de código, siempre una clase o método a la vez y con confirmación previa antes de editar archivos, según `AGENTS.md`.

---

## 7. Estado de ejecución (registro cronológico; última modificación 30/11/2026)

- [25/11/2026] Completado: `GestorVentas` depende de `ItfGestorArchivo`; CSV saneados; tipos migrados a `Integer` nullable y `BigDecimal` con escala 2 y `HALF_UP`; IDs por máximo + 1 en `GestorVentas.darAltaCliente` y `GestorVentas.procesarPago`.
- [25/11/2026] Decisión del usuario: no se crean copias `.bak`; los registros eran datos de prueba sin valor. No reabrir este punto.
- [25/11/2026] Completado: `GestorArchivoJSON` escribe un array JSON con un objeto por línea y conserva los mapas en el gestor (opción A). Compilación y prueba de ida y vuelta verificadas.
- [25/11/2026] Corregido: `GestorArchivoJSON.cargarRepostajes` vaciaba el mapa compartido con `Main` al usar `this.clientes`; ahora lee por el parámetro `clientesCargados`.
- [25/11/2026] Corregido: `GestorArchivoJSON.cargarClientes` y `GestorArchivoJSON.cargarRepostajes` descartan la línea `[]`, que es el estado inicial creado por `prepararArchivo`. Sin esta condición el primer arranque lanzaba `StringIndexOutOfBoundsException`.
- [25/11/2026] Completado: `Main.main` pregunta al arrancar entre CSV y JSON (opción B), sin recompilar.
- [25/11/2026] Completado: clase `Pagos` con `Integer idPago`, `BigDecimal importe`, `LocalDateTime fechaHora` y enum `MedioPago` (`EFECTIVO`, `TARJETA`). Sin `idVenta` hasta que exista `Venta`. Pendiente de confirmar qué campos y comportamientos tenía la `Pagos` anterior.
- [25/11/2026] Completado: clases `Estacion`, `FichaFacturacion`, `Surtidor` y `Empleado`. Todas compilan.
- [26/11/2026] Decisión del usuario: la relación 1:1 estación↔ficha se guarda en `Estacion` (opción A: estación → ficha). La ficha no guarda la estación; la inversa se resolverá en un servicio.
- [26/11/2026] Decisión del usuario: los contactos del empleado se guardan en dos campos, `telefono` y `email` (opción A).
- [26/11/2026] Resuelto: diseño de `AsignacionFuncion`. El usuario elige subclase por función y **clase base abstracta sin métodos abstractos**: `AsignacionFuncion.java` (con `enum TipoFuncion`) y las subclases `AsignacionCajero`, `AsignacionExpendedor`, `AsignacionResponsableTienda` y `AsignacionJefeEstacion`. Cada subclase fija su tipo en `super(...)` y lleva su condición con comportamiento propio (`AsignacionCajero.puedeAutorizar`, `AsignacionExpendedor.acreditacionVigente`, `AsignacionResponsableTienda.puedeComprar`, `AsignacionJefeEstacion.tieneNivel`). La base aporta `AsignacionFuncion.estaVigente` y `AsignacionFuncion.retirar`, que devuelve `false` si el periodo ya está cerrado.
- [26/11/2026] Completado: `Empleado` guarda `List<AsignacionFuncion>` con `Empleado.asignarFuncion`, `Empleado.retirarFuncion`, `Empleado.tieneFuncionVigente` y `Empleado.getAsignaciones`. El control de periodos solapados sigue pendiente para Fase 2 (§4).
- [26/11/2026] Verificado: compilación de todos los `.java` sin errores y prueba temporal fuera del proyecto con Laura: tres asignaciones, dos periodos de cajera con límites 150,00 y 300,00, cierre del periodo vigente sin borrar el antiguo y rechazo de un segundo cierre.
- [26/11/2026] Punto actual: tarjetas de fidelización. Falta decidir si la referencia 1:1 se guarda solo en `TarjetaFidelizacion` (opción A) o en ambos lados, añadiendo el campo a `Cliente` (opción B). En MySQL el FK irá en la tabla de tarjetas en cualquier caso.
- [26/11/2026] Próximos bloques: tarjetas de fidelización, catálogo y campañas, ventas con líneas y pagos, devoluciones e incidencias, jerarquía de producto con su demostración, scripts SQL (`01` a `04`) y entregables (`README.md`, `AUDITORIA_IA.odt` y registro de intervenciones de IA).
- [26/11/2026] Pendientes menores: espacios en la cabecera que escribe `GestorArchivoCSV.prepararArchivo`; comprobación `containsKey` redundante en `GestorVentas.darAltaCliente`.
- [27/11/2026] Documentación: se incorpora la regla de registro cronológico en `AGENTS.md` y se fechan las entradas de este apartado.
- [27/11/2026] Decisión del usuario: la relación 1:1 cliente↔tarjeta se guarda solo en `TarjetaFidelizacion` (opción A). `Cliente` no guarda la tarjeta; para consultarla se usará el repositorio en Fase 2. En MySQL el FK sigue en la tabla de tarjetas.
- [27/11/2026] Completado: `TarjetaFidelizacion.java` con `idTarjeta`, `numeroTarjeta`, `fechaEmision`, `titular` y `fechaAsignacion`. El constructor crea tarjetas sin titular; `TarjetaFidelizacion.asignarTitular` asigna ambos campos y rechaza fechas nulas o una segunda asignación. No hay `setTitular`. Compilación y prueba temporal verificadas.
- [27/11/2026] Completado: `codigoCliente` incorporado a `Cliente` como referencia de negocio separada de `idCliente` (opción A: lo introduce el usuario). `GestorVentas.darAltaCliente` valida código vacío y duplicado antes de instanciar; `Main.main` lo solicita; `GestorArchivoCSV` y `GestorArchivoJSON` lo serializan; `clientes.csv` y `clientes.json` usan `CLI-001`. Compilación y prueba de ida y vuelta verificadas.
- [29/11/2026] Decisión del usuario: firma común con `BigDecimal` para `Producto.validarCantidad` y `Producto.calcularImporte` (opción A), para que el futuro gestor de ticket no pregunte por la modalidad. Queda asumido que una modalidad futura con otros tipos de dato exigiría revisar el contrato.
- [29/11/2026] Completado: `Producto.java` (abstracta, con `enum EstadoProducto`), `ProductoEnvasado.java` (formato de envase; exige cantidad de valor entero mediante `stripTrailingZeros().scale() <= 0`) y `ProductoGranel.java` (precisión de pesada en decimales). Ambas subclases redondean con `HALF_UP` a 2 decimales.
- [29/11/2026] Decisión del usuario: la demostración se aísla en `DemostracionProductos.java` con su propio `main` (opción A), sin modificar `Main.main`. `README.md` deberá documentar ambos comandos de ejecución.
- [29/11/2026] Verificado: compilación sin errores y ejecución de `DemostracionProductos.main` sobre una `List<Producto>` con ambas modalidades. Salida: refresco 2 → 3.00; refresco 1,500 y 1,00001 → rechazadas; almendras 2 → 24.00; almendras 1,500 → 18.00; almendras 1,00001 → rechazada. El terminal usa `stdout.encoding = Cp1252`; para ver los acentos hay que ejecutar Java con `-Dstdout.encoding=UTF-8`.
- [29/11/2026] Decisión del usuario: inscripciones de campaña como clase de asociación propia `InscripcionCampana` (opción A), por encaje con la PK autoincremental de asociaciones fijada en §1.
- [29/11/2026] Decisión del usuario: `Campana` controla sus inscripciones y rechaza duplicados por `codigoCliente` (opción A, comportamiento en dominio).
- [29/11/2026] Completado: `InscripcionCampana.java` y `Campana.java`. Compilación verificada de `Gasolinera/src/*.java` sin errores. Pendiente: validar en servicio que `fechaFin` no sea anterior a `fechaInicio` antes de instanciar `Campana`.
- [29/11/2026] Completado: `DemostracionCampanas.java` con su propio `main`: crea CMP-VERANO, inscribe a Ana y Luis, comprueba el duplicado por `codigoCliente` y muestra la campaña. (Fecha de creación indicada por el usuario; se registra ahora con esa fecha.)
- [30/11/2026] Decisión del usuario: opción A; la validación del orden de fechas queda en un servicio nuevo, no en `DemostracionCampanas.main` ni en el constructor de `Campana`.
- [30/11/2026] Completado: `GestorCampanas.java` con `GestorCampanas.crearCampana(...)`: rechaza código/nombre vacíos, nulos y `fechaFin` anterior a `fechaInicio` antes de instanciar; devuelve `null` como señal de fallo. `DemostracionCampanas.main` usa el servicio y añade un caso con fechas invertidas.
- [30/11/2026] Decisión del usuario: opción A; `Proveedor` controla sus acuerdos y rechaza duplicados por referencia comercial del producto (`Proveedor.agregarAcuerdo`), sin `GestorCatalogo`.
- [30/11/2026] Completado: `AcuerdoProveedorProducto.java` (id, proveedor, producto, referencia del proveedor, precio de compra y plazo de entrega en días) y `Proveedor.java` (contacto en `telefono`/`email`, lista de acuerdos y `Proveedor.tieneAcuerdoCon`). `DemostracionCatalogo.java` verifica alta, duplicado y segundo producto. `Producto.java` no se modifica.
- [30/11/2026] Limitación explicitada: el alta conjunta proveedor+acuerdo y la prohibición de eliminar el último acuerdo (caso práctico, apartado de proveedores) quedan para servicio/Fase 2. Ahora solo se garantiza la no duplicación en dominio.
- [30/11/2026] Decisión del usuario: opción A; `Pagos` incorpora `Integer idVenta` mediante constructor sobrecargado, conservando el constructor anterior y todos sus campos. `Venta` controla líneas, pagos y el estado de cobro.
- [30/11/2026] Completado: `LineaVenta.java` (id propio, idVenta, numeroOrden, producto, cantidad, precio unitario cobrado e importe derivado) y `Venta.java` (enum `EstadoVenta`, `Venta.agregarLinea`, `Venta.calcularTotal`, `Venta.agregarPago`, `Venta.calcularImportePagado` y `Venta.confirmarPago`). `DemostracionVentas.java` comprueba cantidad inválida, orden repetido, cobro insuficiente y cobro exacto.
- [30/11/2026] Regla aplicada: el precio cobrado se copia en la línea al crearla; cambios posteriores en `Producto.precioVenta` no recalculan tickets antiguos. El control de duplicados sigue en dominio, igual que en `Campana.inscribir` y `Proveedor.agregarAcuerdo`.
- [30/11/2026] Decisión del usuario: opción A; `LineaVenta` controla sus devoluciones, sin `GestorDevoluciones`.
- [30/11/2026] Completado: `Devolucion.java` (id, línea, cantidad, motivo, fecha/hora, empleado, importe reintegrado y apta para venta) y `LineaVenta.registrarDevolucion(...)`, con `LineaVenta.calcularCantidadDevuelta` y `LineaVenta.calcularImporteDevuelto`. `DemostracionDevoluciones.java` verifica devoluciones parciales sucesivas, rechazo por cantidad, rechazo por modalidad y tope de importe por redondeo.
- [30/11/2026] Limitación explicitada: la concurrencia y las operaciones simultáneas sobre devoluciones siguen pendientes (caso práctico, línea 109); ahora solo se garantiza la regla acumulada en dominio.
- [30/11/2026] Decisión del usuario: opción A; `Incidencia` controla el responsable con `Incidencia.asignarResponsable` y `Incidencia.liberarResponsable`, sin `setResponsable`.
- [30/11/2026] Decisión del usuario: opción A; enumerado `EstadoIncidencia` con `ABIERTA`, `EN_PROCESO` y `CERRADA`; `Incidencia.cambiarEstado` no reabre una cerrada y exige responsable para pasar a `EN_PROCESO`.
- [30/11/2026] Completado: `Incidencia.java` y `DemostracionIncidencias.java`. Verificado: sin responsable no hay `EN_PROCESO`; en `EN_PROCESO` no se libera; `ABIERTA`→`CERRADA` directo permitido; reapertura y asignación tras cierre rechazadas. Queda abierto a propósito que `Incidencia.setReferencia` y `Incidencia.setDescripcion` siguen modificables en una incidencia cerrada.
- [30/11/2026] Decisión del usuario: opción A; `producto` en una sola tabla con `modalidad`, `formato_envase` y `precision_pesada` opcionales y `CHECK ck_producto_modalidad`. Consecuencia aceptada: `modalidad` puede cambiarse con un `UPDATE`; queda como limitación documentada.
- [30/11/2026] Decisión del usuario: opción A; `asignacion_funcion` única con `tipo`, fechas y cinco columnas de condición opcionales, controladas por `CHECK ck_asignacion_condiciones`.
- [30/11/2026] Decisión del usuario: opción A; todas las claves foráneas con `ON DELETE RESTRICT ON UPDATE RESTRICT`; ninguna baja en cascada.
- [30/11/2026] Decisión del usuario: opción B; `pago.id_venta` obligatorio. Los pagos heredados sin venta no se migran a MySQL y se conservan en CSV/JSON; `Pagos.java` mantiene `idVenta` nullable para esa modalidad.
- [30/11/2026] Decisión del usuario: opción A; `linea_venta.importe` es columna generada `STORED` con `ROUND(cantidad * precio_unitario, 2)`. Se acepta que la regla de redondeo quede escrita en Java (`HALF_UP`) y en SQL (`ROUND`).
- [30/11/2026] Decisión del usuario: opción A; tabla `cliente` espejo de `Cliente.java` (`telefono` y `matricula` opcionales, sin email). No se tocan CSV/JSON.
- [30/11/2026] Decisión del usuario: opción A; `surtidor.tipo_combustible` como `ENUM('DIESEL','GASOLINA_95','GASOLINA_98')`, igual que `TipoCombustible`.
- [30/11/2026] Completado: `sql/01_esquema.sql` con 18 tablas InnoDB y `utf8mb4_unicode_ci`, precedido de `DROP DATABASE IF EXISTS gasolinera`. Verificado en MariaDB 10.11.16 de XAMPP: 18 tablas, 17 `CHECK`, columna generada de `linea_venta` creada como `GENERATED ALWAYS AS (round(cantidad*precio_unitario,2)) STORED`, y rechazo deliberado de `ck_producto_modalidad` con error 4025.
- [30/11/2026] Adiciones del mentor en `01_esquema.sql` no pedidas literalmente por el caso, pendientes de revisión: `UNIQUE` en `empleado.documento_identidad` y `proveedor.identificacion_fiscal`; `ck_incidencia_en_proceso`; `ck_historial_cambio`; `DATETIME` en lugar de `TIMESTAMP`; tamaños `DECIMAL(8,2)` para precios, `(9,3)` para cantidades y `(15,2)` para importes.
- [30/11/2026] Limitaciones que el esquema no impone y que se documentarán en `README.md` y `04_comprobaciones.sql`: ficha huérfana, estación sin surtidores, proveedor o producto sin acuerdo, ciclos de supervisión, periodos solapados, venta sin líneas, cobro distinto del total y devoluciones acumuladas.
- [30/11/2026] Punto actual: pendientes `02_triggers.sql`, `03_datos.sql`, `04_comprobaciones.sql`, `README.md`, `AUDITORIA_IA.odt` y el registro de tres intervenciones de IA. Se detiene el trabajo aquí por indicación del usuario.
