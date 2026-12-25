# Historial de cambios

Todas las versiones de FotosTV, de la más reciente a la más antigua.
El formato sigue la idea de [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## 9.2.1
- Diagnóstico enseña lo que esta tele descarga de Google Fotos, por días (los últimos 14): vídeos del pase y abiertos a mano, intentos, megas, fotos y errores con su código.
- Registro de los últimos 100 vídeos pedidos a Google: hora, quién lo pidió (pase, a mano o ficha), calidad, código de respuesta y megas.
- Si Google pone un límite, queda guardado con todo el detalle: código, qué se estaba pidiendo, cuántas peticiones hubo en la última hora y ese día, y hasta cuándo espera la app. «Borrar registro» no lo borra.

## 9.2
- Vuelven los vídeos al pase y al salvapantallas, con la calidad de siempre. En Ajustes › Vídeo y caché › «En el pase» eliges: «pocos vídeos» (al empezar), «todos los vídeos» o «solo fotos».
- «Pocos vídeos»: como mucho 5 vídeos nuevos al día en cada tele. Los que ya están guardados en la tele no cuentan y, con orden al azar, se repiten sin volver a descargarse.

## 9.1.2
Muchas menos descargas de vídeo, para que Google no lo tome por un uso excesivo.
- El pase y el salvapantallas enseñan solo fotos. Los vídeos se ven al abrirlos en su álbum. Para volver a incluirlos: Ajustes › Vídeo y caché › «En el pase».
- Al actualizar la app ya no se vuelven a revisar todas las fotos y vídeos sin ubicación.
- La app ya no abre vídeos por su cuenta para averiguar dónde se grabaron: usa la ficha de Google. Solo mira dentro de un vídeo si pides su información. Las ubicaciones ya encontradas se conservan.
- El fondo de Projectivy deja de incluir vídeos. Se pueden volver a marcar en su pantalla.
- Si Google limita las descargas, la app deja de pedir vídeos durante horas en vez de insistir, y lo avisa al abrir uno.
- Al pasar deprisa por varios vídeos en el visor ya no se empieza a descargar cada uno.

## 9.1.1
- Pantalla principal: el borde blanco del álbum seleccionado ya no se corta en los extremos de la tira al volver al primero o llegar al último.

## 9.1
- «Viajes» ya no junta las fotos de cada día: solo salen las hechas lejos de casa. La casa se deduce de tus fotos (la zona donde haces fotos en más meses distintos) y se puede cambiar con el botón «Casa».
- El botón «A más de» elige desde qué distancia de casa cuenta como viaje: 15, 30, 50 o 100 km (30 al empezar). Pasar por casa y salir a otro sitio cuenta como otro viaje.
- «Viajes» pasa de la pantalla principal a Ajustes › Explorador, junto a «Estadísticas», y ya no hay que activarlo.

## 9.0
Diseño nuevo en toda la app.
- Pantalla principal: una foto tuya a pantalla completa (un recuerdo de un día como hoy o, si no hay, una favorita), con su álbum, fecha y lugar. Debajo, los botones de uso diario y una tira con las portadas de tus álbumes para entrar directamente.
- Fondo de inicio (Ajustes › Pantalla de inicio): un recuerdo, una foto tuya, un paisaje distinto cada día o uno fijo entre ocho dibujados (mar, sierra, noche, nieve, campo, lago, desierto y faro). Para elegir tu foto: en un álbum, mantén OK sobre ella y pulsa «Fondo de inicio».
- «Filtrar» pasa a la pantalla principal y «Estadísticas» a Ajustes › Explorador, sin tener que activarla.
- «Inicio automático» y «Cerrar pase» están ahora en Ajustes › Salvapantallas, y «Recargar álbumes» en Ajustes › Ayuda y mantenimiento. «Actualizar» sale abajo en la pantalla principal solo cuando hay versión nueva.
- «Buscar», «Invitado», «Ajustes» y el perfil están arriba a la derecha. La dirección y el PIN para el móvil, abajo: OK enseña el código QR.
- Colores del logo en vez del azul, y botones, tarjetas y miniaturas con esquinas redondeadas en todas las pantallas.
- La cámara de las fotos nuevas se lee siempre a la vez que su ubicación, para poder filtrar por cámara y autor.

## 8.2
Versión de arreglos: se corrigen los 59 fallos de la auditoría de la 8.1.1.
- Pase y vídeo: en pausa o con la ficha abierta ya no se corta el vídeo ni entra otra foto por delante. «Sin repetir» no repite, «Al despertar: seguir» funciona también con orden al azar, y al volver atrás a un vídeo a medio bajar se ve sin esperar. Play siempre pone en marcha y Pausa siempre para.
- Una foto ocultada no reaparece en los mosaicos, y «Ocultar» en la ficha actúa sobre la foto de la ficha. Las que oculta el dueño de un álbum compartido ya no se ven en el explorador de otro perfil. El pase del álbum «Ocultas» funciona.
- Pase cerrado solo: el aviso caduca a las 12 horas y se quita en cuanto usas la app.
- Explorador: al marcar favorita u ocultar en una búsqueda o un lugar, el mosaico no se cierra. El foco no salta. Mover un álbum y cancelar no cambia el orden. Al ocultar un álbum del pase los demás siguen saliendo.
- Filtrar: «Todos» incluye también lo que llegue más adelante (por ejemplo, el año que viene). Cambiar el nombre de un álbum ya no rompe los filtros ni los álbumes virtuales.
- Buscar: entiende «del 28 de julio al 5 de agosto», «diciembre 2025 a febrero 2026», «entre 2023 y 2025», «desde 2023» y «hasta 2020», y encuentra álbumes con una fecha en el nombre («Verano 2023»). El día de cada foto es el del lugar donde se hizo.
- Recuerdos: en Año Nuevo, «Semana entera» ya no trae fotos de hace unos días.
- Perfiles: borrar el perfil en uso o copiar de otra tele pide los códigos que haya. Si se olvida un código, se quita desde la web con el PIN, sea del perfil que sea. Cada perfil lleva su cuenta de fotos ya vistas y nuevas.
- Web del móvil: si el PIN ha cambiado lo dice, en vez de descargar una copia falsa. Guardar desde una página abierta hace rato no deshace lo cambiado en la tele. El alta de varios álbumes va siempre al mismo perfil.
- Copia de seguridad: incluye los álbumes elegidos para Projectivy y los perfiles aunque estén desactivados, y avisa de los perfiles que se van a borrar al importar.
- Lugares: un corte de internet ya no deja fotos «sin ubicación» ni zonas «Sin nombre», y las que quedaron así se vuelven a mirar. El mapa y «Solo un lugar» muestran solo las fotos de tu perfil. Atrás ya no se queda atascado en el mapa vacío.
- Cámaras: también se lee la de las fotos HEIC y Live Photos, y las que fallan se repiten. El autor respeta el orden de las reglas.
- Invitado: al caducar borra también el lugar, la cámara y el autor, sin tocar las fotos que ya tenías en tus álbumes.

## 8.1.1
- Inicio automático: si el pase se cierra solo (temporizador «Cerrar pase»), ya no vuelve a abrirse aunque Android reinicie la app; el aviso se guarda 12 horas o hasta que abras la app. El salvapantallas del sistema también se cierra al instante en ese caso.

## 8.1
- Pantalla principal: el icono del perfil abre una ventana pequeña con los perfiles para elegir uno, en vez de pasar al siguiente en cada pulsación.
- Álbumes compartidos: desde el menú del álbum, cada perfil puede ocultarlo o mostrarlo en su pase y su salvapantallas, sin cambiar nada en el perfil del dueño. Va en la copia de seguridad.
- Filtrar: en cada categoría, «Todos» marca todos los valores y «Ninguno» los desmarca, sin cerrar la lista; «Aceptar» lo aplica (Atrás cierra sin cambiar nada).
- La dirección de la web de configuración ya no toma conexiones internas de la tele (por ejemplo una IP que empieza por 172): usa siempre la del cable y, si no hay cable, la de la wifi.

## 8.0
- Compartir álbumes entre perfiles: en Ajustes › Perfiles, al abrir un perfil, el botón «Compartir» elige en qué otros perfiles se ven sus álbumes (en la lista, el pase, el salvapantallas y las búsquedas), con el nombre del perfil de origen junto al título.
- Los álbumes compartidos son de solo lectura: no se pueden renombrar, borrar, reordenar ni ocultar desde el otro perfil.
- Lo que un perfil oculta no se ve en ningún sitio, tampoco en los perfiles con los que comparte.
- Varios perfiles pueden compartir con el mismo (por ejemplo con Familia) y se juntan sin límite. Al dejar de compartir, cada perfil vuelve a lo suyo.
- La copia de seguridad guarda con quién comparte cada perfil. Al borrar un perfil se quitan sus comparticiones.

## 7.34
- Ajustes: al subir hasta el primer botón de un panel (por ejemplo «Perfiles: sí»), el panel sube del todo y se ve el título.

## 7.33
- Ajustes: los paneles largos (por ejemplo Perfiles con varios perfiles) se desplazan para que la fila con foco se vea entera, con más margen al final, y ya no se quedan cortados por abajo.

## 7.32
- Ajustes › Perfiles: al abrir la ficha de un perfil, o al volver a «Todos los perfiles», el foco se queda en el panel (antes saltaba al menú de la izquierda y cambiaba de sección). Al volver a la lista, el foco queda en el perfil que estabas viendo.

## 7.31
- Ajustes: «Móvil y otras teles» desaparece. «Copiar de otra tele» y «Recargar álbumes» pasan a Ayuda y mantenimiento. El mando del móvil se elimina (también de la web de ajustes).
- Pase de fotos: botón «Filtrar» (la pantalla Filtrar elige qué fotos usan el pase y el salvapantallas) y «Solo favoritas». «Continuar» pasa a «Al despertar» en Salvapantallas.
- Aspecto del pase: «Tamaño del texto» (pequeño, normal, grande). Información: «Posición» (abajo o arriba) y «Se ve» (siempre o unos segundos).
- «Salvapantallas y noche» pasa a «Salvapantallas», con una sección Noche: Modo noche, De noche, Música de noche (se calla, baja o sigue) y Oscuridad.
- Música: «Al empezar» (el volumen sube poco a poco), «Callar desde» (hora a partir de la cual se calla hasta las 8) y «Canciones» (al azar o en orden).
- Vídeo y caché: «Duración máxima» de cada vídeo y «Ver caché usada». Las fotos ocultas se mueven al Explorador, con «Álbum Ocultas» para esconder ese álbum de la lista.

## 7.30
- Filtrar: en las listas de valores (Año, Mes…), izquierda o derecha lleva el foco a los botones de abajo (Aceptar), y otra vez izquierda o derecha desde el borde de los botones lo devuelve a la fila donde estabas. Igual en los demás menús de lista con botones (lugar del salvapantallas, carpeta de música, copiar ajustes, elegir perfil).
- Filtrar: «Ver fotos» ahora es un botón verde grande y centrado, y «Quitar filtros» uno rojizo a su lado.
- Lo filtrado se puede guardar como álbum virtual: en el mosaico sale el botón «Guardar», igual que en las búsquedas, y el álbum se actualiza solo.

## 7.29
- Estadísticas y Filtrar enseñan «Cargando…» con una rueda que gira mientras cuentan las fotos (con muchas fotos tardan unos segundos), en vez de quedarse parados.

## 7.28
- Buscar entiende más fechas: rangos («junio-agosto 2026», «2023-2025», «del 10 al 20 de agosto 2025»), varios meses («junio julio agosto 2026», que antes solo contaba agosto), días («15 agosto 2025», «15/08/2025»), épocas («verano», «Navidad», «Semana Santa», con o sin año) y varias fechas a la vez («agosto 2024 y agosto 2025»).
- Pantalla nueva «Filtrar» (desde Estadísticas y desde Buscar): se eligen varios valores de año, mes, día, región, localidad, álbum, cámara y autor. Dentro de una categoría suman y entre categorías se pide todo. Cada valor muestra cuántas fotos tiene, y «Ver fotos» abre el mosaico.
- «Leer cámaras» pasa de Estadísticas a Ajustes › Ayuda y mantenimiento, con su progreso.

## 7.27
- Ajustes reorganizado y más claro. Temas: Pase de fotos (qué fotos salen y cuándo), Aspecto del pase (transición, mosaicos, encuadre, movimiento, velocidad, bordes y relleno), Información, Salvapantallas y noche, Música, Vídeo y caché, Explorador, Perfiles, Móvil y otras teles y Ayuda y mantenimiento.
- Perfiles tiene su propio tema: lista con icono, nombre y estado de cada perfil, y una ficha con Usar, Nombre, Icono o foto, Código, Copiar ajustes de otro perfil y Borrar. «Copiar ajustes de otro» trae todos los ajustes sin tocar álbumes, favoritas, ocultas, código, nombre ni icono.
- Ayuda y mantenimiento: «Buscar actualización» (al abrir comprueba sola); si hay versión nueva enseña qué trae y un botón para instalarla, y si no, «Última versión». Aquí también están Novedades, Diagnóstico, Revisar ubicaciones y Rehacer nombres.
- Se quitan los «Estilos» del pase (Tranquilo, Fiesta, Solo recuerdos); sus ajustes se mantienen como estaban.

## 7.26
- Perfiles: cada perfil (también «Familia») puede tener un código de 4 cifras para entrar. Se pone, cambia o quita en Ajustes › Casa y móvil › Perfiles, y se teclea con el mando (arriba y abajo cambian la cifra, derecha pasa a la siguiente, OK confirma).
- Se pide al pasar a ese perfil (icono junto al QR o «Usar este perfil»), y también para cambiar o quitar el código, borrar el perfil o desactivar los perfiles. Con códigos, el icono del perfil abre una lista para elegir en vez de pasar al siguiente.
- Si se olvida el código, desde la web del móvil (con el PIN), en «Perfil en uso», se pone uno nuevo o se quita.
- La copia de seguridad y «Copiar de otra tele» llevan los códigos (solo una huella cifrada, no el número).

## 7.25
- Estadísticas: «Leer cámaras» ahora ofrece «Leer las que faltan» y «Releer las de sin cámara» (por si alguna se apuntó mal). Si no faltaba ninguna, lo dice en vez de no hacer nada.
- Copiar de otra tele (y la copia de seguridad) trae también las cámaras ya leídas, para no repetir la lectura en cada tele.
- Novedades: ya no sale sola al abrir la app tras actualizar (ya se ve al pulsar actualizar); queda el botón «Novedades» en Ajustes.

## 7.24
- Copiar de otra tele: el campo de la dirección sale con el teclado de letras (que sí tiene el punto) y ya escrito «192.168.1.», para completar solo el final.

## 7.23
- Estilos del pase: «Tranquilo», «Fiesta» y «Solo recuerdos» cambian de golpe los ajustes del pase. Se guardan en cada perfil, pasan a «Personalizado» si cambias algo a mano y «Deshacer estilo» lo devuelve todo a como estaba.
- Buscar con la voz: botón con micrófono en «Buscar» (usa el dictado de la tele); el texto dictado sale en el campo con sus opciones.
- Recuerdos de hoy: nueva opción «Semana entera», con las fotos de los 3 días antes y después de hoy de años anteriores.
- Transición entre fotos a elegir: fundido, corte o cortinilla.
- Copiar de otra tele (Ajustes › Casa y móvil): trae los álbumes y ajustes de otra tele por la wifi con su dirección y PIN, sin archivos.
- Novedades: hay un botón «Novedades» en Ajustes.
- Los tres botones de mosaicos (dos verticales, tres verticales, cuatro juntas) pasan a uno solo, «Mosaicos»: no, pocos, normal o muchos. Quien los tenía encendidos empieza en «normal».
- Fecha y hora: «Reloj grande» desaparece y «Fecha» incluye ahora la opción «con día y hora» (antes era un botón aparte).
- Los iconos de cada pantalla ya no se repiten (Ajustes, menús del explorador, ficha de información), con iconos nuevos.
- Buscar: «Siguiente» en el teclado ya no abre nada después por su cuenta; si hay opciones debajo, pasa a elegirlas.
- Por dentro: pruebas automáticas de la lógica en `tools/test` (`./tools/test/run.sh`).

## 7.22
- Por dentro: las acciones del explorador (menús de álbum y de foto, selección, mover, renombrar, borrar, buscar repetidas y recargar) pasan a su propio archivo. El explorador queda en la mitad de líneas. Todo funciona igual.

## 7.21
- Por dentro: el explorador reparte en archivos propios la construcción de la pantalla (botones, cabecera, rótulos) y de las cuadrículas y casillas de álbumes y fotos. Todo funciona igual.

## 7.20
- Buscar repetidas: los avisos se quedan unos 3 segundos más en pantalla.
- Buscar repetidas: al marcar, el álbum se ordena con cada foto que se queda (sin marcar) seguida de sus repetidas (marcadas), todas al principio, para compararlas. El resto sigue en su orden, y al terminar (ocultar, cancelar o salir) todo vuelve al orden de siempre.
- Por dentro: los diálogos del explorador (menú con iconos, pedir un nombre, música del álbum) pasan a su propio archivo.

## 7.19
- Ajustes: al llegar al borde del panel de la derecha ya no salta a la lista de temas (solo «izquierda» vuelve). Los temas pasan a ser filas de icono y texto, con una barra de color en el elegido, para que no parezcan botones.
- Autor: ahora también sale al ver las fotos a pantalla completa desde el explorador (antes solo en el pase y el salvapantallas).
- Temporizador y «Cerrar pase»: cuando cierran el pase, el inicio automático no lo vuelve a abrir hasta que abras la app.
- «Buscar repetidas» y «Recargar álbum» ya no se quedan esperando detrás de la carga de álbumes. Se quita un icono giratorio que nunca se veía.
- Explorador: nuevo botón «Álbumes: orden manual / recientes primero / antiguos primero» en la lista de álbumes.
- Búsquedas guardadas: el botón «Guardar» sale siempre en el mosaico de una búsqueda y activa los álbumes virtuales al guardar la primera.
- Buscar: ahora también por autor («Lola», «Alex 2024», «motril 2022 Alex»), con sugerencias «Fotos de…».
- Estadísticas: «Leer cámaras» sigue en segundo plano, con la app cerrada o la pantalla apagada, y se retoma si el sistema lo corta.
- Diagnóstico: ya no apunta como fallo los cortes al saltar de foto, y los fallos de vídeo dicen la causa.

## 7.18
- Por dentro: la parte del explorador que crea los álbumes, los ordena, elige portadas, marca las fotos nuevas y arma los álbumes virtuales pasa a su propio archivo. Todo funciona igual.

## 7.17
- Por dentro: el explorador sigue repartiéndose en piezas (aviso de «trabajando…», búsqueda de repetidas) y se ha quitado un repaso de marcas de vídeo al desplazarse que ya no hacía nada. Todo funciona igual.

## 7.16
- Por dentro: el explorador de álbumes se reparte en piezas más pequeñas (entradas, casillas, icono giratorio y funciones sueltas). Todo funciona igual.

## 7.15
- Ajustes rediseñados: los temas van en una lista a la izquierda y a la derecha se ve un solo panel, el del tema elegido. Con el mando: derecha entra al panel e izquierda vuelve a los temas.
- Nuevo «Diagnóstico» (Ajustes › Casa y móvil): lista los últimos errores del pase, la búsqueda, los vídeos y el autor.
- Autor: las reglas (qué cámara o archivo da qué nombre) se pueden editar desde la web de configuración.
- Por dentro: el motor del pase se reparte en piezas más pequeñas (caché de vídeo, mosaicos y autor) y se ha limpiado código sin uso.

## 7.14
- Ajustes: «Ubicaciones» pasa a ser la última tarjeta de la derecha (y la que se estira un poco, para que quepa el texto mientras comprueba) y «Salvapantallas» queda justo encima.

## 7.13
- Ajustes: «Salvapantallas» pasa abajo a la derecha, «Ubicaciones» ya no se estira hasta ser enorme y las dos columnas acaban alineadas.
- Música: el volumen sube de 10 % en 10 % (10, 20, 30… 100).
- Música: «Emisora» y «Carpeta: elegir» intercambian su sitio.

## 7.12
- Pase: corregido que a veces se quedara parado para siempre en una foto (sin poder avanzar, aunque sí retroceder). Si al preparar las fotos siguientes algo fallaba a medias (por ejemplo, falta de memoria al montar un mosaico), esas fotos se quedaban «preparándose» sin fin y no dejaban preparar más. Ahora un fallo así cuenta como foto fallida y se pasa a otra, y un vigilante revisa cada 20 segundos que el pase no esté esperando a una foto colgada.

## 7.11
- Buscar: se quedaba en «Buscando…» porque la búsqueda esperaba detrás de las sugerencias de cada letra, que repasaban todas las fotos de una forma muy lenta. Ahora es mucho más rápida, al dar a «Buscar» se descartan las sugerencias pendientes y, si algo falla, lo dice en pantalla.
- Buscar: Atrás cierra primero el teclado y deja el foco en el botón «Buscar»; la segunda vez sale.

## 7.10
- Buscar: arreglado que al dar a «Buscar» (o «Siguiente» en el teclado de Fire TV) no pasara nada. Ahora busca directamente lo escrito y abre las fotos; si no hay ninguna, lo dice. Hay además un botón «Buscar» bajo el campo, por si el teclado no manda la orden.
- Buscar: Atrás (y Anterior) del mando sale siempre de la pantalla, también con el teclado de Fire TV, que antes dejaba atascado.

## 7.9
- Autor: arreglada la detección. Ahora lee también las fotos en HEIC de iPhone y las Live Photos empaquetadas, mira siempre el nombre del archivo (PIC… es de Lara) aunque no se pueda leer la cámara, y solo recuerda «sin autor» cuando está seguro. La foto sale al momento y el autor se calcula en segundo plano: si termina con la foto en pantalla, la marca aparece entonces.

## 7.8
- Movimiento: al alejar con «Bordes a la vista», el movimiento dura un 60 % más (como los demás) para que no se pare al final.
- Mosaicos: salen menos (dos verticales, una de cada 6 fotos verticales; tres verticales y cuatro juntas, una de cada 14) y nunca llevan vídeos.
- Autor: ahora la detecta casi siempre (usa la cámara ya guardada o la lee de la cabecera de la foto). Una sola vez, al actualizar, se olvidan los autores guardados con el fallo anterior.

## 7.7
- Movimiento: el fundido entre fotos dura ahora 2 segundos y el movimiento se alarga lo mismo, así las dos fotos se solapan y la ligera parada del final queda disimulada.
- Mosaicos sin bordes: «Dos verticales» (dos fotos verticales una al lado de otra), nueva «Tres verticales» (tres verticales juntas) y «Cuatro juntas» (cuatro horizontales en cuadrícula) se unen sin bordes ni huecos. Siempre con fotos del mismo álbum hechas con menos de 15 minutos de diferencia respecto a la primera, un solo pie de foto y sin hora.
- Al ir hacia atrás en el pase, el mosaico vuelve a salir completo (antes solo salía una foto).
- Nueva opción «Autor» (Ajustes, Información en pantalla): marca de agua muy sutil abajo a la derecha, en gris y con letra de mano: «© Lola» (iPhone 12 o 13), «© Alex» (iPhone 14 Pro), «© Pepe» (cámara que no es móvil: Leica, Nikon…) o «© Lara» (archivo que empieza por PIC). En las demás, nada.
- Salvapantallas: en la ficha, Atrás vuelve al pase por donde iba en vez de cerrarlo.
- Ir a la fecha: corregido que al elegir un día de otro mes o año no hiciera nada y se siguiera viendo el filtro anterior. Pulsar OK en el mes muestra todas las fotos de ese mes y OK en el año, las de ese año.

## 7.6
- Movimiento: cambio de fondo. Antes lo movía el hilo de la pantalla, y cualquier trabajo pesado en ese momento (cargar un vídeo, preparar la foto siguiente, escribir ajustes) lo dejaba parado un par de segundos. Ahora lo mueve la tarjeta gráfica, que no depende de ese hilo. El relleno va en una vista aparte y se queda quieto (con «Bordes a la vista» se ve detrás de la foto). Además, la subida de la foto siguiente a la tarjeta gráfica y el guardado de lo ya visto se hacen en segundo plano.
- Dos verticales y cuatro juntas: el hueco entre fotos se rellena con el relleno elegido (difuminado o color), ya no sale negro.
- Ir a la fecha: los cuadros de los días ya no se cortan por abajo.

## 7.5
- Ir a la fecha: el año va arriba del todo, debajo el mes y luego los días, así izquierda y derecha cambian el mes o el año según donde estés. El número de fotos de cada día es mucho más pequeño, entre paréntesis y de otro color, y los cuadros ya no se cortan.
- Movimiento: el parón antes de pasar a un vídeo se debía a que la foto dejaba de moverse (y volvía a su posición inicial) mientras el vídeo cargaba. Ahora la foto sigue moviéndose hasta que el vídeo se ve.
- Dos verticales: ahora solo se juntan dos fotos hechas con menos de 15 minutos de diferencia (del mismo álbum). Llevan un solo pie de foto y sin hora.
- Nueva opción «Cuatro juntas» (Ajustes, Pase de fotos): de vez en cuando salen cuatro fotos hechas casi a la vez (menos de 15 minutos) en cuadrícula, con un solo pie de foto y sin hora. Las parejas y las cuadrículas se preparan en segundo plano y entran al pase cuando están listas.

## 7.4
- Ajustes: ahora todo está en una sola pantalla, ordenado por temas (Pase de fotos, Movimiento y relleno, Información en pantalla, Noche y temporizador, Salvapantallas, Casa y móvil, Música, Vídeo y caché, Explorador, Ubicaciones). Ya no existe la pantalla «Funciones extra». Al pasar por un botón, abajo se explica qué hace.
- Fecha: nueva opción «Fecha» con tres valores: larga («Miércoles 27 de diciembre de 2023 - 15:03»), corta («Mié, 27 dic 2023 - 15:03») o no. «Día y hora» sigue aparte y añade o quita el día de la semana y la hora en la larga y en la corta. El separador de la hora es ahora « - ». La ficha usa el mismo formato.
- Ir a la fecha: ahora es un calendario mensual. Con el mes seleccionado, izquierda y derecha cambian de mes; con el año, cambian de año (solo los que tienen fotos). Al elegir un día se ven solo las fotos de ese día («Ver todo» lo quita).
- Hora de los vídeos en el extranjero: si Google no da la zona horaria y la ubicación está claramente en otra zona (más de 3 h de la de aquí), se calcula una hora aproximada por la longitud del lugar.
- Movimiento: el recorrido dura un 60 % más a la misma velocidad, así la foto no se queda quieta si el cambio se retrasa un instante; se quita una capa gráfica del fundido que podía causar un parón.
- Perfiles: nuevo icono de una sola persona, que llevan por defecto todos los perfiles nuevos («Familia» conserva el de familia).
- Web del móvil: «Emisora propia» pasa justo entre «Copia de seguridad» y «Álbumes», y los iconos del perfil se eligen en un desplegable con botón.

## 7.3
- Movimiento: ya no hay un tirón al final. La foto siguiente se prepara en la tarjeta gráfica con antelación y el movimiento es algo más lento.
- Botones: cuando el texto no cabe, la letra se reduce de verdad (antes se encogía pero el texto seguía cortándose en el mismo sitio).
- Perfiles: se puede elegir su icono (muestra de iconos o foto de un archivo) y, desde la web del móvil, cambiar el nombre y el icono del perfil en uso. Un perfil sin álbumes ya no enseña «Ubicaciones al día…».
- Copia de seguridad: incluye también los perfiles (nombre, icono, álbumes y todos sus ajustes) además de todas las funciones extra.
- Fecha: «Día y hora» separa la hora con « | ». La hora de las fotos y vídeos es la del lugar donde se hicieron (antes salía la de aquí: un vídeo de Tailandia de las 13:44 salía a las 08:44). La ficha de metadatos enseña el día de la semana y la hora.
- Iconos «Fecha» y «Mapa» más juntos.

## 7.2.1
- Perfiles rehechos: «Familia» y los perfiles que añadas con su nombre (se añaden, renombran y borran en Funciones extra → Perfiles), vacíos al principio y cada uno con sus álbumes, ajustes, PIN y web. Se elige con un icono cuadrado con el nombre, a la derecha del QR (el de «Familia», de familia; los demás, formas neutras). Se quita «Invitados».
- Avisos de tareas en segundo plano: solo cuando las lanzas tú (recargar un álbum, buscar repetidas, revisar ubicaciones), como un aviso fijo abajo en el centro que no se quita hasta que acaba. Ya no sale al comprobar los álbumes solo, y se quita el texto de colores junto al título.
- Iconos «Fecha» y «Mapa»: el texto ya no se recorta, con letra gris como la de los botones y algo más separados.

## 7.2
- Búsqueda: la barra de la pantalla principal ya no es un campo de texto (con algunos mandos por RF no se podía salir de ella). Al pulsar OK se abre la búsqueda con el teclado; «Buscar» o Intro abre directamente los resultados, y ↓ baja a la lista.
- Movimiento: dura exactamente el tiempo que cada foto está en pantalla, para que nunca se pare. «Velocidad» cambia lo que recorre. Nueva opción «solo zoom» (acercar y alejar).
- Nuevas funciones extra: «Día y hora» (día de la semana y hora de la foto en la fecha del pase) y «Recuerdos de hoy: mezclados».
- Dos verticales juntas: ahora siempre del mismo álbum.
- Mosaico: iconos «Fecha» y «Mapa» con el mismo color que «Columnas»; «Fecha» ya no ocupa sitio en los botones. Menús de pulsación larga con letra más pequeña. Texto de colores junto al título mientras algo se hace en segundo plano (comprobar álbumes, recargar, buscar repetidas, revisar ubicaciones).
- Los textos de los botones reducen la letra si no caben antes de recortarse.
- Perfiles: el perfil en uso se ve junto a la versión y se explica mejor qué hace.

## 7.1.1
- Bordes «a la vista»: al alejar, la foto empieza ampliada y termina entera (con sus bordes) justo cuando acaba su tiempo en pantalla.

## 7.1
- Movimiento: nuevo ajuste «Bordes». «Tapados» es como antes; «a la vista» hace que la foto empiece entera, sin zoom, y al moverse se vea el relleno (negro, color o difuminado), que se queda quieto detrás.
- Buscar: ahora es una barra discreta en la pantalla principal, justo encima de los botones, donde estaba la frase bajo el logo (que se quita). Se llega subiendo con el mando; escribes y pulsas Intro. Solo aparece con «Buscar» activado en Funciones extra.

## 7.0.1
- Movimiento suave: ya no se para (dura bastante más que la foto, y la que sale sigue moviéndose mientras se funde) y es más lento. Ahora puede ser variado (al azar: acercar, alejar, de lado, arriba y abajo o en diagonal) o siempre acercar, alejar o desplazar, con velocidad lenta o normal.
- «Fondo de las verticales» pasa a ser «Relleno», para todo lo que la foto no llena. El difuminado es mucho más suave, en degradado.
- Funciones extra: nueva tarjeta «Movimiento y relleno».

## 7.0
Nueva pantalla **Ajustes → Funciones extra** con las funciones nuevas (24 interruptores). Todas vienen apagadas: con todo apagado la app funciona como la 6.9.1 y cada una se puede quitar cuando se quiera.
- Pantalla del pase: reloj grande con fecha, tiempo de tu ciudad, recuerdos de un día como hoy, movimiento suave (Ken Burns), fondo de color o difuminado en las verticales, dos verticales juntas y pies de foto.
- Noche y temporizador: modo noche (tenue o pantalla negra, sin música) y temporizador que cierra cualquier pase.
- Música: emisora propia por álbum y música que baja (en vez de callarse) con los vídeos con sonido.
- Salvapantallas: solo las fotos de un lugar, y favoritas más a menudo en el orden inteligente.
- Explorador: Buscar (lugar, álbum, mes, año), álbumes virtuales (búsquedas guardadas), saltar por fecha, Viajes, varias portadas por álbum, marca «NUEVA», buscar fotos repetidas y Estadísticas con filtro por cámara.
- Casa y móvil: perfiles «Familia» e «Invitados», mando en la web del móvil y recarga automática de los álbumes.
- La copia de seguridad incluye las funciones extra, los pies de foto, la música por álbum y los álbumes virtuales.

## 6.9.1
- Copia de seguridad: incluye también los nombres de lugar ya calculados, así que al importar no hay que recalcularlos.

## 6.9
- Copia de seguridad: ahora también incluye las portadas fijadas, el orden de los álbumes en el explorador, las columnas y la forma de las miniaturas, el formato de foto, la calidad de vídeo, el inicio y el cierre automático y los ajustes de Projectivy. La lista de fotos «ya vistas» de los órdenes «sin repetir» e «inteligente» no se copia a propósito.

## 6.8.1
- Ajustes: el orden «aleatorio sin repetir» pasa a llamarse «sin repetir» para que quepa en el botón.

## 6.8
- Álbumes: pulsación larga, «Reordenar álbum» (el álbum queda marcado con flechas en cuatro direcciones; se mueve con el mando y OK fija la posición, Atrás cancela) y «Cambiar nombre» (solo dentro de FotosTV; vacío vuelve al nombre de Google).
- Salvapantallas: nuevo orden «inteligente» (Ajustes, Orden): al azar, pero las fotos que ya han salido tienen muchas menos probabilidades que las nuevas; cuando han salido todas, empieza de cero.

## 6.7
- Mapa de un álbum: icono «Mapa» arriba a la derecha del mosaico de cada álbum. Abre la pantalla de Lugares (lista y mapa de calor, con las mismas funciones) solo con las fotos de ese álbum. Si el álbum tiene un único sitio, la lista sale ya desglosada.

## 6.6.1
- Portadas: el icono pequeño sale en la foto que es portada, dentro del mosaico del álbum (y no en la miniatura del álbum).

## 6.6
- Portadas: con pulsación larga sobre una foto de un álbum, «Fijar como portada». La portada fijada se guarda, ya no cambia al azar y su miniatura lleva un icono. Con pulsación larga sobre el álbum, «Quitar portada» vuelve a la portada aleatoria. Sin portada fijada, los álbumes siguen con una al azar.
- Lugares: Zahara de los Atunes y Atlanterra aparecían como Barbate; corregido solo para esa zona. Los nombres guardados se recalculan solos.

## 6.5.6
- Lugares: la localidad la decide OpenStreetMap y no el Geocoder del equipo (que daba el municipio: Barbate en vez de Zahara de los Atunes, o aldeas como Resinera Voladilla). Si el sitio es solo una aldea, sale el municipio (Estepona). Mismo resultado en Shield y Fire TV. Los nombres guardados se recalculan solos.

## 6.5.5
- Lugares: vuelve la localidad (Zahara de los Atunes, no el municipio Barbate). Las aldeas no se usan: si el sitio es solo una aldea, sale la localidad o municipio al que pertenece (Estepona, no Voladilla). La provincia (Cádiz…) sale también en equipos sin Geocoder, como la Fire TV. Los nombres guardados se recalculan solos.
- Pantalla principal: «Cerrar pase: 10 min» (antes «Cerrar el pase tras»).

## 6.5.4
- Mosaicos: los botones son los mismos en todos los álbumes (se quitan «Pase con música» de Todas y «Recargar» de los álbumes) y se reparten solos todo el ancho, hasta donde acaba la última foto de la primera fila.

## 6.5.3
- Ficha de la foto: los ocho botones tienen la misma altura (caben dos líneas) y «Más de la zona» ya no lleva «(radio de 1 km)». Los iconos de la ficha y de los botones de los mosaicos tienen el mismo tamaño que en la pantalla principal y en Ajustes.

## 6.5.2
- Ficha de la foto: las dos mitades (información y mapa) miden lo mismo y los cuatro botones de cada fila tienen el mismo ancho y la misma separación. Acercar y Alejar pasan a ser dos botones cuadrados «+» y «−» en la esquina inferior izquierda del mapa.

## 6.5.1
- Ficha de la foto: los botones van de dos en dos (dos filas de dos bajo Información y otras dos bajo el mapa).

## 6.5
- Ficha de la foto: botones en dos columnas (debajo de Información: Ir al álbum, Pase de este álbum, Favoritos, Ocultar; debajo del mapa: Más de la localidad, de la provincia/isla/país o de la zona de 1 km, Más de este día, Recargar lugar), con el mismo estilo que Ajustes. El mapa se maneja con el mando y lleva Acercar y Alejar.
- Todos los álbumes se abren con «Recientes primero» por defecto.
- «Todas»: nuevo botón de pase con música (ignora el ajuste del salvapantallas y usa la emisora o carpeta elegida).
- Lugares: se usa el municipio y no la aldea (Estepona, no Voladilla). Los nombres ya guardados se recalculan solos.

## 6.4.6
- Emisoras de 90s90s: direcciones corregidas de Millennium y Dance. «Radio 90s» pasa a «Pop & Hits 90s» (se quita «Pop 90s», que era la misma emisora).

## 6.4.5
- Lugares: «Denizli» pasa a llamarse «Pamukkale» (también en las fotos ya guardadas).
- Ajustes: tras los dos puntos de cada botón, la primera letra va en mayúscula; las dos columnas acaban a la misma altura. La lista de emisoras vuelve a su ancho anterior (la ventana estrecha se veía cortada).
- Web: «Emisora propia» ya no muestra ninguna dirección si la emisora elegida es de la lista.

## 6.4.4
- Emisoras: direcciones corregidas (muchas estaban mal), con los mismos nombres. Se quita Depeche Mode, que no está en la lista nueva. La ventana de selección de emisora es más estrecha.

## 6.4.3
- Emisoras: nombres nuevos y sin descripción, todos distintos (con la década o el estilo para diferenciar las parecidas). Se quita la emisora general en directo (lleva charla y noticias) y se añade Navidad 90s.

## 6.4.2
- Lista de emisoras: la escucha de prueba ya no congela la pantalla (abrir y soltar la emisora se hace en segundo plano), así que el cursor baja con normalidad y suena cada emisora al posarte.

## 6.4.1
- Ajustes: menos margen en tarjetas y botones para que quepa más texto. «Encuadre» muestra auto / llenar / completo. Música: «En salvapantallas» pasa a botón pequeño junto a «Carpeta» y la emisora ocupa una fila entera.

## 6.4
- Ajustes, lista de emisoras: al abrirla suena la emisora elegida y, al ir bajando, suena cada emisora sobre la que te posas (con el volumen de Música). Al cerrar la lista se corta.

## 6.3.1
- Ajustes: los botones vuelven a su tamaño anterior (alineados y sin cortes). Textos más cortos: «Vídeos: 1,5 GB», «Vídeos: calidad auto» y «Continuar: no».

## 6.3
- Lugares: la lista es más estrecha y el mapa más ancho. Mapa: la cruceta mueve bastante menos por pulsación.
- Emisoras: nombres sin «Antenne Bayern», «80s80s» ni «90s90s».
- Web: nuevos botones «Exportar a archivo» e «Importar archivo» (además de copiar/pegar).
- Pantalla principal: la frase bajo el logo queda centrada. Ajustes: los botones con texto largo usan dos líneas.
- Ubicaciones: «OK: pausar» solo aparece mientras lee fotos; si solo faltan nombres sale «OK: reintentar nombres» (actúa al momento). Las zonas que tras 3 intentos no tienen nombre pasan a «Sin nombre» y dejan de contar como pendientes.

## 6.2
- **Mosaico de lugar**: al pulsar OK en una zona con fotos del mapa, o en un lugar de la lista, se abre un mosaico como el de un álbum (con Pase, orden, formato, etc.). El nombre es el del lugar («Zona del mapa» si viene del mapa). Atrás vuelve a Lugares y el foco queda en el mapa o en la lista, según de dónde vengas.
- Mapa: el rótulo «OK: acercar» / «N fotos aquí» pasa arriba y ya no tapa la mira.
- **Ajustes**: nuevo orden de las tarjetas (Presentación, Información en pantalla, Música, Vídeo/caché/ocultas, Ubicaciones y Salvapantallas al final).

## 6.1
- **Ajustes, pantalla independiente** y con tarjetas por secciones (música, ubicaciones, información en pantalla, salvapantallas, presentación, vídeo, caché y fotos ocultas). Ahí están ahora todos los ajustes que antes se tocaban en la web: orden, tiempo por foto, encuadre, seguir donde se quedó, vídeos y sonido, límites de caché, qué datos mostrar y volver a mostrar las ocultas. La pantalla principal queda con cuatro filas: Vista previa, Ver álbumes, Lugares, Recargar álbumes, Inicio y parada del salvapantallas, Actualizar y Ajustes.
- **Web simplificada**: solo enlace del álbum, nombre, reordenar, mostrar/marcar, quitar, añadir en lote y copia de seguridad (Exportar copia al portapapeles). Se añade un único campo para pegar la dirección de una emisora propia; el resto de ajustes se hace en la tele. Logo centrado.
- **Pulsación larga en un álbum**: mismo menú con iconos que el de las fotos.
- **Ficha de la foto**: los botones ya no se salen; van en dos filas (álbum y volver; lugar y recalcular).
- Al subir desde la primera foto de un álbum, el foco va al primer botón.
- **Lugares**: letra más pequeña, menos interlineado y nombre en ámbar. En el mapa, Play acerca y Pausa aleja (además de OK largo).

## 6.0.1
- **Lugares y Mapa en una sola pantalla**: lista a la izquierda y mapa a la derecha. Al moverte por la lista, el mapa te lleva a ese sitio. Derecha entra en el mapa; Atrás vuelve a la lista.
- Mapa: las flechas mueven mucho menos por pulsación.
- Los nombres de lugar se ponen primero a las zonas con más fotos (antes iban por orden de coordenadas, y sitios como Londres podían tardar). Lugares avisa de cuántas fotos aún no tienen nombre.
- Rótulo del pase: si la ubicación ya la conocía el índice o la ficha de la foto, el rótulo la usa también (antes podía quedarse sin lugar aunque la ficha lo mostrara bien).

## 6.0
- **Ajustes**: la pantalla principal queda con lo de uso diario (Vista previa, Ver álbumes, Lugares, Recargar álbumes, Actualizar y Ajustes). Lo demás pasa al panel **Ajustes**, por secciones: salvapantallas, música, vídeo y caché, ubicaciones. Atrás o «Volver» regresa.
- **Música desde la app**: apagada / radio / carpeta, emisora (lista por secciones), carpeta, volumen y música en el salvapantallas. Las direcciones de emisoras propias se siguen escribiendo en la web.
- **Mapa** (primera versión), dentro de Lugares con «Ver mapa»: mapa de OpenStreetMap con mapa de calor de tus fotos. Flechas para mover, OK para ver las fotos de la mira (o acercar), OK largo o ⏪ para alejar, ⏩ para acercar, Atrás para volver a la lista.
- **Copia de seguridad (web)**: «Exportar» copia directamente al portapapeles e incluye también las favoritas y las coordenadas ya revisadas, para no repetir el trabajo en otro dispositivo.

## 5.31.2
- El índice de ubicaciones trabaja por tandas: tras leer las coordenadas de cada 400 fotos, pone nombre a los sitios nuevos. «Lugares» y «Más de…» se van llenando desde el principio, sin esperar a que acabe de revisar todas las fotos.

## 5.31.1
- **Nombres de lugar renovados**: al actualizar se olvidan los nombres guardados («Gran Londres», etc.) y se recalculan con las reglas actuales, en segundo plano.
- «Revisar ubicaciones» (Ajustes) ahora solo revisa lo pendiente: fotos sin ubicación y sitios sin nombre; no toca lo que ya está bien.
- Pulsación larga sobre el contador de ubicaciones (Ajustes): «Rehacer los nombres de lugar» (solo si cambian las reglas).
- «Revisar ubicaciones» en el menú largo de un álbum; «Revisar ubicación» en el menú de una foto y en la selección de fotos.
- Ficha de la foto: botón «Recalcular lugar».

## 5.31.0
- **Lugares**: nueva pantalla (botón «Lugares» en Ajustes) con los países, provincias e islas donde has hecho fotos, con el número de fotos de cada uno. Al elegir uno ves sus localidades; al elegir una localidad o «Todas las fotos de…» arranca un pase con ellas.
- Botón «Revisar ubicaciones» (fila inferior de Ajustes): vuelve a mirar las fotos sin ubicación, como «Recargar álbumes» hace con los álbumes.

## 5.30.0
- **Índice de ubicaciones en segundo plano**: la app va leyendo dónde se hizo cada foto de todos tus álbumes y le pone nombre al lugar, sin que tengas que abrirlas. Funciona con un servicio en primer plano (con aviso en la barra), mantiene la CPU y el wifi despiertos y continúa donde se quedó si se interrumpe.
- En Ajustes, bajo «Tus álbumes», un contador («Ubicaciones: X de Y fotos revisadas») que se puede pausar o reanudar con OK.
- Los botones «ver todas las fotos de este lugar / provincia / país» de la ficha usan ya este índice.
- Solo se indexan las fotos cuya ubicación entrega Google (el álbum debe haberse compartido con ubicación).

## 5.29.1

- **Londres**: ya no sale «Gran Londres», sino «Londres».

## 5.29.0

- **Selección dentro de un álbum**: al dejar pulsada una foto o vídeo, «Seleccionar» permite marcar varios (con «Todas») y ocultarlos o mostrarlos, o añadirlos y quitarlos de favoritos de una vez. «Atrás» sale de la selección.
- **Ficha del pase con botones** (al pulsar ▼ en el pase o en el salvapantallas): «Ir al álbum» (abre el álbum en esa foto), «Pase de este álbum», «Más de [localidad]» y «Más de [provincia, isla o país]», y «Volver». Con «Atrás» del mando también se vuelve al pase. «Más de…» usa las fotos cuya ubicación ya se ha leído, así que va completándose con el uso.
- **Corregido**: al marcar álbumes, el cursor ya no salta al primero.

## 5.28.0

- **Álbumes con pulsación larga**: ahora ofrece Seleccionar, Pase, Pase con música, Recargar, Ocultar (del salvapantallas) y Borrar. Con «Seleccionar» marcas varios álbumes y aplicas Pase, Con música, Ocultar o Borrar a todos a la vez; «Atrás» sale de la selección.
- **Web**: cada álbum tiene un botón rojo con la papelera para borrarlo al momento (además de «Quitar»).
- **Emisoras**: nueva lista organizada por secciones (Relax y baladas, Pop actual, Éxitos y años 2000, Años 90, Años 80, Rock…). Las emisoras de SomaFM salen de la lista.
- **Lugares en el extranjero**: ahora sale la ciudad y no el barrio o el distrito (Londres, Estambul, Yakarta, Copenhague…), y en castellano cuando el nombre existe.

## 5.27.4

- **Emisoras de música nuevas**: SomaFM Lush (voces suaves), Seven Inch Soul (soul clásico), Groove Salad (chill) y Radio Swiss Jazz (jazz suave) sustituyen a las anteriores. Sigues pudiendo pegar la dirección de otra.
- **Logo con el degradado del anterior** (naranja vivo en la esquina, la T y la «o»; rosa y violeta) y limpio de manchas y sombras, en todos los tamaños.

## 5.27.3

- **Logo con los tonos de siempre**: la forma nueva, pero con el degradado naranja-rosa-violeta del logo anterior. El triángulo del play de la «o» de Fotos es blanco.
- **La web de ajustes ya muestra el logo nuevo** (el navegador guardaba el anterior en memoria durante un día).

## 5.27.2

- **Islas en el nombre del lugar**: en Baleares y Canarias ahora sale la isla en vez de la provincia («Santa Eulària des Riu, Ibiza», «Adeje, Tenerife»). Si no se encuentra el pueblo, sale solo la isla.

## 5.27.1

- **Logo nuevo de FotosTV** en todas partes (icono, banner, cabecera de la app, página web de ajustes y GitHub): colores vivos con el degradado más suave, anillo totalmente transparente y hueco blanco entre las dos tarjetas de atrás. El banner de la tele es algo más grande, con un pequeño margen a los lados.
- **Emisoras de música más normales**: Radio Paradise (Main Mix y Rock Mix) y SomaFM (80s, 70s, Indie Pop y PopTron) sustituyen a las ambientales.

## 5.27.0
- **Música del pase** (nueva): en la web de ajustes, «Música del pase» permite elegir una **emisora de internet** (SomaFM Drone Zone, Deep Space One, Space Station, Groove Salad, Radio Paradise Mellow Mix, Radio Swiss Classic, o la dirección que pegues) o una **carpeta con canciones** de la tele o de un USB (se reproducen al azar). Volumen propio y casilla para que suene también en el salvapantallas y en la vista previa. Si un vídeo se oye, la música se calla mientras dura. Si la emisora se corta, reintenta sola. Con carpeta, la tele pide permiso para leer archivos la primera vez.
- **Logo nuevo de FotosTV** en todas sus versiones, con fondo transparente: icono de la app, banner de Android TV, cabecera de la app y de la web de ajustes, y las imágenes del léeme (claro/oscuro).
- **Pase manual:** mientras hay un pase abierto desde «Ver álbumes», el inicio automático ya no lo tapa con el pase de salvapantallas pasados los minutos configurados.

## 5.26.4
- **Lugar:** arreglado el caso en que salía un número en vez de la localidad («129, Illes Balears»): era el número de portal o carretera que a veces devuelve el servicio de direcciones. Ahora nunca se usa; si no hay localidad, se busca en OpenStreetMap y, si tampoco, el núcleo habitado más cercano. Se vuelven a calcular los lugares guardados.

## 5.26.3
- **Recargar:** el texto del botón ya no cambia a «Recargando…» (ensanchaba la barra y el control de columnas se salía); solo gira el icono.
- **Vídeos:** mientras se reproduce un vídeo, el álbum, la fecha y la ubicación salen en pequeño y con transparencia, a la izquierda y justo encima de la barra de progreso (según lo que tengas activado en los ajustes; la hora no).
- **Lugar en castellano:** fuera de España se pide primero a OpenStreetMap, que da el nombre en castellano si existe, si no en inglés, y si no el local. Se vuelven a calcular los lugares guardados.
- Quitados del panel de información el aviso «No consta en el archivo» y la ficha de Google (solo servían para diagnosticar).

## 5.26.2
- **Ubicación:** si ni el archivo ni su vídeo la llevan, se usa la que Google Fotos tiene guardada en su ficha de la foto (es la que ves en la app de Google). Y si tampoco está ahí, el panel de información muestra un resumen de esa ficha para poder averiguar dónde la guarda Google.
- Sin ubicación, el panel de información ya no usa datos guardados: lo vuelve a leer cada vez.
- **Lugares en castellano:** las palabras genéricas inglesas pasan a castellano («Malcapuya Island» → «Isla Malcapuya», «Mount X» → «Monte X», playa, bahía, lago…). El país ya salía siempre en castellano.
- **Recargar:** el icono del botón gira y pone «Recargando…» mientras trabaja.

## 5.26.1
- El botón del mosaico pasa a llamarse solo **«Recargar»**, para que quepa el control de columnas entero (− y +).
- **PIN nuevo cada vez que arranca la app** (antes era siempre el mismo). Va ahora en su propia línea, grande, justo debajo del título de la caja del QR.
- **Ubicación en vídeos:** ahora también se busca en sus metadatos (antes se abandonaba al no ser una foto). Al instalar una versión nueva se vuelven a mirar las fotos guardadas como «sin ubicación» (en la anterior seguían usándose datos viejos).
- **Logo de yuskilabs** completo (la «y» salía cortada por abajo) en la app, la web y el léeme, con un pequeño margen para que no se recorte.

## 5.26.0
- **Recargar álbum:** nuevo botón en el mosaico de un álbum (antes de «Columnas») y en el menú de pulsación larga del mosaico de álbumes. Recarga solo ese álbum (fotos nuevas, título y ubicaciones que faltaban), así que tarda mucho menos.
- «Comprobar álbumes» pasa a llamarse **«Recargar álbumes»**.
- **Ubicación en más fotos:** si el archivo es una Live Photo o un vídeo, la ubicación se busca también en la parte de vídeo (donde el iPhone la guarda) y dentro de los ZIP; además se lee más cabecera de la foto. Si aun así no hay, el panel de información lo indica.
- **Lugar:** siempre sale una localidad. Se descartan nombres en otros alfabetos (La Habana, no «キューバ»), se prueban varias fuentes y, en el mar o el campo, se usa el núcleo habitado más cercano. El país va siempre en español.

## 5.25.0
- **PIN** de la web de ajustes de vuelta, ahora **a la vista**: sale en su propia línea en la zona del QR y en el QR ampliado. El QR ya lo lleva puesto (escaneándolo se entra directo); si abres la dirección a mano, la web lo pide una vez por móvil. La página de invitado no lo necesita.
- **Invitados:** arreglado el «Este código ya no vale» que salía al escanear el QR nada más mostrarlo.
- Pantalla principal: el logo crece para ocupar todo el alto de la fila; «Invitado» y su frase quedan alineados por la línea base; y el hueco entre las cajas es el mismo (14 dp) en todas partes.
- **Ubicación:** fuera de España el lugar sale como «Localidad, País» (sin condados ni comarcas); en España queda igual. Las fotos guardadas como «sin GPS» se vuelven a mirar pasadas 6 horas (antes se daba por bueno para siempre), y «Comprobar álbumes» las reinicia al momento, además de leer de nuevo fotos nuevas y títulos.

## 5.24.0
- Pantalla principal: la caja de arriba a la derecha se divide en **dos zonas** que se ven enteras y se eligen con el mando: el código QR de configuración (OK lo muestra en grande, con su dirección y los pasos) y «Invitado». Se ha quitado el texto de pasos de esa caja para hacer sitio; ahora está en el código ampliado.
- Quitado el **PIN** de la web de ajustes: ya no se pide ni sale en la tele, y el QR vuelve a abrir la web directamente.
- Pase de diapositivas: el nombre del álbum conserva las edades como «(0-1 año)», «3 meses» o «1 año»; solo se quitan las fechas.

## 5.23.3
- Versión de prueba del sistema de actualización: no cambia nada en la app.

## 5.23.2
- El botón «Invitado» pasa a un botón pequeño justo debajo del código QR, en lugar de ocupar una fila entera de botones.

## 5.23.1
- La web de ajustes pide ahora un **PIN** de 4 cifras (sale en la tele junto a la dirección). El código QR ya lo lleva puesto, así que escaneándolo se entra directo; en cada móvil se pide una sola vez. La página de invitado no lo necesita, de modo que una visita solo ve esa página.

## 5.23.0
- **Invitados: álbumes temporales.** Nuevo botón «Invitado» en la pantalla principal: muestra un código QR (vale 15 minutos) que abre en el móvil de la visita una página con solo un campo para pegar el enlace de su álbum compartido y un botón «Mostrar ahora». Al pulsarlo, la tele empieza al momento un pase aleatorio de ese álbum.
- Los temporales duran **2 horas** (o hasta «Quitar ahora», con pulsación larga sobre el álbum) y puede haber varios a la vez, cada uno con su cuenta atrás. Salen **al principio** de «Ver álbumes» con la etiqueta «Temporal · quedan…» y como línea en la caja «Tus álbumes».
- No se mezclan con lo tuyo: no entran en el salvapantallas, ni en «Todas», Favoritos u Ocultas, ni en Projectivy, ni en la copia de seguridad; sus fotos no se pueden marcar como favoritas ni ocultar.
- Al caducar (o al quitarlos) se borra todo: el enlace, la lista de fotos, las miniaturas, los vídeos descargados y los datos guardados de cada foto (vídeo, GPS, lugar). La limpieza se hace al abrir la app, al volver a ella y cada pocos minutos mientras esté en marcha.

## 5.22.2
- Pase de diapositivas: el nombre del álbum se muestra sin la fecha («Tenerife 2026» → «Tenerife», «Roma (3-10 mayo)» → «Roma»), porque la fecha de cada foto ya sale abajo. En los mosaicos y la configuración el nombre sigue completo.

## 5.22.1
- Pase de diapositivas: el nombre del álbum más grande y la fecha más pequeña.
- Los textos destacados pasan de ExtraBold a Bold (Figtree Bold).

## 5.22.0
- Iconos nuevos (Material Symbols, estilo redondeado) en toda la app. «Inicio automático» y «Cerrar el pase tras» tienen ahora iconos distintos, y también «Calidad de vídeo», «Fondo para Projectivy» y «Vaciar caché».
- El lugar de la foto (en el pase y en el mapa de información) va en letra manuscrita Caveat.

## 5.21.5
- Tipografía Figtree (licencia SIL OFL) en toda la app: ExtraBold en títulos, nombres de álbum y hora; Regular en botones y el resto de textos. Sustituye a Quicksand.

## 5.21.4
- Tipografía Quicksand (licencia SIL OFL) en toda la app: Bold en títulos y nombres de álbum, Medium en botones y Regular en el resto. Sustituye a Outfit.

## 5.21.3
- Tipografía Outfit (licencia SIL OFL) en toda la app: ExtraBold en botones, títulos y nombres de álbum, y Regular en el resto.

## 5.21.2
- Prueba de tipografía: botones, títulos y nombres de álbum en Coming Soon (la fuente «casual» de Android); el resto en Roboto normal.

## 5.21.1
- Tipografía combinada: Roboto Black solo en botones, títulos, nombres de álbum, hora y nombre del álbum en el pase; el resto de textos (listas, fechas, lugar, información, versión) en Roboto normal.

## 5.21.0
- Nueva tipografía: todos los textos de la app (menús, botones, títulos de álbum, información y pase de diapositivas) usan Roboto Black, mucho más marcada. Los cuadros de diálogo del sistema (avisos, ayudas) conservan la fuente de Android.

## 5.20.13
- Pantalla principal: margen inferior ajustado (6 dp).

## 5.20.12
- Pantalla principal: el logo de yuskilabs ya no se corta por abajo (más margen inferior).

## 5.20.11
- Pantalla principal: logo, barra y versión alineados en la misma línea (el texto de la versión tenía un margen oculto) y todo más pegado al borde inferior.

## 5.20.10
- Pantalla principal: barra vertical gris entre el logo de yuskilabs y la versión.

## 5.20.9
- Pantalla principal: el texto «yuskilabs» del logo queda alineado con «Versión …» (misma línea base).

## 5.20.8
- Pantalla principal: el hueco entre la columna de botones y las cajas de la derecha es menor, queda justo en el centro y es igual al hueco entre la caja del QR y «Tus álbumes».

## 5.20.7
- Pantalla principal: logo de yuskilabs más pequeño.

## 5.20.6
- Logo de yuskilabs: «labs» en un azul más claro, en la app, la web y GitHub.

## 5.20.5
- Logo de yuskilabs corregido (degradado del icono) en la app, la página de configuración y GitHub. README actualizado con todas las novedades.

## 5.20.4
- Nuevo logo de yuskilabs en la pantalla principal (junto a la versión) y en la página de configuración.

## 5.20.3
- Pantalla principal: todo el conjunto baja, con menos espacio libre en la parte inferior.

## 5.20.2
- Pantalla principal: logo y versión abajo, centrados; los botones quedan alineados por abajo con la caja de álbumes.

## 5.20.1
- Pantalla principal: «Actualizar» y «Vaciar caché» intercambiados; el logo de yuskilabs va antes de la versión.

## 5.20.0
- Código QR junto a la dirección de configuración: se escanea con el móvil para abrir la web. Caja de configuración reorganizada para que quepa. (QR generado con la librería QR Code generator de Nayuki, licencia MIT.)

## 5.19.4
- Pantalla principal: reordenados «Inicio automático», «Comprobar álbumes» y «Elegir salvapantallas».

## 5.19.3
- Pantalla principal: «Vista previa» pasa a ser el primer botón.

## 5.19.2
- Pantalla principal: botones y cajas a partes iguales y caja de configuración con textos más cortos para que no se corten.

## 5.19.1
- Pantalla principal: botones en dos columnas (sin pasarse por abajo) y las dos cajas de la derecha más estrechas. Mayúscula después de los dos puntos.

## 5.19.0
- Nuevo botón «Cerrar el pase tras: 5 / 10 / 15 / 30 min, 1 h, 2 h, nunca» (por defecto 10 min): el pase automático y el salvapantallas se cierran tras ese rato sin tocar el mando, por si la tele está apagada. Las flechas y OK reinician la cuenta.

## 5.18.9
- Quitado el aviso de depuración del inicio automático.

## 5.18.8
- Quitado el botón de audio. El aviso del inicio automático ahora refleja al momento el ajuste elegido.

## 5.18.7
- Nuevo botón «Inicio automático con audio: respetarlo / ignorarlo» para equipos donde alguna app deja el audio «activo» sin sonar.

## 5.18.6
- Inicio automático: al pulsar el botón se muestra el estado del servicio y el último motivo por el que no saltó (diagnóstico).

## 5.18.5
- Inicio automático: si falta el permiso, se muestran en pantalla los pasos y los comandos (con la IP de la tele).

## 5.18.4
- Inicio automático: nueva opción de 1 minuto.

## 5.18.3
- Fondo para Projectivy: quitado «Marcar todos» (lo cubre «Todas»).

## 5.18.2
- Fondo para Projectivy: opción «Todas» (todos los álbumes, incluidos los que añadas después). El orden es siempre aleatorio.

## 5.18.1
- Fondo para Projectivy: nombres de álbum en vez de enlaces, «Marcar todos / Desmarcar todos» (ninguno marcado por defecto), opción de vídeos arriba, ajuste de proporción (rellenar / originales / originales con fondo difuminado) y opción para incluir fotos verticales (con fondo difuminado o rellenando).

## 5.18.0
- Nuevo: FotosTV puede dar fotos (y opcionalmente vídeos) de tus álbumes como fondo de pantalla de Projectivy Launcher. Se eligen los álbumes en «Fondo para Projectivy»; solo se usan fotos horizontales.
- Menú principal desplazable si los botones no caben.

## 5.17.6
- El letrero de ayuda de arriba solo sale la primera vez que abres una foto (ya no cada vez).

## 5.17.5
- Álbum «Ocultas»: la miniatura sale con un desenfoque suave (blur) en vez de pixelada.
- Degradado de las tarjetas de álbum más progresivo.

## 5.17.4
- Pase de diapositivas: un vídeo solo entra cuando ya tiene unos segundos descargados; mientras, siguen las fotos (el orden puede alterarse), así el pase no se para.

## 5.17.3
- Con la barra azul, OK pausa/reanuda solo el vídeo (ya no toca el pase).
- Nuevo botón «Vídeos: calidad automática / alta / media». En Fire TV la automática usa calidad media (720p) y espera a tener unos segundos descargados antes de empezar.

## 5.17.2
- Vídeos en directo: ahora se ven desde un servidor local que lee lo ya descargado, así el búfer es todo lo bajado y se reducen los tirones.
- Los saltos de 5 s solo llegan hasta donde ya está descargado, para que no se bloquee.
- La parte pendiente de la barra de progreso es más transparente.

## 5.17.1
- Línea de tiempo del vídeo: blanca y más pegada al borde inferior.
- Con un vídeo en marcha desaparecen hora, fecha, álbum y demás textos.
- Controles del vídeo: ▼ pone la barra azul (OK pausa/continúa, ◀▶ ±5 s), ▲ vuelve a los controles normales, ▼ otra vez muestra la información.
- La miniatura del álbum «Ocultas» sale difuminada.

## 5.17.0
- Salvapantallas: los vídeos también se reproducen en directo con búfer mientras se guardan en la caché.
- Línea de tiempo al pie de los vídeos: tiempo transcurrido a la izquierda, tiempo restante a la derecha.

## 5.16.4
- Vídeos del visor: se reproducen en directo a máxima calidad con búfer (como YouTube) mientras se guardan en la caché; ya no hay salto de baja a alta calidad.
- Si el directo falla, se usa el vídeo guardado. Quitados los avisos de calidad.

## 5.16.3
- Esquinas de botones y recuadros menos redondeadas y recuadro blanco de los botones más fino.
- El control de columnas vuelve a la fila de botones; botones más compactos para que quepa todo.
- Vídeos del visor: la versión ligera se reproduce en directo (sin descargarla antes) mientras baja la de máxima calidad, y luego se cambia a ella por donde iba.

## 5.16.2
- Botones del álbum: menos espacio entre ellos y el control de columnas pasa a la cabecera, para que quepa todo.
- Panel de información más compacto: caben todos los datos (coordenadas y altitud en una sola línea).
- Al subir a los botones, el recuadro blanco de la foto desaparece.
- Vídeos del visor: la versión ligera se pide a la vez que la buena y arranca al instante; después pasa a la buena por donde iba.
- La caché de vídeos se conserva: solo se borra lo más antiguo cuando se supera el espacio configurado.

## 5.16.1
- Vídeos en el visor: si la alta calidad no llega en un par de segundos, empieza enseguida con una versión ligera y, cuando la buena está lista, cambia a ella por donde iba («Baja calidad por ahora; mejorando…» / «Calidad máxima»). Antes, si Google tardaba, caía en silencio a la calidad más baja.
- La alta calidad espera más (hasta 2 min) a que Google la prepare, y la baja calidad se guarda aparte, para que nunca se confunda con la buena en reproducciones posteriores.

## 5.16.0
- Dentro de un álbum, botón «Todo» / «Vídeos»: muestra solo los vídeos del álbum (se buscan por lotes y van apareciendo; lo ya detectado queda guardado).

## 5.15.0
- Información de la foto (▼): pantalla con los metadatos (archivo, fecha y hora, lugar, coordenadas, altitud, cámara, exposición, resolución) y, si tiene GPS, un mapa de OpenStreetMap con el punto exacto. Cualquier botón la cierra y el pase continúa por donde estaba.
- Nuevos gestos: ▲ oculta la foto (también en el visor), ▼ información, OK pausa / continúa en todos los casos.
- Mantener pulsado OK sobre una foto del mosaico: ocultar/mostrar, ver información, favoritas.
- Álbumes nuevos: «Favoritos» (con estrella, aparece al marcar la primera) y «Ocultas» (al final, con el ojo tachado, donde se pueden volver a mostrar). «Todas» lleva ahora un icono de álbumes. Las fotos ocultas ya no salen en los demás mosaicos.
- Un solo botón de orden (Aleatorio → Antiguas primero → Recientes primero), «Miniaturas» (cuadradas, apaisadas, completas) y nuevo «Pantalla» (automática, rellenar, original: el mismo ajuste «Encuadre» de la web); las columnas pasan al final.
- Fecha en pantalla algo más pequeña y sin cortarse nunca con «…».
- Logo: la «o» y la «s» un poco más separadas.

## 5.14.2
- Botones de la pantalla principal alineados a la izquierda, junto a su icono.
- Un solo botón «Antiguas» / «Recientes» que alterna al pulsarlo (junto a «Aleatorio»).
- Cabeceras de álbumes y de fotos exactamente iguales (misma altura, logo y título) con una barra gris vertical tras el logo.

## 5.14.1
- Dentro de un álbum, el nombre va en blanco y negrita (como «Álbumes»).

## 5.14.0
- Iconos en todos los botones de la app (y emojis en los de la web).
- Dentro de un álbum: cabecera del mismo tamaño que la de álbumes, el nombre en rosa, «Pase» el primer botón.
- Columnas: botones «−» y «+» con la etiqueta «Columnas: N» en medio (sin foco).
- Web: «yuskilabs» (centrado) enlaza con el léeme de GitHub.

## 5.13.0
- Explorador rediseñado: logo de la app a la izquierda en las cabeceras, «Álbumes» en negrita, sin textos de ayuda y con más espacio para las fotos.
- Mosaico de álbumes: botón «Columnas» (2–8); el nombre de cada álbum, más pequeño y pegado al número y al borde de abajo; la primera casilla se llama «Todas».
- Dentro de un álbum: nombre en negrita y color, botones más compactos, botón «Columnas» (3–12) y botón «Formato» de las miniaturas (cuadrada, apaisada o completa).
- Arreglo: un álbum con más de 300 fotos podía quedarse a veces con solo 300 en el mosaico (descarga recortada); ahora una descarga incompleta no sustituye a la lista completa.

## 5.12.3
- La web de configuración lleva el logo arriba y yuskilabs con su logo al final.
- La caché se muestra en el propio botón («Vaciar caché (103 MB)») y ya no ocupa sitio en la lista de álbumes.
- «Buscar actualización» pasa a llamarse «Actualizar».

## 5.12.2
- Web de configuración reordenada: primero los ajustes generales, y al final los álbumes (añadir uno, añadir varios, opciones y lista). Hay un botón «Guardar» también antes de los álbumes.

## 5.12.1
- La caché se muestra solo como total (sin el desglose de vídeos temporales, que siempre salía a 0).

## 5.12.0
- Pantalla principal rediseñada: logo completo y grande arriba; los botones ocupan la misma altura que la caja «Tus álbumes»; la tarjeta «Configúralo desde el móvil» es más pequeña.
- Lista de álbumes: línea en blanco tras el total, solo el número de elementos y el nombre en negrita y de color.
- «Comprobando álbumes…» parpadea suavemente con los colores del logo.
- yuskilabs pasa a la línea de la versión (sin reservar espacio abajo).

## 5.11.7
- Logo: letras más altas, menos achatadas.

## 5.11.6
- Logo: "Fotos" en Bold (algo más fino), con las letras juntas.

## 5.11.5
- Banner: margen lateral algo menor.

## 5.11.4
- Banner: el logo deja un margen a los lados.

## 5.11.3
- Logo: letras del nombre más juntas.

## 5.11.2
- Logo: la parte "Fotos" del nombre es algo más negrita.

## 5.11.1
- Nombre del logo con una letra negrita más ligera y la «o» de «Fotos» convertida en un botón de «play» con el degradado, a juego con el sol del icono.

## 5.11
- **Logo nuevo**: icono con foto apilada, pantalla de tele con montañas y un botón de «play» como sol, y el nombre en una letra mucho más gruesa (con «TV» en degradado). Cambia el icono, el banner del lanzador y el logo de la pantalla principal.

## 5.10.1
- La fecha (y el nombre del álbum y el lugar) ocupan siempre una sola línea y se vuelve a calcular su tamaño al cambiar el texto, para que no salga cortada («18 de diciembre de» sin el año) en las primeras fotos.

## 5.10
- **Ordenar los álbumes**: en la web de ajustes cada álbum tiene botones «↑ Subir» y «↓ Bajar» para ordenarlos a mano (se guarda con «Guardar»), y un nuevo selector **«Orden de los álbumes en el explorador de la tele»**: manual, o por la fecha de captura de la última foto de cada álbum (más reciente primero o más antiguo primero).

## 5.9.2
- Inicio automático: Android desactiva el servicio al actualizar la app. Si se concede una vez el permiso `WRITE_SECURE_SETTINGS` por ADB, la propia app vuelve a activarlo sola al abrirse (ver README).

## 5.9.1
- Pantalla principal: los siete botones de la izquierda caben ahora sin desplazarse (logo, título y botones algo más compactos).
- La lista «Tus álbumes» se puede recorrer con el mando: pulsa ▶ para entrar en ella (se marca con un recuadro azul) y ▲ ▼ para bajar. Con más de 3 álbumes muestra arriba el total de álbumes y elementos.

## 5.9
- **Arreglo de la pantalla negra con muchos álbumes** (probado el fallo con ~30 álbumes y ~30.000 fotos): la caché de todos los álbumes estaba guardada como un único texto gigante dentro de los ajustes y la pantalla principal lo releía entero una vez por cada álbum, bloqueándose. Ahora cada álbum tiene su propio archivo y la lista se prepara en segundo plano. La caché antigua se convierte sola la primera vez, sin perder álbumes ni ajustes.
- La página de configuración del móvil también carga mucho más rápido con muchos álbumes.

## 5.8.1
- Inicio automático más pulido: entra con un fundido suave y sale con otro, y comprueba la inactividad cada 5 segundos (antes 15), así que salta casi en el minuto exacto.

## 5.8
- **Inicio automático (experimental)**, pensado para la Fire TV con FireOS 8, donde Amazon no deja usar salvapantallas de terceros. Un servicio de accesibilidad detecta que no se usa el mando durante unos minutos (y que no hay nada sonando) y abre el pase de fotos. Se elige el tiempo con el nuevo botón «Inicio automático» de la pantalla principal. Hay que activarlo una vez por ADB (ver README).

## 5.7.2
- **Web de configuración más robusta**: atiende varias conexiones a la vez. Antes, una conexión vacía «de reserva» del navegador podía dejar la página cargando hasta agotar su tiempo (visto en un Fire TV Stick).

## 5.7.1
- Mosaicos: el recuadro de selección tiene ahora esquinas rectas, a juego con las miniaturas cuadradas (antes sus esquinas redondeadas sobresalían).

## 5.7
- **La dirección de la web de configuración ya no cambia**: se usa siempre el puerto 8080 (antes saltaba al 8081 si el anterior tardaba en liberarse). Solo usa otro si sigue ocupado tras varios intentos.
- **«Elegir salvapantallas»** abre directamente el ajuste de salvapantallas de Android TV (si el dispositivo no lo permite, abre el ajuste estándar de Android).

## 5.6.7
- El pin del lugar es ahora un dibujo propio, blanco y sencillo, que no depende de la fuente del dispositivo.

## 5.6.6
- El lugar de la foto se indica con un pin 📍 en vez del símbolo de GPS.

## 5.6.5
- Visor: la precarga vuelve a empezar al instante (sin la espera de la 5.6.4, que empeoraba el paso muy rápido). Se mantiene la subida anticipada a la GPU y la prioridad baja.

## 5.6.4
- Visor: quitado el pequeño tirón al pasar hacia delante. Las fotos precargadas se suben a la GPU por detrás, la precarga empieza un instante después de pintar la foto y trabaja con prioridad baja para no competir con la pantalla.

## 5.6.3
- Visor: antes de pasar, la app averigua de golpe cuáles de las siguientes fotos son vídeos. En mitad de un álbum, donde el mosaico no lo había comprobado, cada foto hacía su propia consulta y se notaba más lenta.

## 5.6.2
- Más precarga en el visor: hasta 27 fotos por delante y 3 por detrás, con 4 descargas a la vez. La memoria usada para esto se ajusta al dispositivo (entre 40 y 100 MB).

## 5.6.1
- **Paso manual más rápido**: se precargan por detrás hasta 12 fotos por delante y 2 por detrás (descarga en paralelo), y las 3 más cercanas ya decodificadas.
- Arreglo: el letrero «Cargando vídeo…» se quedaba en pantalla si se seguía pasando sin esperar; ahora desaparece al cambiar de foto.

## 5.6
- **Paso manual instantáneo en el visor**: al ir con ◀ ▶ por un álbum no hay fundido, y la app deja preparadas por detrás las siguientes fotos (y la anterior) para que aparezcan al momento. El pase de diapositivas conserva sus fundidos.

## 5.5.1
- Vídeos verticales: el ajuste al tamaño de la pantalla se hace redimensionando la vista del vídeo (centrada) en vez de con una transformación, para que los lados queden negros y no verdes.

## 5.5
- Tras actualizar desde «Buscar actualización», la app intenta **volver a abrirse sola**. Android puede impedirlo en algunos dispositivos; en ese caso hay que abrirla a mano.

## 5.4.3
- Pie de la pantalla principal: ahora solo el logo seguido de «yuskilabs» en minúsculas, sin «Hecho por».

## 5.4.2
- **Arreglo de «Buscar actualización»**: ya no se queda pidiendo el permiso de instalar aunque esté activado. Ahora se intenta instalar directamente y solo se abre el ajuste si Android bloquea la instalación.

## 5.4.1
- **Arreglo del fotograma verde al abrir un vídeo desde el mosaico**: el vídeo no se muestra hasta que se ha pintado un fotograma real, y si el primero sale verde se espera al siguiente.

## 5.4
- **Arreglo de la actualización desde la app**: ahora se instala con el instalador de paquetes de Android (`PackageInstaller`), sin pasar el fichero a otra app. En Android 11 el instalador no podía leerlo desde la carpeta de la app y fallaba con «Permission denied»; en algunos dispositivos lo abría un gestor de archivos.
- La primera vez que se pulsa «Buscar actualización» sin permiso para instalar, la app abre directamente el ajuste de Android «Permitir de esta fuente» y avisa de que hay que volver a pulsar.
- Muestra un aviso si la instalación falla, con el motivo.

## 5.3
- Logo de **Yuski Labs** en la pantalla principal («Hecho por Yuski Labs»).

## 5.2
- **Botón «Buscar actualización»** en la pantalla principal: consulta la última versión publicada en este repositorio (`update.json`), muestra las novedades y, si quieres, descarga la APK y abre el instalador de Android.
- La pantalla principal muestra la versión instalada y avisa en silencio cuando hay una nueva.
- Se añade el permiso de instalación de paquetes (necesario para actualizar desde la propia app).
- Botones de la pantalla principal algo más compactos para que quepan los seis.

## 5.1
- Nuevo identificador interno de la app: `com.yuskilabs.fotostv`.
  Android la trata como una app distinta, así que hay que desinstalar la versión anterior y volver a configurar (con la copia de seguridad es un solo pegado).

## 5.0
- **Copia de seguridad**: en la web de ajustes, «Exportar» genera un texto con álbumes, ajustes y fotos ocultas, y «Importar» lo restaura en otro dispositivo.
- **Caché configurable** desde la web de ajustes: máximo de miniaturas (100 MB – 2 GB) y de vídeos temporales (300 MB – 3 GB).
  En dispositivos con poco almacenamiento (por ejemplo, un Fire Stick de 8 GB) los valores por defecto son menores (150 MB y 500 MB).
- Identificador provisional `es.yus.fotostv` (sustituido en la 5.1).

## 4.5
- Límite de la caché de miniaturas subido de 120 MB a 500 MB.

## 4.4
- **Miniaturas más rápidas**: al abrir un álbum se descargan por detrás las 150 miniaturas siguientes a la que se está viendo; lo que está en pantalla tiene siempre prioridad. 4 descargas simultáneas.
- **Pantalla principal rediseñada**: dos columnas, logo, degradado azul y tarjetas; los botones ya no se cortan.

## 4.3
- **Ordenar los álbumes en el mosaico**: «Aleatorio», «Más antiguas primero» y «Más recientes primero» (con ✓ en el activo).
- Botón independiente **«▶ Pase de diapositivas»**, que reproduce el álbum en el orden elegido (aleatorio si no se ha elegido ninguno).
- **«Atrás» en dos pasos** dentro de un álbum: primero sube a los botones, después vuelve a los álbumes.
- **Portadas**: cada álbum muestra una foto al azar (la portada elegida en Google Fotos no viaja en el enlace compartido).
- La pantalla principal muestra el **tamaño de la caché**, y «Vaciar caché» borra también los vídeos temporales.

## 4.2
- Se elimina la marca de vídeo propia sobre las miniaturas (Google ya pone la suya).
- **Visor a pantalla completa como un álbum normal**: ◀ ▶ van a la anterior/siguiente en el orden del mosaico y, si es un vídeo, se ve al instante su miniatura con «Cargando vídeo…» hasta que está listo. ▲ u OK activa el pase automático.

## 4.1
- **Precarga robusta en el pase de diapositivas**: hay varias diapositivas preparadas por delante y los vídeos se descargan aparte, así que un vídeo largo ya no congela el pase. Si un vídeo no está listo en su turno, pasa la siguiente foto y el vídeo entra cuando termine de bajar.
- Vídeos en la máxima calidad disponible; se conservan los de las últimas 10 fotos vistas (con tope de espacio) para poder volver atrás sin descargar de nuevo.
- **Importar álbumes en lote** desde la web de ajustes: un cuadro donde se pegan los enlaces, uno por línea, con progreso y resumen.

## 4.0
- **Explorador de álbumes en la tele**: mosaico de álbumes → mosaico de fotos → pantalla completa.
- Reproducir un álbum concreto desde el explorador (aleatorio, más antiguas o más recientes primero).
- Marca de vídeo sobre las miniaturas (retirada después en la 4.2).
- Caché de miniaturas con límite de tamaño (memoria y disco) y cola de descarga que descarta lo que ya no se ve, para que no se cuelgue ni llene la Shield.

## Antes de la 4.0
Primeras versiones, agrupadas por orden de aparición:

- **Salvapantallas** (DreamService) que lee álbumes compartidos de Google Fotos directamente desde la nube, sin descargarlos.
- Información en pantalla: nombre del álbum, fecha de captura (metadatos EXIF), lugar (GPS de la foto) y reloj.
- **Reproducción de vídeos**, con sonido opcional (silenciados por defecto). Detección de vídeos por el nombre del archivo y reproducción desde una copia temporal.
- **Varios álbumes**: añadir, quitar, renombrar, mostrar/ocultar, «marcar todos / desmarcar todos» y «quitar todos» con aviso. Elegir entre todos los álbumes o solo los marcados.
- Los álbumes ocultos se indican claramente en la tele (círculo vacío y «(oculto)»).
- **Configuración desde el móvil** mediante una página web local servida por la propia Shield; los álbumes se añaden al instante, sin pulsar «Guardar».
- **Orden de reproducción**: aleatorio (por defecto), aleatorio sin repetir, por fecha ascendente o descendente, y «seguir donde se quedó».
- Intervalos de cambio de foto desde 5 segundos hasta 10 minutos.
- **Paginación completa** de los álbumes: ya no se queda en las primeras 300 fotos.
- **Control con el mando**: ◀ ▶ cambian de foto, ▲ pausa y reanuda, ▼ oculta la foto para siempre; cualquier otra tecla sale del salvapantallas. Lista de fotos ocultas con opción de volver a mostrarlas.
- **Transiciones con fundido** entre fotos horizontales, verticales y vídeos, sin parpadeos ni fotogramas verdes.
- Botón seleccionado bien visible en la pantalla principal.
- Nombre **FotosTV**, nuevo logo y banner transparente para el lanzador (Projectivy).
