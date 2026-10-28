# Eventia - Sistema Web de Gestión Integral de Eventos Universitaros

**PONTIFICIA UNIVERSIDAD CATÓLICA DEL PERÚ**  
**FACULTAD DE CIENCIAS E INGENIERÍA**  
**Curso:** PROGRAMACIÓN 3  
**Proyecto:** Desarrollo del Sistema Web Eventia (Tarea Académica)  
**Equipo:** Six Seven  
**Docente:** ALLASI BARDALES, DAVID ENRIQUE  
**Año:** Lima, 2026  

---

## 👥 Integrantes / Autores

| Nombre Completo | Código PUCP |
| :--- | :--- |
| **PASTOR FORTÚN, LUCIANA MURIEL** | 20220401 |
| **NAVARRO COLLAO, WALTER JUNIOR** | 20211038 |
| **RAMIREZ GUZMAN, ANTONIO VALENTINO** | 20212601 |
| **SERNA GARRAMPIE, ASTRID CAROLINA** | 20210958 |
| **GÁLVEZ RIEGA, FERNANDO MANUEL** | 20192547 |
| **NECIOSUP SOSA, JEAN PIERRE** | 20173056 |

---

## 📋 Tabla de Contenidos

1. [Introducción](#1-introducción)
2. [Objetivos y Resultados](#2-objetivos-y-resultados)
   - [Objetivo General](#objetivo-general)
   - [Objetivos Específicos](#objetivos-específicos)
   - [Resultados Esperados](#resultados-esperados)
3. [Planificación del Desarrollo del Sistema Web](#3-planificación-del-desarrollo-del-sistema-web)
4. [Descripción del Negocio](#4-descripción-del-negocio)
5. [Descripción del Producto de Software](#5-descripción-del-producto-de-software)
6. [Catálogo de Requerimientos](#6-catálogo-de-requerimientos)
   - [Actores del Sistema](#actores-del-sistema)
   - [Requisitos Funcionales](#61-requisitos-funcionales)
   - [Requisitos No Funcionales](#62-requisitos-no-funcionales)
7. [Diagrama Físico de la Base de Datos y Arquitectura](#7-diagrama-físico-de-la-base-de-datos-y-arquitectura)
8. [Uso de la IA Generativa](#8-uso-de-la-ia-generativa)
9. [Conclusiones](#9-conclusiones)
10. [Referencias](#10-referencias)
11. [Anexos](#11-anexos)

---

## 1. Introducción

El presente documento expone de manera detallada el desarrollo progresivo y la fundamentación técnica de la Tarea Académica (TA) correspondiente al curso de **Programación 3**. Para la realización de este proyecto integrador, el equipo de trabajo ha conceptualizado, diseñado e implementado **"Eventia"**, una aplicación web transaccional orientada a la gestión integral y centralización de los diversos eventos académicos, culturales y profesionales que se desarrollan dentro del entorno universitario.

A lo largo del presente semestre académico, se construirá esta solución tecnológica aplicando un modelo robusto de **arquitectura de software distribuida**. Este enfoque arquitectónico integrará una capa de lógica de negocio y persistencia de datos (*back-end*) desarrollada íntegramente en el lenguaje de programación **JAVA**, con una capa de presentación interactiva (*front-end*) diseñada en **C#**.

---

## 2. Objetivos y Resultados

### Objetivo General
Diseñar, desarrollar e implementar una aplicación web transaccional escalable que brinde soporte integral y automatizado a los procesos de gestión de eventos de la universidad. Este desarrollo se realizará aplicando rigurosamente los principios de diseño de software, las buenas prácticas de programación orientada a objetos (POO) y los patrones de arquitectura distribuida impartidos en el curso de Programación 3, garantizando así un producto de alta calidad técnica.

### Objetivos Específicos
- **Desarrollar la capa de lógica de negocio (back-end)** utilizando el lenguaje de programación **JAVA**, asegurando el correcto encapsulamiento de las reglas del negocio y la integridad de las transacciones hacia la base de datos.
- **Diseñar e implementar las interfaces gráficas de usuario (front-end)** utilizando el lenguaje **C#**, garantizando una experiencia de usuario (UX) intuitiva, fluida y con validaciones de datos precisas en el lado del cliente.
- **Establecer una integración eficiente, bidireccional y segura** entre los entornos de JAVA y C# a través de la publicación y consumo de servicios web (SOAP o REST).
- **Garantizar que toda la información crítica del dominio del sistema** (gestión de usuarios, catálogo de eventos, control de inscripciones y administración de espacios físicos) pueda ser gestionada integralmente mediante operaciones CRUD (Crear, Leer, Actualizar, Eliminar).

### Resultados Esperados
Como resultado tangible del desarrollo de esta Tarea Académica, se espera obtener un producto de software **100% funcional, estable y seguro**, que cumpla de manera estricta y verificable con todo el catálogo de Requerimientos Funcionales y No Funcionales definidos en las fases iniciales del proyecto.

Al finalizar el ciclo académico, la plataforma **Eventia** demostrará la capacidad de conectarse de manera concurrente a una base de datos relacional, procesar múltiples transacciones simultáneas sin pérdida de datos, y generar reportes estadísticos para la toma de decisiones. Asimismo, el sistema deberá ejecutarse sin errores de compilación ni fallos en tiempo de ejecución, asegurando su compatibilidad tanto en los equipos personales de los estudiantes como en la infraestructura de los laboratorios del curso.

---

## 3. Planificación del Desarrollo del Sistema Web

> **Horario Semanal de Trabajo:** Sábados y Domingos de 3:00 pm a 8:00 pm.

| Semana | Días | Actividades a realizar | Entregable |
| :---: | :--- | :--- | :--- |
| **Semana 1** | Sábado 22 y Domingo 23 de agosto | • Redacción de la descripción del producto de software (máx. 2 párrafos).<br>• Redacción de la descripción del negocio (máx. 2 párrafos).<br>• Inicio de la recolección y redacción del Catálogo de Requerimientos Funcionales y No Funcionales. | Preparación Lab2 |
| **Semana 2** | Sábado 29 y Domingo 30 de agosto | • Cierre del Catálogo de Requerimientos.<br>• Programación en JAVA de las clases del estado con todas sus características.<br>• Revisión final de artefactos. | **Presentación Lab2 (02/09)** |
| **Semana 3** | Sábado 5 y Domingo 6 de setiembre | • Levantamiento de observaciones del Lab 02.<br>• Diseño del Diagrama Físico de BD y creación del SCRIPT SQL de tablas.<br>• Programación en JAVA: Inicio de la capa de dominio. | Preparación Lab4 |
| **Semana 4** | Sábado 12 y Domingo 13 de setiembre | • Programación en JAVA: Capa de persistencia (CRUD).<br>• Creación de Scripts SQL de Procedimientos Almacenados (Insertar, Actualizar, Eliminar, Listar).<br>• Programación del método main() o clases TEST para evidenciar el CRUD de al menos 4 entidades. | **Presentación Lab4 (16/09)** |
| **Semana 5** | Sábado 18 y Domingo 20 de setiembre | • Levantamiento de observaciones del Lab 04.<br>• Programación en JAVA: Completar la capa de dominio al 100%.<br>• Programación en JAVA: Completar la capa de persistencia al 100%. | Preparación Lab7 |
| **Semana 6** | Sábado 26 y Domingo 27 de setiembre | • Programación en JAVA: Implementación de la capa de Lógica de Negocio al 100%.<br>• Revisión y actualización de todos los SCRIPTS SQL (Tablas y Procedimientos). | Preparación Lab7 |
| **Semana 7** | Sábado 3 y Domingo 4 de octubre | • Programación en C#: Desarrollo de las interfaces gráficas de usuario (Capa de Presentación).<br>• Integración y pruebas locales. | **Presentación Lab7 (07/10)** |
| **Semana 8** | Sábado 10 y Domingo 11 de octubre | • Levantamiento de observaciones del Lab 07.<br>• Mejora de las interfaces gráficas en C# (UX/UI). | Preparación Lab9 |
| **Semana 9** | Sábado 17 y Domingo 18 de octubre | • Implementación de la programación distribuida: Enlace entre los proyectos JAVA y C#.<br>• Desarrollo de lógica y validaciones. | Preparación Lab9 |
| **Semana 10** | Sábado 24 y Domingo 25 de octubre | • Alcanzar la implementación del software al 40% de todos los requerimientos con validaciones funcionales.<br>• Consolidación de Scripts SQL actualizados. | **Presentación Lab9 (28/10)** |
| **Semana 11** | Sábado 31 de octubre y Domingo 1 de noviembre | • Levantamiento de observaciones del Lab 09.<br>• Continuación de la implementación de software y programación distribuida. | Preparación Lab11 |
| **Semana 12** | Sábado 7 y Domingo 8 de noviembre | • Alcanzar la implementación del software al 80% de todos los requerimientos con validaciones.<br>• Pruebas de integración entre capas. | **Presentación Lab11 (11/11)** |
| **Semana 13** | Sábado 14 y Domingo 15 de noviembre | • Levantamiento de observaciones del Lab 11.<br>• Alcanzar la implementación del software al 100% de todos los requerimientos con validaciones.<br>• Cierre de Scripts SQL finales. | **Presentación Lab12 (18/11)** |
| **Semana 14** | Sábado 21 y Domingo 22 de noviembre | • Levantamiento de observaciones del Lab 12 (Detalles finales).<br>• Pruebas de sistema completas (Testing exhaustivo y corrección de bugs).<br>• Preparación de la sustentación y demostración en vivo. | **Presentación Final (23/11 - 26/11)** |

---

## 4. Descripción del Negocio

El sistema **Eventia** está concebido para brindar soporte tecnológico directo a la Dirección de Tecnologías de Información (DTIC), así como a las distintas facultades, departamentos académicos e intendencias de la universidad que tienen a su cargo la gestión de la vida académica e institucional. En la actualidad, la institución enfrenta el desafío operativo de manejar información altamente fragmentada: las convocatorias a conferencias, talleres y congresos se difunden de manera aislada a través de múltiples canales no estandarizados (correos, redes sociales, afiches físicos). Esta falta de centralización dificulta significativamente el descubrimiento de actividades por parte del alumnado, genera cuellos de botella y demoras en los flujos de reserva de espacios físicos para los organizadores, y limita severamente la visibilidad administrativa sobre el índice real de ocupación del campus.

Para mitigar esta problemática, la implementación de **Eventia** estandariza y digitaliza los procesos críticos del negocio. Esto abarca desde la administración completa del catálogo de actividades (abarcando la propuesta inicial, el proceso de aprobación y su posterior ejecución), hasta la gestión inteligente y automatizada de la infraestructura física (aulas, laboratorios y auditorios), concluyendo con el flujo de matrícula o inscripción de los estudiantes a dichas actividades. La sistematización de estos procesos no solo reducirá drásticamente los tiempos de coordinación administrativa y evitará la duplicidad o cruce de horarios en las reservas, sino que también mejorará la comunicación institucional y fomentará una participación estudiantil mucho más activa y organizada.

---

## 5. Descripción del Producto de Software

**Eventia** se define como una plataforma web transaccional de alto rendimiento, diseñada específicamente para centralizar, optimizar y administrar el ciclo de vida completo de los eventos académicos, institucionales y profesionales dentro del campus universitario. El sistema actuará como un ecosistema digital integrado y un punto de encuentro oficial que facilitará una interacción estructurada y transparente entre los diversos actores del proceso: organizadores (docentes, agrupaciones estudiantiles), asistentes (alumnos, invitados externos) y administradores del sistema. A nivel arquitectónico, la solución operará bajo un robusto modelo distribuido, conectando interfaces de usuario dinámicas desarrolladas en C# (capa de presentación) con un potente motor de procesamiento de reglas de negocio programado en JAVA (capa de servicios), comunicándose fluidamente mediante servicios web estandarizados.

A nivel de características funcionales, el software automatizará tareas complejas como la validación y reserva de espacios físicos en tiempo real, el control estricto de aforos máximos para evitar sobreocupación, el procesamiento ágil de las inscripciones de los usuarios y la emisión de notificaciones automáticas ante cambios de estado. Toda la información crítica será administrada mediante un motor de base de datos relacional, lo que asegurará la integridad referencial y transaccional de los registros. Finalmente, el sistema no solo funcionará como una herramienta operativa para registrar, modificar, eliminar y consultar datos de forma centralizada, sino que también proveerá un módulo de análisis capaz de generar reportes estadísticos clave, dotando a la administración de la universidad de métricas valiosas para la toma de decisiones estratégicas.

---

## 6. Catálogo de Requerimientos

### Actores del Sistema

| Actor | Descripción |
| :--- | :--- |
| **Asistentes** | Usuario final que accede a la plataforma para buscar e inscribirse en eventos académicos y profesionales, ver estadísticas de eventos, registrar su participación, realizar feedback de eventos y visualizar el calendario de actividades. |
| **Organizador Estudiantil** | Usuario que crea eventos y publicaciones para los estudiantes. |
| **Administrador** | Usuario que gestiona el sistema integralmente (usuarios, contenidos, reportes). |

---

### 6.1 Requisitos Funcionales

| Código | Descripción | Usuario | Prioridad |
| :---: | :--- | :--- | :---: |
| **RF-01** | El sistema permitirá al usuario iniciar sesión utilizando sus credenciales institucionales de la PUCP y asignará el rol correspondiente (Asistente/Organizador/Administrador). | Asistente / Organizador Estudiantil / Administrador | **Alta** |
| **RF-02** | El sistema permitirá visualizar y buscar los espacios disponibles para reserva dentro de los complejos, infraestructuras multipropósito y facultades de la PUCP, filtrando por fecha, hora de inicio, horas disponibles, y capacidad máxima. | Organizador Estudiantil / Administrador | **Alta** |
| **RF-03** | El sistema permitirá al organizador enviar un formulario con los detalles del evento una vez enviada la solicitud de reserva: título, fecha, hora inicio, hora fin, modalidad (presencial, híbrido o virtual), ubicación, descripción, tipo de evento (seminario, taller, congreso, etc.), facultad a la que pertenece, requisitos para asistir, capacidad de asistentes, archivos multimedia (banner) y URL en caso aplicable. | Organizador Estudiantil / Administrador | **Alta** |
| **RF-04** | El sistema mostrará la información detallada de cada evento en el catálogo, incluyendo título, fecha, hora inicio, hora fin, modalidad, ubicación, descripción, tipo de evento, facultad, requisitos, capacidad, cantidad de inscritos, banner del evento y URL. | Asistente / Organizador Estudiantil / Administrador | **Media** |
| **RF-05** | El sistema permitirá filtrar por tipo de evento (charla/taller/congreso, etc.), modalidad, facultad, lugar y palabras clave desde la página de inicio. | Asistente | **Media** |
| **RF-06** | El sistema impedirá que se reserven el mismo espacio por dos usuarios en horarios que se superpongan. | Organizador Estudiantil / Administrador | **Alta** |
| **RF-07** | El sistema permitirá desde una vista de lista visualizar los eventos mostrando fecha, hora inicio, hora fin, facultad, tipo de evento, cantidad de inscritos, capacidad de asistentes, botón de más detalles y botón de inscripción. | Asistente | **Alta** |
| **RF-08** | El sistema permitirá visualizar reportes con métricas (eventos creados, cancelados, reprogramados, cantidad de inscritos, tendencias y comparación por facultad/mes). | Organizador Estudiantil / Administrador | **Baja** |
| **RF-09** | El sistema permitirá visualizar un panel de control con herramientas como tablero filtrado por estado de los eventos (pendiente, aprobado y rechazado), por inscripciones, por reprogramación y por cancelación. | Administrador | **Alta** |
| **RF-10** | El sistema registrará la solicitud de reserva en la base de datos y le será asignado el estado de pendiente hasta que un administrador apruebe o rechace la solicitud. | Administrador | **Media** |
| **RF-11** | El sistema deberá asignar prioridad a las solicitudes de reserva según el tipo de organizador, dando preferencia a reservas realizadas por facultades o unidades académicas de la PUCP sobre aquellas realizadas por organizaciones estudiantiles cuando exista conflicto por el mismo espacio y horario. | Organizador Estudiantil / Administrador | **Alta** |
| **RF-12** | El sistema enviará una notificación al organizador en caso de que su evento sea rechazado/aprobado/cancelado. | Organizador Estudiantil | **Media** |
| **RF-13** | El sistema enviará una notificación al organizador/estudiante si el evento ha sido cancelado. | Asistente / Organizador Estudiantil | **Media** |
| **RF-14** | El sistema permitirá al organizador reprogramar el evento por motivos propios del usuario o por haber sido cancelado por el administrador. El organizador podrá seleccionar la nueva fecha, hora y espacio. | Organizador Estudiantil | **Media** |
| **RF-15** | El sistema emitirá un correo recordatorio automático a los asistentes inscritos 24 horas antes del inicio del evento con el resumen de la fecha, hora y ubicación. | Asistente | **Media** |
| **RF-16** | El sistema permitirá al asistente completar una encuesta de satisfacción y retroalimentación en línea una vez finalizado el evento. *(Deseable)* | Asistente | **Baja** |
| **RF-17** | El sistema permitirá al organizador registrar y gestionar el perfil de los ponentes o expositores de cada evento, incluyendo su nombre, biografía, foto y afiliación institucional. | Organizador Estudiantil / Administrador | **Media** |
| **RF-18** | El sistema enviará una notificación automática al organizador en caso de que su reserva sea rechazada o cancelada al menos 48 horas antes del evento. Si la cancelación es efectuada por el administrador con menos de 48 horas de anticipación a la fecha solicitada, el sistema exigirá obligatoriamente el ingreso de un motivo justificatorio antes de enviar el aviso. | Administrador / Organizador | **Media** |
| **RF-19.1** | El sistema permitirá a un organizador solicitar un espacio que ya se encuentra reservado u ocupado. Cuando la capacidad máxima de solicitudes sea alcanzada o exista un cruce de horario, el sistema asignará el lugar en la lista de espera evaluando en orden estricto: 1. Nivel de prioridad del organizador. 2. Orden de llegada (timestamp). | Organizador | **Media** |
| **RF-19.2** | El sistema permitirá que una solicitud de mayor prioridad (ej. Docente o Facultad) desplace a una reserva de menor prioridad. Con >48h de anticipación se cancela automáticamente enviando opciones de reprogramación; con <48h requiere aprobación manual de Administrador con motivo justificatorio. | Administrador / Organizador | **Media** |
| **RF-19.3** | El sistema enviará una notificación automática al organizador cuya reserva haya sido cancelada o desplazada por un evento de mayor prioridad, incluyendo justificación, estado y enlace de reprogramación. | Organizador | **Baja** |
| **RF-20** | El sistema enviará un correo de verificación final con información del organizador, evento y espacio requerido al finalizar la reserva, funcionando como comprobante. | Organizador | **Alta** |
| **RF-21** | El sistema permitirá al administrador registrar el Acta de Entrega / Recepción física del espacio previa al evento, constatando el estado del recinto, mobiliario y el checklist de inventario tecnológico asignado, emitiendo la constancia formal de entrega. | Administrador / Organizador | **Alta** |
| **RF-22** | El sistema permitirá al administrador registrar el Acta de Devolución / Salida física del espacio al culminar el evento, verificando el inventario devuelto, reporte de daños o pérdidas con justificación obligatoria, y asignando una calificación (0 a 5) y visto bueno que actualiza la reputación del organizador y su habilitación para futuras reservas. | Administrador / Organizador | **Alta** |

---

### 6.2 Requisitos No Funcionales

| Código | Descripción | Aspecto | Prioridad |
| :---: | :--- | :--- | :---: |
| **RNF-01** | El sistema deberá contar con una interfaz sencilla e intuitiva que permite realizar una reserva sin necesidad de capacitación previa. | Usabilidad | **Alta** |
| **RNF-02** | El sistema deberá garantizar que durante su horario de funcionamiento (de 06:00 am a 03:00 am del día siguiente), la función de visualización de eventos en la aplicación web esté operativa al menos el 99% del tiempo. | Disponibilidad | **Alta** |
| **RNF-03** | El sistema garantizará una experiencia fluida procesando y cargando el catálogo de eventos en un tiempo de respuesta menor a dos (2) segundos bajo condiciones normales de carga. | Rendimiento | **Alta** |
| **RNF-04** | El sistema deberá encriptar las contraseñas de los usuarios en la base de datos utilizando algoritmos hash seguros (como BCrypt o SHA-256). | Seguridad | **Alta** |
| **RNF-05** | El sistema back-end en JAVA debe ser capaz de soportar hasta 150 peticiones concurrentes simultáneas de inscripción a eventos sin degradar el tiempo de respuesta por encima de los 3 segundos. | Escalabilidad / Rendimiento | **Alta** |
| **RNF-06** | El sistema mantendrá registros de auditoría (logs) de todas las transacciones de modificación, aprobación y cancelación de eventos para fines de control administrativo. | Mantenibilidad / Seguridad | **Media** |
| **RNF-07** | El sistema deberá cerrar automáticamente la sesión de cualquier usuario (asistente, organizador o administrador) y solicitar nuevamente sus credenciales tras superar 15 minutos consecutivos de inactividad total en la aplicación web. | Seguridad | **Alta** |

---

## 7. Diagrama Físico de la Base de Datos y Arquitectura

*(En proceso de actualización e integración del modelo físico de BD y scripts SQL de procedimientos almacenados)*

---

## 8. Uso de la IA Generativa

- **Planificación de Cronograma:** Se utilizó **Google AI Studio** para generar un modelo de cronograma en formato de texto articulado con los lineamientos del curso, el cual posteriormente se adaptó a la disponibilidad horaria establecida por el equipo de trabajo.
- **Corrección Estilística y Redacción:** Se empleó **Claude** para la revisión gramática y de coherencia estilística de los párrafos del informe técnico, corrigiendo errores de redacción detectados antes de la inclusión final.

---

## 9. Conclusiones

- El desarrollo de **Eventia** responde a una necesidad latente en la gestión de eventos académicos y culturales de la universidad, centralizando la oferta de actividades y optimizando el uso de la infraestructura del campus.
- La combinación de **JAVA** en la capa back-end y **C#** en el front-end, comunicados a través de servicios web estandarizados, demuestra una arquitectura distribuida sólida, escalable y mantenible.
- La definición rigurosa del catálogo de requerimientos funcionales y no funcionales fundamenta la construcción de un sistema transaccional seguro y confiable.

---

## 10. Referencias

*(Sección reservada para la inclusión de bibliografía y documentación técnica de soporte)*

---

## 11. Anexos

*(Acceder con cuenta de correo institucional PUCP)*

- 📐 [Diagrama de Clases (Google Drive)](https://drive.google.com/file/d/1g4hslATuGcPURf4tEZMMBDEZC-_aQ9Gw/view?usp=sharing)
- ☕ [Proyecto Eventia Java (Google Drive)](https://drive.google.com/file/d/1DNKboeq2QmtYq1flYo_uCH-iwIe22YmE/view?usp=sharing)
- 📄 [Documento de Documentación Oficial (Google Docs)](https://docs.google.com/document/d/1h2JMI8_o1mHCEs_vQpbfjAZyWICVJj1_/edit)
