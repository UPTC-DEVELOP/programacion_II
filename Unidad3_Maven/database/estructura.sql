-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Versión del servidor:         13.0.2-MariaDB - MariaDB Server
-- SO del servidor:              Win64
-- HeidiSQL Versión:             12.22.0.7382
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Volcando estructura de base de datos para tienda_virtual_libros
CREATE DATABASE IF NOT EXISTS `tienda_virtual_libros` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;
USE `tienda_virtual_libros`;

-- Volcando estructura para tabla tienda_virtual_libros.administradores
CREATE TABLE IF NOT EXISTS `administradores` (
  `correo_electronico` varchar(150) NOT NULL,
  `nombre_completo` varchar(150) NOT NULL,
  `contrasena_hash` char(64) NOT NULL,
  PRIMARY KEY (`correo_electronico`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.carritos
CREATE TABLE IF NOT EXISTS `carritos` (
  `correo_cliente` varchar(150) NOT NULL,
  PRIMARY KEY (`correo_cliente`),
  CONSTRAINT `1` FOREIGN KEY (`correo_cliente`) REFERENCES `clientes` (`correo_electronico`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.clientes
CREATE TABLE IF NOT EXISTS `clientes` (
  `correo_electronico` varchar(150) NOT NULL,
  `nombre_completo` varchar(150) NOT NULL,
  `direccion_envio` varchar(255) NOT NULL,
  `telefono` varchar(10) NOT NULL,
  `tipo_cliente` enum('REGULAR','PREMIUM') NOT NULL,
  `contrasena_hash` char(64) NOT NULL,
  PRIMARY KEY (`correo_electronico`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.items_carrito
CREATE TABLE IF NOT EXISTS `items_carrito` (
  `correo_cliente` varchar(150) NOT NULL,
  `isbn` varchar(25) NOT NULL,
  `titulo` varchar(255) NOT NULL,
  `precio_base` decimal(15,2) NOT NULL,
  `porcentaje_descuento` decimal(5,2) NOT NULL,
  `impuesto_iva` decimal(5,2) NOT NULL,
  `cantidad` int(10) unsigned NOT NULL,
  PRIMARY KEY (`correo_cliente`,`isbn`),
  KEY `isbn` (`isbn`),
  CONSTRAINT `1` FOREIGN KEY (`correo_cliente`) REFERENCES `carritos` (`correo_cliente`) ON DELETE CASCADE,
  CONSTRAINT `2` FOREIGN KEY (`isbn`) REFERENCES `libros` (`isbn`) ON DELETE CASCADE,
  CONSTRAINT `CONSTRAINT_1` CHECK (`cantidad` > 0),
  CONSTRAINT `CONSTRAINT_2` CHECK (`precio_base` > 0),
  CONSTRAINT `CONSTRAINT_3` CHECK (`porcentaje_descuento` between 0 and 90),
  CONSTRAINT `CONSTRAINT_4` CHECK (`impuesto_iva` in (5,19))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.libro_autores
CREATE TABLE IF NOT EXISTS `libro_autores` (
  `isbn` varchar(25) NOT NULL,
  `posicion` int(10) unsigned NOT NULL,
  `nombre_autor` varchar(150) NOT NULL,
  PRIMARY KEY (`isbn`,`posicion`),
  CONSTRAINT `1` FOREIGN KEY (`isbn`) REFERENCES `libros` (`isbn`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.libros
CREATE TABLE IF NOT EXISTS `libros` (
  `isbn` varchar(25) NOT NULL,
  `titulo` varchar(255) NOT NULL,
  `anio_publicacion` smallint(5) unsigned NOT NULL,
  `categoria` enum('CIENCIA_FICCION','HISTORIA','TECNOLOGIA','LITERATURA','CIENCIA','OTRA') NOT NULL,
  `editorial` varchar(150) NOT NULL,
  `numero_paginas` int(10) unsigned NOT NULL,
  `precio_base` decimal(15,2) NOT NULL,
  `stock` int(10) unsigned NOT NULL DEFAULT 0,
  `porcentaje_descuento` decimal(5,2) NOT NULL DEFAULT 0.00,
  `impuesto_iva` decimal(5,2) NOT NULL,
  `formato` enum('FISICO','DIGITAL') NOT NULL,
  PRIMARY KEY (`isbn`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`anio_publicacion` >= 1450),
  CONSTRAINT `CONSTRAINT_2` CHECK (`precio_base` > 0),
  CONSTRAINT `CONSTRAINT_3` CHECK (`porcentaje_descuento` between 0 and 90),
  CONSTRAINT `CONSTRAINT_4` CHECK (`impuesto_iva` in (5,19))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.lineas_pedido
CREATE TABLE IF NOT EXISTS `lineas_pedido` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pedido_id` bigint(20) NOT NULL,
  `isbn` varchar(25) NOT NULL,
  `titulo` varchar(255) NOT NULL,
  `precio_base` decimal(15,2) NOT NULL,
  `porcentaje_descuento` decimal(5,2) NOT NULL,
  `impuesto_iva` decimal(5,2) NOT NULL,
  `cantidad` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `pedido_id` (`pedido_id`),
  KEY `isbn` (`isbn`),
  CONSTRAINT `1` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE,
  CONSTRAINT `2` FOREIGN KEY (`isbn`) REFERENCES `libros` (`isbn`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`cantidad` > 0),
  CONSTRAINT `CONSTRAINT_2` CHECK (`precio_base` > 0),
  CONSTRAINT `CONSTRAINT_3` CHECK (`porcentaje_descuento` between 0 and 90),
  CONSTRAINT `CONSTRAINT_4` CHECK (`impuesto_iva` in (5,19))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.pedidos
CREATE TABLE IF NOT EXISTS `pedidos` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `fecha` datetime NOT NULL,
  `correo_cliente` varchar(150) NOT NULL,
  `subtotal` decimal(15,2) NOT NULL,
  `impuestos` decimal(15,2) NOT NULL,
  `descuento_cliente` decimal(15,2) NOT NULL,
  `total` decimal(15,2) NOT NULL,
  `metodo_pago` enum('EFECTIVO','TARJETA_CREDITO','TARJETA_DEBITO','PSE') NOT NULL,
  PRIMARY KEY (`id`),
  KEY `correo_cliente` (`correo_cliente`),
  CONSTRAINT `1` FOREIGN KEY (`correo_cliente`) REFERENCES `clientes` (`correo_electronico`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`subtotal` >= 0 and `impuestos` >= 0 and `descuento_cliente` >= 0 and `total` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.recibos
CREATE TABLE IF NOT EXISTS `recibos` (
  `pedido_id` bigint(20) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `contenido` text NOT NULL,
  PRIMARY KEY (`pedido_id`),
  CONSTRAINT `1` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.registro_operaciones
CREATE TABLE IF NOT EXISTS `registro_operaciones` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `nivel` varchar(20) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `operacion` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

-- Volcando estructura para tabla tienda_virtual_libros.resenas
CREATE TABLE IF NOT EXISTS `resenas` (
  `isbn` varchar(25) NOT NULL,
  `correo_cliente` varchar(150) NOT NULL,
  `calificacion` tinyint(3) unsigned NOT NULL,
  `comentario` text DEFAULT NULL,
  `fecha` datetime NOT NULL,
  PRIMARY KEY (`isbn`,`correo_cliente`),
  KEY `correo_cliente` (`correo_cliente`),
  CONSTRAINT `1` FOREIGN KEY (`isbn`) REFERENCES `libros` (`isbn`) ON DELETE CASCADE,
  CONSTRAINT `2` FOREIGN KEY (`correo_cliente`) REFERENCES `clientes` (`correo_electronico`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`calificacion` between 1 and 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- La exportación de datos fue deseleccionada.

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
