# MenuGo

Aplicación Android para consultar el menú, gestionar pedidos para retiro y localizar sucursales de una cadena de comida rápida.

## Integrantes

- Bryan Matamoros — GitHub: @Bradza88
- Kristal García — GitHub: @Krily0Angel

## Idea del proyecto

MenuGo permitirá consultar productos de una sola cadena de comida rápida, buscar y filtrar el menú, revisar los detalles de cada producto y agregarlos a un carrito. El cliente podrá seleccionar una sucursal en un mapa y confirmar su pedido para retirarlo.

La aplicación también contará con un área de administración para crear, consultar, editar y eliminar productos del menú, incluyendo sus imágenes.

## Objetivo

Facilitar la consulta del menú y la preparación de pedidos para retiro, y permitir la administración del catálogo de productos.

## Usuarios

- **Cliente:** consulta el menú, filtra productos, utiliza el carrito y selecciona una sucursal.
- **Administrador:** administra los productos del menú y sus imágenes.

## Funcionalidades previstas

### CRUD de productos

El administrador podrá crear, consultar, actualizar y eliminar productos. Cada producto tendrá nombre, descripción, precio, categoría e imagen. La eliminación solicitará confirmación.

### Lista con filtros personalizados

El cliente podrá buscar productos por nombre y combinar filtros por categoría, rango de precio y productos en promoción. También podrá limpiar los filtros aplicados.

### Cámara o galería

Al crear o editar un producto, el administrador podrá tomar una fotografía con la cámara o seleccionar una imagen de la galería.

### Diálogos

Se utilizarán diálogos para confirmar pedidos y eliminaciones de productos. La aplicación mostrará mensajes claros cuando falten datos o una operación no pueda completarse.

### Mapa de sucursales

El cliente podrá visualizar las sucursales en un mapa, consultar su nombre y dirección y seleccionar dónde retirará el pedido.

### Carrito

El cliente podrá revisar los productos seleccionados, modificar cantidades, quitar productos y consultar el total antes de confirmar.

## Alcance inicial

El proyecto contempla el catálogo de productos, su administración, el carrito y la selección de una sucursal para retiro. No incluye pagos en línea ni entregas a domicilio.

## Tecnologías previstas

- Lenguaje: Kotlin.
- Entorno de desarrollo: Android Studio.
- Control de versiones: Git y GitHub.

## Pantallas previstas

1. Inicio con categorías y acceso al menú.
2. Lista de productos con búsqueda y filtros.
3. Detalle de producto.
4. Carrito y resumen del pedido.
5. Mapa y selección de sucursal.
6. Administración de productos.
7. Formulario para agregar o editar un producto.
8. Diálogos de confirmación de pedido y eliminación.

## Criterios de experiencia de usuario

- Navegación consistente y botones con nombres claros.
- Precios y total visibles antes de confirmar el pedido.
- Campos identificados y mensajes de validación comprensibles.

- Confirmación antes de eliminar productos o enviar pedidos.
- Textos legibles, buen contraste y controles fáciles de presionar.
- Mensajes para listas vacías, búsquedas sin resultados y permisos de cámara denegados.

- ## Mockups de la aplicación

Los diseños muestran las diez pantallas previstas para MenuGo.
Los productos, las sucursales y el mapa contienen datos ilustrativos.

## Descripción de las pantallas

### 01 Inicio

![Inicio](<mockups/Captura de pantalla 2026-10-15 172635.png>)

Propósito: Punto de entrada del cliente. Muestra la marca, la sucursal predeterminada y la oferta destacada.
Acciones disponibles: Buscar productos, entrar a una categoría (Hamburguesas, Bebidas, Postres), ver la promoción del día (Combo Doble Queso, CRC 4.200), cambiar la sucursal predeterminada (MenuGo Centro), abrir el modo Admin con el botón superior.

### 02 Menú

![Menú](<mockups/Captura de pantalla 2026-10-15 172644.png>)

Propósito: Lista de 12 productos con imagen, descripción corta y precio.
Acciones disponibles: Buscar por nombre, abrir Filtros (0), pulsar Ver producto en cada tarjeta

### 03 Filtros

![Filtros](<mockups/Captura de pantalla 2026-10-15 172839.png>)

Propósito:Acotar el catálogo.
Acciones disponibles: Elegir categoría (botones de opción), definir precio mínimo y máximo, activar “Solo promociones” (casilla), Aplicar Filtros, Limpiar Filtros, Cancelar o cerrar con [X].

### 04 Detalle de producto

![Detalle de producto](<mockups/Captura de pantalla 2026-10-15 173317.png>)

Propósito: Mostrar la Hamburguesa Clásica (CRC 3.000) con descripción, categoría y nota de pago.
Acciones disponibles: Ajustar cantidad con − / +, ver el subtotal (2 uds. = CRC 6.000), Agregar al Carrito, cerrar con X.

### 05 Carrito

![Carrito](<mockups/Captura de pantalla 2026-10-15 173327.png>)

Propósito: Revisar el pedido antes de confirmarlo.
Acciones disponibles: Cambiar cantidad, [Quitar], Elegir sucursal, ver el desglose (subtotal, pago al retirar, modalidad, total) y pulsar Revisar Pedido.

### 06 Sucursales

![Sucursales](<mockups/Captura de pantalla 2026-10-15 173354.png>)

Propósito: Consultar y elegir dónde retirar.
Acciones disponibles: Ver el mapa ilustrativo con marcadores A y B, ver dirección y horario de cada sede, Seleccionar Sucursal. Centro aparece como “Activa”.

### 07 Administración

![Administración](<mockups/Captura de pantalla 2026-10-15 173407.png>)

Propósito: Gestión del catálogo (modo admin).
Acciones disponibles: Buscar en el inventario, + Agregar, Editar y Eliminar por producto, Volver a App Cliente.

### 08 Agregar o editar producto

![Formulario de producto](<mockups/Captura de pantalla 2026-10-15 173422.png>)

Propósito: Formulario de alta y edición.
Acciones disponibles: Tomar foto, Abrir galería, completar nombre, descripción, precio y categoría, Guardar Cambios, Cancelar.

### 09 Confirmación del pedido

![Confirmación del pedido](<mockups/Captura de pantalla 2026-10-15 173448.png>)

Propósito: Último paso antes de enviar el pedido.
Acciones disponibles: Revisar productos, monto, sucursal y modalidad, leer el aviso de pago al retirar, Confirmar Pedido o Volver al Carrito.

### 10 Confirmación de eliminación

![Confirmación de eliminación](<mockups/Captura de pantalla 2026-10-15 173506.png>)

Propósito: Confirmar el borrado de un producto (Hamburguesa BBQ Bacon, CRC 3.800).
Acciones disponibles: Leer la advertencia de irreversibilidad, Eliminar Producto o Cancelar y Volver.

## Cumplimiento de funcionalidades

Funcionalidad: CRUD: Crear
Pantallas que la cubren: 07 (+ Agregar) → 08
Observaciones: Formulario vacío para producto nuevo.

Funcionalidad: CRUD: Leer
Pantallas que la cubren: 02 y 07 (listados), 04 (detalle)
Observaciones: Cliente y administrador tienen su propia vista.

Funcionalidad: CRUD: Actualizar
Pantallas que la cubren: 07 (Editar) → 08
Observaciones: La pantalla 08 sirve para crear y editar, y se muestra con datos de la Hamburguesa Clásica.

Funcionalidad: CRUD: Eliminar
Pantallas que la cubren: 07 (Eliminar) → 10
Observaciones: Pasa siempre por diálogo de confirmación.

Funcionalidad: Filtros
Pantallas que la cubren: 02 (botón Filtros) y 03
Observaciones: Categoría, rango de precio y solo promociones.

Funcionalidad: Cámara o galería
Pantallas que la cubren: 08
Observaciones: Botones Tomar foto y Abrir galería.

Funcionalidad: Dialog
Pantallas que la cubren: 09 y 10
Observaciones: Ambos son modales sobre contenido atenuado.

Funcionalidad: Mapa
Pantallas que la cubren: 06
Observaciones: Mapa ilustrativo con marcadores A y B.

## Decisiones de UX

Navegación
-Barra inferior fija con cuatro destinos: [Inicio], [Menú], [Carrito], [Sucursales]. La pestaña activa se marca con subrayado y negrita.
-Cada pantalla lleva una etiqueta numerada en la franja oscura inferior (01 INICIO, 02 MENÚ…), útil para documentar el flujo.
-Las pantallas secundarias (03, 04, 08) se cierran con [X]. Los diálogos ofrecen una salida explícita.
-El modo administrador se distingue con el rótulo “MODO ADMIN” en la barra de estado y una ruta de regreso (“Volver a App Cliente”).
-La sucursal predeterminada es visible desde Inicio y Carrito, con acceso directo para cambiarla.

Etiquetas y mensajes
-Los botones usan verbos claros: Aplicar, Limpiar, Agregar al Carrito, Revisar Pedido, Confirmar Pedido.
-La jerarquía visual distingue la acción principal (fondo oscuro) de la secundaria (gris).
-El precio total aparece en el botón “Agregar al Carrito (CRC 6.000)” y en “Total a Pagar en Caja”.
-La modalidad de pago se repite en tres puntos: nota en el detalle (04), resumen del carrito (05) y aviso del diálogo (09).

Validación de campos
-En el formulario 08, los campos obligatorios llevan asterisco () y la leyenda “ Campos obligatorios” en el pie.
-Los diseños no muestran estados de error ni reglas de validación.

Confirmaciones
-Enviar pedido: el diálogo 09 resume el pedido y avisa que el tiempo de retiro se confirma en caja.
-Eliminar: el diálogo 10 muestra el nombre y precio del producto, advierte que la acción es irreversible y afecta a todas las sucursales, y ofrece cancelar.

---

## Persistencia de datos con Room

### Funcionalidades completadas

- Consulta de productos y filtros por nombre, categoría, precio y promociones.
- Administración de productos mediante operaciones de creación, consulta, edición y eliminación.
- Diálogos de confirmación para actualizaciones y eliminaciones.
- Carrito de compras con modificación de cantidades, subtotales y total.
- Selección de sucursal para retirar el pedido.
- Recursos de interfaz disponibles en inglés y español.

### Implementación de base de datos

MenuGo utiliza Room como mecanismo de persistencia local para almacenar productos, sucursales, artículos del carrito, pedidos y detalles de pedidos.

Los datos se conservan después de cerrar y volver a abrir la aplicación. Los productos y las sucursales de ejemplo se insertan cuando la base de datos se crea por primera vez.

La implementación está organizada de la siguiente manera:

- domain/model: contiene los modelos de datos de la aplicación.
- domain/repository: contiene la interfaz MenuGoRepository.
- data/local: contiene las entidades, los DAO, AppDatabase, DatabaseSeed y MenuGoRoomRepository.

Los ViewModels y las actividades utilizan corrutinas para consultar y guardar información de forma asíncrona.

### Funcionalidades pendientes

- **Confirmación de pedidos:** falta conectar el botón Review order con el diálogo de confirmación y realizar la creación del pedido desde la interfaz. Las operaciones de pedidos del repositorio ya están implementadas y probadas.
- **Cámara:** actualmente existe el botón en el formulario de productos, pero todavía no permite tomar ni guardar fotografías.
- **Galería:** actualmente existe el botón, pero todavía no permite seleccionar ni guardar imágenes.
- **Mapa:** la pantalla de sucursales utiliza un mapa ilustrativo, no un mapa interactivo con ubicaciones reales.

La selección realizada en la pantalla de sucursales se mantiene en su ViewModel. La sucursal que se utilizará para el pedido se selecciona desde el carrito.

### Video demostrativo

**Demostración de la app funcional**

Enlace: https://drive.google.com/file/d/1dq7m5P26-dusreZOLD1LaTnYJYQAcCHD/view?usp=sharing
