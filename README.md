<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/fotostv-logo.png">
    <img src="assets/fotostv-logo-claro.png" alt="FotosTV" width="420">
  </picture>
</p>

# FotosTV

Tus álbumes compartidos de Google Fotos en la tele: como **salvapantallas** y como **visor** con mosaico, sin descargar nada y sin cuenta de Google en el dispositivo.

Pensada para **Android TV** (probada en una Nvidia Shield TV 2017 con Android TV 11) y, con alguna limitación, para **Fire TV**.

> **Aviso.** FotosTV no está afiliada a Google ni usa su API oficial (que ya no permite este uso). Lee las páginas públicas de los enlaces compartidos, así que si Google cambia esas páginas la app puede dejar de funcionar hasta que se actualice.

## Qué hace

### Pantalla principal
- **Portada con una foto tuya** a pantalla completa: un recuerdo de un día como hoy (si no hay, una favorita), con su álbum, fecha y lugar; cambia sola cada 45 segundos.
- **Fondo de inicio** (Ajustes › Pantalla de inicio): un recuerdo, una foto tuya (en un álbum, mantén OK sobre ella y pulsa «Fondo de inicio»), un paisaje distinto cada día o uno fijo entre ocho dibujados: mar, sierra, noche, nieve, campo, lago, desierto y faro.
- **Botones de uso diario**: Ver pase, Álbumes, Filtrar y Lugares. Arriba a la derecha, Buscar, Invitado, Ajustes y el perfil.
- **Tira «Tus álbumes»** con las portadas: OK abre el álbum y Atrás vuelve a la pantalla principal.
- Abajo, la dirección y el PIN para configurar desde el móvil; OK enseña el código QR.

### Ver tus álbumes
- **Salvapantallas** con fotos y vídeos de uno o varios álbumes compartidos, directamente desde la nube.
- **Explorador en la tele**: mosaico de álbumes, mosaico de fotos y pantalla completa, como una galería normal.
- **Álbumes especiales**: **Todas** (todas las fotos de todos tus álbumes), **Favoritos** y **Ocultas** (con la miniatura difuminada).
- **Reordenar y renombrar álbumes**: pulsación larga sobre un álbum, «Reordenar álbum» (flechas del mando, OK fija la posición) y «Cambiar nombre» (solo interno, no toca Google Fotos).
- **Portada** de cada álbum: al azar por defecto; con pulsación larga sobre una foto, «Fijar como portada» (esa foto lleva un icono en el mosaico) y, con pulsación larga sobre el álbum, «Quitar portada».
- **Orden inteligente** del salvapantallas (Ajustes): fotos al azar, pero las que ya han salido tienen pocas probabilidades hasta que salgan todas; luego se reinicia.
- **Orden** de cada álbum desde su mosaico: más recientes primero (por defecto), más antiguas primero o aleatorio. El pase de un álbum respeta el orden que elijas; si no eliges ninguno, el pase va aleatorio.
- **Pase de diapositivas** desde el mosaico. Los botones del mosaico son los mismos en todos los álbumes y ocupan todo el ancho.
- **Formato** de las fotos: auto, llenar o completo, con fondo difuminado opcional en las verticales.
- **Fundidos suaves** entre fotos horizontales, verticales y vídeos. En el pase, un vídeo solo entra cuando ya tiene unos segundos listos, para que no se pare.
- **Paso manual instantáneo** en el visor, sin fundido: decenas de fotos se descargan por adelantado para que ◀ ▶ respondan al momento.
- **Precarga**: las siguientes fotos se preparan antes de que toquen.
- **Pase que no se atasca**: si una foto falla o se queda colgada al prepararse, se descarta y el pase sigue con otra.
- **Seguir donde se quedó**: el álbum se reanuda en la última foto vista (opcional).

### Vídeos
- Se ven al abrirlos en su álbum y también en el pase y el salvapantallas. Con **«En el pase»** (Ajustes › Vídeo y caché) eliges: «pocos vídeos» (como mucho 5 nuevos al día en cada tele y, con orden al azar, se repiten los ya guardados), «todos los vídeos» o «solo fotos».
- **Freno de descargas**: si Google limita los vídeos, la app espera horas en vez de insistir. No se abren vídeos para averiguar dónde se grabaron, salvo que pidas su información.
- Empiezan al momento mientras se descargan, con búfer (como en YouTube) y línea de tiempo con tiempo transcurrido y restante.
- Calidad automática, alta o media (en Fire TV la automática usa 720p).
- Con la barra de tiempo seleccionada (▼) se pausa y se salta ±5 s.
- Sonido opcional y caché de vídeos con límite.

### Información de cada foto
- **Rótulo en el pase**: nombre del álbum, fecha, hora y lugar (cada dato se puede activar o no en Ajustes).
- **Ficha completa** (▼): archivo, fecha y hora, lugar, coordenadas y altitud, cámara, exposición, resolución y álbum, y un **mapa** de OpenStreetMap con el punto exacto.
- **Botones de la ficha**, en dos columnas:
  - Bajo la información: *Ir al álbum* (se abre en esa foto), *Pase de este álbum*, *Añadir o quitar de favoritos* y *Ocultar*.
  - Bajo el mapa: *Más de (localidad)* y *Más de (provincia, isla o país)*; en capitales o sitios con un solo nombre, *Más de la zona (radio de 1 km)* y *Más de (el sitio)*; *Más de este día* (fotos hechas el mismo día del calendario) y *Recargar lugar*.
  - Dentro del mapa, **Acercar** y **Alejar**. El mapa se maneja con el mando como en Lugares; Atrás devuelve el foco a los botones.
- **Selección múltiple** en un álbum: con una pulsación larga, «Seleccionar» permite marcar varias fotos (o todas) y ocultarlas, mostrarlas, o añadirlas y quitarlas de favoritos de una vez.
- **Favoritas y ocultas**: se marcan desde el mando y quedan guardadas en sus álbumes.

### Lugares y mapa
- **Índice de ubicaciones** en segundo plano: la app lee dónde se hizo cada foto de todos tus álbumes y le pone nombre al sitio, sin que las abras. Funciona con un servicio en primer plano (con aviso en la barra), trabaja por tandas y continúa donde se quedó si se interrumpe. Solo cuenta con las fotos cuya ubicación entrega Google (el álbum debe haberse compartido con ubicación).
- **Nombres de lugar**: se usa la **localidad**, no la aldea ni el barrio; si solo hay aldea, la localidad o municipio al que pertenece (Estepona y no Voladilla). En España sale «Municipio, Provincia» (o «Municipio, Isla» en Baleares y Canarias; solo la ciudad si es capital) y en el extranjero «Ciudad, País», en castellano y con letras latinas. Las zonas con más fotos se nombran primero y las que no consiguen nombre tras varios intentos quedan como «Sin nombre».
- **Pantalla Lugares**: lista a la izquierda (países, provincias e islas con su número de fotos; al elegir uno, sus localidades) y **mapa de calor** a la derecha. Al moverte por la lista, el mapa te lleva a ese sitio.
- **Mapa**: flechas para mover, OK para ver las fotos de la mira (o acercar), Play acerca, Pausa aleja.
- **Mapa de un álbum**: el icono «Mapa» de la esquina superior derecha del mosaico abre Lugares con solo las fotos de ese álbum (si hay un único sitio, la lista sale ya desglosada).
- **Mosaico de lugar**: al elegir una localidad, una zona del mapa o «Todas las fotos de…», se abre un mosaico como el de un álbum (con pase, orden y formato). Atrás vuelve a Lugares.
- **Revisar ubicaciones** (Ajustes, menú largo de un álbum o de una foto): vuelve a mirar solo lo pendiente. Pulsación larga sobre el contador: rehacer los nombres.

### Música
- Apagada, **emisora de internet** o **carpeta** de canciones (de la tele o de un USB), con **volumen propio** (de 10 % en 10 %).
- Lista de emisoras por estilos y épocas (relax, pop, años 80 y 90, rock, Navidad…), con **escucha previa**: al abrir la lista suena la elegida y, al bajar, suena cada emisora sobre la que te posas. También se puede pegar la dirección de una emisora propia desde la web.
- Suena en los pases que abres tú y, si quieres, en el salvapantallas. Se calla mientras suena el audio de un vídeo.

### Invitados
- Botón **Invitado** con un código QR para que una visita enseñe su álbum de Google Fotos en tu tele al momento, sin tocar tu cuenta ni tus álbumes.
- Dura 2 horas (puede haber varios a la vez), sale al principio de «Tus álbumes» y, al caducar, se borra todo rastro.

### Configuración
- **Pantalla Ajustes** en la tele, con tarjetas por secciones: pase de fotos y su aspecto (orden, tiempo por foto, encuadre, filtro), información en pantalla, música, vídeo y caché, explorador (con las fotos ocultas), perfiles y ayuda y mantenimiento (copiar de otra tele, recarga, ubicaciones, cámaras).
- **Página web local** que sirve la propia tele, con **código QR** (con OK sobre el código se ve en grande) y PIN: añadir enlaces (uno a uno o en lote), nombre, reordenar o ocultar álbumes, quitarlos, emisora propia y copia de seguridad.
- **Copia de seguridad**: exportar e importar, copiando y pegando o con archivo, con álbumes (orden, nombres y portadas), todos los ajustes, todos los perfiles (aunque estén desactivados), fotos ocultas, favoritas, coordenadas ya revisadas y nombres de lugar.
- **Pulsación larga** en un álbum o foto: menú con iconos (ocultar, información, favoritos, seleccionar, revisar ubicación…).
- **Cachés con límite** configurable, para no llenar el dispositivo.
- **Actualización desde la propia app** (el botón sale solo cuando hay versión nueva).

### Dispositivos y extras
- **Copiar de otra tele** (Ajustes › Ayuda y mantenimiento): trae por la wifi los álbumes y ajustes de otra tele con FotosTV, escribiendo su dirección y su PIN. **Novedades** (Ajustes › Ayuda y mantenimiento): lo que cambió en las últimas versiones. Las cámaras ya leídas de Estadísticas también viajan con la copia.
- **Buscar con la voz**: en «Buscar», el botón del micrófono dicta la búsqueda con el reconocimiento de voz de la tele (mando con micrófono).
- **Inicio automático** del pase tras 1, 2, 5, 10, 15 o 30 minutos sin tocar el mando (pensado para Fire TV) y **cierre automático** del pase pasado un rato (5 min a 2 h, o nunca), por si la tele se apaga.
- **Fondo de pantalla para Projectivy Launcher** con fotos (y opcionalmente vídeos) de tus álbumes.

### Funciones extra (7.0)
Están en **Ajustes**, junto a los demás ajustes y ordenadas por temas (desde la 7.4 ya no hay pantalla aparte). Todas vienen **apagadas**: con todo apagado, la app funciona igual que antes, y al apagar una vuelve a ser como era. Al pasar con el mando por cada botón, abajo se explica qué hace.

**Pantalla del pase**
- **Transición**: fundido, corte o cortinilla (la foto nueva aparece desde la derecha).
- **Tiempo**: temperatura y cielo de tu ciudad junto a la hora (Open-Meteo, cada media hora). La ciudad se escribe en «Ciudad».
- **Recuerdos de hoy**: «solo» (el salvapantallas enseña únicamente fotos de un día como hoy de años anteriores, si hay al menos 5) o «mezclados» (esas salen antes, una sí y una no, y también se ven todas las demás; con orden aleatorio o inteligente). Con «hace N años» junto a la fecha. **Semana entera** amplía los recuerdos a los 3 días antes y después de hoy.
- **Fecha**: larga, corta, sin fecha o «con día y hora» (el día de la semana y la hora a la que se hizo, separada con « - »). La hora es la del lugar donde se hizo la foto (no la de tu casa), y la ficha de metadatos también la enseña.
- **Movimiento** (efecto Ken Burns): movimiento lento de cada foto, variado (al azar acercar, alejar, de lado, arriba y abajo o en diagonal) «solo zoom» (acercar y alejar) o siempre el mismo. El movimiento dura justo lo que la foto está en pantalla, así que nunca se para; la velocidad (lenta o normal) cambia lo que recorre en ese tiempo. La foto siempre está algo ampliada, así que nunca asoma un borde vacío.
- **Bordes**: «tapados» (la foto va ampliada y no se ve el relleno) o «a la vista» (la foto empieza entera, sin zoom, y al moverse se ve el relleno quieto detrás; al alejar empieza ampliada y acaba entera al terminar su tiempo).
- **Relleno** de lo que la foto no llena (verticales, fotos con otra forma): negro, el color de la foto o la foto muy difuminada, en degradado suave.
- **Mosaicos** (no, pocos, normal, muchos): fotos hechas casi a la vez (menos de 15 minutos) del mismo álbum salen juntas y sin bordes, con un solo pie de foto y sin hora: dos o tres verticales, o cuatro horizontales en cuadrícula. «Normal» es una de cada 14 fotos más o menos, «pocos» la mitad y «muchos» el doble; nunca con vídeos. Sustituye a los tres interruptores de antes.
- **Autor**: marca de agua muy sutil abajo a la derecha («© Lola» iPhone 12/13, «© Alex» iPhone 14 Pro, «© Pepe» cámaras que no son móvil, «© Lara» archivos que empiezan por PIC); las reglas se editan en la web. Se preparan en segundo plano y entran al pase cuando están listas.
- **Pies de foto**: con pulsación larga en el mosaico, «Pie de foto»; sale en el pase y en la ficha.

**Noche, temporizador y música**
- **Modo noche** (Ajustes › Salvapantallas › Noche; 22 a 8 h, 23 a 7 h o 0 a 7 h): el salvapantallas se atenúa (o se queda en negro) y los vídeos se callan. La música se calla, baja o sigue («Música») y la oscuridad de lo tenue se elige («Oscuridad»). Si tocas el mando, despierta durante 15 minutos.
- **Al despertar** (Ajustes › Salvapantallas): el salvapantallas sigue por la foto donde se quedó o empieza de cero.
- **Temporizador**: cualquier pase se cierra solo tras 15 min, 30 min, 1 h o 1 h 30, aunque se use el mando.
- **Música por álbum**: con pulsación larga en un álbum, «Música del álbum» elige su emisora, que suena en el pase de ese álbum.
- **Con vídeo: bajar música**: con un vídeo con sonido, la música baja en vez de callarse.

**Salvapantallas**
- **Solo un lugar**: el salvapantallas enseña solo las fotos de una provincia, isla, país o localidad.
- **Filtrar** (Ajustes › Pase de fotos): la misma pantalla Filtrar, para que el pase y el salvapantallas usen solo las fotos que cumplan lo elegido; con «Usar en el pase» se guarda. En cada categoría, «Todos» marca todos los valores y «Ninguno» los desmarca, sin cerrar la lista; «Aceptar» lo aplica.
- **Solo favoritas**: el pase y el salvapantallas enseñan solo las favoritas (si hay).
- **Tamaño del texto** (Ajustes › Aspecto del pase): pequeño, normal o grande para fecha, lugar, álbum, pies de foto y hora.
- **Posición** y **Se ve** (Ajustes › Información): la información y la hora, abajo o arriba, y cuánto rato se ve el texto de cada foto.
- **Música** (Ajustes › Música): **Al empezar** (el volumen sube poco a poco), **Callar desde** (21, 22, 23 o 0 h hasta las 8) y **Canciones** (al azar o en orden, con música de carpeta).
- **Vídeo y caché**: **Duración máxima** de cada vídeo en el pase y **Ver caché usada**.
- **Álbum Ocultas** (Ajustes › Explorador): lo esconde de la lista de álbumes, y «Mostrar las N ocultas» vuelve a mostrar las fotos ocultas.
- **Más favoritas**: con el orden «inteligente», las favoritas salen tres veces más a menudo.

**Explorador**
- **Buscar** (se activa en Ajustes › Pantalla de inicio; botón arriba a la derecha en la pantalla principal): por lugar, nombre del álbum, autor o fecha («Zahara», «Lola 2024»). Las fechas admiten rangos («junio-agosto 2026», «2023-2025», «entre 2023 y 2025», «desde 2023», «hasta 2020», «diciembre 2025 a febrero 2026», «del 10 al 20 de agosto 2025»), varios meses («junio julio agosto 2026»), días («15 agosto 2025», «15/08/2025»), épocas («verano 2025», «Navidad», «Semana Santa 2026») y varias fechas a la vez («agosto 2024 y agosto 2025»). El botón «Filtrar por varios datos» abre la pantalla Filtrar. Se lanza con «Buscar» del teclado, Intro, «Siguiente» o el botón «Buscar» de la pantalla; Atrás cierra el teclado y, a la segunda, sale.
- **Álbumes virtuales**: el resultado de una búsqueda se guarda como álbum (botón «Guardar» del mosaico) y se actualiza solo. Se borran con pulsación larga.
- **Saltar por fecha**: icono «Fecha» (junto al de «Mapa», arriba a la derecha del mosaico) que abre un calendario mensual: izquierda/derecha cambia de mes (o de año, si lo seleccionas) y al elegir un día se ven solo sus fotos; OK en el mes o en el año muestra todas las de ese mes o año.
- **Viajes** (Ajustes › Explorador): agrupa solas las fotos hechas lejos de casa, con su lugar y fechas. La casa se deduce de las fotos (la zona con fotos en más meses distintos) o se elige con el botón «Casa»; «A más de» fija la distancia (15, 30, 50 o 100 km). Las fotos sin ubicación solo entran si están entre otras del mismo viaje.
- **Varias portadas**: «Añadir a portadas» en varias fotos; cada vez que entras en los álbumes sale una de ellas.
- **Marcar nuevas**: las fotos añadidas al álbum desde la última vez que lo abriste llevan «NUEVA», y el álbum dice cuántas hay.
- **Fotos repetidas**: con pulsación larga en un álbum, «Buscar repetidas» marca las casi iguales hechas seguidas para ocultarlas de una vez (se queda la primera de cada grupo).
- **Estadísticas** (Ajustes › Explorador): fotos por año, lugar, álbum y cámara; cada fila abre sus fotos.
- **Filtrar** (botón en la pantalla principal): combina año, mes, día, región, localidad, álbum, cámara y autor, eligiendo varios valores en cada uno (dentro de una categoría suman; entre categorías se exige todo), con el número de fotos de cada valor y «Ver fotos (N)»; lo filtrado se guarda como álbum virtual con «Guardar» en el mosaico. En las listas, izquierda/derecha salta a los botones de abajo y vuelve. «Leer cámaras» averigua la cámara de las fotos que aún no la tienen y está en Ajustes › Ayuda y mantenimiento.

**Perfiles y mantenimiento**
- **Perfiles**: «Familia» (el de siempre) y los perfiles que añadas en Ajustes → Perfiles, cada uno con sus álbumes, ajustes, PIN y web de configuración; los nuevos empiezan vacíos. En la pantalla principal, arriba a la derecha, está el perfil en uso; al pulsarlo se abre una ventana pequeña con los perfiles (icono y nombre) para elegir uno, y cambian el QR y el PIN. «Familia» lleva un icono de familia y los demás, uno de una sola persona (cambiable). El icono se elige de una muestra o con una foto de un archivo (también desde la web del móvil, donde además se cambia el nombre del perfil en uso). Cada perfil puede llevar un **código de 4 cifras** (se pone en Perfiles, con el mando: arriba/abajo cambian la cifra, derecha avanza, OK confirma) que se pide al pasar a ese perfil. Si se olvida, se quita desde la web del móvil con el PIN de la tele, en «Perfil en uso» (también el de los perfiles que no están en uso). La copia de seguridad incluye todos los perfiles, con su nombre, icono y código (solo la huella). **Compartir álbumes**: en Perfiles, el botón «Compartir» de cada perfil elige en qué otros perfiles se ven sus álbumes (lista, pase, salvapantallas, búsquedas), con el nombre del perfil junto al título; son de solo lectura, lo que un perfil oculta no se ve en ningún sitio y, al quitarlo, cada perfil vuelve a lo suyo. Varios perfiles pueden compartir con el mismo y se juntan. Cada perfil puede ocultar o mostrar en su pase y salvapantallas un álbum que le comparten (menú del álbum), sin cambiar nada en el perfil del dueño.
- **Recargar álbumes** (Ajustes › Ayuda y mantenimiento): los vuelve a leer en el momento. **Recarga automática**: cada 6, 12 o 24 horas vuelve a leer los álbumes de Google mientras la app o el salvapantallas estén en marcha.
- **Ayuda y mantenimiento** (Ajustes): **Buscar actualización** (si hay una nueva, enseña aquí mismo qué trae y un botón para instalarla; si no, «Última versión»), Novedades, Diagnóstico (fallos y lo descargado de Google por días), Revisar ubicaciones, Rehacer nombres y Leer cámaras.

## Instalación

1. Descarga la última [`FotosTV.apk`](https://github.com/yuskilabs/fotostv/raw/main/dist/FotosTV.apk) (la versión actual está en [`update.json`](update.json)).
2. Instálala en la tele (por ejemplo con *Send Files to TV*, una memoria USB o `adb install FotosTV.apk`).
3. Abre **FotosTV**.

### Inicio automático (Fire TV con FireOS 8 y otros)

FireOS 8 sustituye el salvapantallas de Android por su «Fondo ambiental», y no admite salvapantallas de terceros. Como alternativa, FotosTV puede abrir el pase de fotos por sí sola tras unos minutos sin usar el mando (y sin nada sonando). Se activa una vez por ADB:

```
adb shell settings put secure enabled_accessibility_services com.yuskilabs.fotostv/com.yuskilabs.fotostv.IdleService
adb shell settings put secure accessibility_enabled 1
adb shell appops set com.yuskilabs.fotostv SYSTEM_ALERT_WINDOW allow
```

Atención: ese primer comando **sustituye** la lista de servicios de accesibilidad que tuvieras activos. Si usas otros, añade el de FotosTV separado por `:` a los existentes.

Opcional, para que sobreviva a las actualizaciones de la app (Android desactiva el servicio al actualizar): concede una sola vez este permiso y FotosTV volverá a activar el servicio sola al abrirse.

```
adb shell pm grant com.yuskilabs.fotostv android.permission.WRITE_SECURE_SETTINGS
```

Después, en Ajustes › Salvapantallas, el botón **Inicio automático** elige el tiempo (1, 2, 5, 10, 15 o 30 minutos). Si falta algún permiso, la propia app muestra los pasos y los comandos con la IP de tu tele. El tiempo de FotosTV debe ser menor que el del reposo de la Fire TV. El servicio solo observa que se pulsa una tecla: no lee la pantalla ni guarda nada.

El botón **Cerrar pase** (Ajustes › Salvapantallas; 5, 10, 15 o 30 min, 1 h, 2 h, nunca; 10 min por defecto) cierra el pase si nadie toca el mando, para no dejar la pantalla encendida si la tele se apaga. Las flechas y OK reinician la cuenta. Una vez cerrado así, el inicio automático no vuelve a abrir el pase hasta que abras la app (se recuerda aunque Android reinicie FotosTV, hasta 12 horas).

Para quitar el inicio automático: `adb shell settings put secure enabled_accessibility_services ""` (esto también desactiva el resto de servicios de accesibilidad).

### Elegir FotosTV como salvapantallas

- **Android TV / Google TV**: botón **«Elegir salvapantallas»** (Ajustes › Salvapantallas de la app), o Ajustes → Preferencias del dispositivo → Salvapantallas.
- **Fire TV**: Amazon no permite elegir salvapantallas de terceros en los ajustes. Se puede activar por ADB (en algunas versiones de Fire OS no funciona o se revierte):

  ```
  adb shell settings put secure screensaver_components com.yuskilabs.fotostv/.PhotoDream
  ```

## Uso

### Añadir álbumes

1. En el móvil, abre el álbum en Google Fotos → **Compartir** → **Crear enlace** y copia el enlace.
2. En la pantalla principal de FotosTV, abajo, aparece una dirección del tipo `http://192.168.1.x:8080`. Ábrela en el móvil (misma wifi).
3. Pega el enlace en **Añadir álbum**, o varios enlaces (uno por línea) en **Añadir varios álbumes a la vez**.

Los álbumes se añaden al instante, sin pulsar «Guardar». Se pueden ordenar a mano con «Subir» / «Bajar» (y «Guardar»), o automáticamente por la fecha de la última foto de cada álbum. El resto de ajustes (orden, tiempo por foto, encuadre, vídeos, información en pantalla, música, ubicaciones, fotos ocultas y caché) se hacen en la pantalla **Ajustes** de la tele.

### Mando a distancia

| Dónde | Tecla | Acción |
|---|---|---|
| Salvapantallas / pase | ◀ ▶ | foto anterior / siguiente |
| | OK | pausar / continuar |
| | ▲ | ocultar esa foto (queda en el álbum «Ocultas», donde se puede volver a mostrar) |
| | ▼ | pausa y abre la ficha de la foto (con mapa y botones si tiene GPS); Atrás la cierra y continúa |
| | cualquier otra | salir |
| Mientras suena un vídeo | ▼ | barra azul de control: OK pausa / continúa el vídeo, ◀ ▶ saltan 5 s (hasta donde esté descargado) |
| | ▲ (con la barra azul) | vuelve a los controles normales |
| | ▼ (con la barra azul) | información del vídeo |
| Ficha | ▲ ▼ ◀ ▶ | moverse por los botones; si el foco entra en el mapa, flechas para moverlo, OK para acercar, Atrás para salir del mapa |
| Visor (desde el mosaico) | ◀ ▶ | anterior / siguiente en el orden del mosaico, al instante y sin fundido |
| | OK | activar el pase automático (OK otra vez, vuelve al modo álbum) |
| | ▲ / ▼ | ocultar la foto / información con mapa |
| | Atrás | volver al mosaico |
| Mosaico de fotos | mantener OK | ocultar o mostrar · ver información · favoritos · seleccionar · revisar ubicación |
| Mosaico de fotos | Atrás | 1.ª vez: sube a los botones · 2.ª vez: vuelve a los álbumes |

### Fondo de pantalla en Projectivy Launcher (experimental)

FotosTV incluye un proveedor de fondos para [Projectivy Launcher](https://play.google.com/store/apps/details?id=com.spocky.projengmenu), que necesita su versión **Premium** para usar proveedores externos.

1. En FotosTV, pulsa **Fondo para Projectivy** y marca los álbumes que quieras (o **Todas**, que incluye también los que añadas después). El orden es siempre aleatorio.
2. Elige cómo encajan las fotos (rellenar, originales u originales con fondo difuminado), si quieres incluir fotos verticales (con o sin desenfoque) y si quieres vídeos.
3. En Projectivy, en los ajustes de fondos de pantalla, elige FotosTV como proveedor.

Aún no está probado en todos los equipos. Projectivy decide cada cuánto cambia la foto; FotosTV no puede cambiar ese intervalo.

### Copia de seguridad

En la página web del móvil, «Exportar» copia al portapapeles (o «Exportar a archivo» guarda un archivo) con álbumes (orden, nombres y portadas), todos los ajustes, fotos ocultas, favoritas, coordenadas revisadas y nombres de lugar; en otro dispositivo se pega en el mismo cuadro (o se elige «Importar archivo») y se pulsa «Importar».

### Actualizar

Cuando hay una versión nueva sale el botón **Actualizar a la…** abajo en la pantalla principal; también está en Ajustes › Ayuda y mantenimiento › **Buscar actualización**. Compara con la última versión publicada en este repositorio, muestra las novedades y descarga la APK. Android pedirá confirmar la instalación y, si hace falta, permitir a FotosTV «instalar apps desconocidas».
GitHub tarda unos minutos en refrescar los archivos tras publicar una versión, así que conviene esperar unos 5 minutos. Tras actualizar, la app intenta abrirse sola; Android puede impedirlo en algunos dispositivos.
Todas las APK deben ir firmadas con la misma clave para que Android acepte la actualización encima de la instalada.

## Privacidad

- Los enlaces de los álbumes y los ajustes se guardan **solo en el dispositivo**.
- La app se conecta a: la emisora de música que elijas (si la activas), Google Fotos (para leer los álbumes compartidos), GitHub (para buscar actualizaciones), para poner nombre a los lugares y dibujar el mapa a OpenStreetMap (Nominatim y sus teselas; se le envían las coordenadas de las fotos con GPS) y, solo si activas el tiempo, a Open-Meteo (se le envía el nombre de la ciudad y sus coordenadas).
- La página de configuración es accesible desde cualquier dispositivo de tu red local mientras la pantalla principal está abierta y pide un **PIN** de 4 cifras que sale en la tele (el código QR ya lo lleva). No uses la app en redes que no sean de confianza.
- Quien tenga el enlace de un álbum puede verlo: no compartas enlaces de álbumes privados.

## Limitaciones conocidas

- Depende del formato de las páginas públicas de Google Fotos (sin API oficial).
- La precarga del visor usa hasta 100 MB de memoria (según el dispositivo); en equipos muy justos puede notarse menos fluida.
- Las portadas de los álbumes son fotos al azar: la portada elegida en Google no viaja en el enlace compartido.
- Solo se ha probado a fondo en una Nvidia Shield TV; en Fire TV puede haber diferencias (salvapantallas, almacenamiento reducido, vídeos algo más lentos).
- El inicio automático y el fondo de Projectivy son novedades poco probadas fuera de unos pocos equipos.
- Los vídeos dependen de que Google tenga ya preparada la versión de vídeo; los recién subidos pueden tardar en estar disponibles.

## Estructura

```
AndroidManifest.xml
build.sh
res/                         iconos, banner y textos
src/com/yuskilabs/fotostv/
  SettingsActivity, Home, HomeBgDialog   pantalla principal: diseño, datos (fondo y tira de álbumes) y ventana «Fondo de inicio»
  IdleSetup                  «Inicio automático»: tiempos, permiso y ayuda
  BrowserActivity            explorador de álbumes (mosaicos)
  Entry, Tile, BrowseUtil, BusyBar, DupeScan, EntryOps, Dialogs, BrowserUi, Tiles, BrowserActions   piezas del explorador: álbum, casilla, funciones sueltas, aviso de trabajo, búsqueda de repetidas, operaciones con los álbumes, diálogos, construcción de la pantalla y acciones (menús, selección, mover, borrar)
  PlayerActivity             visor y pase desde el explorador
  PhotoDream, PreviewActivity   salvapantallas y vista previa
  Music                      música de fondo (emisora o carpeta)
  Slideshow                  motor del pase: precarga, fundidos, vídeo, mando
  VideoCache, Mosaic, Credit   piezas del motor: caché de vídeo, mosaicos y autor
  CamScanService             lectura de cámaras en segundo plano (Estadísticas)
  Diag, DiagActivity         registro y pantalla de Diagnóstico (últimos errores)
  Traffic, VideoGate         cuentas de lo descargado de Google y freno si pone un límite
  VideoProxy                 servidor local para ver vídeos mientras se descargan
  InfoPanel                  ficha de información con mapa y botones
  Nav                        saltos desde la ficha (álbum, pase del álbum, lugar, zona o día)
  PlacesActivity, MapView, MapTiles   pantalla Lugares y mapa de OpenStreetMap
  GeoIndex, GeoService       índice de ubicaciones en segundo plano
  AjustesActivity, SettingsBase   pantalla de ajustes única: temas a la izquierda, panel a la derecha (y piezas comunes)
  Extras                     claves de las funciones extra (7.0)
  Presets                    estilos del pase (aparcado: ya no sale en Ajustes; se conserva por si se retoma)
  TvCopy                     copiar los ajustes de otra tele por la red (con su dirección y PIN)
  Novedades                  lo nuevo de las últimas versiones (botón en Ajustes)
  CalendarDialog             calendario mensual de «Ir a la fecha» (7.4)
  FxLogic                    lógica pura de las funciones extra (noche, búsqueda, viajes, repetidas…)
  SearchActivity, Search     buscar por lugar, álbum o fecha
  TripsActivity, StatsActivity, CamScan   viajes y estadísticas (con la cámara de cada foto)
  FilterActivity, FilterData pantalla Filtrar y su lógica (también para álbumes virtuales de filtros)
  Weather                    tiempo de la ciudad elegida (Open-Meteo)
  Guest                      álbumes de invitados
  IdleService                inicio automático (servicio de accesibilidad)
  ProjectivyService, ProjectivyActivity   fondo de pantalla para Projectivy
  AlbumFetcher, MetaFetcher  lectura de álbumes y metadatos (EXIF, vídeo, lugar)
  Thumbs                     caché de miniaturas (memoria y disco, con desenfoque)
  WebConfigServer            página de ajustes servida desde la tele
  Updater                    búsqueda e instalación de actualizaciones
  App, InstallReceiver, ReopenReceiver   arranque de la app y vuelta tras actualizarse
  Prefs, Item, Session, Ui   utilidades
  io/nayuki/qrcodegen        generador del código QR (Project Nayuki, MIT)
tools/publish.py             publica la APK en dist/ y genera update.json
tools/test/                  pruebas automáticas de la lógica (./tools/test/run.sh)
```

## Historial de cambios

Consulta [CHANGELOG.md](CHANGELOG.md).

Notas de compilación y publicación: [DESARROLLO.md](DESARROLLO.md).

## Licencia

Por ahora sin licencia: el código es visible, pero no se concede permiso para reutilizarlo ni redistribuirlo.

---

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/yuskilabs-horizontal-oscuro.png">
    <img src="assets/yuskilabs-horizontal-claro.png" alt="yuskilabs" width="240">
  </picture>
</p>

## Créditos

Las tipografías son [Figtree](https://github.com/erikdkennedy/figtree) y [Caveat](https://github.com/googlefonts/caveat) (licencia SIL OFL); los iconos, [Material Symbols](https://github.com/google/material-design-icons) de Google (licencia Apache 2.0). El código QR se genera con [QR Code generator](https://github.com/nayuki/QR-Code-generator) de Project Nayuki (licencia MIT).
