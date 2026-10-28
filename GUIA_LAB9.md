# EventiaWeb – Laboratorio 9 (Blazor + Bootstrap)

Proyecto único Blazor Web App (.NET 10) con **solo la capa de presentación**, como pide el Lab 9:

- Pantallas para los requerimientos funcionales de la Tarea Académica.
- Navegación funcional entre todas las pantallas.
- Sin lógica de negocio, sin base de datos y sin servicios web: los formularios muestran sus campos y botones,
  y al guardar solo muestran un mensaje. Los datos son de ejemplo (`Data/DatosDemo.cs`).
- El backend sigue siendo el proyecto Java; en los siguientes laboratorios Blazor consumirá sus servicios web.

## Cómo ejecutar
Abrir `EventiaWeb.slnx` en Visual Studio con el SDK de .NET 10 y ejecutar con el perfil **https**.

## Ingreso (como el proyecto de referencia)
1. `/` muestra **"Seleccione su tipo de usuario"**: Asistente, Organizador, Autoridad y Administración.
2. Cada tarjeta abre su **login por rol** (`/login/organizador`, etc.) con el color del rol.
3. **Iniciar sesión** entra con la cuenta de demostración de ese rol (no valida credenciales):

| Persona | Rol | Color |
|---|---|---|
| Astrid Serna (20210958) | Asistente | Celeste |
| Luciana Pastor (20220401) | Organizador | Ámbar |
| Valentino Ramírez (20212601) | Autoridad | Morado |
| Jorge Paredes (20050123) | Administrador | Verde |

Para cambiar de cuenta sin volver al inicio: clic en tu nombre (arriba a la derecha) → *Cambiar de cuenta*.

## Convenciones tomadas de clase (SisPedProg)
- Bootstrap 5.3.8, letra `Segoe UI, Arial`, variables `--app-primary`, `--app-background`, `--app-text`, `--app-muted`, `--app-border`.
- Rutas `entidad/acción`: `eventos/listar`, `solicitudes/registrar`, `espacios/editar/{id}`… (todas en `Data/Rutas.cs`).
- Encabezado de página con texto en mayúsculas + título + descripción; inicio con tarjetas "Abrir opción →".
- Búsquedas: tarjeta de filtros con **Buscar** y **Limpiar filtro**, "Resultados: N", alerta azul si no hay resultados.
- Grillas `table-striped table-hover` con `caption` y columna Acciones.
- Mensajes `alert-success` al registrar (como `RegistrarCliente`).
- Modelo de formulario con `DataAnnotations` (`Models/SolicitudFormulario.cs`, como `PedidoFormulario`).
- Code-behind `.razor.cs` en las páginas con más lógica de pantalla (como `Login.razor.cs` y `NuevoPedido.razor.cs`).

## Tomado del proyecto de referencia (PazCitas)
- Pantalla de tipo de usuario, login partido con panel de color, color por rol.
- Barra superior con "¡Hola, …! Bienvenido/a de nuevo." y el usuario a la derecha.
- Botones de acción cuadrados: 🟩 editar · 🟥 eliminar · 🟦 ver (más botones grises para otras acciones).
- Reserva **paso a paso** con *Atrás* y *Confirmar y registrar*.
- Correo de confirmación con "¡Solicitud registrada!", "Estimado/a…" y la lista de detalles.

## Estructura
```
EventiaWeb/
├─ Data/DatosDemo.cs          Datos de ejemplo
├─ Data/Rutas.cs              Todas las rutas (entidad/acción)
├─ Models/                    Modelos de vista y SolicitudFormulario
├─ Services/SesionUsuario.cs  Cuenta y rol conectados en la demo
├─ Components/Layout/         MainLayout (menú + barra), LoginLayout, NavMenu
├─ Components/Shared/         PageHeader, AccionesFila, Paginacion, EstadoBadge, ModalConfirmacion, Pasos…
└─ Components/Pages/
   ├─ Autenticacion/   SeleccionUsuario, Login (+ .razor.cs)
   ├─ Eventos/         ListarEventos (+ .cs), VerEvento, ReprogramarEvento
   ├─ Inscripciones/   ListarInscripciones, RegistrarInscripcion, RegistrarEncuesta
   ├─ Solicitudes/     ListarSolicitudes, RegistrarSolicitud, SeguimientoSolicitud (+ .cs), ComprobanteSolicitud
   ├─ Ponentes/        ListarPonentes
   ├─ Espacios/        BuscarEspacios (+ .cs)
   ├─ Aprobaciones/    ListarAprobacionesAutoridad, ListarAprobacionesAdministrador, EvaluarSolicitud (+ .cs)
   ├─ Administracion/  PanelControl, ListarEspacios, RegistrarEspacio
   ├─ Actas/           ListarActas, RegistrarActaRecepcion, RegistrarActaSalida, VerActa
   ├─ Usuarios/        ListarUsuarios, RegistrarUsuario
   └─ Notificaciones/  ListarNotificaciones
```

## Pantallas por requerimiento
| Req. | Pantalla | Ruta |
|---|---|---|
| RF-01 | Tipo de usuario y login por rol | `/`, `/login/{rol}` |
| RF-02, RF-06, RF-19.1 | Buscar espacios (disponible / ocupado / lista de espera) | `/espacios/buscar` |
| RF-03, RF-10 | Reserva paso a paso | `/solicitudes/registrar` |
| RF-04 | Detalle del evento | `/eventos/ver/{id}` |
| RF-05, RF-07 | Catálogo con filtros y vista de lista | `/eventos/listar` |
| RF-09, RF-18 | Panel de control y cancelación con motivo | `/panel/ver` |
| RF-10, RF-12 | Seguimiento de la solicitud | `/solicitudes/seguimiento/{id}` |
| RF-11, RF-19.2 | Aprobaciones por prioridad / Evaluar | `/aprobaciones/administrador/listar`, `/aprobaciones/evaluar/{id}` |
| RF-12, RF-13, RF-19.3 | Notificaciones | `/notificaciones/listar` |
| RF-14 | Reprogramar evento | `/eventos/reprogramar/{id}` |
| RF-15 | Recordatorio 24 h al inscribirse | `/inscripciones/registrar/{id}` |
| RF-16 | Encuesta de satisfacción | `/encuestas/registrar/{id}` |
| RF-17 | Ponentes | `/ponentes/listar/{id}` |
| RF-20 | Correo de confirmación | `/solicitudes/comprobante/{id}` |
| RF-21, RF-22 | Actas de entrega (recepción) y devolución (salida) | `/actas/listar`, `/actas/recepcion/registrar/{id}`, `/actas/salida/registrar/{id}`, `/actas/ver/{id}` |
| — | Visto bueno de autoridad | `/aprobaciones/autoridad/listar` |
| — | Gestión de espacios y de usuarios (roles) | `/espacios/listar`, `/usuarios/listar` |

RF-08 (reportes) no se incluye todavía: se verá en clase más adelante.

## Recorrido sugerido para la presentación
1. **Luciana (Organizador)** → Reservar espacio → busca el 20/11/2026 a las 15:00 → *Unirme a la lista de espera* en un espacio ocupado
   o *Solicitar reserva* en uno libre → pasos 1, 2 y 3 → Confirmar y registrar → Ver comprobante.
2. **Valentino (Autoridad)** → Visto bueno → Evaluar *Taller de Python* → Aprobar o Rechazar (el rechazo exige motivo).
3. **Jorge (Administrador)** → Aprobaciones → Evaluar *Hackatón Smart Campus* (conflicto de horario) → Panel de control.
4. **Astrid (Asistente)** → Eventos → Buscar → Detalle → Inscribirme (marcar requisitos) → Mis inscripciones → Encuesta.
5. **Luciana** → Mis eventos → 🟦 ver seguimiento de cada solicitud.
6. **Jorge (Administrador) / Luciana (Organizador)** → Actas de espacios → Registrar entrega de espacio (Acta de Entrada) → Registrar devolución al finalizar (Acta de Salida con verificación de inventario, calificación 0-5 y visto bueno) → Ver e imprimir Constancia Oficial.

## Pendientes en el informe
- Agregar el actor **Autoridad** al catálogo y los RF para el *visto bueno* y *actas de entrega/salida*.
- Las entidades Java de inventario, oficinas, direcciones, bloqueos y auditoría se integran en los siguientes laboratorios.
