package efficient_sort

import groovy.transform.CompileStatic
import groovy.transform.PackageScope

@CompileStatic
@PackageScope
class RedBlackNode {
    int key
    int count
    boolean red
    RedBlackNode left
    RedBlackNode right

    RedBlackNode(int value) {
        key = value
        count = 1
        red = true
    }
}
