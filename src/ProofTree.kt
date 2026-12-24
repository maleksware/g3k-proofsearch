class ProofTree(val root: Sequent, val assumptions: List<ProofTree>?) {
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
            println(" ".repeat(depth) + "OBTAINED $root")
        }
        if (proofFailed) println(" ".repeat(depth) + "PROOF FAILED (see above)")
    }
}