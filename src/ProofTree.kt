class ProofTree(val root: Sequent, val assumptions: List<ProofTree?>) {
    fun printTree(depth: Int = 0) {
        println(" ".repeat(depth) + "BEGIN ASSUMPTIONS FOR $root")
        assumptions.forEach { if (it == null) println("PROOF FAILED") else it.printTree(depth + 2) }
        println(" ".repeat(depth) + "DONE ASSUMPTIONS FOR $root")
        println(" ".repeat(depth) + "OBTAINED $root")
    }
}