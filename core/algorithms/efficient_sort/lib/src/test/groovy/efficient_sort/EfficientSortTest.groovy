package efficient_sort

import spock.lang.Specification

class EfficientSortTest extends Specification {

    static final Map<String, Closure<int[]>> MUTABLE_SORTS = [
            quickSort: { int[] a -> EfficientSort.quickSort(a) },
            heapSort : { int[] a -> EfficientSort.heapSort(a) },
    ]
    static final Map<String, Closure<int[]>> COPYING_SORTS = [
            mergeSort        : { int[] a -> EfficientSort.mergeSort(a) },
            redBlackTreeSort : { int[] a -> EfficientSort.redBlackTreeSort(a) },
    ]

    static final List<List> SORT_CASES = [
            ['unordered sequence', [12, 11, 13, 5, 6, 7], [5, 6, 7, 11, 12, 13]],
            ['sequence with duplicates', [4, 10, 3, 5, 1, 4], [1, 3, 4, 4, 5, 10]],
            ['all equal', [5, 5, 5], [5, 5, 5]],
            ['ascending', [1, 2, 3, 4, 5], [1, 2, 3, 4, 5]],
            ['reverse-ordered sequence', [9, 8, 7, 6, 5, 4], [4, 5, 6, 7, 8, 9]],
            ['odd sized sequence', [3, 1, 2], [1, 2, 3]],
            ['even sized sequence', [4, 2, 1, 3], [1, 2, 3, 4]],
            ['sequence with negatives', [0, -5, 7, -2, 3], [-5, -2, 0, 3, 7]],
            ['two elements unordered', [2, 1], [1, 2]],
            ['two elements ordered', [1, 2], [1, 2]],
            ['two elements equal', [1, 1], [1, 1]],
            ['repeated negatives', [-1, 0, -1], [-1, -1, 0]],
            ['single element', [1], [1]],
            ['empty sequence', [], []],
    ]

    private static int[] toArray(List<Integer> values) {
        return values as int[]
    }

    private static Map<Integer, Integer> frequencies(int[] values) {
        Map<Integer, Integer> counts = [:]
        for (int value : values) {
            counts[value] = (counts[value] ?: 0) + 1
        }
        return counts
    }

    private static void assertSortedPermutation(String caseName, String subject, int[] input, int[] actual, List<Integer> expected) {
        assert actual != null : "${subject} should return a sequence in the ${caseName} case"
        assert actual.length == input.length : "${subject} should preserve the length in the ${caseName} case"
        assert (actual as List<Integer>) == expected : "${subject} should return the sorted sequence in the ${caseName} case"
        assert frequencies(actual) == frequencies(toArray(expected)) :
                "${subject} should preserve element frequencies in the ${caseName} case"
    }

    def "mutable sorts sort in place and return the same container for every case"() {
        expect:
        MUTABLE_SORTS.each { String name, Closure<int[]> sort ->
            SORT_CASES.each { List testCase ->
                String caseName = testCase[0]
                int[] standardInput = toArray(testCase[1] as List<Integer>)
                List<Integer> standardOutput = testCase[2] as List<Integer>
                int[] result = sort(standardInput)
                assertSortedPermutation(caseName, name, standardInput, result, standardOutput)
                assert result.is(standardInput) : "${name} should keep the input identity in the ${caseName} case"
            }
        }
    }

    def "copying sorts preserve the input and return a different container for every case"() {
        expect:
        COPYING_SORTS.each { String name, Closure<int[]> sort ->
            SORT_CASES.each { List testCase ->
                String caseName = testCase[0]
                int[] standardInput = toArray(testCase[1] as List<Integer>)
                List<Integer> original = testCase[1] as List<Integer>
                List<Integer> standardOutput = testCase[2] as List<Integer>
                int[] result = sort(standardInput)
                assertSortedPermutation(caseName, name, standardInput, result, standardOutput)
                assert !result.is(standardInput) : "${name} should return a different container in the ${caseName} case"
                assert (standardInput as List<Integer>) == original : "${name} should not alter the input in the ${caseName} case"
            }
        }
    }

    def "every sort returns absent for absent input and distinguishes it from present arrays"() {
        expect:
        (MUTABLE_SORTS + COPYING_SORTS).each { String name, Closure<int[]> sort ->
            assert sort(null) == null : "${name} should return absent for absent input"
            assert sort(new int[0]) != null : "${name} should return a present empty sequence for an empty input"
            assert (sort(toArray([0])) as List<Integer>) == [0] : "${name} should sort the [0] input"
            assert (sort(toArray([-1])) as List<Integer>) == [-1] : "${name} should sort the [-1] input"
        }
    }

    private static boolean isMaxHeap(int[] arr, int n) {
        for (int i = 0; i < n; i++) {
            int left = 2 * i + 1
            int right = left + 1
            if (left < n && arr[i] < arr[left]) {
                return false
            }
            if (right < n && arr[i] < arr[right]) {
                return false
            }
        }
        return true
    }

    def "heap keeps the parent >= children property after build and after every extraction"() {
        expect:
        SORT_CASES.each { List testCase ->
            String caseName = testCase[0]
            int[] arr = toArray(testCase[1] as List<Integer>)
            Map<Integer, Integer> before = frequencies(arr)
            int n = arr.length

            EfficientSort.heapBuild(arr)
            assert isMaxHeap(arr, n) : "heap should satisfy parent >= children after heapBuild in the ${caseName} case"
            assert frequencies(arr) == before : "heapBuild should permute the elements in the ${caseName} case"

            for (int end = n - 1; end >= 1; end--) {
                int top = arr[0]
                arr[0] = arr[end]
                arr[end] = top
                EfficientSort.siftDown(arr, end, 0)
                assert isMaxHeap(arr, end) :
                        "heap should satisfy parent >= children after extraction to ${end} in the ${caseName} case"
                for (int i = end; i < n - 1; i++) {
                    assert arr[i] <= arr[i + 1] : "heap suffix should be sorted after extraction to ${end} in the ${caseName} case"
                }
                for (int i = 0; i < end; i++) {
                    assert arr[i] <= arr[end] : "heap prefix should be <= suffix after extraction to ${end} in the ${caseName} case"
                }
            }
            assert frequencies(arr) == before : "heap extraction should preserve frequencies in the ${caseName} case"
        }
    }

    def "heap covers a node with only a left child for odd and even sizes"() {
        expect:
        [[1, 5, 2], [1, 5, 2, 4], [1, 5, 2, 4, 3]].each { List<Integer> values ->
            int[] arr = toArray(values)
            EfficientSort.heapBuild(arr)
            assert isMaxHeap(arr, arr.length) : "heapBuild should satisfy parent >= children for size ${values.size()}"
        }
    }

    def "siftDown rejects invalid bounds without mutating the array"() {
        expect:
        [[0, 0], [5, 0], [4, -1], [2, 2]].each { List<Integer> bounds ->
            int n = bounds[0]
            int root = bounds[1]
            int[] target = toArray([4, 2, 1, 3])
            EfficientSort.siftDown(target, n, root)
            assert (target as List<Integer>) == [4, 2, 1, 3] :
                    "siftDown should leave the array untouched for n=${n}, root=${root}"
        }
        int[] valid = toArray([1, 5, 3])
        EfficientSort.siftDown(valid, 3, 0)
        assert isMaxHeap(valid, 3) : "siftDown should repair a valid call"
    }

    def "heapBuild tolerates absent input"() {
        expect:
        EfficientSort.heapBuild(null)
        true
    }

    private static int blackHeight(RedBlackNode node, String message) {
        if (node == null) {
            return 1
        }
        if (node.red) {
            assert !(node.left != null && node.left.red) : "tree should have no red-red link in ${message}"
            assert !(node.right != null && node.right.red) : "tree should have no red-red link in ${message}"
        }
        assert !(node.right != null && node.right.red) : "LLRB should have no right-leaning red link in ${message}"
        assert node.count > 0 : "tree should keep positive counters in ${message}"
        int leftHeight = blackHeight(node.left, message)
        int rightHeight = blackHeight(node.right, message)
        assert leftHeight == rightHeight : "tree should keep equal black height in ${message}"
        return leftHeight + (node.red ? 0 : 1)
    }

    private static void assertBst(RedBlackNode node, Integer low, Integer high, String message) {
        if (node == null) {
            return
        }
        assert low == null || node.key > low : "tree should respect the ancestor lower bound in ${message}"
        assert high == null || node.key < high : "tree should respect the ancestor upper bound in ${message}"
        assertBst(node.left, low, node.key, message)
        assertBst(node.right, node.key, high, message)
    }

    private static int totalCount(RedBlackNode node) {
        return node == null ? 0 : node.count + totalCount(node.left) + totalCount(node.right)
    }

    private static List<Integer> inOrder(RedBlackNode root) {
        List<Integer> result = []
        EfficientSort.appendInOrder(root, result)
        return result
    }

    private static final List<List> TREE_CASES = [
            ['left rotation [1, 2]', [1, 2]],
            ['right rotation [3, 2, 1]', [3, 2, 1]],
            ['combined rotations [3, 1, 2]', [3, 1, 2]],
            ['propagation [1..7]', [1, 2, 3, 4, 5, 6, 7]],
            ['propagation reverse [7..1]', [7, 6, 5, 4, 3, 2, 1]],
            ['counters [2, 2, 1, 3, 2]', [2, 2, 1, 3, 2]],
    ]

    def "red-black tree keeps every invariant after each complete insertion"() {
        expect:
        TREE_CASES.each { List testCase ->
            String caseName = testCase[0]
            List<Integer> values = testCase[1] as List<Integer>
            RedBlackNode root = null
            List<Integer> inserted = []
            for (int value : values) {
                root = EfficientSort.llrbInsert(root, value)
                String message = "the ${caseName} case after inserting ${value}"
                assert root != null : "llrbInsert should return a root in ${message}"
                root.red = false
                inserted << value
                assertBst(root, null, null, message)
                blackHeight(root, message)
                assert totalCount(root) == inserted.size() : "tree counters should add up to the insertions in ${message}"
                assert inOrder(root) == inserted.sort(false) : "tree in-order should be sorted in ${message}"
            }
        }
    }
}
