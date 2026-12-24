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
    // LeftDiamond,
)

val modalGeneratingRules: List<GeneratingRule> = listOf(
    LeftBox,
    // RightDiamond,
)

val frameRules: List<GeneratingRule> = listOf() // to be added as extensions

val rules = buildList {
    addAll(propositionalRules)
    addAll(modalDischargingRules)
    addAll(modalGeneratingRules)
    addAll(frameRules)
}


fun findProof(sequent: Sequent): ProofTree? {
    if (sequent.isInitial()) return ProofTree(sequent, mutableListOf())
    for (rule in rules) {
        when (rule) {
            is DischargingRule -> {
                // Apply to any target and prove recursively
                if (rule.applicableBackward(sequent)) {
                    println("applying ${rule.javaClass}")
                    val assumptionSequents = rule.applyBackward(sequent)
                    println(assumptionSequents)
                    readln()
                    val assumptionProofs = assumptionSequents.map{findProof(it)}
                    return ProofTree(sequent, assumptionProofs)
                }
            }
            is GeneratingRule -> {
                // Compute all targets
                // Apply targets one by one (using the fact that every such rule produces ex. 1 top sequent)
                val targets = rule.computeBackwardTargets(sequent)
                val targetApplicationChain: MutableList<Sequent> = mutableListOf(sequent)
                for (target in targets) {
                    println("applying gen ${rule.javaClass}")
                    val applicationResult = rule.applyBackwardToTarget(targetApplicationChain.last(), target)
                    targetApplicationChain.add(applicationResult)
                }
                val proofOfLastSequent = findProof(targetApplicationChain.last())
                targetApplicationChain.removeLast()
                return targetApplicationChain.reversed().fold(proofOfLastSequent) {
                    pf, sq -> ProofTree(sq, listOf(pf))
                }
            }
        }
    }

    // if no valid rules, construct a Kripke countermodel (TODO)
    return null
}

/*
Idea of rule application:
Given a proof goal, if we have something that is unprovable (eg there are no applying rules),
    the original sequent must be unprovable with the same Kripke countermodel.
If the sequent is initial, construct a proof tree and notify parent sequent (by decrementing refcount).
We apply discharging rules first, and then generating ones.
Discharging rule: apply it to the first possible target, then turn both resulting sequents into proof obligations.
Generating rule (left box/right diamond): create a sequent for each target application, and then add
    these to a proof queue (where we only need to prove one sequent to succeed).
 */