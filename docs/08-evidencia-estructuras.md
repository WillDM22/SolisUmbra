# Evidencia de las estructuras de datos

Este documento junta, para cada estructura pedida por la cátedra, **dónde está en el código, dónde se usa dentro del juego y qué prueba la verifica**. Ninguna usa arreglos ni colecciones de `java.util`: todas se apoyan en nuestra `ListaEnlazada`, `PilaEnlazada` y `ColaEnlazada` (de `java.util` solo se usa `Random`).

| Estructura | Clase | Se usa en el juego para | Pruebas (`PruebaJuego`) |
|---|---|---|---|
| Árbol general | `estructuras/Arbol.java` | Árbol de habilidades de cada clase | `pruebasArbol`, `pruebasArbolDeHabilidades` |
| Árbol binario de búsqueda (ABB) | `estructuras/ArbolBinarioBusqueda.java` | Salón de la fama (ranking de partidas) | `pruebasArbolBinarioBusqueda`, `pruebasRankingYBestiario` |
| Trie | `estructuras/Trie.java` | Bestiario con buscador por prefijo | `pruebasTrie`, `pruebasRankingYBestiario` |
| Cadena de Markov | `estructuras/CadenaMarkov.java` | Generación de los tipos de lugar del mapa | `pruebasMarkov` |

Para verlas funcionando: `java -cp out juego.pruebas.PruebaJuego` (hoy 550 comprobaciones, sin ventana) o jugando.

---

## 1. Árbol general: árbol de habilidades

**La estructura.** `Arbol<T>`: cada nodo guarda un dato, una referencia a su padre y una `ListaEnlazada` con sus hijos (cualquier cantidad). Métodos: `agregarHijo`, `getHijo`, `cantidadHijos`, `esRaiz`, `esHoja`, `nivel`, `altura`, `tamanio`, `buscar`, y tres recorridos:

- `preorden()` (profundidad: el nodo y después cada hijo completo),
- `porNiveles()` (anchura, **con una `ColaEnlazada`**),
- `caminoDesdeLaRaiz()` (sube por los padres y los apila en una **`PilaEnlazada`** para devolverlos desde la raíz).

**Dónde se usa.**

- `juego/entidades/ArbolHabilidades.java` arma el árbol de cada clase con la misma forma (la raíz es el hechizo inicial; de ahí cuelgan el 2.º y el 3.º, y del 2.º cuelga el 4.º). Un hechizo solo se puede aprender cuando ya se conoce el hechizo del que cuelga (`sePuedeAprender`, `disponibles`).
- `Jugador.habilidadesDisponibles()` y `proximaHabilidadPorAprender()` usan ese árbol.
- `Partida.crearEventoCofre()` ofrece como pergaminos hasta **dos** hechizos disponibles del árbol (el jugador elige el camino que quiere seguir).
- `EscenaArbolHabilidades` dibuja el árbol (tecla **T** en el mapa): dorado lo aprendido, borde verde lo disponible, gris lo bloqueado.

**Cómo se ve en juego.** Mapa → **T**. Caballero: Furia → (Golpe de escudo → Segundo aliento) y (Grito de guerra). Mago: Golpe potente → (Luz sanadora → Maldición) y (Canalizar). Druida: Savia vital → (Luz sanadora → Piel de corteza) y (Zarzas). Pícaro: Veneno → (Puñalada → Paso sombrío) y (Bolsa cortada).

**Pruebas.** `pruebasArbol`: raíz, hojas, niveles, altura, tamaño, búsqueda, preorden (`ABDEC`), por niveles (`ABCDE`), camino desde la raíz. `pruebasArbolDeHabilidades`: cada clase tiene 4 nodos y 3 niveles; al empezar se pueden aprender 2 hechizos; el 4.º está bloqueado hasta aprender el 2.º; el cofre ofrece dos pergaminos y un botín.

---

## 2. Árbol binario de búsqueda (ABB): Salón de la fama

**La estructura.** `ArbolBinarioBusqueda<T extends Comparable<T>>`. Regla: todo lo de la izquierda es menor que el nodo y todo lo de la derecha es mayor. Métodos: `insertar` (devuelve `false` si ya estaba), `buscar`, `contiene`, `minimo`, `maximo`, `eliminar` (con los tres casos: hoja, un hijo y dos hijos con el sucesor), `tamanio`, `altura` y los recorridos `enOrden`, `enOrdenDescendente`, `preorden` y `postorden`.

**Dónde se usa.**

- `juego/reglas/RegistroRanking.java` es una partida terminada (puntaje, clase, lugares, enemigos, victoria, semilla) y **implementa `Comparable`**: eso es lo que le dice al ABB qué va a la izquierda y qué a la derecha. Puntaje = 100 por enemigo + 20 por lugar + 2 por moneda + 1000 si se venció al Rey Oscuro.
- `juego/reglas/Ranking.java` envuelve un ABB: al pasar de 10 partidas elimina la peor (`minimo()` + `eliminar`), y la tabla sale con `enOrdenDescendente()` (ya ordenada, sin ordenar a mano).
- `Recursos.registrarEnRanking` lo llama `EscenaCombate` al ganar o perder; se guarda en `datos/ranking.txt` (`GestorArchivos.guardarRanking` / `cargarRanking`, con `Tokenizador`; las líneas dañadas se ignoran).
- `EscenaRanking` muestra la tabla (tecla **R** en el menú y en la pantalla final, que además muestra el puntaje y el puesto).

**Pruebas.** `pruebasArbolBinarioBusqueda`: inserción, repetidos, búsqueda, mínimo/máximo, altura, los cuatro recorridos, eliminación de hoja / un hijo / dos hijos / raíz / inexistente, 300 inserciones al azar quedan ordenadas y se puede vaciar. `pruebasRankingYBestiario`: tope de 10, tabla de mejor a peor, un récord entra primero, uno muy bajo no entra, guardar y cargar da lo mismo, líneas dañadas.

---

## 3. Trie: bestiario con autocompletado

**La estructura.** `Trie`: cada nodo representa una letra y guarda sus hijos ordenados en una `ListaEnlazada`; el nodo donde termina una palabra guarda la palabra. Las palabras que empiezan igual comparten camino. Métodos: `insertar`, `contiene`, `tienePrefijo`, `autocompletar(prefijo)` (en orden alfabético), `tamanio`. No distingue mayúsculas ni tildes (`Araña` se encuentra con `aran`).

**Dónde se usa.**

- `juego/reglas/Bestiario.java` guarda los nombres de los 8 enemigos en el trie y devuelve los enemigos que empiezan con el texto escrito.
- `EscenaBestiario` (tecla **B** en el menú): se escribe y la lista se filtra en cada letra; con ↑ ↓ se elige uno y se ve su dibujo, vida, daño y oro.

**Pruebas.** `pruebasTrie`: palabras completas vs. prefijos, repetidas, autocompletado (`lo` → Lobo, Lobo gris, Lodo), tildes y mayúsculas, prefijo vacío devuelve todo ordenado, palabra vacía falla. `pruebasRankingYBestiario`: `es` → Espectro y Esqueleto, sin coincidencias, `ara` → Araña.

---

## 4. Cadena de Markov: generación del mapa

**La estructura.** `CadenaMarkov`: estados numerados y, para cada uno, los pesos de pasar a cada otro estado (una `ListaEnlazada` de filas, cada fila una `ListaEnlazada<Integer>`). El próximo estado depende **solo del actual**. Métodos: `setPeso`, `getPeso`, `sumaDeFila`, `probabilidad`, `siguiente(estado, Random)` (ruleta con porciones desiguales), `generar`, `estaCompleta` y `distribucionEstacionaria` (repite "distribución × matriz" hasta estabilizarse).

**Dónde se usa.** `MapaMazmorra` sortea el tipo de cada lugar con una cadena de 3 estados (combate, evento, cofre):

| Si el lugar anterior fue... | Combate | Evento | Cofre |
|---|---|---|---|
| Combate | 50 | 40 | 10 |
| Evento | 55 | 30 | 15 |
| Cofre | 60 | 35 | 5 |

Así es poco probable ver varios cofres seguidos. Además, si un mapa sale muy desparejo (menos de 5 o más de 8 combates, menos de 3 eventos, más de 5 cofres) se vuelve a sortear (hasta 30 veces); como todo sale de la semilla, **la misma semilla sigue dando el mismo mapa** (por eso el guardado alcanza con guardar la semilla; se subió la versión del archivo de guardado a 3).

**Resultado medido (simulación de 300 mapas).** Antes la cantidad de combates variaba entre 0 y 13 y la de cofres entre 3 y 14; ahora los combates están siempre entre 5 y 8 y los cofres entre 3 y 5.

**Pruebas.** `pruebasMarkov`: pesos y probabilidades, el sorteo respeta los pesos (20 000 sorteos dan ≈ 80 %), un peso 0 nunca se sortea, `generar` es repetible con la misma semilla, distribución estacionaria del clima (5/7 y 2/7), filas sin pesos y estados fuera de rango fallan, y **300 mapas reales** tienen 5 a 8 combates y 3 a 5 cofres.

---

## Cómo defenderlo en una frase cada una

- **Árbol:** "cada clase tiene un árbol de hechizos; para aprender uno hay que tener el anterior".
- **ABB:** "el ranking se guarda ordenado por puntaje; la tabla es un recorrido en orden".
- **Trie:** "al escribir letras, el bestiario baja por el árbol de letras y lista lo que cuelga de ese punto".
- **Markov:** "el tipo de cada lugar del mapa depende del tipo del lugar anterior, con probabilidades que definimos nosotros".
