# Algorithms Pure — Groovy

Implementaciones de la [Fase 1 — Algoritmos Puros](https://yorche3.github.io/programming_languages/ROADMAP/#fase-1--algoritmos-puros--algorithms-pure-) en **Groovy** sobre la JVM: ordenamientos elementales, estructuras de datos propias, ordenamientos óptimos y distribuidos, y búsqueda.

Los módulos de esta fase trabajan sobre `List<Integer>`, el tipo de colección idiomático de Groovy, y ordenan una **copia** (`clone()`) para no mutar la entrada del llamador.

---

## 📂 Módulos / Modules

| Módulo | Especificación | Enfoque | Tests | Estado |
|--------|---------------|---------|:-----:|:------:|
| [`naive_sort/`](naive_sort/) | [05_Naive_Sort](https://yorche3.github.io/programming_languages/core/algorithms/05_Naive_Sort/) | `./gradlew test` + Spock | 3 | ✅ |
| [`data_structures_basics/`](data_structures_basics/) | [06_Data_Structures_Basics](https://yorche3.github.io/programming_languages/core/algorithms/06_Data_Structures_Basics/) | `./gradlew test` + Spock | 3 | ✅ |
| [`data_structures_advanced/`](data_structures_advanced/) | [07_Data_Structures_Advanced](https://yorche3.github.io/programming_languages/core/algorithms/07_Data_Structures_Advanced/) | `./gradlew test` + Spock | 3 | ✅ |
| [`efficient_sort/`](efficient_sort/) | [08_Efficient_Sort](https://yorche3.github.io/programming_languages/core/algorithms/08_Efficient_Sort/) | `./gradlew test` + Spock | 8 | ✅ |

---

## 📁 Estructura / Structure

```text
algorithms/
├── naive_sort/                          # 05_Naive_Sort
│   ├── settings.gradle
│   ├── gradle.properties
│   ├── .gitignore / .gitattributes
│   ├── gradlew / gradlew.bat
│   ├── gradle/
│   │   ├── libs.versions.toml
│   │   └── wrapper/
│   └── lib/
│       ├── build.gradle
│       └── src/
│           ├── main/groovy/naive_sort/
│           │   └── NaiveSort.groovy     # selectionSort, bubbleSort, insertionSort
│           └── test/groovy/naive_sort/
│               └── NaiveSortTest.groovy # 3 tests × (7 casos + caso nulo)
└── data_structures_basics/              # 06_Data_Structures_Basics
    ├── settings.gradle
    ├── gradle.properties
    ├── .gitignore / .gitattributes
    ├── gradlew / gradlew.bat
    ├── gradle/
    │   ├── libs.versions.toml
    │   └── wrapper/
    └── lib/
        ├── build.gradle
        └── src/
            ├── main/groovy/data_structures_basics/
            │   ├── Node.groovy          # Nodo genérico para listas enlazadas
            │   ├── LinkedList.groovy    # Lista enlazada (append, toList, size)
            │   ├── Stack.groovy         # Pila (push, pop, peek, isEmpty, size)
            │   └── Queue.groovy         # Cola (enqueue, dequeue, front, isEmpty, size)
            └── test/groovy/data_structures_basics/
                └── DataStructuresBasicsTest.groovy # Specs Spock para LinkedList, Stack y Queue
├── data_structures_advanced/            # 07_Data_Structures_Advanced
    ├── settings.gradle
    ├── gradle.properties
    ├── .gitignore / .gitattributes
    ├── gradlew / gradlew.bat
    ├── gradle/
    │   ├── libs.versions.toml
    │   └── wrapper/
    └── lib/
        ├── build.gradle
        └── src/
            ├── main/groovy/data_structures_advanced/
            │   ├── Node.groovy          # Clase base abstracta portadora del valor
            │   ├── TreeNode.groovy      # Nodo de árbol con enlaces izquierdo y derecho
            │   ├── BinaryTree.groovy    # Árbol binario de búsqueda
            │   ├── GraphNode.groovy     # Nodo de grafo con vecinos ordenados
            │   └── Graph.groovy         # Grafo dirigido con registro enlazado canónico
            └── test/groovy/data_structures_advanced/
                └── DataStructuresAdvancedTest.groovy # Specs Spock para TreeNode, BinaryTree y Graph
└── efficient_sort/                      # 08_Efficient_Sort
    ├── settings.gradle
    ├── gradle.properties
    ├── .gitignore / .gitattributes
    ├── gradlew / gradlew.bat
    ├── gradle/
    │   ├── libs.versions.toml
    │   └── wrapper/
    └── lib/
        ├── build.gradle
        └── src/
            ├── main/groovy/efficient_sort/
            │   ├── EfficientSort.groovy # quickSort, mergeSort, heapSort, redBlackTreeSort
            │   └── RedBlackNode.groovy  # Nodo LLRB propio (key, count, red, left, right)
            └── test/groovy/efficient_sort/
                └── EfficientSortTest.groovy # Specs Spock de orden, propiedad, ausencia e invariantes
```

---

## 🛠️ Patrón común / Common Pattern

| Característica | Descripción |
|---------------|-------------|
| **Runtime** | JVM (JDK 21) |
| **CLI** | `./gradlew build`, `./gradlew test` |
| **Build** | Gradle 9.x con DSL de Groovy, proyecto multiproyecto con submódulo `lib` |
| **Manifiesto** | `settings.gradle` (raíz + `include('lib')`) y `lib/build.gradle` |
| **Catálogo** | `gradle/libs.versions.toml` — versiones centralizadas |
| **Framework de tests** | Spock `2.4-groovy-4.0` sobre JUnit Platform |
| **Descubrimiento** | Toda clase `extends Specification` en `src/test` |
| **Entry point** | No aplica: `./gradlew test` descubre las specs |
| **Separación** | `lib/src/main` (código) ↔ `lib/src/test` (specs) |
| **Iteración** | Bucles `for`/`while` explícitos sobre `List<Integer>` |
| **Visibilidad** | `static` en la clase `NaiveSort`, como `Numbers` en `numbers/` |
| **Naming** | `camelCase` (`selectionSort`), archivos en `PascalCase` |
| **Indicador de fallo** | `null` — se devuelve tal cual, sin lanzar excepciones |
| **Artefactos** | `.gradle`, `build`, `.kotlin`, `bin` — ignorados en `.gitignore` |

---

## 🚀 Compilación rápida / Quick Build

```bash
# Naive Sort Tests
cd naive_sort
./gradlew test

# Data Structures Basics Tests
cd data_structures_basics
./gradlew test

# Data Structures Advanced Tests
cd data_structures_advanced
./gradlew test

# Efficient Sort Tests
cd efficient_sort
./gradlew test
```

---

### 🌐 Otras implementaciones / Other implementations

Este proyecto también está implementado en otros lenguajes. Explora el [repositorio principal](https://github.com/yorche3/programming_languages) para ver todas las versiones.

---

## ▶️ Siguiente / Next

👉 Continúa con los módulos pendientes de esta fase en el [Roadmap](https://yorche3.github.io/programming_languages/ROADMAP/).
👉 Continue with the pending modules of this phase in the [Roadmap](https://yorche3.github.io/programming_languages/ROADMAP/).

---

*[← Volver a Core](../README.md)*

*🌐 [github.com/yorche3/programming_languages](https://github.com/yorche3/programming_languages) · [GitHub Pages](https://yorche3.github.io/programming_languages/)*
