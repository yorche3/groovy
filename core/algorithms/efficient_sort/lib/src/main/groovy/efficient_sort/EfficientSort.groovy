package efficient_sort

import groovy.transform.CompileStatic
import groovy.transform.PackageScope

import java.util.ArrayList
import java.util.Arrays
import java.util.List

/**
 * Módulo 08: ordenación eficiente (quick, merge, heap y árbol rojo-negro).
 *
 * Contrato: `null` es la secuencia ausente y el array vacío la presente vacía, de modo que se
 * distinguen. Quick y heap ordenan in-place y devuelven el mismo array; merge y rojo-negro
 * devuelven un array nuevo, también para cero o un elemento, sin modificar la entrada.
 *
 * Costes reales: quick usa Hoare con pivote central y recurre solo sobre la partición menor (pila
 * O(log n) aunque la partición se desbalancee; O(n log n) promedio, O(n²) peor). Merge es
 * top-down estable y reserva O(n) por nivel. Heap opera sobre un `int[]` mutable con acceso e
 * intercambio O(1): construir cuesta O(n), cada descenso O(log n) y ordenar O(n log n) con O(1)
 * auxiliar. El árbol LLRB muta en el sitio, con contador por clave, y emite en Θ(n).
 *
 * Superficie de prueba (Vía A, mismo paquete que `tests/`): `heapBuild`, `siftDown`, `llrbInsert`
 * y `appendInOrder`, más los campos de `RedBlackNode`. Las invariantes las comprueba la suite; no
 * hay un `isValid` opaco. `siftDown` valida `0 <= root < n <= longitud` antes de escribir y, al
 * no devolver valor, una llamada inválida deja el array intacto (el fallo no se puede señalar con
 * ausente en una firma `void`; se declara en el README del módulo).
 */
@CompileStatic
class EfficientSort {

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i]
        arr[i] = arr[j]
        arr[j] = temp
    }

    // -----------------------------------------------------------------------
    // Quick sort: Hoare con pivote central
    // -----------------------------------------------------------------------

    /**
     * Devuelve la frontera `j` con `low <= j < high`; el pivote es el valor del índice central y no
     * cambia durante la partición. Las guardas `i < high` y `j > low` evitan leer fuera del rango.
     */
    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[low + Math.floorDiv(high - low, 2)]
        int i = low
        int j = high
        while (true) {
            while (i < high && arr[i] < pivot) {
                i++
            }
            while (j > low && arr[j] > pivot) {
                j--
            }
            if (i >= j) {
                return j
            }
            swap(arr, i, j)
            i++
            j--
        }
    }

    /** Recurre sobre la partición menor e itera sobre la mayor: pila O(log n). */
    private static void quickSortHelper(int[] arr, int low, int high) {
        int lo = low
        int hi = high
        while (lo < hi) {
            int boundary = partition(arr, lo, hi)
            if (boundary - lo < hi - boundary) {
                quickSortHelper(arr, lo, boundary)
                lo = boundary + 1
            } else {
                quickSortHelper(arr, boundary + 1, hi)
                hi = boundary
            }
        }
    }

    static int[] quickSort(int[] arr) {
        if (arr == null) {
            return null
        }
        if (arr.length <= 1) {
            return arr
        }
        quickSortHelper(arr, 0, arr.length - 1)
        return arr
    }

    // -----------------------------------------------------------------------
    // Merge sort: top-down y estable
    // -----------------------------------------------------------------------

    /** Fusiona dos tramos ordenados prefiriendo la izquierda en los empates (estable). */
    private static int[] merge(int[] left, int[] right) {
        int[] result = new int[left.length + right.length]
        int i = 0
        int j = 0
        int k = 0
        while (i < left.length && j < right.length) {
            if (left[i] <= right[j]) {
                result[k++] = left[i++]
            } else {
                result[k++] = right[j++]
            }
        }
        while (i < left.length) {
            result[k++] = left[i++]
        }
        while (j < right.length) {
            result[k++] = right[j++]
        }
        return result
    }

    /** Las mitades llegan ya copiadas por `Arrays.copyOfRange`, así que puede devolver slices. */
    private static int[] mergeSortHelper(int[] arr) {
        if (arr.length <= 1) {
            return arr
        }
        int mid = Math.floorDiv(arr.length, 2)
        int[] left = mergeSortHelper(Arrays.copyOfRange(arr, 0, mid))
        int[] right = mergeSortHelper(Arrays.copyOfRange(arr, mid, arr.length))
        return merge(left, right)
    }

    static int[] mergeSort(int[] arr) {
        if (arr == null) {
            return null
        }
        if (arr.length <= 1) {
            return Arrays.copyOf(arr, arr.length)
        }
        return mergeSortHelper(arr)
    }

    // -----------------------------------------------------------------------
    // Heap sort: max-heap plano sobre un array mutable
    // -----------------------------------------------------------------------

    static int[] heapSort(int[] arr) {
        if (arr == null) {
            return null
        }
        int n = arr.length
        if (n <= 1) {
            return arr
        }
        heapBuild(arr)
        for (int end = n - 1; end > 0; end--) {
            swap(arr, 0, end)
            siftDown(arr, end, 0)
        }
        return arr
    }

    /** Construcción bottom-up del max-heap: O(n). */
    @PackageScope
    static void heapBuild(int[] arr) {
        if (arr == null) {
            return
        }
        int n = arr.length
        for (int i = Math.floorDiv(n, 2) - 1; i >= 0; i--) {
            siftDown(arr, n, i)
        }
    }

    /**
     * Restaura la propiedad de max-heap en `arr[0, n)` desde `root`. Exige
     * `0 <= root < n <= arr.length`; fuera de ese rango devuelve sin tocar el array, porque la
     * firma `void` no puede señalar la ausencia.
     */
    @PackageScope
    static void siftDown(int[] arr, int n, int root) {
        if (arr == null || n <= 0 || n > arr.length || root < 0 || root >= n) {
            return
        }
        int current = root
        while (true) {
            int largest = current
            int left = 2 * current + 1
            int right = left + 1

            if (left < n && arr[left] > arr[largest]) {
                largest = left
            }
            if (right < n && arr[right] > arr[largest]) {
                largest = right
            }
            if (largest == current) {
                return
            }
            swap(arr, current, largest)
            current = largest
        }
    }

    // -----------------------------------------------------------------------
    // Árbol rojo-negro LLRB 2-3
    // -----------------------------------------------------------------------

    static int[] redBlackTreeSort(int[] arr) {
        if (arr == null) {
            return null
        }
        RedBlackNode root = null
        for (int value : arr) {
            root = llrbInsert(root, value)
        }
        if (root != null) {
            root.red = false
        }
        List<Integer> emitted = new ArrayList<>(arr.length)
        appendInOrder(root, emitted)
        int[] result = new int[emitted.size()]
        for (int i = 0; i < result.length; i++) {
            result[i] = emitted.get(i)
        }
        return result
    }

    /**
     * Inserción LLRB recursiva que repara el camino recorrido. Devuelve la nueva raíz del
     * subárbol, que puede ser roja: ennegrecerla corresponde a la inserción completa.
     */
    @PackageScope
    static RedBlackNode llrbInsert(RedBlackNode node, int value) {
        if (node == null) {
            return new RedBlackNode(value)
        }
        if (value < node.key) {
            node.left = llrbInsert(node.left, value)
        } else if (value > node.key) {
            node.right = llrbInsert(node.right, value)
        } else {
            node.count = node.count + 1
        }
        return repair(node)
    }

    /** Emisión in-order con repetición: visita O(d) nodos y crea n entradas en Θ(n). */
    @PackageScope
    static void appendInOrder(RedBlackNode node, List<Integer> result) {
        if (node == null) {
            return
        }
        appendInOrder(node.left, result)
        for (int i = 0; i < node.count; i++) {
            result.add(node.key)
        }
        appendInOrder(node.right, result)
    }

    private static boolean isRed(RedBlackNode node) {
        return node != null && node.red
    }

    private static boolean leftLeftRed(RedBlackNode node) {
        return node.left != null && isRed(node.left.left)
    }

    /** El hijo hereda el color del enlace y el nodo pasa a rojo: `count` viaja con su clave. */
    private static RedBlackNode rotateLeft(RedBlackNode node) {
        RedBlackNode child = node.right
        node.right = child.left
        child.left = node
        child.red = node.red
        node.red = true
        return child
    }

    private static RedBlackNode rotateRight(RedBlackNode node) {
        RedBlackNode child = node.left
        node.left = child.right
        child.right = node
        child.red = node.red
        node.red = true
        return child
    }

    /** Presupone ambos hijos presentes y rojos, garantizado por la inserción. */
    private static void flipColors(RedBlackNode node) {
        node.red = !node.red
        node.left.red = !node.left.red
        node.right.red = !node.right.red
    }

    /** Las tres reglas en orden: una rotación puede exponer la siguiente. */
    private static RedBlackNode repair(RedBlackNode node) {
        RedBlackNode current = node
        if (isRed(current.right) && !isRed(current.left)) {
            current = rotateLeft(current)
        }
        if (isRed(current.left) && leftLeftRed(current)) {
            current = rotateRight(current)
        }
        if (isRed(current.left) && isRed(current.right)) {
            flipColors(current)
        }
        return current
    }
}
