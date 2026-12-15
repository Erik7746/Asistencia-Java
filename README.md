# Sistema de Asistencia Java

API REST para registrar asistencia por clase. Un administrador prepara los datos,
el docente abre y cierra sus clases y los estudiantes consultan sus marcas y
solicitan justificaciones. Se prueba desde Postman en el puerto 8080.

## Aplicaciones

| Aplicación | Puerto | Responsabilidad | Base |
| --- | --- | --- | --- |
| ms-config-server | 7070 | Sirve los archivos de config-data en modo local o desde GitHub. | |
| ms-eureka-server | 8761 | Registro de instancias. | |
| ms-gateway-server | 8080 | Entrada HTTP, rutas y autenticación básica. | |
| ms-usuarios-service | 8081 | Perfiles de docentes y estudiantes. | MariaDB: asistencia_usuarios |
| ms-cursos-service | 8082 | Carreras y cursos con su semestre, período y docente. | PostgreSQL: asistencia_cursos |
| ms-matriculas-service | 8083 | Inscripción de un estudiante en un curso. | MariaDB: asistencia_matriculas |
| ms-sesiones-service | 8084 | Apertura de clases, fecha y docente responsable. | PostgreSQL: asistencia_sesiones |
| ms-asistencias-service | 8085 | Marcas, cierre de la toma y resumen por sesión. | PostgreSQL: asistencia_registros |
| ms-justificaciones-service | 8086 | Solicitud, evidencia en texto y decisión. | MongoDB: asistencia_justificaciones |

Cada fila de negocio tiene su propia base lógica. Una instancia local de cada
gestor es suficiente. El módulo Maven asistencia-comun es una biblioteca Java
que reúne la autenticación interna y las respuestas de error comunes.

Una Carrera, por ejemplo Ingeniería de Software, agrupa cursos. El semestre del
curso es un valor del I al X. El período identifica cuándo se dicta, por
ejemplo 2026-II. Así se puede tener Ingeniería de Software en el semestre VII
durante el período 2026-II. La matrícula y la sesión se vinculan al curso de ese período.

## Abrir y ejecutar en IntelliJ IDEA

1. Abre la carpeta Sistema-Asistencia-Java como proyecto Maven mediante su
   pom.xml principal. Usa un JDK 17 o superior compatible con la versión de
   Maven elegida. El código compila para Java 17.
2. Crea localmente las bases y los usuarios de la tabla. Dale al usuario de
   cada gestor permiso para leer, escribir y crear tablas o colecciones en sus
   bases. Hibernate crea o actualiza las tablas de desarrollo al arrancar.
3. Usa los nombres de .env.example para definir variables de entorno. Puedes
   copiarlas a Environment variables de la configuración Run/Debug de cada
   aplicación. El archivo de ejemplo sirve como referencia de nombres.
4. Ejecuta MsConfigServerApplication con la carpeta Sistema-Asistencia-Java
   como Working directory. Si usas otro directorio de trabajo, define
   ASISTENCIA_CONFIG_PATH con la ruta absoluta a config-data, por ejemplo
   file:/ruta/Sistema-Asistencia-Java/config-data/. Luego ejecuta
   MsEurekaServerApplication.
5. Inicia las seis clases Application de negocio y, al final,
   MsGatewayServerApplication. Espera a que los servicios aparezcan en Eureka
   en http://127.0.0.1:8761. El cliente de Eureka actualiza su registro
   periódicamente, así que una ruta puede tardar unos segundos en estar disponible.

### Variables por aplicación

| Aplicación | Variables a definir |
| --- | --- |
| Config Server y Eureka | El modo local funciona con la configuración incluida. |
| Gateway | ASISTENCIA_CLAVE_INTERNA y una variable de contraseña por cuenta, como se indica en .env.example. |
| Usuarios y Matrículas | ASISTENCIA_CLAVE_INTERNA, ASISTENCIA_MARIA_USER y ASISTENCIA_MARIA_PASSWORD. |
| Cursos, Sesiones y Asistencias | ASISTENCIA_CLAVE_INTERNA, ASISTENCIA_PG_USER y ASISTENCIA_PG_PASSWORD. |
| Justificaciones | ASISTENCIA_CLAVE_INTERNA y ASISTENCIA_MONGO_URI. |

Usa la misma clave interna en Gateway y los servicios de negocio. PostgreSQL y
MariaDB apuntan por defecto a 127.0.0.1:5432 y 127.0.0.1:3306. Puedes cambiar el
host o puerto con ASISTENCIA_PG_URL_BASE y ASISTENCIA_MARIA_URL_BASE. La URI de
MongoDB debe incluir la base asistencia_justificaciones. Si MongoDB autentica al
usuario en otra base, indica authSource en la URI.

Desde la raíz también puedes compilar la aplicación completa con
`./mvnw clean package` en Linux o macOS, o `mvnw.cmd clean package` en Windows.

### Usar GitHub para la configuración

En modo local, Config Server lee los YAML de config-data directamente. Para usar
GitHub, sube el proyecto al repositorio que elijas y configura estas variables en
la ejecución de MsConfigServerApplication.

| Variable | Valor |
| --- | --- |
| SPRING_PROFILES_ACTIVE | git |
| ASISTENCIA_CONFIG_GIT_URI | La URL de tu repositorio Git. |
| ASISTENCIA_CONFIG_GIT_BRANCH | main por defecto. |
| ASISTENCIA_CONFIG_GIT_PATH | config-data si publicas esta carpeta como raíz del repositorio. Usa Sistema-Asistencia-Java/config-data si está dentro de otro repositorio. |

Para un repositorio privado se pueden pasar las credenciales de Git por
SPRING_CLOUD_CONFIG_SERVER_GIT_USERNAME y SPRING_CLOUD_CONFIG_SERVER_GIT_PASSWORD.
Define las contraseñas y la clave interna en IntelliJ o en el entorno local.
Los YAML contienen referencias a esas variables.

## Probar en Postman

Importa postman/Sistema-Asistencia.postman_collection.json. Completa las
variables de contraseña de la colección de forma local. Ejecuta los pasos en
orden, idealmente sobre bases recién creadas. Los pasos de creación guardan
los IDs de la carrera, curso, sesión y justificación como variables de colección.
La colección usa las contraseñas de admin, docente y carla.

| Cuenta de prueba | Operaciones |
| --- | --- |
| admin | Registrar perfiles, carreras, cursos y matrículas. |
| docente | Abrir sus sesiones, registrar marcas, cerrar listas y resolver justificaciones. |
| ana, luis y carla | Consultar su propia asistencia, enviar una justificación y consultar sus solicitudes. |

El Gateway autentica por HTTP Basic en cada solicitud. Las cuentas se cargan
en memoria para la demo. Los perfiles con IDs docente, ana, luis y carla se
crean por la API de Usuarios. El Gateway verifica el rol, reemplaza cualquier
identidad recibida del cliente por la identidad autenticada y presenta la clave
interna al servicio de destino. Los servicios de negocio aceptan las llamadas
internas con esa clave y escuchan en la interfaz local. Si se expone el Gateway
fuera de la máquina, usa HTTPS.

## Flujo y puntos del código para explicar

1. El administrador registra perfiles y crea una carrera y un curso, por
   ejemplo Ingeniería de Software, semestre VII y período 2026-II. Después
   matricula a Ana, Luis y Carla. CursoController y MatriculaController
   consultan los recursos relacionados con clientes Feign.
2. La docente abre una sesión con su curso. SesionController valida con Cursos
   que pertenece a la docente autenticada y guarda la hora de apertura.
3. RegistroService consulta Sesiones y Matrículas antes de aceptar una marca.
   Una restricción de base evita repetir la combinación de sesión y estudiante.
   El mismo PUT puede corregir una marca mientras la sesión esté abierta.
4. La docente cierra la toma en Asistencias. El cierre y las marcas se
   coordinan en una transacción local de PostgreSQL usando un bloqueo por
   sesión. Así una marca y un cierre simultáneos se resuelven en orden.
   Sesiones conserva los datos de la clase y Asistencias conserva su cierre.
5. ConsultaService enumera los inscritos al momento de la apertura. Marca
   como ausente a quien quedó sin marca en una sesión cerrada. Las matrículas
   posteriores a la apertura quedan fuera de esa clase.
6. Carla presenta una justificación. JustificacionService consulta Asistencias
   para comprobar la falta y guarda una solicitud por sesión y estudiante.
   La docente resuelve la solicitud. El resumen consulta las aprobaciones y
   muestra AUSENCIA_JUSTIFICADA para Carla.

Si Sesiones o Matrículas fallan al validar una marca, la API puede devolver
503 antes de escribir. Para enriquecer el resumen, Resilience4j permite seguir
mostrando los IDs cuando Usuarios no responde. Si Justificaciones no responde,
el resumen indica que la información de justificaciones está indisponible.
Las rutas /interno de los servicios quedan fuera de las rutas públicas del Gateway.
