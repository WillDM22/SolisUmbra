# Guía de estudio y defensa oral

Esta guía te prepara para exponer **Solis Umbra** y responder preguntas del profesor. Está organizada así:

1. El guion de la exposición (7 a 8 minutos)
2. Qué demostrar en vivo
3. Preguntas sobre cada estructura de datos
4. Preguntas sobre grafos, archivos y POO
5. Preguntas trampa
6. Lo que NO tenés que decir
7. Tarjetas de repaso

---

## 1. Guion de la exposición

**Minuto 0–1: qué es.**
"Es un roguelike de decisiones inspirado en Peglin. Elegís una clase (caballero, mago, druida o pícaro), avanzás por una mazmorra ramificada con eventos de 2 o 3 opciones y peleás por turnos, estilo Pokémon, con minijuegos de precisión como los de Undertale. Es un solo personaje humano con tres atributos, maná, energía y hasta cuatro hechizos."

**Minuto 1–3: las ocho estructuras y para qué sirve cada una.**
- *Grafo dirigido:* el mapa. Cada lugar es un vértice y cada camino una arista. Solo se puede ir hacia adelante.
- *Lista enlazada:* los hechizos del héroe (máximo 4) y las opciones de cada evento.
- *Cola:* los turnos del combate. El primero que entra es el primero que actúa.
- *Pila:* el historial. La ruta de lugares visitados y el diario de decisiones: lo último que pasó es lo primero que se ve.
- *Árbol:* el árbol de habilidades de cada clase (tecla T en el mapa).
- *ABB:* el salón de la fama, ordenado por puntaje.
- *Trie:* el bestiario, con buscador que autocompleta.
- *Markov:* el tipo de cada lugar del mapa depende del lugar anterior.

"Las cuatro son propias, hechas con nodos y referencias. No uso `ArrayList`, `Stack` ni `Queue`. De `java.util` solo uso `Random`."

**Minuto 3–5: cómo se conectan las piezas.**
1. Las stats (Fuerza, Destreza, Inteligencia) alimentan fórmulas. La Destreza agranda la zona crítica de los minijuegos, baja la velocidad del cursor y da más energía. Cada clase arranca con stats y arma distintos y tiene sus propios cuatro hechizos.
2. El mapa se genera con una **semilla**: la misma semilla produce el mismo grafo. Por eso al guardar no guardo el grafo, solo la semilla.
3. El guardado es un archivo de texto con una línea `CLAVE=valor` por dato. Los eventos narrativos se leen de otro archivo, así que se pueden agregar sin tocar el código.

**Minuto 5–7: decisiones de diseño que puedo defender.**
- Se separó la lógica (sin Swing) de las pantallas: por eso se pudieron hacer 550 pruebas automáticas sin abrir ventana.
- Herencia donde hay comportamiento distinto (`Habilidad`, `Enemigo` y `Minijuego` son abstractas), pero solo donde hay un motivo. Y composición donde no lo hay: `Jugador` y `Enemigo` **tienen** un `EstadoVeneno`, no heredan de una clase común.
- Si el archivo de guardado está dañado, el juego no se rompe: `cargar` devuelve `null`.
- Si falta una imagen de `src/ui`, el juego avisa por consola y dibuja una versión simple (los sprites con texto y Graphics2D): nunca falla por una imagen.
- El arte (menús, sprites, fuentes, puntero e ícono) lo hizo una parte del equipo y se integró con `ImagenesUi`, `Fuentes` y `Personajes`, sin tocar las reglas del juego (esa separación hizo que las 550 pruebas siguieran pasando).

**Minuto 7–8: demo en vivo y cierre** (ver sección 2).

---

## 2. Qué demostrar en vivo

1. **Nueva partida** → se ve el mapa. Señalá: "estos son los vértices, estas las aristas; solo puedo ir a los que tienen anillo blanco".
2. Apretá **H**: "este es el diario, es una pila; muestra primero lo último".
3. Entrá a un **combate**: elegí *Luchar → arma* y mostrá el minijuego (sale al azar: barra, ráfaga o anillo). "Si frenó en el centro es crítico". Mostrá arriba la **cola de turnos** (T = turno tuyo, E = enemigo) y la **barra de energía** que baja al golpear. Probá también **Defender** y **Huir**.
4. Entrá a un **evento**: mostrá las 2 o 3 opciones y una opción gris (`te falta oro`).
5. Volvé al mapa, apretá **ESC**, elegí **Continuar**: "se guardó y recupera exactamente donde estaba".
6. Abrí `datos/guardado.txt` en el bloc de notas: "es texto plano, una clave por línea".
7. Si te preguntan por los eventos, abrí `datos/eventos.txt` y agregá uno en vivo (ver trampa 9).

Tené compilado el proyecto **antes** de la exposición y probá el recorrido completo una vez.

---

## 3. Preguntas sobre las estructuras de datos

### Lista enlazada

**¿Por qué una lista enlazada y no un arreglo para los hechizos?**
Porque la cantidad cambia durante el juego (empieza con 1 y llega a 4) y la cátedra pide estructuras dinámicas con nodos. Con la lista no hay que saber el tamaño de antemano ni copiar elementos al crecer. En este caso el máximo es 4, así que técnicamente un arreglo funcionaría, pero la consigna es justamente practicar la estructura dinámica.

**¿Cuánto cuesta cada operación?**
| Operación | Costo | Por qué |
|---|---|---|
| `agregar` al final | O(1) | Hay una referencia `ultimo` |
| `obtener(i)` | O(i) | Hay que caminar nodo por nodo desde `primero` |
| `insertar(i, x)` | O(i) | Hay que llegar hasta el nodo anterior |
| `eliminar(i)` | O(i) | Ídem |
| `indiceDe(x)` | O(n) | Se recorre todo en el peor caso |

**¿Qué pasa si elimino el último nodo y después agrego uno?**
Hay que actualizar `ultimo` al eliminar (lo apunto al anterior) y, si la lista queda vacía, ponerlo en `null`. Si no, `agregar` enlazaría el nodo nuevo detrás de un nodo ya borrado. Está probado en `PruebaJuego` ("agregar tras eliminar el último enlaza bien").

**¿Por qué `obtener` lanza `IndexOutOfBoundsException`?**
Porque el verificador del kit lo exige y porque es la excepción estándar de Java para "índice fuera de rango". Es una excepción no verificada: no obliga a poner `try/catch` en todos lados.

### Pila

**¿Qué es una pila y dónde la usás?**
Estructura LIFO (el último en entrar es el primero en salir). La uso en `Partida` para la **ruta** (el tope es el lugar actual) y el **diario** (el tope es lo más reciente). También en el recorrido en profundidad del grafo.

**¿Por qué una pila y no una lista para el diario?**
Porque lo que se consulta casi siempre es "lo último que pasó": el tope se lee en O(1) y agregar también es O(1), sin recorrer nada.

**Pero una pila no se puede recorrer. ¿Cómo mostrás las últimas 8 entradas?**
Saco elementos con `desapilar` y los paso a una **pila auxiliar** mientras los voy copiando a una lista; después los devuelvo a la pila original. Así miro sin destruir. Está en `Partida.getUltimosRegistros`. El costo es O(k) para k entradas.

**¿Cómo guardás una pila en un archivo?**
La paso a una pila auxiliar (que invierte el orden) y la vuelvo a pasar a la original mientras escribo: así se escribe del más antiguo al más nuevo. Al cargar, voy apilando en ese orden y el último queda en el tope. Está en `Partida.getDiarioCompleto` y `getRuta`.

### Cola

**¿Qué es una cola y dónde la usás?**
FIFO (el primero en entrar es el primero en salir). La uso en `Combate` para los **turnos**: se encolan Jugador, Enemigo (y el Lobo, dos veces) y se va sacando de a uno.

**¿Por qué una cola para los turnos y no un `if`?**
Con una cola el orden es *datos*, no código: el Lobo "actúa dos veces" con solo encolar dos veces al enemigo, sin cambiar la lógica del combate. Si mañana agrego un enemigo muy lento o un aliado, solo cambia lo que se encola.

**¿Cómo mostrás la cola en pantalla si no se puede mirar adentro?**
`getOrdenDeTurnos` desencola todos los elementos, y a medida que los saca los encola en una cola copia y en la original. Cuando termina, la original quedó igual y la copia es la que se recorre. Costo O(n).

**¿Qué pasa cuando la cola se vacía?**
`prepararSiguienteTurno` arma una ronda nueva (`rondas++` y vuelve a encolar). Siempre hay alguien al frente.

### Grafo

**¿Qué es un grafo y por qué el mapa lo es?**
Un conjunto de vértices unidos por aristas. En el mapa cada lugar es un vértice y cada camino una arista. Un árbol no alcanza porque dos lugares de un piso pueden llevar al mismo lugar del piso siguiente (hay caminos que se reúnen).

**¿Por qué dirigido?**
Porque el jugador solo avanza: de un lugar del piso *n* se va a uno del piso *n+1*, nunca para atrás. La arista A→B no implica B→A. Eso también hace que el grafo no tenga ciclos.

**¿Por qué listas de adyacencia y no matriz?**
Cada lugar tiene solo 1 a 3 caminos. Una matriz de 15×15 guardaría 225 celdas casi todas vacías y no se puede hacer sin arreglos (que no están permitidos). La lista guarda solo las aristas que existen: ocupa O(V + A).

| Operación | Costo con listas de adyacencia |
|---|---|
| `agregarVertice` | O(1) |
| `existeArista(a, b)` | O(grado de a) |
| `idsAdyacentes(a)` | O(grado de a) |
| Recorrido (anchura o profundidad) | O(V + A) |

**¿Cuál es la diferencia entre recorrido en anchura y en profundidad?**
En **anchura** se visita por niveles y se usa una **cola**. En **profundidad** se avanza lo más posible por un camino antes de volver, y se usa una **pila**. Son el mismo algoritmo cambiando la estructura. En el juego uso la anchura en `hayCamino` (¿se puede llegar al jefe?) y las pruebas verifican con ella que todos los nodos son alcanzables.

**¿Qué garantiza que el jugador nunca queda atrapado?**
`MapaMazmorra.conectarPisos`: tras unir cada lugar con el "proporcional" del piso siguiente, revisa los lugares sin entrada y les agrega una. Así ningún lugar queda sin salida (salvo el jefe) ni sin entrada. Lo verifiqué en `PruebaJuego` con 40 semillas: desde el inicio se llega a todos los nodos y al jefe.

**¿Por qué `agregarArista` devuelve `boolean`?**
Para avisar si realmente agregó algo: devuelve `false` si es un lazo (un vértice conectado consigo mismo) o una arista repetida. El generador puede intentar agregar la misma arista dos veces sin ensuciar el grafo.

### Árbol general (habilidades)

**¿Qué es un árbol y qué lo distingue de un grafo?**
Una estructura jerárquica: hay una raíz y cada nodo tiene un solo padre y cualquier cantidad de hijos. No hay ciclos ni caminos que se reúnan. Por eso el árbol sirve para las habilidades (cada hechizo depende de uno solo) y no para el mapa (donde dos lugares pueden llevar al mismo).

**¿Cómo está hecho?**
`Arbol<T>`: cada nodo guarda su dato, su padre y una `ListaEnlazada` de hijos. `porNiveles()` usa una **cola** y `caminoDesdeLaRaiz()` usa una **pila**.

**¿Cómo se usa en el juego?**
`ArbolHabilidades.crear(clase)` arma el árbol con los 4 hechizos de la clase. Se puede aprender un hechizo si ya se conoce el de arriba. Los cofres ofrecen dos pergaminos entre los disponibles y el jugador elige la rama.

### Árbol binario de búsqueda (ranking)

**¿Qué regla cumple un ABB?**
Todo lo de la izquierda de un nodo es menor y todo lo de la derecha es mayor. Por eso buscar descarta media rama en cada paso: O(altura), que en un árbol equilibrado es O(log n).

**¿Por qué un ABB para el ranking?**
Porque el recorrido **en orden** entrega los datos ordenados sin ordenar a mano, el peor puesto es `minimo()` (el nodo más a la izquierda) y se puede insertar y eliminar sin correr elementos. `RegistroRanking` implementa `Comparable` para que el árbol sepa comparar.

**¿Cuál es su punto débil?**
Si se insertan datos ya ordenados queda una "rama" larga (altura n) y pierde la ventaja. Con puntajes de partidas distintas es raro; la solución profesional serían árboles AVL o rojo-negro.

**¿Cómo se elimina un nodo?**
Tres casos: hoja (se borra), un hijo (el hijo ocupa su lugar) y dos hijos (se reemplaza por el menor de la derecha, el sucesor, y se borra ese).

### Trie (bestiario)

**¿Qué es un trie?**
Un árbol donde cada nodo es una letra; las palabras que empiezan igual comparten el camino. Buscar una palabra o un prefijo cuesta el largo del texto, sin importar cuántas palabras haya.

**¿Para qué se usa?**
`Bestiario` guarda los nombres de los enemigos. Al escribir "es" baja dos nodos y lista lo que cuelga de ahí (Espectro y Esqueleto). Como los hijos de cada nodo se guardan ordenados, el autocompletado sale en orden alfabético.

**¿Cómo maneja tildes y mayúsculas?**
`Trie.normalizar` pasa cada letra a minúscula y sin tilde antes de insertar o buscar; el nodo final guarda la palabra original para mostrarla bien.

### Cadena de Markov (mapa)

**¿Qué es una cadena de Markov?**
Un conjunto de estados y las probabilidades de pasar de uno a otro, donde el próximo estado depende **solo del actual** (no tiene memoria del pasado).

**¿Cómo se usa en el juego?**
Los estados son combate, evento y cofre. Para sortear el tipo de un lugar se mira el tipo del lugar anterior y se tira una "ruleta" con los pesos de su fila (`siguiente`). Así es poco probable que salgan cofres seguidos. Además se descartan mapas desparejos (5 a 8 combates, al menos 3 eventos, a lo sumo 5 cofres) volviendo a sortear.

**¿Sigue siendo el mismo mapa para la misma semilla?**
Sí: todo el sorteo sale de `new Random(semilla)`, incluso los reintentos, por eso el guardado alcanza con guardar la semilla.

**¿Qué es la distribución estacionaria?**
La proporción de tiempo que la cadena pasa en cada estado si se la deja andar mucho. `CadenaMarkov.distribucionEstacionaria` la calcula repitiendo "distribución × matriz". La usamos en las pruebas con el ejemplo del clima (5/7 sol y 2/7 lluvia).

---

## 4. Preguntas sobre archivos, POO y diseño

**¿Cómo guardás la partida?**
Con un `PrintWriter` sobre un `OutputStreamWriter` en UTF-8, escribo una línea `CLAVE=valor` por dato. Uso `try-with-resources` para que el archivo se cierre aunque haya una excepción.

**¿Y cómo la cargás?**
Con un `BufferedReader`: leo todas las líneas a una lista, busco cada clave con `valorDe` y reconstruyo los objetos. El mapa se regenera con la semilla.

**¿Por qué no guardás el grafo?**
Porque `MapaMazmorra` usa `new Random(semilla)`: la misma semilla produce el mismo mapa. Guardo un número en vez de decenas de nodos y aristas. Está probado: "la misma semilla genera el mismo mapa".

**¿Qué pasa si el archivo de guardado está dañado o lo editó el usuario?**
`cargar` atrapa cualquier `RuntimeException` (número mal escrito, falta una clave, habilidad inventada) y devuelve `null`; antes valida que la ruta sea un camino real del grafo y que empiece en el inicio. El menú muestra "El archivo de guardado está dañado" y no se rompe. Hay pruebas de archivos dañados (número roto, clase inexistente, hechizos de más, ruta imposible...).

**¿Por qué `null` y no lanzar una excepción?**
Porque que falte o esté dañado el guardado no es un error del programa: es una situación esperable. El que llama (el menú) decide qué mostrar. Una excepción obligaría a envolver todo en `try/catch` en cada pantalla.

**¿Qué pasa si no se puede escribir (disco lleno)?**
`guardar` atrapa la `IOException` y devuelve `false`; el mapa muestra "No se pudo guardar la partida".

**¿Qué es el polimorfismo en tu juego? Dame un ejemplo.**
`Combate` llama `habilidad.aplicar(...)` sin saber si es el arma, los puños, una curación o un hechizo: cada subclase tiene su versión. Lo mismo con `minijuego.pulsar()`: no sabe si es la barra, la ráfaga o el anillo. Lo mismo con `enemigo.atacar(...)`: el Brujo se cura cada tercera acción, el Rey Oscuro pega doble cada cuarta, el Goblin roba oro, la Araña envenena y el Golem prepara su golpe; `Combate` no tiene ningún `if` por tipo de enemigo (por eso agregar cuatro enemigos nuevos no tocó `Combate`).

**¿Por qué `Habilidad` y `Enemigo` son abstractas?**
Porque no existe "una habilidad cualquiera" ni "un enemigo cualquiera": tienen que ser de un tipo concreto. La abstracta obliga a cada hija a implementar `aplicar` o `accionar`.

**¿Qué es el método plantilla en `Enemigo`?**
`atacar` es `final`: cuenta la acción y llama al método abstracto `accionar`. La estructura es siempre la misma (contar y actuar) y las hijas solo cambian el "cómo".

**¿Por qué `Jugador` es `final`?**
Porque no pensé en heredarlo (hay un único personaje) y evita que una subclase rompa las validaciones. Además su constructor llama a métodos propios y el compilador advertía de ese riesgo (`this-escape`).

**¿Para qué sirve `Calidad`?**
Para que `entidades` no dependa de `reglas`. Los minijuegos (en `reglas`) devuelven un número y las habilidades (en `entidades`) lo reciben. Si `Habilidad` importara `BarraPrecision` habría un ciclo: `reglas → entidades → reglas`.

**¿Por qué usás `enum` en `TipoNodo` y `EfectoEvento.Tipo`?**
Son listas cerradas de valores (calavera, `?`, cofre...). Un `enum` evita escribir un tipo inexistente (el compilador lo rechaza) y `Tipo.valueOf("FUEGO")` lanza `IllegalArgumentException`, que uso para descartar eventos mal escritos del archivo.

**¿Dónde validás datos y con qué excepciones?**
En los constructores y setters: `IllegalArgumentException` para valores inválidos (atributo 0, daño negativo, dificultad 0), `IllegalStateException` si se usa un objeto en un estado incorrecto (desapilar una pila vacía), `IndexOutOfBoundsException` en las listas.

**¿Cómo evitás que el combate sea "demasiado fácil o difícil"?**
Hicimos un "jugador robot" que juega 60 aventuras completas con una puntería regular (en `PruebaJuego`) y verificamos que a veces gane y a veces pierda. Los números de enemigos y las fórmulas se ajustaron con eso.

---

## 5. Preguntas trampa

**1. "¿Por qué no usaste `ArrayList`? Es más rápido."**
La consigna pide estructuras propias con nodos y referencias para aprender cómo funcionan por dentro. Es más rápida para acceso por índice (O(1) contra O(n)), pero con listas de 1 a 4 elementos la diferencia no se nota.

**2. "¿Cuál es la complejidad de `obtener` en tu lista? ¿Tiene algún problema recorrerla con `for` y `obtener(i)`?"**
`obtener(i)` es O(i); un `for` con `obtener(i)` es O(n²) en total. Para listas chicas (hechizos, opciones, vecinos) no importa. Para listas grandes convendría un iterador o guardar el nodo actual. Lo sé y lo asumo: tiene un costo, y lo elegí a cambio de simplicidad.

**3. "¿Qué pasa si agrego una arista a un vértice que no existe?"**
`Grafo.buscar` lanza `IllegalArgumentException("no existe el vértice N")` antes de modificar nada (está probado).

**4. "Si el grafo no se guarda, ¿qué pasa si cambio el algoritmo de generación y cargo una partida vieja?"**
El mapa saldría distinto y la ruta guardada podría no ser un camino válido. Por eso hay un campo `VERSION` y la carga valida la ruta contra el grafo regenerado: si no encaja, devuelve `null`. Es una limitación conocida del diseño.

**5. "¿El mismo nodo siempre tiene el mismo enemigo? ¿Y si recargo la partida para 'tirar' de nuevo?"**
El enemigo y el evento de cada nodo salen de una semilla propia (`semilla * 1000 + idNodo`), así que son siempre los mismos: cargar la partida no sirve para repetir la tirada.

**6. "¿Por qué la pila de ruta guarda `Integer` y no el `NodoMapa`?"**
Porque guardar el id alcanza (el nodo se pide al grafo) y es lo que se escribe en el archivo. Si guardara objetos tendría que reconstruirlos al cargar.

**7. "¿Qué pasa si el jugador se queda sin maná, o sin energía?"**
Siempre le queda algo por hacer: el arma y los puños cuestan **energía**, no maná, y **Defender** no cuesta nada y devuelve 4 de energía. Además el arma devuelve maná al acertar. Y `cargar` rechaza un guardado sin ningún hechizo (todo héroe empieza con uno).

**8. "¿Qué es el `this-escape`?"**
Una advertencia del compilador: llamar a un método sobrescribible desde el constructor puede ejecutar código de una subclase antes de que esté terminada. `final class Jugador` lo evita.

**9. "Agregame un evento nuevo ahora."**
Abrís `datos/eventos.txt`, agregás al final:
```
EVENTO|Un viejo pozo|Un pozo de piedra susurra tu nombre.
OPCION|Arrojar una moneda (5 oro)|ORO:-5;MANA:6|El agua brilla un instante.
OPCION|Mirar adentro|VIDA:-2;INTELIGENCIA:1|Ves algo que no debías.
```
Reiniciás el juego. No hay que recompilar porque los eventos son datos, no código.

**10. "¿Qué pasa si las opciones de un evento son 4?"**
El constructor de `EventoNarrativo` lanza `IllegalArgumentException` y el cargador descarta ese evento (los otros se cargan igual).

**11. "¿Dónde está el `Grafo` dirigido si dibujás líneas entre los dos lados?"**
Las líneas se dibujan por cada arista recorriendo cada vértice y su lista de adyacentes (`EscenaMapa.dibujarSenderos`); es dirigido aunque visualmente no haya flechas porque todas van de izquierda a derecha.

**12. "¿Qué hace el `Tokenizador` y por qué no usás `split`?"**
Parte un texto por un separador devolviendo un trozo por vez. `String.split` devuelve un **arreglo** y la consigna evita arreglos en nuestro código. Además es mi librería propia y se usa en el archivo de eventos, el de guardado, los sprites y el corte de líneas de texto.

---

## 6. Lo que NO tenés que decir

- "No sé quién hizo esta parte." Todo el equipo tiene que poder explicar cualquier clase: leé `06-explicacion-clase-por-clase.md` y respondé siempre con lo que realmente se hizo.
- "No sé por qué funciona." Si no sabés, decí cómo lo comprobarías: "Lo probaría con una prueba chica, como las de `PruebaJuego`".
- Inventar complejidades. Usá las tablas de esta guía.

---

## 7. Tarjetas de repaso

| Pregunta | Respuesta corta |
|---|---|
| Grafo del mapa | `Grafo<NodoMapa>`, dirigido, listas de adyacencia, 14 a 20 vértices |
| Lista | Hechizos (máx. 4), opciones (2 a 3), efectos, adyacentes, vecinos ordenados |
| Cola | Turnos del combate; BFS |
| Pila | Ruta y diario; DFS |
| Árbol | Árbol de habilidades por clase; `porNiveles` usa cola |
| ABB | Ranking ordenado por puntaje; recorrido en orden = tabla |
| Trie | Bestiario con autocompletado por prefijo |
| Markov | Tipo de cada lugar del mapa según el lugar anterior |
| Semilla | Regenera el mapa; por eso se guarda solo un número |
| Archivos | `guardado.txt` (`PrintWriter`) y `eventos.txt` (`BufferedReader`) |
| Archivo dañado | `cargar` devuelve `null`, el menú avisa |
| Minijuegos | Barra, ráfaga y anillo al azar; Destreza los facilita; el nivel (enemigos derrotados, tope 12) los endurece |
| Estados del combate | ELECCION, APUNTANDO, RESULTADO, TURNO_ENEMIGO, VICTORIA, DERROTA, HUIDA |
| Pruebas | 550 comprobaciones + verificador del kit (36/23/22) |

---

## 8. Preguntas nuevas (clases, energía, minijuegos y opciones)

**¿Por qué `Clase` es un `enum` y no cuatro clases hijas de `Jugador`?**
Porque las clases no se comportan distinto: solo cambian **datos** (atributos, arma y la lista de sus hechizos). Un `enum` con datos lo resuelve sin herencia; en cambio `Habilidad` y `Enemigo` sí tienen comportamiento distinto y por eso son clases abstractas con hijas.

**¿Por qué el veneno es una clase aparte (`EstadoVeneno`) y no un campo en cada clase?**
Lo usan `Jugador` y `Enemigo`, que no comparten padre. En lugar de duplicar el código o forzar una herencia artificial, los dos **tienen** un `EstadoVeneno` (composición).

**¿Cómo se evitan los arreglos en `Clase.porOrden`?**
Con `if` encadenados. `values()[i]` devolvería un arreglo, y la cátedra lo prohíbe en el código propio.

**¿Cómo sabe la pantalla qué minijuego dibujar sin `instanceof`?**
`Minijuego` tiene `getTipo()` (una constante entera). La escena pregunta el tipo y llama a la función de dibujo correspondiente; `Combate` expone `getBarra()`, `getRafaga()` y `getAnillo()`, y solo una no es `null`.

**¿Por qué la dificultad tiene tope?**
`Dificultad.NIVEL_MAXIMO = 12`: a partir de ahí los minijuegos no se endurecen más, así que el juego sigue siendo posible. Las pruebas lo comprueban (el nivel 500 da lo mismo que el 12).

**¿Por qué las pruebas usan un `AzarFijo`?**
`Combate` recibe el `Random` por constructor. En las pruebas se le pasa un `Random` que siempre devuelve el mismo número, así el minijuego que sale (y si la huida funciona) es siempre el esperado y las pruebas son **determinísticas**.

**¿Por qué una ventana propia (`VentanaJuego`)?**
La `Ventana` del kit tiene tamaño fijo. Para cambiar el modo de pantalla en vivo (Normal, Grande, Pantalla completa) hacía falta una ventana que escale el dibujo; el juego sigue dibujando en 1024×640, se agranda con el mismo factor en ancho y alto (nunca se estira, sobran franjas negras) y `Escalado` convierte las coordenadas del mouse.

**¿Y el brillo?**
Es una capa semitransparente (negra o blanca) dibujada **encima** del juego: no toca el monitor ni cada pantalla.

**¿Qué pasaba con las flechas invertidas en el mapa?**
El grafo guarda los vecinos en el orden en que se crearon las aristas, no en el orden de pantalla. Se corrigió con `Partida.getAdyacentesOrdenados()`, un ordenamiento por inserción sobre la lista enlazada, ordenado por la coordenada `y` del nodo.
