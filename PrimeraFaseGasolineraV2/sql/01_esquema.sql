-- ============================================================
-- 01_esquema.sql · Gasolinera · Fase 1
-- MySQL 8.0 / MariaDB 10.11 · InnoDB · utf8mb4
-- Orden de ejecución: 01 -> 02 -> 03 -> 04
-- ============================================================

DROP DATABASE IF EXISTS gasolinera;
CREATE DATABASE gasolinera
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE gasolinera;

-- 1. Ficha de facturación -------------------------------------
CREATE TABLE ficha_facturacion (
    id_ficha             INT          NOT NULL AUTO_INCREMENT,
    codigo_configuracion VARCHAR(20)  NOT NULL,
    serie_tickets        VARCHAR(10)  NOT NULL,
    siguiente_numero     INT          NOT NULL DEFAULT 1,
    texto_pie            VARCHAR(255) NOT NULL,
    CONSTRAINT pk_ficha_facturacion PRIMARY KEY (id_ficha),
    CONSTRAINT uq_ficha_codigo UNIQUE (codigo_configuracion),
    CONSTRAINT ck_ficha_siguiente_numero CHECK (siguiente_numero >= 1)
) ENGINE=InnoDB;

-- 2. Estación (FK a ficha: cada estación tiene exactamente una)
CREATE TABLE estacion (
    id_estacion      INT          NOT NULL AUTO_INCREMENT,
    codigo_interno   VARCHAR(15)  NOT NULL,
    nombre_comercial VARCHAR(100) NOT NULL,
    direccion        VARCHAR(150) NOT NULL,
    telefono         VARCHAR(20)  NOT NULL,
    fecha_apertura   DATE         NOT NULL,
    id_ficha         INT          NOT NULL,
    CONSTRAINT pk_estacion PRIMARY KEY (id_estacion),
    CONSTRAINT uq_estacion_codigo UNIQUE (codigo_interno),
    CONSTRAINT uq_estacion_ficha UNIQUE (id_ficha),
    CONSTRAINT fk_estacion_ficha FOREIGN KEY (id_ficha)
        REFERENCES ficha_facturacion (id_ficha)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- 3. Surtidor --------------------------------------------------
CREATE TABLE surtidor (
    id_surtidor      INT NOT NULL AUTO_INCREMENT,
    codigo_equipo    VARCHAR(20) NOT NULL,
    numero_visible   INT NOT NULL,
    tipo_combustible ENUM('DIESEL','GASOLINA_95','GASOLINA_98') NOT NULL,
    estado           ENUM('OPERATIVO','AVERIADO') NOT NULL DEFAULT 'OPERATIVO',
    id_estacion      INT NOT NULL,
    CONSTRAINT pk_surtidor PRIMARY KEY (id_surtidor),
    CONSTRAINT uq_surtidor_codigo UNIQUE (codigo_equipo),
    CONSTRAINT uq_surtidor_numero_estacion UNIQUE (id_estacion, numero_visible),
    CONSTRAINT fk_surtidor_estacion FOREIGN KEY (id_estacion)
        REFERENCES estacion (id_estacion)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- 4. Empleado (supervisor: autorreferencia opcional) -----------
CREATE TABLE empleado (
    id_empleado         INT          NOT NULL AUTO_INCREMENT,
    numero_interno      VARCHAR(15)  NOT NULL,
    documento_identidad VARCHAR(20)  NOT NULL,
    nombre              VARCHAR(100) NOT NULL,
    telefono            VARCHAR(20)  NOT NULL,
    email               VARCHAR(100) NOT NULL,
    fecha_incorporacion DATE         NOT NULL,
    id_estacion         INT          NOT NULL,
    id_supervisor       INT          NULL,
    CONSTRAINT pk_empleado PRIMARY KEY (id_empleado),
    CONSTRAINT uq_empleado_numero UNIQUE (numero_interno),
    CONSTRAINT uq_empleado_documento UNIQUE (documento_identidad),
    CONSTRAINT fk_empleado_estacion FOREIGN KEY (id_estacion)
        REFERENCES estacion (id_estacion)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_empleado_supervisor FOREIGN KEY (id_supervisor)
        REFERENCES empleado (id_empleado)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- 5. Asignación de función (una fila por periodo y tipo) -------
CREATE TABLE asignacion_funcion (
    id_asignacion          INT           NOT NULL AUTO_INCREMENT,
    id_empleado            INT           NOT NULL,
    tipo                   ENUM('CAJERO','EXPENDEDOR','RESPONSABLE_TIENDA','JEFE_ESTACION') NOT NULL,
    fecha_inicio           DATE          NOT NULL,
    fecha_fin              DATE          NULL,
    limite_devoluciones    DECIMAL(10,2) NULL,
    acreditacion_numero    VARCHAR(30)   NULL,
    acreditacion_caducidad DATE          NULL,
    presupuesto_compras    DECIMAL(12,2) NULL,
    nivel_autorizacion     TINYINT       NULL,
    CONSTRAINT pk_asignacion_funcion PRIMARY KEY (id_asignacion),
    CONSTRAINT fk_asignacion_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleado (id_empleado)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_asignacion_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    CONSTRAINT ck_asignacion_condiciones CHECK (
        (tipo = 'CAJERO' AND limite_devoluciones IS NOT NULL
            AND acreditacion_numero IS NULL AND acreditacion_caducidad IS NULL
            AND presupuesto_compras IS NULL AND nivel_autorizacion IS NULL)
        OR
        (tipo = 'EXPENDEDOR' AND limite_devoluciones IS NULL
            AND acreditacion_numero IS NOT NULL AND acreditacion_caducidad IS NOT NULL
            AND presupuesto_compras IS NULL AND nivel_autorizacion IS NULL)
        OR
        (tipo = 'RESPONSABLE_TIENDA' AND limite_devoluciones IS NULL
            AND acreditacion_numero IS NULL AND acreditacion_caducidad IS NULL
            AND presupuesto_compras IS NOT NULL AND nivel_autorizacion IS NULL)
        OR
        (tipo = 'JEFE_ESTACION' AND limite_devoluciones IS NULL
            AND acreditacion_numero IS NULL AND acreditacion_caducidad IS NULL
            AND presupuesto_compras IS NULL AND nivel_autorizacion IS NOT NULL)
    )
) ENGINE=InnoDB;

-- 6. Cliente (teléfono y matrícula opcionales) -----------------
CREATE TABLE cliente (
    id_cliente     INT          NOT NULL AUTO_INCREMENT,
    codigo_cliente VARCHAR(15)  NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    telefono       VARCHAR(20)  NULL,
    matricula      VARCHAR(15)  NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_codigo UNIQUE (codigo_cliente)
) ENGINE=InnoDB;

-- 7. Tarjeta de fidelización (1:1 con cliente, puede estar sin titular)
CREATE TABLE tarjeta_fidelizacion (
    id_tarjeta       INT         NOT NULL AUTO_INCREMENT,
    numero_tarjeta   VARCHAR(20) NOT NULL,
    fecha_emision    DATE        NOT NULL,
    id_cliente       INT         NULL,
    fecha_asignacion DATE        NULL,
    CONSTRAINT pk_tarjeta_fidelizacion PRIMARY KEY (id_tarjeta),
    CONSTRAINT uq_tarjeta_numero UNIQUE (numero_tarjeta),
    CONSTRAINT uq_tarjeta_cliente UNIQUE (id_cliente),
    CONSTRAINT fk_tarjeta_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_tarjeta_asignacion CHECK (
        (id_cliente IS NULL AND fecha_asignacion IS NULL)
        OR (id_cliente IS NOT NULL AND fecha_asignacion IS NOT NULL
            AND fecha_asignacion >= fecha_emision)
    )
) ENGINE=InnoDB;

-- 8. Producto (una tabla; modalidad y columnas condicionales) --
CREATE TABLE producto (
    id_producto          INT          NOT NULL AUTO_INCREMENT,
    referencia_comercial VARCHAR(20)  NOT NULL,
    descripcion          VARCHAR(100) NOT NULL,
    precio_venta         DECIMAL(8,2) NOT NULL,
    estado               ENUM('EN_VENTA','RETIRADO') NOT NULL DEFAULT 'EN_VENTA',
    modalidad            ENUM('ENVASADO','GRANEL') NOT NULL,
    formato_envase       VARCHAR(50)  NULL,
    precision_pesada     TINYINT      NULL,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto),
    CONSTRAINT uq_producto_referencia UNIQUE (referencia_comercial),
    CONSTRAINT ck_producto_precio CHECK (precio_venta > 0),
    CONSTRAINT ck_producto_modalidad CHECK (
        (modalidad = 'ENVASADO' AND formato_envase IS NOT NULL AND precision_pesada IS NULL)
        OR (modalidad = 'GRANEL' AND formato_envase IS NULL AND precision_pesada IS NOT NULL)
    ),
    CONSTRAINT ck_producto_precision CHECK (precision_pesada IS NULL OR precision_pesada > 0)
) ENGINE=InnoDB;

-- 9. Proveedor -------------------------------------------------
CREATE TABLE proveedor (
    id_proveedor          INT          NOT NULL AUTO_INCREMENT,
    codigo_proveedor      VARCHAR(15)  NOT NULL,
    identificacion_fiscal VARCHAR(20)  NOT NULL,
    razon_social          VARCHAR(100) NOT NULL,
    telefono              VARCHAR(20)  NOT NULL,
    email                 VARCHAR(100) NOT NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (id_proveedor),
    CONSTRAINT uq_proveedor_codigo UNIQUE (codigo_proveedor),
    CONSTRAINT uq_proveedor_fiscal UNIQUE (identificacion_fiscal)
) ENGINE=InnoDB;

-- 10. Acuerdo proveedor-producto ------------------------------
CREATE TABLE acuerdo_proveedor_producto (
    id_acuerdo           INT          NOT NULL AUTO_INCREMENT,
    id_proveedor         INT          NOT NULL,
    id_producto          INT          NOT NULL,
    referencia_proveedor VARCHAR(30)  NOT NULL,
    precio_compra        DECIMAL(8,2) NOT NULL,
    plazo_entrega_dias   INT          NOT NULL,
    CONSTRAINT pk_acuerdo_proveedor_producto PRIMARY KEY (id_acuerdo),
    CONSTRAINT uq_acuerdo_proveedor_producto UNIQUE (id_proveedor, id_producto),
    CONSTRAINT fk_acuerdo_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedor (id_proveedor)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_acuerdo_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_acuerdo_precio CHECK (precio_compra > 0),
    CONSTRAINT ck_acuerdo_plazo CHECK (plazo_entrega_dias >= 0)
) ENGINE=InnoDB;

-- 11. Campaña --------------------------------------------------
CREATE TABLE campana (
    id_campana     INT          NOT NULL AUTO_INCREMENT,
    codigo_campana VARCHAR(15)  NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    descripcion    VARCHAR(255) NOT NULL,
    fecha_inicio   DATE         NOT NULL,
    fecha_fin      DATE         NOT NULL,
    CONSTRAINT pk_campana PRIMARY KEY (id_campana),
    CONSTRAINT uq_campana_codigo UNIQUE (codigo_campana),
    CONSTRAINT ck_campana_fechas CHECK (fecha_fin >= fecha_inicio)
) ENGINE=InnoDB;

-- 12. Inscripción en campaña ----------------------------------
CREATE TABLE inscripcion_campana (
    id_inscripcion    INT  NOT NULL AUTO_INCREMENT,
    id_campana        INT  NOT NULL,
    id_cliente        INT  NOT NULL,
    fecha_inscripcion DATE NOT NULL,
    CONSTRAINT pk_inscripcion_campana PRIMARY KEY (id_inscripcion),
    CONSTRAINT uq_inscripcion_campana_cliente UNIQUE (id_campana, id_cliente),
    CONSTRAINT fk_inscripcion_campana FOREIGN KEY (id_campana)
        REFERENCES campana (id_campana)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_inscripcion_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- 13. Venta (id_cliente NULL = compra anónima) -----------------
CREATE TABLE venta (
    id_venta          INT         NOT NULL AUTO_INCREMENT,
    referencia_ticket VARCHAR(20) NOT NULL,
    fecha_hora        DATETIME    NOT NULL,
    id_estacion       INT         NOT NULL,
    id_empleado       INT         NOT NULL,
    id_cliente        INT         NULL,
    estado            ENUM('PENDIENTE_COBRO','PAGADA') NOT NULL DEFAULT 'PENDIENTE_COBRO',
    CONSTRAINT pk_venta PRIMARY KEY (id_venta),
    CONSTRAINT uq_venta_ticket UNIQUE (referencia_ticket),
    CONSTRAINT fk_venta_estacion FOREIGN KEY (id_estacion)
        REFERENCES estacion (id_estacion)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_venta_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleado (id_empleado)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- 14. Línea de venta (importe generado por el motor) -----------
CREATE TABLE linea_venta (
    id_linea        INT           NOT NULL AUTO_INCREMENT,
    id_venta        INT           NOT NULL,
    numero_orden    INT           NOT NULL,
    id_producto     INT           NOT NULL,
    cantidad        DECIMAL(9,3)  NOT NULL,
    precio_unitario DECIMAL(8,2)  NOT NULL,
    importe         DECIMAL(15,2) AS (ROUND(cantidad * precio_unitario, 2)) STORED,
    CONSTRAINT pk_linea_venta PRIMARY KEY (id_linea),
    CONSTRAINT uq_linea_orden UNIQUE (id_venta, numero_orden),
    CONSTRAINT fk_linea_venta FOREIGN KEY (id_venta)
        REFERENCES venta (id_venta)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_linea_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_linea_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_linea_precio CHECK (precio_unitario > 0)
) ENGINE=InnoDB;

-- 15. Pago (siempre de una venta: opción B) --------------------
CREATE TABLE pago (
    id_pago    INT           NOT NULL AUTO_INCREMENT,
    id_venta   INT           NOT NULL,
    importe    DECIMAL(15,2) NOT NULL,
    fecha_hora DATETIME      NOT NULL,
    medio_pago ENUM('EFECTIVO','TARJETA') NOT NULL,
    CONSTRAINT pk_pago PRIMARY KEY (id_pago),
    CONSTRAINT fk_pago_venta FOREIGN KEY (id_venta)
        REFERENCES venta (id_venta)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_pago_importe CHECK (importe > 0)
) ENGINE=InnoDB;

-- 16. Devolución -----------------------------------------------
CREATE TABLE devolucion (
    id_devolucion       INT           NOT NULL AUTO_INCREMENT,
    id_linea            INT           NOT NULL,
    cantidad            DECIMAL(9,3)  NOT NULL,
    motivo              VARCHAR(255)  NOT NULL,
    fecha_hora          DATETIME      NOT NULL,
    id_empleado         INT           NOT NULL,
    importe_reintegrado DECIMAL(15,2) NOT NULL,
    apta_para_venta     BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_devolucion PRIMARY KEY (id_devolucion),
    CONSTRAINT fk_devolucion_linea FOREIGN KEY (id_linea)
        REFERENCES linea_venta (id_linea)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_devolucion_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleado (id_empleado)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_devolucion_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_devolucion_importe CHECK (importe_reintegrado >= 0)
) ENGINE=InnoDB;

-- 17. Incidencia -----------------------------------------------
CREATE TABLE incidencia (
    id_incidencia       INT          NOT NULL AUTO_INCREMENT,
    referencia          VARCHAR(20)  NOT NULL,
    descripcion         VARCHAR(255) NOT NULL,
    fecha_hora_apertura DATETIME     NOT NULL,
    estado              ENUM('ABIERTA','EN_PROCESO','CERRADA') NOT NULL DEFAULT 'ABIERTA',
    id_estacion         INT          NOT NULL,
    id_responsable      INT          NULL,
    CONSTRAINT pk_incidencia PRIMARY KEY (id_incidencia),
    CONSTRAINT uq_incidencia_referencia UNIQUE (referencia),
    CONSTRAINT fk_incidencia_estacion FOREIGN KEY (id_estacion)
        REFERENCES estacion (id_estacion)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_incidencia_responsable FOREIGN KEY (id_responsable)
        REFERENCES empleado (id_empleado)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_incidencia_en_proceso CHECK (
        estado <> 'EN_PROCESO' OR id_responsable IS NOT NULL
    )
) ENGINE=InnoDB;

-- 18. Historial de precios (lo llena el trigger de 02) ---------
CREATE TABLE historial_precio (
    id_historial    INT          NOT NULL AUTO_INCREMENT,
    id_producto     INT          NOT NULL,
    precio_anterior DECIMAL(8,2) NOT NULL,
    precio_nuevo    DECIMAL(8,2) NOT NULL,
    fecha_hora      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_historial_precio PRIMARY KEY (id_historial),
    CONSTRAINT fk_historial_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_historial_cambio CHECK (precio_anterior <> precio_nuevo)
) ENGINE=InnoDB;
