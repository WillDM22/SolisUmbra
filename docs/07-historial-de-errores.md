# Historial de errores y arreglos

Registro de los defectos que fuimos descubriendo al **jugar** el juego y cómo se resolvieron. Cada entrada cuenta lo mismo: qué se veía (síntoma), por qué pasaba (causa), qué se cambió (arreglo) y dónde está. Sirve para la defensa: muestra que cada falla se **aisló, se reprodujo y se buscó su causa** antes de tocar el código, y que después se agregó una comprobación para que no vuelva.

Están en el orden en que aparecieron. Los números de día son los de `04-historial-de-desarrollo.md`.

## Resumen

| # | Dónde | Síntoma | Causa | Estado |
|---|---|---|---|---|
| 1 | Paquetes | Dependencia circular entre `juego` y `juego.pantallas` | `Recursos` estaba en el paquete equivocado | Resuelto |
| 2 | Mapa | Las flechas movían el selector al revés | El grafo guarda los vecinos en orden de creación | Resuelto |
| 3 | Equilibrio | El Caballero ganaba casi siempre y el Pícaro nunca | Armas y costos mal calibrados | Resuelto |
| 4 | Pantalla | Ventana que no entraba en la pantalla y mouse desfasado | Tamaños fijos y mouse con el tamaño pedido, no el real | Resuelto |
| 5 | Opciones | La flecha ◀ de Brillo y Texto subía el valor | El click se decidía por la mitad de la pantalla | Resuelto |
| 6 | Opciones | Después de cambiar de modo, el mouse dejaba de responder | Se perdía el aviso de "botón soltado" al reabrir | Resuelto |
| 7 | Puntero | El puntero propio quedaba "corrido" respecto del click | El punto activo estaba en una esquina vacía del dibujo | Resuelto |
| 8 | Web | Trabas la primera vez que se usaba cada imagen | Leer y achicar imágenes tarda mucho más en el navegador | Resuelto |
| 9 | Web | Clicks que no hacían nada | Se perdía el aviso de "botón soltado" del mouse | Resuelto |
| 10 | Web | Falla al preparar ícono y puntero | El navegador no tiene esas funciones del sistema | Resuelto |
| 11 | Web | "Pantalla completa" no ocupaba la pantalla | La ventana la maneja CheerpJ, no se le puede cambiar el borde ni la posición | Resuelto |
| 12 | Web | 2 cuadros por segundo con la ventana maximizada | Agrandar el dibujo en cada cuadro es muy costoso | Resuelto |
| 13 | Web | Al cambiar la resolución en Opciones se rompía todo | Cambiar el modo de pantalla no es compatible con la ventana de CheerpJ | Resuelto (se oculta la opción) |

---

## 1. Dependencia circular entre paquetes (Día 22)

- **Síntoma:** `Recursos` (que comparten todas las pantallas) y `Main` estaban en el mismo paquete, `juego`, mientras las pantallas están en `juego.pantallas` y usan `Recursos`: los dos paquetes se necesitaban entre sí.
- **Causa:** `Recursos` estaba en el paquete equivocado.
- **Arreglo:** se movió a `juego.recursos`. Ahora `juego` depende de `juego.pantallas` y `juego.recursos`, y ninguno depende de `juego`.
- **Para la defensa:** los ciclos entre paquetes hacen difícil entender y probar el código; se evitan para que la dependencia vaya en un solo sentido.

## 2. Flechas del mapa al revés (Día 24)

- **Síntoma:** en el mapa, al apretar ↑ el selector iba hacia abajo, y lo mismo con ← y →.
- **Causa:** el grafo guarda los vecinos de cada nodo en el **orden en que se crearon las aristas**, no en el orden en que se ven en pantalla. El selector recorría esa lista tal cual.
- **Arreglo:** `Partida.getAdyacentesOrdenados()` devuelve los destinos ordenados por posición en pantalla, con **ordenamiento por inserción** sobre la `ListaEnlazada` (sin arreglos ni `sort`).
- **Lección:** una estructura de datos no tiene por qué guardar sus elementos en el orden que necesita la interfaz; ese orden se calcula al usarla.

## 3. Equilibrio entre clases (Día 28)

- **Síntoma:** al hacer jugar a un "jugador robot" aventuras completas con las cuatro clases, el Caballero ganaba casi siempre y el Pícaro (código `LADRON`) casi nunca.
- **Causa:** el daño y el costo de las armas y los hechizos de cada clase no estaban calibrados entre sí.
- **Arreglo:** se rebalancearon armas y costos hasta que ninguna clase domina; el robot quedó como prueba permanente en `PruebaJuego`.
- **Lección:** el equilibrio no se ve jugando una sola vez; se mide con muchas partidas automáticas.

## 4. Ventana que no entra y mouse desfasado (Día 29)

- **Síntoma:** en laptops o con zoom de Windows al 125 % o 150 %, la ventana de 1280×800 o 1536×960 no entraba en la pantalla, y los clicks caían corridos.
- **Causa:** el tamaño de la ventana era fijo, y el mouse se convertía usando el tamaño **pedido** de la ventana, no el **real** del panel en ese momento. Cuando no coincidían, el click quedaba desfasado.
- **Arreglo:** tres modos (Normal, Grande y Pantalla completa); la ventana nunca es más grande que la pantalla (`Escalado.limitarFactor`); el juego se agranda con el **mismo factor** en ancho y alto, así que nunca se estira (sobran franjas negras); y `sincronizarTamanio` hace que el dibujo y el mouse usen siempre el tamaño real del panel.
- **Comprobación:** se prueba con una ventana real en una pantalla virtual; `PruebaJuego` llegó a 395 controles.

## 5. Flechas ◀ ▶ de Opciones (Día 30)

- **Síntoma:** en Brillo y Tamaño del texto, apretar la flecha ◀ **subía** el valor.
- **Causa:** las flechas iban alineadas a la derecha y el click se decidía según si caía en la mitad izquierda o derecha de la pantalla. Con valores cortos, la ◀ quedaba en la mitad "subir".
- **Arreglo:** las flechas están en columnas fijas y el click se decide respecto del **centro del valor**.

## 6. Mouse muerto después de cambiar el modo de pantalla (Día 30)

- **Síntoma:** al cambiar la resolución en Opciones, el juego dejaba de registrar clicks.
- **Causa:** cambiar el modo cierra y reabre la ventana, y se perdía el aviso de "botón soltado". La `Entrada` del kit quedaba creyendo que el botón seguía apretado y no registraba clicks nuevos.
- **Arreglo:** se limpia el estado del mouse (`soltarMouse`) al reabrir la ventana y con el primer movimiento. Además la pantalla completa pasó a ser una ventana sin bordes (se dejó el modo exclusivo de Java, que en Windows con zoom o varios monitores podía dejar el mouse o el foco mal).
- **Comprobación:** `PruebaJuego` quedó en 403 controles.

## 7. El puntero propio no coincidía con el click

- **Síntoma:** el dibujo del puntero (la luna) quedaba siempre un poco corrido respecto de donde hacía click.
- **Causa:** el "punto activo" del puntero, que es el pixel que cuenta, estaba en la esquina superior izquierda de la imagen de 52×60, que es una zona vacía. Se apuntaba con el medio de la luna pero el click salía de la esquina.
- **Arreglo:** el punto activo es el **centro** del dibujo (`new Point(ancho / 2, alto / 2)`), de modo que se apunta con el medio de la luna.
- **Cómo se encontró:** con el modo de depuración (F3), que dibuja una cruz roja donde el juego cree que está el mouse.

## 8. Trabas la primera vez que se usa cada imagen (versión web)

- **Síntoma:** en el navegador, el juego se trababa de golpe, por ejemplo al elegir un ataque en el combate, y después andaba bien.
- **Causa:** la primera vez que se usa una imagen hay que leerla, decodificarla, achicarla y recorrer sus píxeles para saber qué parte es visible. En CheerpJ eso tarda mucho más que en una PC.
- **Arreglo, en dos partes:**
  1. `ImagenesUi.Guardada` recorre los píxeles **por filas** (`getRGB` de una fila entera) en vez de pedirlos de a uno.
  2. `EscenaCarga` (ver 9.12 de `06-explicacion-clase-por-clase.md`) lee **todas** las imágenes antes del menú, de a una por cuadro, con una barra de progreso.

## 9. Clicks que no hacían nada (versión web)

- **Síntoma:** en el combate, hacer click en "Atacar con espada" no reaccionaba, pero con el teclado sí.
- **Causa:** como en el error 6, a veces se perdía el aviso de "botón soltado". La `Entrada` creía que el botón seguía apretado y el click siguiente no contaba.
- **Arreglo:** `mousePressed` empieza llamando a `entrada.soltarMouse()`: cada apretón se cuenta como un click nuevo.
- **Cómo se encontró:** con F3, que mostró que las coordenadas eran correctas (o sea, el problema no era la posición sino el estado del botón).

## 10. Fallas al preparar el ícono y el puntero (versión web)

- **Síntoma:** en el navegador, la preparación del ícono y del puntero personalizado podía fallar.
- **Causa:** CheerpJ no tiene todas las funciones del sistema (barra de tareas, punteros personalizados), y la falla llega como `LinkageError`, que no es una `Exception`, así que no la atrapaba el `catch` normal.
- **Arreglo:** los `catch` de `configurarIcono` y `configurarPuntero` también capturan `LinkageError`. Si algo no está disponible, se sigue sin eso: **el juego nunca se cae por un recurso gráfico**.

## 11. "Pantalla completa" no ocupaba toda la pantalla (versión web)

- **Síntoma:** al elegir pantalla completa, el cuadro del juego quedaba igual, o la ventana quedaba corrida y cortada por abajo.
- **Causa:** en el navegador, las ventanas de Java las dibuja y ubica CheerpJ, con su propia barra de título; ignora la posición y el tamaño que le pida el programa y no deja cambiar entre con y sin bordes. Los intentos de dibujar una ventana sin bordes del tamaño de la pantalla no funcionaron.
- **Arreglo:** "Pantalla completa" **maximiza** la ventana (`setExtendedState(MAXIMIZED_BOTH)`) en lugar de cerrarla y reabrirla, y `index.html` aprieta solo el botón de maximizar al arrancar, para que se abra ya ocupando todo el cuadro de la página.
- **Lección:** cuando una plataforma controla un recurso (acá, la ventana), conviene trabajar con lo que permite en vez de pelear contra ella.

## 12. Dos cuadros por segundo con la ventana maximizada (versión web)

- **Síntoma:** con la ventana a tamaño normal el juego andaba bien, pero maximizada iba a unos 2 cuadros por segundo.
- **Causa:** maximizada, el juego se dibujaba agrandado, y en CheerpJ agrandar cada imagen y cada letra por separado en cada cuadro es muy costoso; el costo crece con la cantidad de píxeles que se pintan.
- **Intentos, en orden:**
  1. Dibujar el juego en una imagen de 1024×640 y agrandarla **una sola vez**: subió a unos 10 cuadros por segundo, todavía poco.
  2. Poner un tope de 1,25× al agrandado, con copia sin suavizado y franjas negras más baratas: solo mejoró un poco.
  3. **Solución final:** el juego se dibuja **siempre a tamaño real**, centrado, y el resto de la ventana se rellena con el fondo del dungeon, en un panel aparte que casi nunca se vuelve a pintar (ver `VentanaJuego.crearContenedorWeb`). Quedó fluido, sin franjas negras.
- **Lección:** el cuello de botella no era la lógica del juego sino la cantidad de píxeles pintados; en lugar de optimizar el dibujo, se **evitó el trabajo** que no hacía falta.

## 13. Cambiar la resolución rompía la versión web

- **Síntoma:** en el navegador, al cambiar la fila "Resolución" de Opciones la ventana quedaba rota (mal ubicada o con el dibujo desfasado).
- **Causa:** en la versión de escritorio, cambiar el modo cierra y reabre la ventana. En el navegador la ventana es de CheerpJ: se ubica sola y no admite ese cambio, así que cada modo nuevo la desacomodaba.
- **Arreglo:** en la versión web la fila "Resolución" **no se muestra** (`EscenaOpciones`, constante `EN_WEB`); quedan Brillo, Tamaño del texto y Volver. La web siempre arranca en pantalla completa (maximizada). La versión de escritorio conserva las tres resoluciones.
- **Lección:** cuando un modo no se puede sostener en una plataforma, es más seguro quitarlo ahí que dejar una opción que rompe el juego.

---

## Cómo se trabaja un error (el método que se repitió)

1. **Reproducir:** repetirlo a propósito, anotando los pasos.
2. **Aislar:** reducirlo hasta saber qué parte lo causa (por ejemplo, F3 para separar "posición del mouse" de "estado del botón").
3. **Entender la causa** antes de cambiar nada.
4. **Arreglar lo mínimo** y, cuando se puede, agregar un control a `PruebaJuego` para que no vuelva (hoy son 550 controles; los defectos de la versión web, que solo existe en el navegador, se verificaron jugando).
5. **Anotarlo** acá.
