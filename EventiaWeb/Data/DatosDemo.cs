using EventiaWeb.Models;

namespace EventiaWeb.Data;

// =====================================================================
// DATOS DE EJEMPLO (solo presentación - Laboratorio 9)
// Listas estáticas para que las pantallas muestren contenido realista.
// No hay conexión a base de datos ni a servicios web. En los siguientes
// laboratorios esta clase será reemplazada por clientes de los servicios
// web publicados por el backend Java.
// =====================================================================
public static class DatosDemo
{
    public static readonly string[] Facultades =
    {
        "Ciencias e Ingeniería", "Letras y Ciencias Humanas", "Gestión y Alta Dirección",
        "Arte y Diseño", "Derecho", "Ciencias Sociales", "Arquitectura y Urbanismo"
    };

    public static readonly string[] TiposEvento = { "TALLER", "CHARLA", "CONGRESO", "FERIA", "HACKATON" };
    public static readonly string[] Modalidades = { "PRESENCIAL", "HIBRIDO", "VIRTUAL" };
    // RF-03: la tipología debe coincidir exactamente con el catálogo de requisitos
    // y con el enum TipoEspacio de Java / el ENUM de la tabla ESPACIO.
    // Observación del Lab 9 ("Ajustar tipos"): faltaban CANCHA_DEPORTIVA y SALA_ESTUDIO.
    public static readonly string[] TiposEspacio =
    {
        "SALON", "LABORATORIO", "AUDITORIO", "CANCHA_DEPORTIVA",
        "SALA_ESTUDIO", "SALA_USOS_MULTIPLES", "AREA_VERDE"
    };
    public static readonly string[] EstadosEvento = { "PENDIENTE", "APROBADO", "RECHAZADO", "CANCELADO", "REPROGRAMADO" };
    public static readonly string[] EstadosRecurso = { "DISPONIBLE", "EN_MANTENIMIENTO", "DANIADO", "DE_BAJA" };
    public static readonly string[] Categorias =
    {
        "ALTAS_AUTORIDADES", "AUTORIDADES_UNIDAD_ACADEMICA", "CARGOS_ACADEMICOS",
        "CARGOS_ADMINISTRATIVOS", "AGRUPACION_ESTUDIANTIL", "PERSONAL_ADMINISTRATIVO", "ESTUDIANTE"
    };
    public static readonly string[] Roles = { "Asistente", "Organizador", "Autoridad", "Administrador" };

    // Cuentas PUCP de demostración: lo que "respondería" la API de la universidad para cada usuario.
    // Los roles NO vienen de la API: se calculan en Services/ReglasRoles.cs a partir del cargo.
    public static readonly List<CuentaPucp> Cuentas = new()
    {
        new("20210958", "a.serna@pucp.edu.pe", "Astrid Carolina Serna Garrampie", "Astrid Serna",
            "PERSONA", "Alumna de pregrado", "ESTUDIANTE", Femenino: true),
        new("20220401", "l.pastor@pucp.edu.pe", "Luciana Muriel Pastor Fortún", "Luciana Pastor",
            "PERSONA", "Alumna de pregrado", "ESTUDIANTE", Femenino: true),
        new("", "circulo.ia@pucp.edu.pe", "Círculo de IA PUCP", "Círculo de IA",
            "ORGANIZACION_ESTUDIANTIL", "Organización estudiantil", "AGRUPACION_ESTUDIANTIL", "Círculo de IA PUCP"),
        new("20212601", "a.ramirez@pucp.edu.pe", "Antonio Valentino Ramírez Guzmán", "Valentino Ramírez",
            "PERSONA", "Director de estudios de Derecho", "AUTORIDADES_UNIDAD_ACADEMICA", "Facultad de Derecho"),
        new("20050123", "jparedes@pucp.edu.pe", "Jorge Luis Paredes Salas", "Jorge Paredes",
            "PERSONA", "Jefe de oficina", "CARGOS_ADMINISTRATIVOS", "Oficina de Gestión de Espacios",
            AdministraOficina: true, Oficina: "Oficina de Gestión de Espacios"),
        new("19980077", "r.quispe@pucp.edu.pe", "Rosa Elena Quispe Valdivia", "Rosa Quispe",
            "PERSONA", "Rectora", "ALTAS_AUTORIDADES", "Rectorado", Femenino: true,
            AdministraOficina: true, Oficina: "Rectorado"),
    };

    // Cuenta con la que arranca la sesión si se abre una URL directamente (sin pasar por el login).
    public static CuentaPucp CuentaInicial => Cuentas[0];

    // Tipos de usuario de la pantalla inicial (cada uno con su color).
    public static readonly List<TemaRol> Temas = new()
    {
        new("Asistente", "rol-asistente", "bi-person-badge", "Asistente",
            "Busca eventos de la comunidad PUCP, inscríbete y revisa tus inscripciones.",
            "Ingresar como asistente", "¡Hola, Asistente!", "Descubre lo que pasa en el campus"),
        new("Organizador", "rol-organizador", "bi-megaphone", "Organizador",
            "Reserva espacios, registra tus eventos y sigue el estado de tus solicitudes.",
            "Ingresar como organizador", "¡Hola, Organizador!", "Gestiona tus eventos y reservas"),
        new("Autoridad", "rol-autoridad", "bi-patch-check", "Autoridad académica",
            "Revisa las solicitudes de eventos y da el visto bueno de tu unidad.",
            "Ingresar como autoridad", "¡Hola, Autoridad!", "Accede con tu cuenta institucional"),
        new("Administrador", "rol-administrador", "bi-gear-wide-connected", "Administración",
            "Aprueba reservas de espacios y administra espacios y usuarios del sistema.",
            "Panel de administración", "Panel del Administrador", "Ingresa tus credenciales"),
    };

    public static TemaRol Tema(string rol) => Temas.FirstOrDefault(t => t.Rol == rol) ?? Temas[0];

    public static List<EventoVM> Eventos { get; } = new()
    {
        new() { IdEvento = "EV-001", Nombre = "Taller de Inteligencia Artificial Generativa",
            Descripcion = "Taller práctico sobre modelos de lenguaje, prompts y casos de uso en ingeniería. Se trabajará en laboratorio con ejercicios guiados.",
            TipoEvento = "TALLER", TipoModalidad = "PRESENCIAL", Estado = "APROBADO", Facultad = "Ciencias e Ingeniería",
            Espacio = "Laboratorio de Cómputo V-203", Ubicacion = "Pabellón V, 2.º piso", Organizador = "Círculo de IA PUCP",
            Fecha = new DateOnly(2026, 11, 5), HoraInicio = new TimeOnly(15, 0), HoraFin = new TimeOnly(18, 0),
            Capacidad = 40, CantidadInscritos = 34, Requisitos = { "Laptop propia", "Conocimientos básicos de Python" }, ColorBanner = "#0072ce" },
        new() { IdEvento = "EV-002", Nombre = "Congreso de Derecho Constitucional 2026",
            Descripcion = "Ponencias de especialistas nacionales e internacionales sobre reformas constitucionales y derechos fundamentales.",
            TipoEvento = "CONGRESO", TipoModalidad = "HIBRIDO", Estado = "APROBADO", Facultad = "Derecho",
            Espacio = "Auditorio de Derecho", Ubicacion = "Facultad de Derecho", Organizador = "Facultad de Derecho", Url = "https://zoom.us/j/000000",
            Fecha = new DateOnly(2026, 11, 12), HoraInicio = new TimeOnly(9, 0), HoraFin = new TimeOnly(13, 0),
            Capacidad = 250, CantidadInscritos = 198, Requisitos = { "Inscripción previa" }, ColorBanner = "#7c2d12" },
        new() { IdEvento = "EV-003", Nombre = "Charla: Emprendimiento e Innovación Social",
            Descripcion = "Emprendedores egresados comparten su experiencia creando empresas con impacto social.",
            TipoEvento = "CHARLA", TipoModalidad = "VIRTUAL", Estado = "APROBADO", Facultad = "Gestión y Alta Dirección",
            Espacio = "—", Ubicacion = "Plataforma Zoom", Organizador = "AIESEC PUCP", Url = "https://zoom.us/j/111111",
            Fecha = new DateOnly(2026, 11, 8), HoraInicio = new TimeOnly(19, 0), HoraFin = new TimeOnly(20, 30),
            Capacidad = 300, CantidadInscritos = 120, ColorBanner = "#15803d" },
        new() { IdEvento = "EV-004", Nombre = "Feria de Arte y Diseño Emergente",
            Descripcion = "Exposición de proyectos de estudiantes de las especialidades de Diseño Gráfico, Industrial y Pintura.",
            TipoEvento = "FERIA", TipoModalidad = "PRESENCIAL", Estado = "PENDIENTE", Facultad = "Arte y Diseño",
            Espacio = "Jardín de Letras", Ubicacion = "Área verde frente a Letras", Organizador = "Centro Federado de Arte",
            Fecha = new DateOnly(2026, 11, 20), HoraInicio = new TimeOnly(10, 0), HoraFin = new TimeOnly(17, 0),
            Capacidad = 500, CantidadInscritos = 0, ColorBanner = "#a21caf" },
        new() { IdEvento = "EV-005", Nombre = "Hackatón Smart Campus",
            Descripcion = "24 horas para proponer soluciones tecnológicas que mejoren la vida en el campus universitario.",
            TipoEvento = "HACKATON", TipoModalidad = "PRESENCIAL", Estado = "PENDIENTE", Facultad = "Ciencias e Ingeniería",
            Espacio = "Sala de Usos Múltiples del CIA", Ubicacion = "Complejo de Innovación Académica", Organizador = "Círculo de IA PUCP",
            Fecha = new DateOnly(2026, 11, 28), HoraInicio = new TimeOnly(8, 0), HoraFin = new TimeOnly(20, 0),
            Capacidad = 120, CantidadInscritos = 0, Requisitos = { "Equipos de 3 a 5 personas", "Ser estudiante PUCP" }, ColorBanner = "#b45309" },
        new() { IdEvento = "EV-006", Nombre = "Seminario de Urbanismo Sostenible",
            Descripcion = "Debate sobre planificación urbana resiliente para ciudades latinoamericanas.",
            TipoEvento = "CHARLA", TipoModalidad = "PRESENCIAL", Estado = "REPROGRAMADO", Facultad = "Arquitectura y Urbanismo",
            Espacio = "Aula Magna", Ubicacion = "Edificio Mac Gregor", Organizador = "Facultad de Arquitectura",
            Fecha = new DateOnly(2026, 11, 15), HoraInicio = new TimeOnly(16, 0), HoraFin = new TimeOnly(18, 0),
            Capacidad = 180, CantidadInscritos = 75, ColorBanner = "#0f766e" },
        new() { IdEvento = "EV-007", Nombre = "Taller de Escritura Creativa",
            Descripcion = "Sesión práctica de narrativa breve guiada por escritores invitados.",
            TipoEvento = "TALLER", TipoModalidad = "PRESENCIAL", Estado = "CANCELADO", Facultad = "Letras y Ciencias Humanas",
            Espacio = "Salón E-301", Ubicacion = "Pabellón E, 3.er piso", Organizador = "Grupo Literario Palabra",
            Fecha = new DateOnly(2026, 10, 30), HoraInicio = new TimeOnly(11, 0), HoraFin = new TimeOnly(13, 0),
            Capacidad = 30, CantidadInscritos = 30, ColorBanner = "#475569" },
        new() { IdEvento = "EV-008", Nombre = "Foro: Datos abiertos e Inteligencia Artificial",
            Descripcion = "Uso de datos abiertos para la investigación en ciencias sociales en el Perú.",
            TipoEvento = "CHARLA", TipoModalidad = "HIBRIDO", Estado = "RECHAZADO", Facultad = "Ciencias Sociales",
            Espacio = "Auditorio de Ciencias Sociales", Ubicacion = "Facultad de Ciencias Sociales", Organizador = "Círculo de IA PUCP",
            Fecha = new DateOnly(2026, 11, 18), HoraInicio = new TimeOnly(14, 0), HoraFin = new TimeOnly(16, 0),
            Capacidad = 150, CantidadInscritos = 0, ColorBanner = "#1d4ed8" },
        new() { IdEvento = "EV-009", Nombre = "Congreso de Ingeniería Civil",
            Descripcion = "Avances en infraestructura sostenible, gestión de riesgos y nuevos materiales de construcción.",
            TipoEvento = "CONGRESO", TipoModalidad = "PRESENCIAL", Estado = "APROBADO", Facultad = "Ciencias e Ingeniería",
            Espacio = "Auditorio de Ciencias e Ingeniería", Ubicacion = "Facultad de Ciencias e Ingeniería", Organizador = "Sección de Ingeniería Civil",
            Fecha = new DateOnly(2026, 11, 20), HoraInicio = new TimeOnly(14, 0), HoraFin = new TimeOnly(18, 0),
            Capacidad = 300, CantidadInscritos = 142, ColorBanner = "#334155" },
        new() { IdEvento = "EV-010", Nombre = "Taller de Diseño de Experiencia de Usuario",
            Descripcion = "Introducción al diseño UX: investigación con usuarios, prototipos y pruebas de usabilidad.",
            TipoEvento = "TALLER", TipoModalidad = "VIRTUAL", Estado = "APROBADO", Facultad = "Arte y Diseño",
            Espacio = "—", Ubicacion = "Plataforma Zoom", Organizador = "Colectivo Diseño PUCP", Url = "https://zoom.us/j/222222",
            Fecha = new DateOnly(2026, 11, 10), HoraInicio = new TimeOnly(18, 0), HoraFin = new TimeOnly(20, 0),
            Capacidad = 80, CantidadInscritos = 61, ColorBanner = "#be185d" },
        new() { IdEvento = "EV-011", Nombre = "Feria Laboral PUCP 2026",
            Descripcion = "Empresas nacionales e internacionales presentan ofertas de prácticas y empleo para estudiantes y egresados.",
            TipoEvento = "FERIA", TipoModalidad = "PRESENCIAL", Estado = "APROBADO", Facultad = "Gestión y Alta Dirección",
            Espacio = "Jardín de Letras", Ubicacion = "Frente a la Facultad de Letras", Organizador = "Bolsa de Trabajo PUCP",
            Fecha = new DateOnly(2026, 11, 25), HoraInicio = new TimeOnly(9, 0), HoraFin = new TimeOnly(17, 0),
            Capacidad = 500, CantidadInscritos = 310, Requisitos = { "Llevar CV impreso" }, ColorBanner = "#047857" },
        new() { IdEvento = "EV-012", Nombre = "Meetup de Machine Learning",
            Descripcion = "Encuentro de estudiantes para compartir proyectos de aprendizaje automático y resolver dudas en comunidad.",
            TipoEvento = "CHARLA", TipoModalidad = "PRESENCIAL", Estado = "REPROGRAMADO", Facultad = "Ciencias e Ingeniería",
            Espacio = "Salón E-301", Ubicacion = "Pabellón E, 3.er piso", Organizador = "Círculo de IA PUCP",
            Fecha = new DateOnly(2026, 11, 18), HoraInicio = new TimeOnly(17, 0), HoraFin = new TimeOnly(19, 0),
            Capacidad = 45, CantidadInscritos = 28, ColorBanner = "#4338ca" },
        new() { IdEvento = "EV-013", Nombre = "Taller de Python para principiantes",
            Descripcion = "Primeros pasos en programación con Python: variables, estructuras de control y pequeños proyectos.",
            TipoEvento = "TALLER", TipoModalidad = "PRESENCIAL", Estado = "PENDIENTE", Facultad = "Ciencias e Ingeniería",
            Espacio = "Laboratorio de Cómputo V-203", Ubicacion = "Pabellón V, 2.º piso", Organizador = "Círculo de IA PUCP",
            Fecha = new DateOnly(2026, 11, 26), HoraInicio = new TimeOnly(16, 0), HoraFin = new TimeOnly(18, 0),
            Capacidad = 40, CantidadInscritos = 0, Requisitos = { "Laptop propia" }, ColorBanner = "#0e7490" },
        new() { IdEvento = "EV-014", Nombre = "Workshop de Arquitectura en la Nube con AWS",
            Descripcion = "Aprende los fundamentos de AWS: servicios EC2, S3, Lambda y despliegue de microservicios escalables en la nube. Guiado por mentores certificados.",
            TipoEvento = "TALLER", TipoModalidad = "HIBRIDO", Estado = "APROBADO", Facultad = "Ciencias e Ingeniería",
            Espacio = "Laboratorio de Cómputo V-203", Ubicacion = "Pabellón V, 2.º piso / Transmisión Zoom", Organizador = "IEEE Computer Society PUCP",
            Fecha = new DateOnly(2026, 11, 21), HoraInicio = new TimeOnly(15, 0), HoraFin = new TimeOnly(18, 0),
            Capacidad = 60, CantidadInscritos = 48, Requisitos = { "Cuenta activa en AWS Free Tier", "Laptop propia" }, ColorBanner = "#ff9900" },
        new() { IdEvento = "EV-015", Nombre = "Bootcamp de Blockchain, Smart Contracts y Ethereum",
            Descripcion = "Inmersión práctica en tecnología Blockchain: arquitectura descentralizada, desarrollo de Smart Contracts con Solidity y pruebas en Testnet.",
            TipoEvento = "TALLER", TipoModalidad = "PRESENCIAL", Estado = "APROBADO", Facultad = "Ciencias e Ingeniería",
            Espacio = "Sala de Usos Múltiples del CIA", Ubicacion = "Complejo de Innovación Académica, piso 1", Organizador = "Club Blockchain PUCP",
            Fecha = new DateOnly(2026, 11, 24), HoraInicio = new TimeOnly(17, 0), HoraFin = new TimeOnly(20, 0),
            Capacidad = 80, CantidadInscritos = 62, Requisitos = { "Conocimientos intermedios de programación", "Instalar Metamask" }, ColorBanner = "#627eea" },
        new() { IdEvento = "EV-016", Nombre = "Seminario de Finanzas Cuantitativas y Algorithmic Trading",
            Descripcion = "Modelado cuantitativo de mercados financieros, cálculo de riesgo con Python y diseño de estrategias de trading automatizado con datos en tiempo real.",
            TipoEvento = "CHARLA", TipoModalidad = "HIBRIDO", Estado = "APROBADO", Facultad = "Gestión y Alta Dirección",
            Espacio = "Auditorio de Ciencias e Ingeniería", Ubicacion = "Facultad de Ciencias e Ingeniería", Organizador = "Club Blockchain PUCP",
            Fecha = new DateOnly(2026, 11, 27), HoraInicio = new TimeOnly(18, 0), HoraFin = new TimeOnly(20, 30),
            Capacidad = 150, CantidadInscritos = 115, Requisitos = { "Nociones básicas de estadística y finanzas" }, ColorBanner = "#10b981" },
        new() { IdEvento = "EV-017", Nombre = "Introducción a la Computación Cuántica con Qiskit",
            Descripcion = "Explora la física cuántica aplicada a la computación: qubits, superposición, entrelazamiento cuántico y algoritmos básicos ejecutados en hardware cuántico de IBM.",
            TipoEvento = "CHARLA", TipoModalidad = "PRESENCIAL", Estado = "APROBADO", Facultad = "Ciencias e Ingeniería",
            Espacio = "Auditorio de Ciencias e Ingeniería", Ubicacion = "Facultad de Ciencias e Ingeniería", Organizador = "IEEE Computer Society PUCP",
            Fecha = new DateOnly(2026, 11, 30), HoraInicio = new TimeOnly(16, 0), HoraFin = new TimeOnly(18, 30),
            Capacidad = 120, CantidadInscritos = 85, Requisitos = { "Interés en computación y física moderna" }, ColorBanner = "#8b5cf6" },
    };

    public static List<EspacioVM> Espacios { get; } = new()
    {
        new() { IdEspacio = 1, Nombre = "Auditorio de Ciencias e Ingeniería", TipoEspacio = "AUDITORIO", Ubicacion = "Facultad de Ciencias e Ingeniería",
            CapacidadMaxima = 300, Oficina = "Oficina de Infraestructura FCI", Estado = "DISPONIBLE",
            Inventario = { new() { IdItem = 1, Nombre = "Proyector multimedia", Cantidad = 2, Estado = "DISPONIBLE" },
                           new() { IdItem = 2, Nombre = "Micrófono inalámbrico", Cantidad = 4, Estado = "DISPONIBLE" },
                           new() { IdItem = 3, Nombre = "Butacas", Cantidad = 300, Estado = "DISPONIBLE" } } },
        new() { IdEspacio = 2, Nombre = "Laboratorio de Cómputo V-203", TipoEspacio = "LABORATORIO", Ubicacion = "Pabellón V, 2.º piso",
            CapacidadMaxima = 40, Oficina = "DTI - Laboratorios", Estado = "DISPONIBLE",
            Inventario = { new() { IdItem = 4, Nombre = "Computadoras de escritorio", Cantidad = 40, Estado = "DISPONIBLE" },
                           new() { IdItem = 5, Nombre = "Pizarra acrílica", Cantidad = 1, Estado = "DISPONIBLE" } } },
        new() { IdEspacio = 3, Nombre = "Salón E-301", TipoEspacio = "SALON", Ubicacion = "Pabellón E, 3.er piso",
            CapacidadMaxima = 45, Oficina = "Oficina de Infraestructura Letras", Estado = "DISPONIBLE",
            Inventario = { new() { IdItem = 6, Nombre = "Carpetas", Cantidad = 45, Estado = "DISPONIBLE" },
                           new() { IdItem = 7, Nombre = "Proyector", Cantidad = 1, Estado = "DANIADO" } } },
        new() { IdEspacio = 4, Nombre = "Sala de Usos Múltiples del CIA", TipoEspacio = "SALA_USOS_MULTIPLES", Ubicacion = "Complejo de Innovación Académica",
            CapacidadMaxima = 120, Oficina = "Oficina del CIA", Estado = "DISPONIBLE",
            Inventario = { new() { IdItem = 8, Nombre = "Mesas plegables", Cantidad = 30, Estado = "DISPONIBLE" },
                           new() { IdItem = 9, Nombre = "Pantalla LED", Cantidad = 2, Estado = "DISPONIBLE" },
                           new() { IdItem = 11, Nombre = "Proyector multimedia", Cantidad = 1, Estado = "DISPONIBLE" },
                           new() { IdItem = 12, Nombre = "Laptops de apoyo", Cantidad = 5, Estado = "DISPONIBLE" } } },
        new() { IdEspacio = 5, Nombre = "Aula Magna", TipoEspacio = "AUDITORIO", Ubicacion = "Edificio Mac Gregor",
            CapacidadMaxima = 180, Oficina = "Secretaría General", Estado = "EN_MANTENIMIENTO",
            FechaInicioMant = new DateOnly(2026, 11, 19),
            FechaFinMant = new DateOnly(2026, 11, 21),
            HoraInicioMant = new TimeOnly(8, 0),
            HoraFinMant = new TimeOnly(18, 0),
            Inventario = { new() { IdItem = 10, Nombre = "Sistema de sonido", Cantidad = 1, Estado = "EN_MANTENIMIENTO" } } },
        new() { IdEspacio = 6, Nombre = "Jardín de Letras", TipoEspacio = "AREA_VERDE", Ubicacion = "Frente a la Facultad de Letras",
            CapacidadMaxima = 500, Oficina = "Intendencia", Estado = "DISPONIBLE" },
        new() { IdEspacio = 7, Nombre = "Cancha de Fútbol del Polideportivo", TipoEspacio = "CANCHA_DEPORTIVA", Ubicacion = "Complejo Polideportivo",
            CapacidadMaxima = 200, Oficina = "Dirección de Deportes", Estado = "DISPONIBLE",
            Inventario = { new() { IdItem = 13, Nombre = "Arco de fútbol", Cantidad = 2, Estado = "DISPONIBLE" },
                           new() { IdItem = 14, Nombre = "Silla apilable", Cantidad = 60, Estado = "DISPONIBLE" } } },
        new() { IdEspacio = 8, Nombre = "Sala de Estudio de la Biblioteca Central", TipoEspacio = "SALA_ESTUDIO", Ubicacion = "Biblioteca Central, 3.er piso",
            CapacidadMaxima = 35, Oficina = "Sistema de Bibliotecas", Estado = "DISPONIBLE",
            Inventario = { new() { IdItem = 15, Nombre = "Mesa plegable", Cantidad = 8, Estado = "DISPONIBLE" },
                           new() { IdItem = 16, Nombre = "Pizarra acrílica", Cantidad = 2, Estado = "DISPONIBLE" },
                           new() { IdItem = 17, Nombre = "Punto de red cableado", Cantidad = 10, Estado = "DISPONIBLE" } } },
    };


    public static List<InscripcionVM> Inscripciones { get; } = new()
    {
        new() { IdInscripcion = 101, IdEvento = "EV-001", FechaInscripcion = new DateTime(2026, 10, 20, 10, 15, 0), Estado = "CONFIRMADA" },
        new() { IdInscripcion = 102, IdEvento = "EV-002", FechaInscripcion = new DateTime(2026, 10, 22, 18, 40, 0), Estado = "CONFIRMADA" },
        new() { IdInscripcion = 103, IdEvento = "EV-006", FechaInscripcion = new DateTime(2026, 10, 10, 9, 0, 0), Estado = "REPROGRAMADA" },
        new() { IdInscripcion = 104, IdEvento = "EV-007", FechaInscripcion = new DateTime(2026, 10, 5, 12, 30, 0), Estado = "CANCELADA" },
    };

    // Una solicitud por paso: AUTORIDAD (visto bueno) y ADMINISTRADOR_ESPACIO (aprobación del espacio).
    // Los eventos de Luciana cubren todas las etapas para poder mostrar el seguimiento.
    public static List<SolicitudVM> Solicitudes { get; } = new()
    {
        // EV-004 (Centro Federado de Arte): esperando visto bueno
        new() { IdAprobacion = 1, IdEvento = "EV-004", Organizador = "Centro Federado de Arte", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 21, 11, 0, 0), Estado = "PENDIENTE", TipoAprobacion = "AUTORIDAD" },

        // EV-005 (Luciana): visto bueno otorgado, en lista de espera por el espacio
        new() { IdAprobacion = 2, IdEvento = "EV-005", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 23, 16, 20, 0), Estado = "APROBADO", TipoAprobacion = "AUTORIDAD",
            FechaRespuesta = new DateTime(2026, 10, 24, 9, 0, 0), Responsable = "Valentino Ramírez" },
        new() { IdAprobacion = 3, IdEvento = "EV-005", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 24, 9, 0, 0), Estado = "PENDIENTE", TipoAprobacion = "ADMINISTRADOR_ESPACIO", TieneConflicto = true, PosicionListaEspera = 2 },

        // EV-002 (Facultad de Derecho): aprobado y publicado
        new() { IdAprobacion = 4, IdEvento = "EV-002", Organizador = "Facultad de Derecho", Categoria = "AUTORIDADES_UNIDAD_ACADEMICA", NivelPrioridad = 2,
            FechaEmision = new DateTime(2026, 10, 1, 8, 30, 0), Estado = "APROBADO", TipoAprobacion = "ADMINISTRADOR_ESPACIO",
            FechaRespuesta = new DateTime(2026, 10, 2, 9, 12, 0), Responsable = "Jorge Paredes" },

        // EV-008 (Luciana): rechazado en el visto bueno
        new() { IdAprobacion = 5, IdEvento = "EV-008", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 15, 14, 0, 0), Estado = "RECHAZADO", TipoAprobacion = "AUTORIDAD",
            FechaRespuesta = new DateTime(2026, 10, 18, 11, 58, 0), Responsable = "Valentino Ramírez",
            MotivoRechazo = "El espacio solicitado no cuenta con el equipamiento requerido para la modalidad híbrida." },

        // EV-006 (Facultad de Arquitectura): nueva fecha esperando aprobación de espacio
        new() { IdAprobacion = 6, IdEvento = "EV-006", Organizador = "Facultad de Arquitectura", Categoria = "AUTORIDADES_UNIDAD_ACADEMICA", NivelPrioridad = 2,
            FechaEmision = new DateTime(2026, 10, 25, 10, 0, 0), Estado = "PENDIENTE", TipoAprobacion = "ADMINISTRADOR_ESPACIO", TieneConflicto = true, PosicionListaEspera = 1 },

        // EV-001 (Luciana): aprobado en ambos pasos y publicado
        new() { IdAprobacion = 7, IdEvento = "EV-001", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 10, 10, 0, 0), Estado = "APROBADO", TipoAprobacion = "AUTORIDAD",
            FechaRespuesta = new DateTime(2026, 10, 11, 12, 30, 0), Responsable = "Valentino Ramírez" },
        new() { IdAprobacion = 8, IdEvento = "EV-001", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 11, 12, 30, 0), Estado = "APROBADO", TipoAprobacion = "ADMINISTRADOR_ESPACIO",
            FechaRespuesta = new DateTime(2026, 10, 12, 16, 0, 0), Responsable = "Jorge Paredes" },

        // EV-013 (Luciana): recién enviada, esperando visto bueno
        new() { IdAprobacion = 9, IdEvento = "EV-013", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 26, 20, 15, 0), Estado = "PENDIENTE", TipoAprobacion = "AUTORIDAD" },

        // EV-012 (Luciana): aprobado y luego reprogramado
        new() { IdAprobacion = 10, IdEvento = "EV-012", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 5, 9, 0, 0), Estado = "APROBADO", TipoAprobacion = "AUTORIDAD",
            FechaRespuesta = new DateTime(2026, 10, 6, 10, 0, 0), Responsable = "Valentino Ramírez" },
        new() { IdAprobacion = 11, IdEvento = "EV-012", Organizador = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL", NivelPrioridad = 4,
            FechaEmision = new DateTime(2026, 10, 6, 10, 0, 0), Estado = "APROBADO", TipoAprobacion = "ADMINISTRADOR_ESPACIO",
            FechaRespuesta = new DateTime(2026, 10, 7, 15, 0, 0), Responsable = "Jorge Paredes" },
    };

    public static List<NotificacionVM> Notificaciones { get; } = new()
    {
        new() { IdNotificacion = 1, Asunto = "Recordatorio: tu evento es mañana", Mensaje = "El Taller de Inteligencia Artificial Generativa inicia mañana a las 15:00 en el Laboratorio de Cómputo V-203.",
            FechaEnvio = new DateTime(2026, 10, 26, 15, 0, 0), Estado = "ENVIADA", Icono = "bi-alarm", IdEvento = "EV-001", Enlace = "eventos/ver/EV-001" },
        new() { IdNotificacion = 2, Asunto = "Evento reprogramado", Mensaje = "El Seminario de Urbanismo Sostenible fue reprogramado para el 15/11/2026 a las 16:00.",
            FechaEnvio = new DateTime(2026, 10, 25, 9, 30, 0), Estado = "ENVIADA", Icono = "bi-calendar2-week", IdEvento = "EV-006", Enlace = "eventos/ver/EV-006" },
        new() { IdNotificacion = 3, Asunto = "Evento cancelado", Mensaje = "El Taller de Escritura Creativa ha sido cancelado por el organizador. Lamentamos los inconvenientes.",
            FechaEnvio = new DateTime(2026, 10, 24, 18, 0, 0), Estado = "ENVIADA", Icono = "bi-x-octagon", IdEvento = "EV-007", Enlace = "eventos/ver/EV-007" },
        new() { IdNotificacion = 4, Asunto = "Tu solicitud fue rechazada", Mensaje = "La solicitud del evento 'Foro: Datos abiertos e Inteligencia Artificial' fue rechazada. Motivo: el espacio no cuenta con el equipamiento requerido.",
            FechaEnvio = new DateTime(2026, 10, 18, 12, 0, 0), Estado = "LEIDA", Icono = "bi-envelope-x", IdEvento = "EV-008", Enlace = "solicitudes/seguimiento/EV-008", Destino = "Organizador" },
        new() { IdNotificacion = 5, Asunto = "Reserva desplazada por mayor prioridad", Mensaje = "Tu reserva del Salón E-301 para el 'Meetup de Machine Learning' fue desplazada por una solicitud de una unidad académica. Puedes reprogramar tu evento.",
            FechaEnvio = new DateTime(2026, 10, 17, 8, 0, 0), Estado = "LEIDA", Icono = "bi-arrow-left-right", IdEvento = "EV-012", Enlace = "eventos/reprogramar/EV-012", Destino = "Organizador" },
        new() { IdNotificacion = 6, Asunto = "Solicitud de reserva registrada", Mensaje = "Registramos tu solicitud para 'Hackatón Smart Campus'. Revisa tu comprobante.",
            FechaEnvio = new DateTime(2026, 10, 23, 16, 21, 0), Estado = "ENVIADA", Icono = "bi-receipt", IdEvento = "EV-005", Enlace = "solicitudes/comprobante/EV-005", Destino = "Organizador" },
        new() { IdNotificacion = 7, Asunto = "Nueva solicitud por revisar", Mensaje = "La 'Feria de Arte y Diseño Emergente' espera tu visto bueno.",
            FechaEnvio = new DateTime(2026, 10, 21, 11, 1, 0), Estado = "ENVIADA", Icono = "bi-patch-check", IdEvento = "EV-004", Enlace = "aprobaciones/evaluar/1", Destino = "Autoridad" },
        new() { IdNotificacion = 8, Asunto = "Solicitud con conflicto de horario", Mensaje = "Dos solicitudes compiten por la Sala de Usos Múltiples del CIA. Revisa la prioridad.",
            FechaEnvio = new DateTime(2026, 10, 24, 9, 6, 0), Estado = "ENVIADA", Icono = "bi-exclamation-triangle", IdEvento = "EV-005", Enlace = "aprobaciones/evaluar/3", Destino = "Administrador" },
    };

    public static List<UsuarioVM> Usuarios { get; } = new()
    {
        new() { IdUsuario = 1, CodigoPUCP = "20210958", Nombres = "Astrid Carolina", Apellidos = "Serna Garrampie", Correo = "a.serna@pucp.edu.pe", Rol = "Asistente", Categoria = "ESTUDIANTE", Estado = "ACTIVO", UltimoAcceso = new DateTime(2026, 10, 26, 20, 10, 0) },
        new() { IdUsuario = 2, CodigoPUCP = "20212601", Nombres = "Antonio Valentino", Apellidos = "Ramírez Guzmán", Correo = "a.ramirez@pucp.edu.pe", Rol = "Autoridad", Categoria = "AUTORIDADES_UNIDAD_ACADEMICA", Estado = "ACTIVO", UltimoAcceso = new DateTime(2026, 10, 26, 18, 2, 0) },
        new() { IdUsuario = 3, CodigoPUCP = "19980011", Nombres = "María Elena", Apellidos = "Quispe Torres", Correo = "mquispe@pucp.edu.pe", Rol = "Asistente", Categoria = "CARGOS_ACADEMICOS", Estado = "ACTIVO", UltimoAcceso = new DateTime(2026, 10, 25, 11, 45, 0) },
        new() { IdUsuario = 4, CodigoPUCP = "20050123", Nombres = "Jorge Luis", Apellidos = "Paredes Salas", Correo = "jparedes@pucp.edu.pe", Rol = "Administrador", Categoria = "CARGOS_ADMINISTRATIVOS", Estado = "ACTIVO", UltimoAcceso = new DateTime(2026, 10, 26, 9, 0, 0) },
        new() { IdUsuario = 5, CodigoPUCP = "20220401", Nombres = "Luciana Muriel", Apellidos = "Pastor Fortún", Correo = "l.pastor@pucp.edu.pe", Rol = "Organizador", Categoria = "AGRUPACION_ESTUDIANTIL", Estado = "ACTIVO", UltimoAcceso = new DateTime(2026, 10, 24, 16, 30, 0) },
        new() { IdUsuario = 6, CodigoPUCP = "20173056", Nombres = "Jean Pierre", Apellidos = "Neciosup Sosa", Correo = "j.neciosup@pucp.edu.pe", Rol = "Organizador", Categoria = "AGRUPACION_ESTUDIANTIL", Estado = "INACTIVO", UltimoAcceso = new DateTime(2026, 9, 30, 10, 0, 0) },
    };






    public static List<PonenteVM> Ponentes { get; } = new()
    {
        new() { IdPonente = 1, Nombre = "Dra. Carla Mendoza", Afiliacion = "PUCP - Departamento de Ingeniería", Biografia = "Investigadora en aprendizaje automático y procesamiento de lenguaje natural." },
        new() { IdPonente = 2, Nombre = "Ing. Diego Salazar", Afiliacion = "Startup Andina AI", Biografia = "Egresado PUCP, fundador de una startup de soluciones con IA para el agro." },
    };

    // =================================================================
    // CATÁLOGO MAESTRO DE ARTÍCULOS (tabla ARTICULO del script SQL)
    // RF-03: alimenta el autocompletado del inventario de los espacios y
    // evita que el mismo implemento se escriba de diez maneras distintas.
    // =================================================================
    public static List<ArticuloVM> Articulos { get; } = new()
    {
        new() { IdArticulo = 1,  Nombre = "Proyector multimedia",      Categoria = "Audiovisual" },
        new() { IdArticulo = 2,  Nombre = "Micrófono inalámbrico",     Categoria = "Audiovisual" },
        new() { IdArticulo = 3,  Nombre = "Sistema de sonido",         Categoria = "Audiovisual" },
        new() { IdArticulo = 4,  Nombre = "Pantalla LED",              Categoria = "Audiovisual" },
        new() { IdArticulo = 5,  Nombre = "Ecran de proyección",       Categoria = "Audiovisual" },
        new() { IdArticulo = 6,  Nombre = "Computadora de escritorio", Categoria = "Cómputo" },
        new() { IdArticulo = 7,  Nombre = "Laptop de apoyo",           Categoria = "Cómputo" },
        new() { IdArticulo = 8,  Nombre = "Punto de red cableado",     Categoria = "Cómputo" },
        new() { IdArticulo = 9,  Nombre = "Butaca",                    Categoria = "Mobiliario" },
        new() { IdArticulo = 10, Nombre = "Carpeta",                   Categoria = "Mobiliario" },
        new() { IdArticulo = 11, Nombre = "Mesa plegable",             Categoria = "Mobiliario" },
        new() { IdArticulo = 12, Nombre = "Silla apilable",            Categoria = "Mobiliario" },
        new() { IdArticulo = 13, Nombre = "Podio",                     Categoria = "Mobiliario" },
        new() { IdArticulo = 14, Nombre = "Pizarra acrílica",          Categoria = "Mobiliario" },
        new() { IdArticulo = 15, Nombre = "Aire acondicionado",        Categoria = "Climatización" },
        new() { IdArticulo = 16, Nombre = "Ventilador de techo",       Categoria = "Climatización" },
        new() { IdArticulo = 17, Nombre = "Extintor",                  Categoria = "Seguridad" },
        new() { IdArticulo = 18, Nombre = "Señalética de evacuación",  Categoria = "Seguridad" },
        new() { IdArticulo = 19, Nombre = "Arco de fútbol",            Categoria = "Deportivo" },
        new() { IdArticulo = 20, Nombre = "Tablero de básquet",        Categoria = "Deportivo" },
    };

    public static IEnumerable<ArticuloVM> ArticulosActivos =>
        Articulos.Where(a => a.Estado == "ACTIVO").OrderBy(a => a.Nombre);

    // Normaliza un nombre para comparar sin importar mayúsculas, tildes ni
    // espacios de más. Se usa para detectar artículos duplicados.
    public static string Normalizar(string? texto)
    {
        if (string.IsNullOrWhiteSpace(texto)) return "";

        var descompuesto = texto.Trim().ToLowerInvariant()
            .Normalize(System.Text.NormalizationForm.FormD);

        var limpio = new System.Text.StringBuilder();
        foreach (var c in descompuesto)
        {
            var categoria = System.Globalization.CharUnicodeInfo.GetUnicodeCategory(c);
            if (categoria != System.Globalization.UnicodeCategory.NonSpacingMark)
                limpio.Append(c);
        }

        // "Computadoras" y "computadora" deben considerarse el mismo artículo.
        var resultado = limpio.ToString().Normalize(System.Text.NormalizationForm.FormC);
        while (resultado.Contains("  ")) resultado = resultado.Replace("  ", " ");
        if (resultado.EndsWith("es") && resultado.Length > 4) resultado = resultado[..^2];
        else if (resultado.EndsWith("s") && resultado.Length > 3) resultado = resultado[..^1];
        return resultado;
    }

    public static ArticuloVM? BuscarArticuloPorNombre(string? nombre) =>
        Articulos.FirstOrDefault(a => Normalizar(a.Nombre) == Normalizar(nombre));

    public static int SiguienteIdArticulo() =>
        Articulos.Count == 0 ? 1 : Articulos.Max(a => a.IdArticulo) + 1;

    // Actas de Entrega / Recepción inicial (cuando el Administrador entrega el espacio al Organizador)
    public static List<ActaRecepcionVM> ActasRecepcion { get; } = new()
    {
        new()
        {
            IdActa = "REC-EV-001",
            IdEvento = "EV-001",
            Evento = "Taller de Inteligencia Artificial Generativa",
            Espacio = "Laboratorio de Cómputo V-203",
            Ubicacion = "Pabellón V, 2.º piso",
            Organizador = "Círculo de IA PUCP",
            ResponsableEntrega = "Jorge Paredes (Infraestructura / Admin)",
            ResponsableRecepcion = "Luciana Pastor (Círculo de IA PUCP)",
            FechaHoraRegistro = new DateTime(2026, 11, 5, 14, 30, 0),
            EstadoEspacio = "BUENO",
            MobiliarioCompleto = true,
            ObservacionesEntrega = "Se entrega con 40 computadoras de escritorio operativas y 1 proyector con cables HDMI.",
            Inventario = new()
            {
                new() { IdItem = 4, Nombre = "Computadoras de escritorio", CantidadEsperada = 40, CantidadVerificada = 40, Estado = "DISPONIBLE" },
                new() { IdItem = 5, Nombre = "Pizarra acrílica", CantidadEsperada = 1, CantidadVerificada = 1, Estado = "DISPONIBLE" }
            }
        },
        new()
        {
            IdActa = "REC-EV-002",
            IdEvento = "EV-002",
            Evento = "Congreso de Derecho Constitucional 2026",
            Espacio = "Auditorio de Derecho",
            Ubicacion = "Facultad de Derecho",
            Organizador = "Facultad de Derecho",
            ResponsableEntrega = "Jorge Paredes (Infraestructura / Admin)",
            ResponsableRecepcion = "Dra. Elena Ramos (Decanato)",
            FechaHoraRegistro = new DateTime(2026, 11, 12, 8, 30, 0),
            EstadoEspacio = "BUENO",
            MobiliarioCompleto = true,
            ObservacionesEntrega = "Auditorio impecable, 4 micrófonos inalámbricos probados, podio y butacas completas.",
            Inventario = new()
            {
                new() { IdItem = 1, Nombre = "Proyector multimedia", CantidadEsperada = 2, CantidadVerificada = 2, Estado = "DISPONIBLE" },
                new() { IdItem = 2, Nombre = "Micrófono inalámbrico", CantidadEsperada = 4, CantidadVerificada = 4, Estado = "DISPONIBLE" },
                new() { IdItem = 3, Nombre = "Butacas", CantidadEsperada = 250, CantidadVerificada = 250, Estado = "DISPONIBLE" }
            }
        },
        new()
        {
            IdActa = "REC-EV-012",
            IdEvento = "EV-012",
            Evento = "Meetup de Machine Learning",
            Espacio = "Salón E-301",
            Ubicacion = "Pabellón E, 3.er piso",
            Organizador = "Círculo de IA PUCP",
            ResponsableEntrega = "Jorge Paredes (Infraestructura / Admin)",
            ResponsableRecepcion = "Luciana Pastor (Círculo de IA PUCP)",
            FechaHoraRegistro = new DateTime(2026, 10, 15, 16, 45, 0),
            EstadoEspacio = "BUENO",
            MobiliarioCompleto = true,
            ObservacionesEntrega = "45 carpetas y conexión HDMI habilitada.",
            Inventario = new()
            {
                new() { IdItem = 6, Nombre = "Carpetas", CantidadEsperada = 45, CantidadVerificada = 45, Estado = "DISPONIBLE" },
                new() { IdItem = 7, Nombre = "Proyector", CantidadEsperada = 1, CantidadVerificada = 1, Estado = "DISPONIBLE" }
            }
        }
    };

    // Actas de Salida / Devolución final (al concluir el evento)
    public static List<ActaSalidaVM> ActasSalida { get; } = new()
    {
        new()
        {
            IdActa = "SAL-EV-001",
            IdActaRecepcion = "REC-EV-001",
            IdEvento = "EV-001",
            Evento = "Taller de Inteligencia Artificial Generativa",
            Espacio = "Laboratorio de Cómputo V-203",
            Ubicacion = "Pabellón V, 2.º piso",
            Organizador = "Círculo de IA PUCP",
            ResponsableRecepcion = "Jorge Paredes (Infraestructura / Admin)",
            ResponsableEntrega = "Luciana Pastor (Círculo de IA PUCP)",
            FechaHoraRegistro = new DateTime(2026, 11, 5, 18, 15, 0),
            EstadoEspacio = "BUENO",
            EstadoEquipamientoFinal = "Equipos informáticos y proyector apagados y en perfecto orden",
            HuboDanios = false,
            DetalleDanios = "",
            Puntaje = 5,
            Vistado = true,
            Inventario = new()
            {
                new() { IdItem = 4, Nombre = "Computadoras de escritorio", CantidadEsperada = 40, CantidadVerificada = 40, Estado = "DISPONIBLE" },
                new() { IdItem = 5, Nombre = "Pizarra acrílica", CantidadEsperada = 1, CantidadVerificada = 1, Estado = "DISPONIBLE" }
            }
        },
        new()
        {
            IdActa = "SAL-EV-012",
            IdActaRecepcion = "REC-EV-012",
            IdEvento = "EV-012",
            Evento = "Meetup de Machine Learning",
            Espacio = "Salón E-301",
            Ubicacion = "Pabellón E, 3.er piso",
            Organizador = "Círculo de IA PUCP",
            ResponsableRecepcion = "Jorge Paredes (Infraestructura / Admin)",
            ResponsableEntrega = "Luciana Pastor (Círculo de IA PUCP)",
            FechaHoraRegistro = new DateTime(2026, 10, 15, 19, 20, 0),
            EstadoEspacio = "REGULAR",
            EstadoEquipamientoFinal = "Proyector con cable dañado y 2 sillas rayadas",
            HuboDanios = true,
            DetalleDanios = "Cable HDMI roto en la conexión y 2 sillas rayadas con plumón indeleble.",
            Puntaje = 2,
            Vistado = false, // Sin visto bueno -> el organizador pierde oportunidad para futuras reservas
            Inventario = new()
            {
                new() { IdItem = 6, Nombre = "Carpetas", CantidadEsperada = 45, CantidadVerificada = 43, Estado = "DANIADO", Observacion = "2 sillas dañadas" },
                new() { IdItem = 7, Nombre = "Proyector", CantidadEsperada = 1, CantidadVerificada = 1, Estado = "DANIADO", Observacion = "Cable HDMI roto" }
            }
        }
    };
    // =================================================================
    // FIRMAS DIGITALES DE LAS ACTAS (RF-10 y RF-11)
    // Las actas históricas de los datos de prueba ya están firmadas por
    // ambas partes. Se deja SAL-EV-012 pendiente de la firma del
    // organizador para poder demostrar el flujo de firma en el laboratorio.
    // =================================================================
    static DatosDemo()
    {
                foreach (var a in ActasRecepcion)
        {
            a.FirmaAdministrador ??= FirmaDigitalVM.Generar(a.IdActa, a.ResponsableEntrega,
                "Administrador del espacio", a.FechaHoraRegistro);

            // REC-EV-002 (Facultad de Derecho) queda pendiente para demostrar
            // la firma de una Autoridad que es responsable de su propio evento.
            if (a.IdActa != "REC-EV-002")
            {
                a.FirmaOrganizador ??= FirmaDigitalVM.Generar(a.IdActa, a.ResponsableRecepcion,
                    "Organizador responsable", a.FechaHoraRegistro.AddMinutes(25));
            }
        }

        foreach (var a in ActasSalida)
        {
            a.FirmaAdministrador ??= FirmaDigitalVM.Generar(a.IdActa, a.ResponsableRecepcion,
                "Administrador del espacio", a.FechaHoraRegistro);

            if (a.IdActa != "SAL-EV-012")
            {
                a.FirmaOrganizador ??= FirmaDigitalVM.Generar(a.IdActa, a.ResponsableEntrega,
                    "Organizador responsable", a.FechaHoraRegistro.AddMinutes(40));
            }
        }
    }

    // Actas que el administrador ya firmó y esperan la firma del organizador.
    public static List<ActaRecepcionVM> RecepcionesPendientesDeFirma(Func<string, bool> esDelOrganizador) =>
        ActasRecepcion.Where(a => a.PendienteFirmaOrganizador && esDelOrganizador(a.Organizador))
                      .OrderBy(a => a.FechaHoraRegistro).ToList();

    public static List<ActaSalidaVM> SalidasPendientesDeFirma(Func<string, bool> esDelOrganizador) =>
        ActasSalida.Where(a => a.PendienteFirmaOrganizador && esDelOrganizador(a.Organizador))
                   .OrderBy(a => a.FechaHoraRegistro).ToList();
    public static ActaRecepcionVM? BuscarActaRecepcion(string? id) =>
        ActasRecepcion.FirstOrDefault(a => a.IdActa == id);

    public static ActaSalidaVM? BuscarActaSalida(string? id) =>
        ActasSalida.FirstOrDefault(a => a.IdActa == id);

    public static ActaRecepcionVM? BuscarActaRecepcionPorEvento(string? idEvento) =>
        ActasRecepcion.FirstOrDefault(a => a.IdEvento == idEvento);

    public static ActaSalidaVM? BuscarActaSalidaPorEvento(string? idEvento) =>
        ActasSalida.FirstOrDefault(a => a.IdEvento == idEvento);

    public static void GuardarActaRecepcion(ActaRecepcionVM acta)
    {
        var existe = ActasRecepcion.FindIndex(a => a.IdActa == acta.IdActa);
        if (existe >= 0) ActasRecepcion[existe] = acta;
        else ActasRecepcion.Insert(0, acta);
    }

    public static void GuardarActaSalida(ActaSalidaVM acta)
    {
        var existe = ActasSalida.FindIndex(a => a.IdActa == acta.IdActa);
        if (existe >= 0) ActasSalida[existe] = acta;
        else ActasSalida.Insert(0, acta);
    }


    // =================================================================
    // REPUTACIÓN DE LOS ORGANIZADORES (RF-08 y RF-11)
    // Refleja Organizador.rating y Organizador.tieneOportunidad del backend
    // Java. La autoridad y el administrador la consultan antes de decidir.
    // =================================================================
    public static List<OrganizadorVM> Organizadores { get; } = new()
    {
        new() { IdOrganizador = 1, Nombre = "Círculo de IA PUCP", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Agrupación estudiantil reconocida", Correo = "circulo.ia@pucp.edu.pe",
            Descripcion = "Agrupación de estudiantes de Ingeniería Informática dedicada a difundir la inteligencia artificial en el campus.",
            TieneOportunidad = true },
        new() { IdOrganizador = 2, Nombre = "Facultad de Derecho", Categoria = "AUTORIDADES_UNIDAD_ACADEMICA",
            Cargo = "Unidad académica", Correo = "decanato.derecho@pucp.edu.pe",
            Descripcion = "Decanato de la Facultad de Derecho.", TieneOportunidad = true },
        new() { IdOrganizador = 3, Nombre = "Centro Federado de Arte", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Centro federado", Correo = "cf.arte@pucp.edu.pe",
            Descripcion = "Representación estudiantil de la Facultad de Arte y Diseño.", TieneOportunidad = true },
        new() { IdOrganizador = 4, Nombre = "Facultad de Arquitectura", Categoria = "AUTORIDADES_UNIDAD_ACADEMICA",
            Cargo = "Unidad académica", Correo = "decanato.arquitectura@pucp.edu.pe",
            Descripcion = "Decanato de la Facultad de Arquitectura y Urbanismo.", TieneOportunidad = true },
        new() { IdOrganizador = 5, Nombre = "IEEE Computer Society PUCP", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Rama estudiantil", Correo = "ieee.cs@pucp.edu.pe",
            Descripcion = "Rama estudiantil IEEE Computer Society.", TieneOportunidad = true },
        new() { IdOrganizador = 6, Nombre = "Club Blockchain PUCP", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Agrupación estudiantil reconocida", Correo = "blockchain@pucp.edu.pe",
            Descripcion = "Comunidad de estudio de tecnologías descentralizadas.", TieneOportunidad = true },
        new() { IdOrganizador = 7, Nombre = "AIESEC PUCP", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Agrupación estudiantil reconocida", Correo = "aiesec@pucp.edu.pe",
            Descripcion = "Organización de liderazgo e intercambio juvenil.", TieneOportunidad = true },
        new() { IdOrganizador = 8, Nombre = "Grupo Literario Palabra", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Agrupación estudiantil", Correo = "palabra@pucp.edu.pe",
            Descripcion = "Taller permanente de narrativa y poesía.", TieneOportunidad = true },
        new() { IdOrganizador = 9, Nombre = "Bolsa de Trabajo PUCP", Categoria = "CARGOS_ADMINISTRATIVOS",
            Cargo = "Oficina institucional", Correo = "bolsadetrabajo@pucp.edu.pe",
            Descripcion = "Oficina de empleabilidad y vinculación con empresas.", TieneOportunidad = true },
        new() { IdOrganizador = 10, Nombre = "Sección de Ingeniería Civil", Categoria = "CARGOS_ACADEMICOS",
            Cargo = "Sección académica", Correo = "civil@pucp.edu.pe",
            Descripcion = "Sección académica del Departamento de Ingeniería.", TieneOportunidad = true },
        new() { IdOrganizador = 11, Nombre = "Colectivo Diseño PUCP", Categoria = "AGRUPACION_ESTUDIANTIL",
            Cargo = "Agrupación estudiantil", Correo = "colectivodiseno@pucp.edu.pe",
            Descripcion = "Colectivo de estudiantes de Diseño Gráfico e Industrial.", TieneOportunidad = true },
    };

    // Recalcula rating, actas evaluadas e incidentes a partir de las actas de
    // salida registradas, igual que Organizador.calcularRating() en Java.
    public static OrganizadorVM? BuscarOrganizador(string? nombre)
    {
        if (string.IsNullOrWhiteSpace(nombre)) return null;

        var organizador = Organizadores.FirstOrDefault(o =>
            string.Equals(o.Nombre, nombre, StringComparison.OrdinalIgnoreCase));
        if (organizador is null) return null;

        var actas = ActasSalida.Where(a =>
            string.Equals(a.Organizador, organizador.Nombre, StringComparison.OrdinalIgnoreCase)).ToList();

        organizador.ActasEvaluadas = actas.Count;
        organizador.IncidentesRegistrados = actas.Count(a => a.HuboDanios);
        organizador.Rating = actas.Count == 0
            ? 5.0
            : Math.Round(actas.Average(a => (double)a.Puntaje), 2);
        organizador.TieneOportunidad = actas.Count == 0 || actas.OrderBy(a => a.FechaHoraRegistro).Last().Vistado;
        organizador.EventosOrganizados = Eventos.Count(e =>
            string.Equals(e.Organizador, organizador.Nombre, StringComparison.OrdinalIgnoreCase));

        return organizador;
    }

    // Eventos publicados de un organizador (para el enlace del catálogo, RF-06).
    public static List<EventoVM> EventosDeOrganizador(string? organizador, bool soloPublicados = true) =>
        Eventos
            .Where(e => string.Equals(e.Organizador, organizador, StringComparison.OrdinalIgnoreCase))
            .Where(e => !soloPublicados || e.Estado is "APROBADO" or "REPROGRAMADO")
            .OrderBy(e => e.Fecha)
            .ToList();

    // Nivel de prioridad de cada CategoriaUsuario (igual que el enum Java: 1 = mayor prioridad).
    public static int NivelPrioridad(string categoria) => categoria switch
    {
        "ALTAS_AUTORIDADES" => 1,
        "AUTORIDADES_UNIDAD_ACADEMICA" => 2,
        "CARGOS_ACADEMICOS" or "CARGOS_ADMINISTRATIVOS" => 3,
        "AGRUPACION_ESTUDIANTIL" or "PERSONAL_ADMINISTRATIVO" => 4,
        _ => 5
    };

    // Métodos de apoyo SOLO para buscar datos de ejemplo por id (no es lógica de negocio).
    // Devuelven null si el código no existe (para mostrar "no encontrado").
    public static EventoVM? BuscarEvento(string? id) => Eventos.FirstOrDefault(e => e.IdEvento == id);
    public static EspacioVM? BuscarEspacio(int? id) => Espacios.FirstOrDefault(e => e.IdEspacio == id);
    public static SolicitudVM? BuscarSolicitud(int id) => Solicitudes.FirstOrDefault(s => s.IdAprobacion == id);

    public static EventoVM ObtenerEvento(string? id) =>
        Eventos.FirstOrDefault(e => e.IdEvento == id) ?? Eventos[0];
    // =================================================================
    // DECISIÓN DE APROBACIÓN (RF-08)
    // Antes "Registrar decisión" solo escribía en la bitácora y volvía a
    // la bandeja: la solicitud seguía PENDIENTE. Ahora:
    //  - Autoridad aprueba  → se crea el paso del Administrador del espacio.
    //  - Administrador aprueba → el evento pasa a APROBADO y se publica.
    //  - Cualquiera rechaza → el evento pasa a RECHAZADO (motivo obligatorio).
    // =================================================================
    public static void RegistrarDecision(SolicitudVM solicitud, bool aprobar, string motivo,
                                         string observacion, string responsable)
    {
        if (solicitud.Estado != "PENDIENTE") return;

        var evento = BuscarEvento(solicitud.IdEvento);
        solicitud.Estado = aprobar ? "APROBADO" : "RECHAZADO";
        solicitud.FechaRespuesta = DateTime.Now;
        solicitud.Responsable = responsable;
        solicitud.MotivoRechazo = aprobar ? "" : motivo.Trim();
        solicitud.Observacion = aprobar ? observacion.Trim() : "";

        if (evento is null) return;

        var esPasoAutoridad = solicitud.TipoAprobacion == "AUTORIDAD";

        if (!aprobar)
        {
            evento.Estado = "RECHAZADO";
            // Si la autoridad rechaza, el paso del administrador ya no corresponde.
            Solicitudes.RemoveAll(s => s.IdEvento == evento.IdEvento
                                       && s.TipoAprobacion == "ADMINISTRADOR_ESPACIO"
                                       && s.Estado == "PENDIENTE");

            Notificar("Organizador", "Solicitud rechazada",
                $"{evento.Nombre} fue rechazada {(esPasoAutoridad ? "en el visto bueno de la autoridad" : "por el administrador del espacio")}. Motivo: {solicitud.MotivoRechazo}",
                "bi-x-circle", evento.IdEvento, Rutas.SolicitudSeguimiento(evento.IdEvento));
            return;
        }

        if (esPasoAutoridad)
        {
            // Paso 2: ahora decide el administrador del espacio.
            var yaExiste = Solicitudes.Any(s => s.IdEvento == evento.IdEvento && s.TipoAprobacion == "ADMINISTRADOR_ESPACIO");
            if (!yaExiste)
            {
                Solicitudes.Add(new SolicitudVM
                {
                    IdAprobacion = Solicitudes.Max(s => s.IdAprobacion) + 1,
                    IdEvento = evento.IdEvento,
                    Organizador = solicitud.Organizador,
                    Categoria = solicitud.Categoria,
                    NivelPrioridad = solicitud.NivelPrioridad,
                    FechaEmision = DateTime.Now,
                    Estado = "PENDIENTE",
                    TipoAprobacion = "ADMINISTRADOR_ESPACIO",
                    TieneConflicto = solicitud.TieneConflicto,
                    PosicionListaEspera = solicitud.PosicionListaEspera
                });
            }

            Notificar("Organizador", "Visto bueno otorgado",
                $"La autoridad dio su visto bueno a {evento.Nombre}. Ahora la evalúa el administrador del espacio.",
                "bi-patch-check", evento.IdEvento, Rutas.SolicitudSeguimiento(evento.IdEvento));
            Notificar("Administrador", "Nueva solicitud por aprobar",
                $"{evento.Organizador} solicita {evento.Espacio} para {evento.Nombre} ({evento.Fecha:dd/MM/yyyy}).",
                "bi-building-check", evento.IdEvento, Rutas.AprobacionesAdministrador);
            return;
        }

        // Paso final: el administrador aprueba y el evento se publica.
        evento.Estado = "APROBADO";
        Notificar("Organizador", "Evento aprobado",
            $"{evento.Nombre} fue aprobado y ya está publicado en el catálogo. El administrador preparará el acta de entrega del espacio.",
            "bi-check-circle", evento.IdEvento, Rutas.EventoVer(evento.IdEvento));
    }
    // =================================================================
    // GESTIÓN DE NOTIFICACIONES (RF-12)
    // Inserta una nueva notificación al inicio de la lista de notificaciones.
    // =================================================================
    public static void Notificar(string destino, string asunto, string mensaje, string icono, string idEvento, string enlace)
    {
        var nuevoId = Notificaciones.Count == 0 ? 1 : Notificaciones.Max(n => n.IdNotificacion) + 1;
        Notificaciones.Insert(0, new NotificacionVM
        {
            IdNotificacion = nuevoId,
            Destino = destino,
            Asunto = asunto,
            Mensaje = mensaje,
            Icono = icono,
            IdEvento = idEvento,
            Enlace = enlace,
            FechaEnvio = DateTime.Now,
            Estado = "ENVIADA"
        });
    }
    // =================================================================
    // CONFLICTOS DE OCUPACIÓN Y REGLA DE LAS 48 HORAS (RF-04 y RF-09)
    // =================================================================

    // Eventos vigentes que se cruzan con el horario pedido en un espacio.
    // Un evento RECHAZADO o CANCELADO ya no ocupa el espacio.
    public static List<EventoVM> EventosEnConflicto(int idEspacio, DateOnly fecha,
                                                    TimeOnly inicio, TimeOnly fin,
                                                    string? idEventoExcluido = null)
    {
        var espacio = BuscarEspacio(idEspacio);
        if (espacio is null) return new List<EventoVM>();

        return Eventos
            .Where(e => e.Espacio == espacio.Nombre)
            .Where(e => e.IdEvento != idEventoExcluido)
            .Where(e => e.Fecha == fecha)
            .Where(e => e.Estado is not ("RECHAZADO" or "CANCELADO"))
            .Where(e => e.HoraInicio < fin && inicio < e.HoraFin)
            .OrderBy(e => e.HoraInicio)
            .ToList();
    }

    // Bloqueo absoluto: el espacio está en mantenimiento en esa fecha.
    public static bool EnMantenimiento(int idEspacio, DateOnly fecha)
    {
        var espacio = BuscarEspacio(idEspacio);
        if (espacio is null) return false;
        if (espacio.Estado != "EN_MANTENIMIENTO") return false;
        if (espacio.FechaInicioMant is null || espacio.FechaFinMant is null) return true;
        return fecha >= espacio.FechaInicioMant && fecha <= espacio.FechaFinMant;
    }

    // Primer horario libre sugerido el mismo día, en bloques de 30 minutos.
    public static TimeOnly? SugerirHorarioLibre(int idEspacio, DateOnly fecha,
                                                TimeOnly inicio, TimeOnly fin,
                                                string? idEventoExcluido = null)
    {
        var duracion = fin - inicio;
        var candidato = inicio;
        var limite = new TimeOnly(21, 0);

        while (candidato.Add(duracion) <= limite)
        {
            candidato = candidato.AddMinutes(30);
            var finCandidato = candidato.Add(duracion);
            if (finCandidato > limite) break;

            if (EventosEnConflicto(idEspacio, fecha, candidato, finCandidato, idEventoExcluido).Count == 0)
                return candidato;
        }
        return null;
    }

    // Horas que faltan para que empiece el evento (negativo si ya pasó).
    public static double HorasParaInicio(EventoVM evento) =>
        (evento.Fecha.ToDateTime(evento.HoraInicio) - DateTime.Now).TotalHours;

    // RF-09: el administrador solo puede cancelar con 48 h o más de anticipación.
    public static bool PuedeCancelarAdministrador(EventoVM evento) =>
        (evento.Estado is "APROBADO" or "REPROGRAMADO") && HorasParaInicio(evento) >= 48;

    public static bool PuedeReprogramar(EventoVM evento) =>
        (evento.Estado is "APROBADO" or "REPROGRAMADO" or "CANCELADO" or "PENDIENTE")
        && HorasParaInicio(evento) > 0;

    public static EspacioVM ObtenerEspacio(int id) =>
        Espacios.FirstOrDefault(e => e.IdEspacio == id) ?? Espacios[0];

    // Texto para mostrar los valores de los enums de Java con tildes y ñ.
    // El valor interno no cambia (por ejemplo DANIADO), para que coincida con el backend.
    private static readonly Dictionary<string, string> textos = new()
    {
        ["DANIADO"] = "Dañado",
        ["DE_BAJA"] = "De baja",
        ["EN_MANTENIMIENTO"] = "En mantenimiento",
        ["HIBRIDO"] = "Híbrido",
        ["HACKATON"] = "Hackatón",
        ["SALON"] = "Aula / Salón de clase",
        ["LABORATORIO"] = "Laboratorio de cómputo",
        ["AUDITORIO"] = "Auditorio",
        ["CANCHA_DEPORTIVA"] = "Cancha deportiva",
        ["SALA_ESTUDIO"] = "Sala de estudio",
        ["SALA_USOS_MULTIPLES"] = "Sala de usos múltiples",
        ["AREA_VERDE"] = "Área verde / espacio abierto",
        ["ALTAS_AUTORIDADES"] = "Altas autoridades",
        ["AUTORIDADES_UNIDAD_ACADEMICA"] = "Autoridades de unidad académica",
        ["CARGOS_ACADEMICOS"] = "Cargos académicos",
        ["CARGOS_ADMINISTRATIVOS"] = "Cargos administrativos",
        ["AGRUPACION_ESTUDIANTIL"] = "Agrupación estudiantil",
        ["PERSONAL_ADMINISTRATIVO"] = "Personal administrativo",
        ["LEIDA"] = "Leída",
        ["ADMINISTRADOR_ESPACIO"] = "Administrador de espacio",
        ["CONFIRMADA"] = "Confirmada",
    };

    public static string Etiqueta(string valorEnum) =>
        string.IsNullOrEmpty(valorEnum) ? "" :
        textos.TryGetValue(valorEnum, out var texto) ? texto :
        char.ToUpper(valorEnum[0]) + valorEnum[1..].ToLower().Replace('_', ' ');
    public static List<EventoRealizadoVM> EventosRealizados { get; } = new()
    {
        new() { IdEvento = "EV-101", Nombre = "Taller de Git y GitHub", TipoEvento = "TALLER", Facultad = "Ciencias e Ingeniería", Espacio = "Laboratorio de Cómputo V-203", Fecha = new DateOnly(2026, 9, 8), Inscritos = 38, Asistentes = 31 },
        new() { IdEvento = "EV-102", Nombre = "Charla de Ciberseguridad", TipoEvento = "CHARLA", Facultad = "Ciencias e Ingeniería", Espacio = "Auditorio de Ciencias e Ingeniería", Fecha = new DateOnly(2026, 9, 15), Inscritos = 210, Asistentes = 164 },
        new() { IdEvento = "EV-103", Nombre = "Conversatorio de Literatura Peruana", TipoEvento = "CHARLA", Facultad = "Letras y Ciencias Humanas", Espacio = "Salón E-301", Fecha = new DateOnly(2026, 9, 17), Inscritos = 45, Asistentes = 36 },
        new() { IdEvento = "EV-104", Nombre = "Feria de Voluntariado", TipoEvento = "FERIA", Facultad = "Ciencias Sociales", Espacio = "Jardín de Letras", Fecha = new DateOnly(2026, 9, 24), Inscritos = 420, Asistentes = 305 },
        new() { IdEvento = "EV-105", Nombre = "Hackatón de Datos Abiertos", TipoEvento = "HACKATON", Facultad = "Ciencias e Ingeniería", Espacio = "Sala de Usos Múltiples del CIA", Fecha = new DateOnly(2026, 9, 27), Inscritos = 110, Asistentes = 92 },
        new() { IdEvento = "EV-106", Nombre = "Seminario de Arquitectura Bioclimática", TipoEvento = "CHARLA", Facultad = "Arquitectura y Urbanismo", Espacio = "Aula Magna", Fecha = new DateOnly(2026, 10, 1), Inscritos = 160, Asistentes = 118 },
        new() { IdEvento = "EV-107", Nombre = "Taller de Excel Avanzado", TipoEvento = "TALLER", Facultad = "Gestión y Alta Dirección", Espacio = "Laboratorio de Cómputo V-203", Fecha = new DateOnly(2026, 10, 6), Inscritos = 40, Asistentes = 22 },
        new() { IdEvento = "EV-108", Nombre = "Congreso de Psicología Educativa", TipoEvento = "CONGRESO", Facultad = "Ciencias Sociales", Espacio = "Aula Magna", Fecha = new DateOnly(2026, 10, 9), Inscritos = 175, Asistentes = 151 },
        new() { IdEvento = "EV-109", Nombre = "Taller de Diseño de Afiches", TipoEvento = "TALLER", Facultad = "Arte y Diseño", Espacio = "Salón E-301", Fecha = new DateOnly(2026, 10, 13), Inscritos = 30, Asistentes = 27 },
        new() { IdEvento = "EV-110", Nombre = "Charla de Emprendimiento Estudiantil", TipoEvento = "CHARLA", Facultad = "Gestión y Alta Dirección", Espacio = "Sala de Usos Múltiples del CIA", Fecha = new DateOnly(2026, 10, 15), Inscritos = 95, Asistentes = 60 },
        new() { IdEvento = "EV-111", Nombre = "Feria de Carreras FCI", TipoEvento = "FERIA", Facultad = "Ciencias e Ingeniería", Espacio = "Jardín de Letras", Fecha = new DateOnly(2026, 10, 20), Inscritos = 480, Asistentes = 390 },
        new() { IdEvento = "EV-112", Nombre = "Conferencia de IA Responsable", TipoEvento = "CONGRESO", Facultad = "Ciencias e Ingeniería", Espacio = "Auditorio de Ciencias e Ingeniería", Fecha = new DateOnly(2026, 10, 22), Inscritos = 290, Asistentes = 247 },
        new() { IdEvento = "EV-113", Nombre = "Taller de Python Intermedio", TipoEvento = "TALLER", Facultad = "Ciencias e Ingeniería", Espacio = "Laboratorio de Cómputo V-203", Fecha = new DateOnly(2026, 10, 23), Inscritos = 40, Asistentes = 35 },
    };

}
