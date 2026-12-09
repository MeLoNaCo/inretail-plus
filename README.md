# Proyecto: Sistema de Súper y Farmacia con Retiro en Tienda InRetail+

## Integrantes

- Cabanillas Romero, Erick (U22233099)
- Garay Llaja, Leonardo Luis (U23324618)
- Magariño Raymondi, Kevin Sebastián (U21315770)
- Ortiz Gonzales, Derek Valentin (U22209547)
- Vivanco Mercado, Jose Maria Joel (U23257537)

## Descripción

**InRetail+** es un sistema web de venta online de supermercado y farmacia. Permitirá a los clientes consultar productos, gestionar un carrito y realizar compras con retiro en tienda; además, contará con un panel administrativo para controlar productos, ventas, usuarios, tiendas y stock por tienda.

## Objetivo

Desarrollar una plataforma web responsive que centralice la venta online de productos de supermercado y farmacia, con stock por tienda y retiro en tienda.

## Tecnologías

- HTML5
- CSS3
- Bootstrap
- Java
- Spring Boot
- Thymeleaf

## Estado actual

El proyecto se encuentra implementado con **Spring Boot, Thymeleaf, JPA, Spring Security y H2**. Incluye catálogo, carrito, checkout con modalidad **retiro express / domicilio**, reserva con descuento de stock por tienda, código de retiro simulado de 6 dígitos, seguimiento de pedidos para el cliente, panel administrativo de pedidos (filtros por estado y tienda, y avance **Recibido → Listo → Entregado** desde la tabla), tiendas y stock por tienda.

## Ejecución

Ejecutar `.\mvnw.cmd spring-boot:run` y abrir `http://localhost:8086`. La base H2 en memoria se reinicia en cada arranque y carga los datos de ejemplo desde `data.sql`.


## Avance 1: Diseño e interfaces frontend
En este primer avance se incluye el diseño y la implementación de las interfaces frontend:
* Documentación inicial del proyecto (Puntos 5.1 al 5.6).
* Interfaces estáticas desarrolladas en **HTML5, CSS3 y Bootstrap**.
* Vistas implementadas: Login, Registro, Página Principal (Home), Contacto y Publicidad.

## Arquitectura

El proyecto se desarrollará como un **monorepo**. El frontend estará integrado dentro de la aplicación **Spring Boot**, con la siguiente distribución:

- **Backend:** Java y Spring Boot.
- **Frontend:** HTML5, CSS3 y Bootstrap.
- **Vistas:** Thymeleaf, dentro de la aplicación Spring Boot.
- **Recursos estáticos:** hojas de estilos, JavaScript e imágenes gestionados por Spring Boot.

## Estructura de carpetas

### Avance 1: estructura actual

En este avance, las interfaces se mantienen en la raíz para poder abrir directamente `index.html`:

```text
Proyecto---Marcos-de-desarrollo-web/
├── index.html                 # Landing principal
├── html/
│   ├── login.html             # Inicio de sesión
│   ├── registro.html          # Registro de usuarios
│   ├── catalogo.html          # Listado, búsqueda y filtros de productos
│   ├── producto-detalle.html  # Información de un producto
│   ├── carrito.html           # Productos seleccionados para comprar
│   ├── checkout.html          # Confirmación y datos del pedido
│   ├── pago-resultado.html    # Resultado del proceso de pago
│   ├── admin/
│   │   ├── dashboard.html     # Resumen del panel administrativo
│   │   ├── productos.html     # CRUD visual de productos
│   │   ├── ventas.html        # Consulta de ventas totales
│   │   ├── clientes.html      # Consulta de usuarios activos
│   │   └── reportes.html      # Reporte y control de stock
│   └── error/
│       ├── 404.html           # Página para recursos no encontrados
│       └── 500.html           # Página para errores internos
├── css/
│   └── estilos.css            # Estilos propios
└── README.md
```

### Siguientes avances: estructura Spring Boot

Cuando se integre Spring Boot, la estructura objetivo del monorepo será la siguiente:

```text
Proyecto---Marcos-de-desarrollo-web/
├── src/
│   └── main/
│       ├── java/                         # Siguientes avances: backend Spring Boot
│       │   └── com/inretailplus/
│       │       ├── InRetail+Application.java
│       │       ├── controlador/
│       │       ├── servicios/
│       │       ├── repositorio/
│       │       ├── entidad/
│       │       └── dto/
│       └── resources/                    # Siguientes avances: vistas y recursos Spring Boot
│           ├── templates/
│           │   ├── index.html             # Landing principal
│           │   ├── login.html             # Inicio de sesión
│           │   ├── registro.html          # Registro de usuarios
│           │   ├── catalogo.html          # Listado, búsqueda y filtros de productos
│           │   ├── producto-detalle.html  # Información de un producto
│           │   ├── carrito.html           # Productos seleccionados para comprar
│           │   ├── checkout.html          # Confirmación y datos del pedido
│           │   ├── pago-resultado.html    # Resultado del proceso de pago
│           │   ├── fragments/             # Componentes Thymeleaf reutilizables
│           │   │   ├── header.html        # Metadatos y recursos comunes
│           │   │   ├── navbar.html        # Barra de navegación
│           │   │   └── footer.html        # Pie de página
│           │   ├── admin/
│           │   │   ├── dashboard.html     # Resumen del panel administrativo
│           │   │   ├── productos.html     # CRUD de productos
│           │   │   ├── ventas.html        # Consulta de ventas totales
│           │   │   ├── usuarios.html      # Consulta de usuarios activos
│           │   │   └── reporte-stock.html  # Reporte y control de stock
│           │   └── error/
│           │       ├── 404.html            # Página para recursos no encontrados
│           │       └── 500.html            # Página para errores internos del servidor
│           ├── static/
│           │   ├── css/                   # Hojas de estilos propias
│           │   ├── js/                    # JavaScript del frontend
│           │   └── img/                   # Imágenes y recursos visuales
│           └── application.properties
├── pom.xml                               # Siguientes avances: configuración Spring Boot
└── README.md
```

### Distribución por avances

- **Avance 1:** diseño e implementación de todas las interfaces frontend en HTML5, CSS3 y Bootstrap, organizadas en `html/` y `css/`.
- **Siguientes avances:** migración de las vistas a `resources/templates`, integración funcional con Spring Boot y Thymeleaf, además de controladores, servicios, repositorios, entidades y funcionalidades del sistema.

## Próximos avances

- Integración del frontend con la estructura de Spring Boot.
- Integración de vistas con Thymeleaf.
- Implementación del catálogo y la gestión de productos.
- Implementación del carrito, checkout y flujo de pago.
- Desarrollo del panel administrativo.
- Conexión con la persistencia de datos.

## Requisitos funcionales

| ID | Requisito | Descripción |
|---|---|---|
| RF-01 | Registro de usuarios | El sistema permitirá crear una cuenta de usuario. |
| RF-02 | Inicio de sesión | El sistema permitirá iniciar sesión con las credenciales registradas. |
| RF-03 | Cierre de sesión | El usuario podrá cerrar su sesión de forma segura. |
| RF-04 | Visualización del catálogo | El cliente podrá consultar los productos disponibles. |
| RF-05 | Búsqueda de productos | El cliente podrá buscar productos por su nombre o información relacionada. |
| RF-06 | Filtrado de productos | El cliente podrá filtrar productos según sus categorías. |
| RF-07 | Detalle de producto | El sistema mostrará la información detallada de cada producto. |
| RF-08 | Categoría del producto | Cada producto pertenecerá exclusivamente a una categoría. |
| RF-09 | Recomendación de productos | El sistema recomendará productos relacionados con la categoría consultada. |
| RF-10 | Agregar al carrito | El cliente podrá agregar productos al carrito de compra. |
| RF-11 | Quitar del carrito | El cliente podrá quitar productos del carrito. |
| RF-12 | Actualizar cantidades | El cliente podrá modificar las cantidades de los productos del carrito. |
| RF-13 | Resumen de compra | El sistema mostrará el resumen de productos, cantidades y total. |
| RF-14 | Proceso de pago | El sistema dirigirá al cliente al proceso de pago. |
| RF-15 | Confirmación del pedido | El sistema mostrará el resultado del pago y la confirmación del pedido. |
| RF-16 | Dashboard administrativo | El administrador podrá consultar un resumen de la operación de la tienda. |
| RF-17 | CRUD de productos | El administrador podrá crear, consultar, actualizar y eliminar productos. |
| RF-18 | Consulta de ventas | El administrador podrá consultar las ventas totales. |
| RF-19 | Consulta de usuarios | El administrador podrá consultar los usuarios activos. |
| RF-20 | Reporte de stock | El administrador podrá consultar y controlar el stock de productos. |


## Reglas de negocio

| ID | Regla |
|---|---|
| RN-01 | Solo los clientes con un pedido no cancelado que incluya el producto pueden registrar una reseña. |
| RN-02 | Cada usuario puede tener una sola reseña por producto. |
| RN-03 | El descuento VIP es 5% (vip1), 10% (vip2) y 15% (vip3). |
| RN-04 | El envío es gratis en compras mayores a S/ 200 y solo aplica a la modalidad DOMICILIO. |
| RN-05 | Todo pedido nuevo nace en estado RECIBIDO y cuenta como pagado para reportes, membresía VIP y compra verificada. |
| RN-06 | El stock por tienda nunca puede ser negativo. |
| RN-07 | Un pedido solo puede modificarse o cancelarse mientras está en estado RECIBIDO; al hacerlo se repone o ajusta el stock de la tienda. |
| RN-08 | Un pedido solo puede reservarse en una tienda que tenga stock suficiente de todos los productos del carrito. |

## Notas

- Un producto puede tener exclusivamente una categoría.
- Incluir 20 funcionalidades.
- El sistema debe ser responsive.
