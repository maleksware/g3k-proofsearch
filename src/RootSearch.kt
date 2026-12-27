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

fun findProof(sequent: Sequent): ProofTree {
    if (sequent.isInitial()) return ProofTree(sequent, mutableListOf(), null)
    for (dischargingRule in dischargingRules) {
        // Apply to any target and prove recursively
        if (dischargingRule.applicableBackward(sequent)) {
            val assumptionSequents = dischargingRule.applyBackward(sequent)
            val assumptionProofs = assumptionSequents.map{findProof(it)}
            return ProofTree(sequent, assumptionProofs, dischargingRule)
        }
    }

    val targetApplicationChain: MutableList<Sequent> = mutableListOf(sequent)
    val usedRules: MutableList<Rule> = mutableListOf()
    for (generatingRule in generatingRules) {
        // Compute all targets
        // Apply targets one by one (using the fact that every such rule produces ex. 1 top sequent)
        val targets = generatingRule.computeBackwardTargets(sequent)
        for (target in targets) {
            val applicationResult = generatingRule.applyBackwardToTarget(targetApplicationChain.last(), target)
            targetApplicationChain.add(applicationResult)
            usedRules.add(generatingRule)
        }
    }

    if (targetApplicationChain.size == 1) return ProofTree(sequent,null, null)  // No valid rules, there is a countermodel (extraction TODO)

    val proofOfLastSequent = findProof(targetApplicationChain.last())
    targetApplicationChain.removeLast()  // don't repeat the sequent which is already recorded in the last sequent proof
    return targetApplicationChain.zip(usedRules).reversed().fold(proofOfLastSequent) {
            pf, (sq, rule) -> ProofTree(sq, listOf(pf), rule)
    }
}
