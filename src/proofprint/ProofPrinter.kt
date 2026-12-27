package proofprint

import ProofTree
import Sequent
import shortenedName

const val SUBTREE_HORIZONTAL_SEP = 3

typealias Width = Int
typealias Height = Int

fun getSequentRenderingWidth(sequent: Sequent): Width {
    return sequent.toString().length
}

fun findProofRenderingSize(tree: ProofTree): Pair<Height, Width> {
    if (tree.assumptions == null) return Pair(3, 0)
    if (tree.assumptions.isEmpty()) return Pair(3, getSequentRenderingWidth(tree.root))
    val renderingSizesOfSubtrees = tree.assumptions.map {findProofRenderingSize(it)}
    val height = 2 + renderingSizesOfSubtrees.maxBy {it.first}.first
    val totalSubtreesWidth = SUBTREE_HORIZONTAL_SEP * (tree.assumptions.size - 1) + renderingSizesOfSubtrees.sumOf {it.second}
    val width = totalSubtreesWidth.coerceAtLeast(
        getSequentRenderingWidth(tree.root)
    ) + (if (tree.rule == null) 0 else tree.rule.shortenedName().length + 1)
    return Pair(height, width)
}

private fun printTextAt(text: String, cursorI: Int, cursorJ: Int, buffer: Array<CharArray>) {
    for ((index, c) in text.withIndex()) {
        buffer[cursorI][cursorJ + index] = c
    }
}

private fun printLineAt(length: Int, cursorI: Int, cursorJ: Int, buffer: Array<CharArray>) {
    for (index in 0..<length) {
        buffer[cursorI][cursorJ + index] = '-'
    }
}

fun printProofTree(tree: ProofTree) {
    val fullTreeSize = findProofRenderingSize(tree)
    val buffer = Array(fullTreeSize.first) {CharArray(fullTreeSize.second) {' '} }
    println("PROOF ATTEMPT FOR ${tree.root}")
    printProofTreeAt(tree, fullTreeSize.first - 1, 0, buffer)
    printBuffer(buffer)
    println(if (tree.proofFailed) "PROOF FAILED, marked unprovable leaves" else "PROOF OK")
    println()
}

/**
 * Prints a proof tree in the box whose bottom left corner is at (cursorI, cursorJ).
 * Assumes that the dimensions of everything have been correctly computed.
 */
private fun printProofTreeAt(tree: ProofTree, cursorI: Int, cursorJ: Int, buffer: Array<CharArray>) {
    var assumptionCursorJ = cursorJ
    if (tree.assumptions == null) {
        printTextAt(tree.root.toString(), cursorI, cursorJ, buffer)
        val lineLength = tree.root.toString().length
        printLineAt(lineLength, cursorI - 1, cursorJ, buffer)
        printTextAt("<not provable>", cursorI - 2, cursorJ + (lineLength - "<not provable>".length) / 2, buffer)
        return
    }

    for (assumption in tree.assumptions) {
        printProofTreeAt(assumption, cursorI - 2, assumptionCursorJ, buffer)
        assumptionCursorJ += findProofRenderingSize(assumption).second + SUBTREE_HORIZONTAL_SEP
    }

    if (tree.assumptions.isEmpty()) {
        printLineAt(tree.root.toString().length, cursorI - 1, cursorJ, buffer)
        printTextAt(tree.root.toString(), cursorI, cursorJ, buffer)
    } else {
        // print horizontal line (assuming we printed something above)
        val leftmostNonemptyIndexAbove = buffer[cursorI - 2].withIndex().find { it.value != ' ' }!!.index
        val rightmostNonemptyIndexAbove = buffer[cursorI - 2].withIndex().findLast { it.value != ' ' }!!.index

        val lineLength = (rightmostNonemptyIndexAbove - leftmostNonemptyIndexAbove + 1).coerceAtLeast(tree.root.toString().length)
        val lineBackOffsetFromLeft = (lineLength - (rightmostNonemptyIndexAbove - leftmostNonemptyIndexAbove + 1)) / 2
        val lineStartJ = leftmostNonemptyIndexAbove - lineBackOffsetFromLeft

        printLineAt(lineLength, cursorI - 1, lineStartJ, buffer)
        // print rule name (1 space between end of line and rule)
        if (tree.rule != null) {
            printTextAt(tree.rule.shortenedName(), cursorI - 1, lineStartJ + lineLength + 1, buffer)
        }

        // print sequent on next line
        val lengthDifference = lineLength - tree.root.toString().length
        val sequentOffsetFromLeft = lengthDifference / 2
        printTextAt(tree.root.toString(), cursorI, lineStartJ + sequentOffsetFromLeft, buffer)
    }
}

private fun printBuffer(buffer: Array<CharArray>) {
    for (line in buffer) {
        for (c in line) {
            print(c)
        }
        println()
    }
}
