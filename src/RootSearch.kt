val propositionalRules: List<DischargingRule> = listOf(
    LeftImplication,
    RightImplication,
    LeftConjunction,
    RightConjunction,
    LeftDisjunction,
    RightDisjunction,
    LeftAbsurd,
)

val modalDischargingRules: List<DischargingRule> = listOf(
    RightBox,
    LeftDiamond,
)

val modalGeneratingRules: List<GeneratingRule> = listOf(
    LeftBox,
    RightDiamond,
)

val frameRules: List<GeneratingRule> = listOf() // to be added as extensions

val dischargingRules: List<DischargingRule> = buildList {
    addAll(propositionalRules)
    addAll(modalDischargingRules)
}

val generatingRules: List<GeneratingRule> = buildList {
    addAll(modalGeneratingRules)
    addAll(frameRules)
}

fun findProof(sequent: Sequent): ProofTree? {
    if (sequent.isInitial()) return ProofTree(sequent, mutableListOf())
    for (dischargingRule in dischargingRules) {
        // Apply to any target and prove recursively
        if (dischargingRule.applicableBackward(sequent)) {
            println("applying ${dischargingRule.javaClass}")
            val assumptionSequents = dischargingRule.applyBackward(sequent)
            println(assumptionSequents)
            readln()
            val assumptionProofs = assumptionSequents.map{findProof(it)}
            return ProofTree(sequent, assumptionProofs)
        }
    }

    val targetApplicationChain: MutableList<Sequent> = mutableListOf(sequent)
    for (generatingRule in generatingRules) {
        // Compute all targets
        // Apply targets one by one (using the fact that every such rule produces ex. 1 top sequent)
        val targets = generatingRule.computeBackwardTargets(sequent)
        for (target in targets) {
            println("applying gen ${generatingRule.javaClass}")
            val applicationResult = generatingRule.applyBackwardToTarget(targetApplicationChain.last(), target)
            println(applicationResult)
            targetApplicationChain.add(applicationResult)
        }
    }

    if (sequent == targetApplicationChain.last()) return null  // No valid rules, there is a countermodel (extraction TODO)

    val proofOfLastSequent = findProof(targetApplicationChain.last())
    targetApplicationChain.removeLast()
    return targetApplicationChain.reversed().fold(proofOfLastSequent) {
            pf, sq -> ProofTree(sq, listOf(pf))
    }
}
