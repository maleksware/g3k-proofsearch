/**
 * Represents a portion of a (possibly failed) proof.
 * If rule is present, it illustrates which rule was used to derive root from assumptions.
 * If rule is null, then either the sequent is initial or proof has failed.
 * (This is in 1:1 correspondence with assumptions == null.)
 */
class ProofTree(val root: Sequent, val assumptions: List<ProofTree>?, val rule: Rule?) {
    val proofFailed: Boolean = (assumptions == null) || assumptions.any {it.proofFailed}

    fun printTree(depth: Int = 0) {
        if (assumptions == null) {
            println(" ".repeat(depth) + "PROOF FAILED, not provable: $root")
            return
        }

        if (assumptions.isEmpty()) {
            if (root.isInitial()) {
                println(" ".repeat(depth) + "<initial> $root")
            } else {
                println(" ".repeat(depth) + "<no assumptions> $root")
            }
        } else {
            println(" ".repeat(depth) + "BEGIN ASSUMPTIONS FOR $root")
            assumptions.forEach { it.printTree(depth + 2) }
            println(" ".repeat(depth) + "DONE ASSUMPTIONS FOR $root")
            println(" ".repeat(depth) + "OBTAINED $root BY RULE ${rule?.shortenedName()}")
        }
        if (proofFailed) println(" ".repeat(depth) + "PROOF FAILED (see above)")
        if (depth == 0) println()
    }
}