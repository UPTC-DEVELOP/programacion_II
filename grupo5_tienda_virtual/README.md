# Tienda Virtual de Libros

Aplicación de escritorio en Java (Swing) para la gestión de una tienda virtual de libros.

Proyecto académico — Programación II, 2026-II.

## Integrantes — Grupo 5

- Juan Pablo Barrero
- Cristhian Camilo Peña
- Liz Alejandra Rojas

## Descripción

Permite administrar el catálogo de libros y los clientes, gestionar un carrito de
compras y registrar las compras con su recibo.

## Arquitectura (Maven + principios SOLID)

Proyecto Maven (`pom.xml`) organizado en capas dentro de `src/main/java`:

- `persistencia` — contratos y repositorios: la interfaz `IRepositorio<T>` y sus
  implementaciones en archivo plano, JSON (librería Gson, importada desde el
  `pom.xml`) y base de datos SQLite, por módulo (`RepositorioClientes*`,
  `RepositorioLibros*`, `RepositorioCompras*`).
- `config` — `ProjectConfig`: único lugar donde se decide qué repositorio usa
  cada módulo.
- `service` — interfaces de la lógica de negocio: `IServicioClientes`,
  `IServicioLibros` e `IServicioCompras` (más `ResultadoCompra`).
- `controller` — la lógica concreta (`ControladorCliente`, `ControladorLibro`,
  `ControladorCompras`): implementa las interfaces de `service` y recibe el
  repositorio por inyección de dependencias.
- `model` — clases de datos del dominio (sin depender de la interfaz gráfica ni
  del disco).
- `view` — interfaz gráfica (Swing): depende **solo** de las interfaces de
  `service`, nunca de las implementaciones. `Eventos` es la clase base con
  utilidades comunes de la interfaz.

Principios aplicados:

- **SRP:** cada clase hace una sola cosa: el modelo solo modela datos, el
  repositorio solo persiste y el controlador solo decide.
- **OCP:** la lógica puede cambiar o crecer sin tocar las ventanas.
- **LSP:** `ClienteRegular` y `ClientePremium` se usan indistintamente.
- **ISP:** interfaces pequeñas y específicas (`IServicioClientes`,
  `IServicioLibros`, `IServicioCompras`).
- **DIP:** las ventanas dependen de `service.*` y los controladores de
  `persistencia.IRepositorio`, jamás de una clase concreta.

## Módulos

| Módulo | Responsable | Clases |
|--------|-------------|--------|
| Libros | Cristhian Camilo Peña | `Libro`, `FormatoLibro` |
| Clientes | Juan Pablo Barrero | `Cliente`, `ClienteRegular`, `ClientePremium` |
| Compras | Liz Alejandra Rojas | `CarritoCompras`, `Compra`, `ItemCompra`, `MetodoPago` |

## Persistencia

Los datos no viven en memoria: se guardan y se leen desde archivo plano, JSON
(librería Gson importada con Maven) o base de datos SQLite. Cada módulo usa
**una sola** opción a la vez, elegida en `config/ProjectConfig.java`:

| Módulo | Archivo plano | JSON | Base de datos | Valor por defecto |
|--------|---------------|------|---------------|-------------------|
| Clientes | `datos/clientes.txt` | `datos/clientes.json` (incluye el tipo Regular/Premium) | `datos/tienda.db` | Archivo plano |
| Libros | `datos/libros.txt` | `datos/libros.json` (inventario de libros) | `datos/tienda.db` | JSON |
| Compras | `datos/compras.txt` | `datos/compras.json` | `datos/tienda.db` | Base de datos |

Para cambiar la persistencia de un módulo se modifica **una sola línea** en
`ProjectConfig`. Por ejemplo, para pasar Compras de base de datos a JSON:

```java
public static IRepositorio<Compra> compras() {
    return comprasJson();   // antes: return comprasBD();
}
```

No se toca ninguna ventana ni ningún controlador.

La carpeta `datos/` se crea automáticamente al ejecutar y está ignorada por Git;
borrarla reinicia los datos de demostración.

El carrito de cada cliente se guarda en `datos/carritos/<correo>.json`.
El recibo muestra subtotal, IVA, descuento Premium y total.
Un libro con ventas asociadas no se puede eliminar.


## Requisitos

- Java 21.
- Maven (el proyecto se compila con `mvn compile`).

## Compilación y ejecución

```bash
mvn compile
```

Desde Eclipse: importar el proyecto y ejecutar
`src/main/java/view/Main.java` (clic derecho > Run As > Java Application).

Si no hay datos, `Main` crea el cliente Premium `juan@uptc.edu.co` / `1234` y
tres libros de demostración.

## Pruebas

Pruebas automáticas (JUnit 5):

```bash
mvn test
```

Son 16 pruebas:

| Clase | Pruebas | Contenido |
|---|---:|---|
| `FlujosPersistenciaTest` | 7 | compra persistente, fallo de guardado, libro con ventas, carrito JSON, validaciones, stock y descuento |
| `ReglasNegocioTest` | 6 | stock insuficiente, descuento Premium, compra inválida, duplicados, eliminación e inventario |
| `CrudCompletoTest` | 3 | CRUD completo de Clientes, Libros y Compras |

También se pueden ejecutar una por una:

```bash
mvn -Dtest=FlujosPersistenciaTest#carritoSePersisteEnJson test
```

## Base de datos

- Esquema: `sql/schema.sql` (tablas `clientes`, `libros`, `compras`, `detalle_compra`).
- Datos de demostración: `sql/seed.sql` (idempotente).

```bash
sqlite3 datos/tienda.db < sql/schema.sql
sqlite3 datos/tienda.db < sql/seed.sql
```

## Evidencias

- Índice: `docs/evidencias/README.md`
- Capturas del recorrido: `docs/evidencias/app/`
- Capturas por operación CRUD: `docs/evidencias/crud/`
- Logs de pruebas: `docs/evidencias/pruebas/`

## Clonar y ejecutar

```bash
git clone -b feature/grupo5 https://github.com/UPTC-DEVELOP/programacion_II.git
cd programacion_II/grupo5_tienda_virtual
mvn clean test
mvn compile
```

Para abrir la aplicación, ejecutar `src/main/java/view/Main.java` desde Eclipse
o desde la línea de comandos con las dependencias de Maven en el classpath.

Si la carpeta `datos/` está vacía, `Main` crea el cliente `juan@uptc.edu.co`
(contraseña `1234`) y tres libros de demostración.

## Estructura

```
pom.xml
src/main/java/
  config/         ProjectConfig
  persistencia/   IRepositorio y repositorios (plano, JSON, BD) por módulo
  service/        IServicioClientes, IServicioLibros, IServicioCompras, ResultadoCompra
  controller/     ControladorCliente, ControladorLibro, ControladorCompras
  model/          Cliente, Libro, Compra, CarritoCompras, ...
  view/           Main, Eventos, VentanaLogin, VentanaRegistroCliente, ...
diseno/
prototipos/
docs/             guías, tareas y pruebas
datos/            (generada en runtime: clientes, libros, compras y tienda.db)
```
