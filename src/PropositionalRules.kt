sealed class Rule

// Discharging rules remove propositions. Enumerating all targets is not required.
sealed class DischargingRule: Rule() {
    // Applies the rule backward, returning the collection of rule premises.
    abstract fun applyBackward(sequent: Sequent): List<Sequent>
    // Checks if the rule is applicable. Must be checked before the call to applyBackward().
    abstract fun applicableBackward(sequent: Sequent): Boolean
}

// Generating rules only add propositions. Must have at most one sequent as the premise
// (a current limitation of the proof queue concept)
sealed class GeneratingRule: Rule() {
    /**
     * Applies the rule to the target, returning the list of assumed sequents.
     */
    abstract fun applyBackwardToTarget(sequent: Sequent, target: ApplicationTarget): Sequent

    abstract fun computeBackwardTargets(sequent: Sequent): List<ApplicationTarget>
}

typealias ApplicationTarget = Pair<Set<Proposition>, Set<Proposition>>

object LeftImplication: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val implication = sequent.premises.find {it is LabelledFormula && it.formula is Implication} as LabelledFormula
        val gamma = sequent.premises.filter {it !is LabelledFormula || it != implication}.toSet()
        val delta = sequent.conclusions.toSet()
        val (a, b) = implication.extractFormulaeWithWorld()
        return listOf(
            Sequent(gamma, delta union setOf(a)),
            Sequent(gamma union setOf(b), delta)
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.premises.any { it is LabelledFormula && it.formula is Implication }
    }
}

object RightImplication: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val implication = sequent.conclusions.find {it is LabelledFormula && it.formula is Implication} as LabelledFormula
        val gamma = sequent.premises.toSet()
        val delta = sequent.conclusions.filter {it != implication}.toSet()
        val (a, b) = implication.extractFormulaeWithWorld()
        return listOf(
            Sequent(gamma union setOf(a), delta union setOf(b))
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.conclusions.any {it is LabelledFormula && it.formula is Implication}
    }
}

object LeftConjunction: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val conjunction = sequent.premises.find {it is LabelledFormula && it.formula is Conjunction} as LabelledFormula
        val gamma = sequent.premises.filter {it != conjunction}.toSet()
        val delta = sequent.conclusions.toSet()
        val (a, b) = conjunction.extractFormulaeWithWorld()
        return listOf(
            Sequent(gamma union setOf(a, b), delta)
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.premises.any {it is LabelledFormula && it.formula is Conjunction}
    }
}

object RightConjunction: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val conjunction = sequent.conclusions.find {it is LabelledFormula && it.formula is Conjunction} as LabelledFormula
        val gamma = sequent.premises.toSet()
        val delta = sequent.conclusions.filter {it != conjunction}.toSet()
        val (a, b) = conjunction.extractFormulaeWithWorld()
        return listOf(
            Sequent(gamma, delta union setOf(a)),
            Sequent(gamma, delta union setOf(b))
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.conclusions.any {it is LabelledFormula && it.formula is Conjunction}
    }
}

object LeftDisjunction: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val disjunction = sequent.premises.find {it is LabelledFormula && it.formula is Disjunction} as LabelledFormula
        val gamma = sequent.premises.filter {it != disjunction}.toSet()
        val delta = sequent.conclusions.toSet()
        val (a, b) = disjunction.extractFormulaeWithWorld()
        return listOf(
            Sequent(gamma union setOf(a), delta),
            Sequent(gamma union setOf(b), delta)
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.premises.any {it is LabelledFormula && it.formula is Disjunction}
    }
}

object RightDisjunction: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val disjunction = sequent.conclusions.find {it is LabelledFormula && it.formula is Disjunction} as LabelledFormula
        val gamma = sequent.premises.toSet()
        val delta = sequent.conclusions.filter {it != disjunction}.toSet()
        val (a, b) = disjunction.extractFormulaeWithWorld()
        return listOf(
            Sequent(gamma, delta union setOf(a, b)),
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.conclusions.any {it is LabelledFormula && it.formula is Disjunction}
    }
}

object LeftAbsurd: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val absurd = sequent.premises.find { it is LabelledFormula && it.formula is Absurd } as LabelledFormula
        val gamma = sequent.premises.filter { it != absurd }.toSet()
        val delta = sequent.conclusions.toSet()
        return listOf()
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.premises.any {it is LabelledFormula && it.formula is Absurd}
    }
}

fun Rule.shortenedName(): String {
    return when (this) {
        is LeftConjunction -> "L &"
        is RightConjunction -> "R &"
        is LeftDisjunction -> "L |"
        is RightDisjunction -> "R |"
        is LeftImplication -> "L ->"
        is RightImplication -> "R ->"
        is LeftAbsurd -> "L ⊥"
        is LeftBox -> "L N"
        is RightBox -> "R N"
        is LeftDiamond -> "L P"
        is RightDiamond -> "R P"
    }
}