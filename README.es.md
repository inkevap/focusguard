[English](README.md) · [Español](README.es.md)

# FocusGuard

**TL;DR:** bloqueador de apps, webs y contenido adulto para Android. Puedes hacer que aflojar tus propias reglas exija esperar, completar un reto o que alguien de tu confianza lo apruebe por correo. Gratis y software libre (AGPL-3.0); las funciones de correo necesitan tu propio servidor. Android 8 o superior, probado por ahora en un solo teléfono.

Bloqueador personal de apps, webs, contenido adulto e imágenes para Android, con compañeros de responsabilidad que aprueban por correo los cambios que debilitan la protección. Es software libre ([AGPL-3.0](LICENSE)) y se pone en marcha en un servidor propio, sin cuenta de ninguna empresa. No tiene planes de pago ni anuncios.

> Estado: versión 0.10.0, uso personal en pruebas. Necesita Android 8 o superior. Funciona en un Motorola edge 40 neo con Android 14; el resto de teléfonos está sin probar (ver [instalación por teléfono](docs/INSTALACION.md#5-por-teléfono)).

<p align="center">
  <img src="docs/capturas/es/inicio.png" width="23%" alt="Inicio">
  <img src="docs/capturas/es/proteccion.png" width="23%" alt="Protección">
  <img src="docs/capturas/es/bloqueo.png" width="23%" alt="Pantalla de bloqueo">
  <img src="docs/capturas/es/estadisticas.png" width="23%" alt="Estadísticas">
</p>

<p align="center"><sub>Capturas con datos de ejemplo.</sub></p>

## Qué hace

La app tiene cinco pestañas: Inicio, Perfiles, Progreso, Protección y Ajustes. La app, los correos del servidor y las páginas de aprobación están en español, inglés, portugués y francés.

### Perfiles, horarios y límites

- **Perfiles**: apps y webs que se bloquean o, con «Permitir solo esto», las únicas que se permiten. Puedes tener varios a la vez.
- **Horarios**: varios bloques por día, que pueden cruzar la medianoche. Hay pausas, aviso de horarios que chocan y atajo «Block Me» para elegir días y horas en un paso.
- **Condiciones**: red Wi-Fi, dispositivo Bluetooth, cargador o ubicación (dentro o fuera de un lugar).
- **Límites de uso**: por minutos, aperturas o minutos seguidos, por hora, día o semana. Compartidos por el perfil o uno por cada app. Una notificación dice cuánto queda.
- **Categorías y plantillas**: añade de golpe redes, vídeo, juegos y otros tipos de apps, o parte de una plantilla de perfil o de horario.
- **Candado por perfil**: impide apagarlo, editarlo o borrarlo hasta cumplir las salidas que elijas, o hasta una hora (máximo 24 h).
- **Al editar**: puedes duplicar un perfil y ver su vista previa. Con el modo estricto apagado, editar un horario pide esperar 10 segundos.
- **Inicio del día**: eliges a qué hora empieza, y con ello cuándo se reinician los límites diarios.

### Bloqueo de apps y webs

- **Webs**: lee la barra de direcciones de más de 30 navegadores. Bloquea por dominio o por palabra, admite listas de permitidos e importa desde texto o CSV.
- **Navegadores**: puede bloquear los que no sabe leer y los integrados dentro de otras apps.
- **Partes de una app**: Shorts y búsqueda de YouTube; Reels, historias, búsqueda y mensajes de Instagram; historias, Spotlight y Comunidad de Snapchat; Reels de Facebook; canales y estados de WhatsApp; búsqueda de X.
- **Apps nuevas**: puede bloquearlas un plazo o añadirlas solas a un perfil.
- **Más opciones**: pausar la música o el vídeo, cerrar ventanas flotantes, impedir la pantalla dividida, forzar la búsqueda segura sin VPN (Android 11 o superior) y marcar apps ignoradas.

### Contenido adulto

- **Texto y webs**: viene activado. Usa listas del servidor y tus palabras. Lee el texto de pantalla, salvo en apps de notas, documentos y similares. Si lo apagas, vuelve a encenderse solo pasado un tiempo.
- **Errores**: puedes dejar pasar algo escribiendo una frase de confirmación, o reportar una web mal bloqueada desde la pantalla de bloqueo (con cuenta).
- **Filtro DNS**: una VPN local consulta a tu servidor y filtra dominios en todas las apps, también en incógnito.
- **Imágenes** (Android 11 o superior, apagado de serie): dos modelos en el teléfono, GantMan y NudeNet, revisan capturas. Lo explícito se bloquea y lo sugerente avisa. Ninguna imagen se guarda ni sale del teléfono.
- **Pestañas privadas**: con la detección de imágenes encendida, puede bloquearlas o preparar los navegadores compatibles para revisarlas.

### Bloqueos rápidos

- **Bloquear ya**: un bloqueo con duración. Decides antes si puede terminarse cuando quieras, solo al final o al cumplir una condición.
- **Enfoque (Pomodoro)**: alterna foco y descanso.
- **Ayúdame**: botón de pánico que bloquea el teléfono un rato. No se puede deshacer.
- **Dormir**: bloquea hasta la hora de despertar y deja la alarma y las apps que elijas. No se puede deshacer.
- **Desbloqueo de emergencia**: unos minutos tras responder unas preguntas y escribir un compromiso, con tope semanal.

Las llamadas y las emergencias nunca se bloquean.

### Para no saltarte tus reglas

- **Aprobaciones** (apagadas de serie): para aflojar una protección hay que esperar 24 o 72 h, escribir una frase larga, caminar o pedirlo al compañero. Endurecer es libre.
- **Modo estricto**, siempre o en un horario: impide editar perfiles y entrar en ajustes que apagan la app. Se sale cumpliendo todos los métodos elegidos: esperar, pedirlo y esperar, seguir el horario, cargador, PIN o compañero.
- **Protecciones opcionales**: cerrar apps recientes, menú de apagado, panel de notificaciones, administrador de tareas, cambio de usuario, compras o ahorro extremo de batería.
- **Bloqueo de arranque**: tapa la pantalla unos minutos tras reiniciar, hasta que la app está lista.
- **Contra la desinstalación**: con el administrador del dispositivo, Android no deja desinstalar la app.
- **PIN o patrón** para entrar, con recuperación por correo, e **icono disimulado** (calculadora, notas o reloj).

### Compañeros de responsabilidad

- **Hasta tres**. Reciben cada solicitud por correo y basta con que uno la apruebe.
- **Avisos a su medida**: eliges qué le manda el teléfono y qué cambios o protecciones pasan por él, incluso sin modo estricto.
- **Modo parental**: todo cambio que debilite la protección lo aprueba el compañero.
- **Ayuda mutua**: ves a quién ayudas y cuántas solicitudes esperan tu respuesta.

### Recuperación y estadísticas

- **Rachas**, **modo impulsos** con respiración guiada, **diario** con hasta tres actividades al día, **programa de siete pasos** y **test** (no es un diagnóstico).
- **Informe de impulsos**: a qué hora llegan y qué los desencadena. Si lo permites, tu compañero recibe un resumen semanal.
- **Estadísticas e informe semanal** de uso y bloqueos, con comparaciones y tendencia, calculados en el teléfono. Guardar las webs visitadas es opcional.
- **Hábitos**: aviso de tiempo, recordatorios y pregunta de ánimo.

### Comodidades

- Pantalla de bloqueo con tus colores, emoji y mensajes.
- Widgets de estado y de acciones, botón «Ayúdame» en los ajustes rápidos y cuatro atajos del icono: Ayúdame, Bloquear ya, Quitar bloqueos y Tengo un impulso.
- Avisos configurables y notificaciones guardadas de las apps bloqueadas. Puede ocultar 24 h el aviso del sistema de «app en segundo plano».
- Copia cifrada en tu servidor, sincronización entre dispositivos y exportación a un archivo.
- El servidor añade tablas nuevas de identificadores y categorías sin actualizar la app.
- Asistente de permisos, solucionador de problemas, registro de fallos y ayuda dentro de la app (Ajustes → Ayuda, 39 fichas con buscador).

Cambios de cada versión en [CHANGELOG.es.md](CHANGELOG.es.md).

## Privacidad y límites

El bloqueo se decide en el teléfono. El texto de pantalla, las imágenes y tu uso no salen de él. Al servidor va lo necesario para lo que actives: cuenta, avisos al compañero, copias cifradas y consultas del filtro DNS.

Conviene saber que:

- No frena el modo seguro ni el restablecimiento de fábrica.
- Android solo admite una VPN a la vez.
- El bloqueo de partes de una app puede fallar cuando esa app se actualiza.

## Arquitectura

- **Teléfono**: el servicio de accesibilidad detecta la app, la dirección web y el texto. La lógica de `core-decision`, con datos en Room, decide y muestra la pantalla de bloqueo.
- **Servidor** (Docker Compose): Caddy da HTTPS a una API en Node y Fastify con PostgreSQL, y a AdGuard Home para el DNS sobre HTTPS.
- **Fuera**: la API manda los correos al compañero y, si configuras Firebase, un push cuando responde.

Diagrama: [docs/diagramas/arquitectura.es.html](docs/diagramas/arquitectura.es.html) (descárgalo o clona el repositorio y ábrelo en el navegador).

## Cómo ponerlo en marcha

Hacen falta dos cosas: un **servidor** (un VPS pequeño con Docker) y el **APK** en el teléfono.

| Servicio | Para qué | ¿Obligatorio? |
|---|---|---|
| VPS con Docker y un dominio | API, listas de bloqueo y filtro DNS | Sí |
| Proveedor de correo (SMTP) | Avisos y aprobaciones de los compañeros | Sí, sin él el servidor no arranca |
| Firebase (FCM) | Push cuando el compañero responde | No: sin él la app consulta al abrirse y cada 6 h |
| Almacenamiento en la nube (rclone) | Copias cifradas de la base de datos | Recomendado |

Guía completa, paso a paso, con lo que cambia según el servicio y según el teléfono: **[docs/INSTALACION.md](docs/INSTALACION.md)**. Referencia más corta del servidor: [docs/DESPLIEGUE.md](docs/DESPLIEGUE.md).

Resumen:

```
git clone https://github.com/inkevap/focusguard && cd focusguard
cp server/.env.example .env            # rellena dominio, secretos y SMTP
docker compose up -d --build           # servidor y filtro DNS

echo "sdk.dir=/ruta/al/android-sdk" > local.properties
scripts/crear-keystore.sh ~/focusguard-release.jks       # una vez; haz copia
FG_KEYSTORE_FILE=~/focusguard-release.jks FG_KEYSTORE_PASSWORD=... \
  ./gradlew :app:assembleRelease -PserverUrl=https://focusguard.midominio.com
adb install -r app/build/outputs/apk/release/app-release.apk
```

Para la detección de imágenes hay que descargar los dos modelos aparte: no van en el repositorio (ver [NOTICE](NOTICE)).

## Estructura

| Carpeta | Contenido |
|---|---|
| `app/` | App Android (Kotlin, Jetpack Compose, Room). Los módulos `core-model` y `core-decision` son Kotlin puro y se prueban sin Android |
| `server/` | API (Node, Fastify, PostgreSQL): cuentas, compañeros, aprobaciones, correos, push y listas |
| `dns/` | Configuración del filtro DNS propio (AdGuard Home) |
| `data/` | Tablas de categorías, plantillas y paleta compartida |
| `docs/` | Decisiones, pendientes, especificación y guías |

## Probar y compilar

```
./gradlew :core-decision:test :app:testDebugUnitTest      # pruebas de la lógica y de la app
./gradlew :app:assembleDebug                              # APK de depuración
(cd server && npm ci && npm test)                         # servidor (las pruebas usan PGlite: no hace falta base de datos)
```

Hace falta JDK 17 y el SDK de Android.

## Apoyar el proyecto

FocusGuard es gratis, sin funciones de pago. Si te sirve, puedes invitarme a un café en [Ko-fi](https://ko-fi.com/kevinpocon).

## Licencia y créditos

FocusGuard se publica bajo la **GNU Affero General Public License v3.0** ([LICENSE](LICENSE)). Si alguien ofrece una versión modificada como servicio, tiene que compartir sus cambios con los usuarios. Los modelos de detección tienen sus propias licencias: [NOTICE](NOTICE).

## Reglas del proyecto

- Implementación limpia: el código se escribe desde cero a partir de una descripción de comportamiento. No se copia ni se incluye código descompilado de otras apps.
- El análisis de apps comerciales vive fuera de este repositorio.
- Las decisiones de diseño y lo que queda pendiente están en [docs/DECISIONES.md](docs/DECISIONES.md) y [docs/PENDIENTES.md](docs/PENDIENTES.md).
