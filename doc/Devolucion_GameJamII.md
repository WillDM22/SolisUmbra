# Devolución — Game Jam Java II

Programación II · Tecnicatura Universitaria en Programación · UTN FRRe

## Equipo SolisUmbra

- **Integrantes:** Gomez Rosende, Gustavo Nahuel; Bonapelch, Juan; Reviriego, Leila; Reviriego, Florencia; Diaz Miño, William; Zarza, Juan Pablo
- **Compila:** Sí, de cero con javac (revisado tras la actualización del 30/11)
- **Requisitos de aprobación (sección 4):** no cumplidos
- **Nota sin defensa:** 0,55 (escala 0 a 1) · 51 de 92 puntos

_La nota final se completa con la defensa oral individual (8 puntos). Revisión hecha sobre el código del repositorio, compilado de cero con javac._

## Calificación por criterio

| Criterio | Puntaje | Escala 0–1 | Comentario |
|---|:-:|:-:|---|
| Árboles | 8 / 15 | 0,53 | Agregaron un ABB genérico con eliminación y recorridos en-orden, pre-orden y post-orden que devuelven Lista (salón de la fama) y un árbol general con pre-orden y por niveles (árbol de habilidades). Faltan el árbol binario genérico, la cantidad de hojas y el in-orden iterativo con Pila. |
| Grafos | 6 / 12 | 0,50 | BFS, DFS y hayCamino en el mapa; siguen faltando camino mínimo (Dijkstra) y detección de ciclos o componentes. |
| Markov y tokens | 5 / 13 | 0,38 | La CadenaMarkov es una matriz fija de 3 estados para generar el mapa: no es de orden k ni se entrena desde un archivo de corpus. El Trie busca por prefijo en el bestiario, pero no tokeniza por coincidencia más larga. |
| Persistencia | 8 / 12 | 0,67 | El ranking se guarda en ranking.txt y reconstruye el ABB; try-with-resources y formato documentado. Falta guardar y reconstruir un árbol en pre-orden. |
| POO y diseño | 8 / 10 | 0,80 | Buen encapsulamiento y uso de clases abstractas e interfaces. |
| Lista, Pila y Cola | 4 / 5 | 0,80 | Lista, Pila y Cola propias presentes. |
| Juego | 7 / 8 | 0,88 | Juego trabajado: sprites, minijuegos, mapa y combate; ahora con árbol de habilidades, salón de la fama y bestiario. |
| Informe y pruebas | 5 / 7 | 0,71 | Amplia batería de pruebas en PruebaJuego. La presentación está en un enlace externo; el informe debe incluir el Big-O de las estructuras nuevas. |
| Descuentos | 0 | 0,00 | Sin descuentos. |
| **Subtotal sin defensa** | **51 / 92** | **0,55** | Suma de los ocho criterios menos los descuentos. |
| Defensa oral individual | __ / 8 | | A completar en la defensa. |

## Lo que está bien

- Las estructuras nuevas cumplen una función real en el juego (habilidades, ranking, bestiario, mapa).
- Buena reacción a la devolución: compila y está probado.
- Juego muy trabajado visualmente.

## Lo que hay que mejorar

- Implementar Dijkstra y detección de ciclos en el grafo del mapa.
- Convertir la cadena de Markov en un modelo de orden k entrenado con un corpus en datos/ (por ejemplo, para nombres de enemigos o salas).
- Agregar al Trie la tokenización por coincidencia más larga.
- Agregar un árbol binario genérico y guardar un árbol en pre-orden para reconstruirlo desde archivo.

## Preguntas posibles en la defensa

- ¿Por qué su cadena de Markov no es de orden k? ¿Cómo la entrenarían desde un archivo?
- ¿Cuánto cuesta buscar en el ABB del ranking en el peor caso?
- ¿Cómo agregarían camino mínimo al grafo del mapa?

---

Prof. Ing. Juan Manuel Goya
