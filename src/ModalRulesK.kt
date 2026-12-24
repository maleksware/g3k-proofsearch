object LeftBox: GeneratingRule() {
    override fun applyBackwardToTarget(sequent: Sequent, target: ApplicationTarget): Sequent {
        val boxA = target.first.find {it is LabelledFormula} as LabelledFormula
        val relation = target.first.find {it is Relation} as Relation
        return Sequent(
            setOf(LabelledFormula((boxA.formula as Box).formula, relation.right)) union sequent.premises,
            sequent.conclusions
        )
    }

    override fun computeBackwardTargets(sequent: Sequent): List<ApplicationTarget> {
        val boxFormulae: List<LabelledFormula> = sequent.premises.filter {it is LabelledFormula && it.formula is Box}.map {it as LabelledFormula}
        val boxAndRelationPairs = boxFormulae.map {
            boxFormula -> boxFormula to sequent.premises.filter {it is Relation && it.left == boxFormula.world}.map {it as Relation}
        }.flatMap {pair -> pair.second.map {pair.first to it}}
        return boxAndRelationPairs.map {Pair(setOf(it.first, it.second), setOf())}
    }
}

object RightBox: DischargingRule() {
    override fun applyBackward(sequent: Sequent): List<Sequent> {
        val boxA = sequent.conclusions.find {it is LabelledFormula && it.formula is Box} as LabelledFormula
        val freshWorld = getFreshWorld(sequent)
        val conclusionsAfterDischarge = sequent.conclusions.filter {it != boxA}
        return listOf(
            Sequent(
                setOf(Relation(boxA.world, freshWorld)) union sequent.premises,
                conclusionsAfterDischarge union setOf(LabelledFormula((boxA.formula as Box).formula, freshWorld))
            )
        )
    }

    override fun applicableBackward(sequent: Sequent): Boolean {
        return sequent.conclusions.any {it is LabelledFormula && it.formula is Box}
    }
}