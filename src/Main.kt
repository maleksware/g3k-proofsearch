import proofprint.printProofTree

fun main() {
    val world = World("x")
    val a = Atomic("A")
    val b = Atomic("B")

    val initialSequent = Sequent(
        setOf(LabelledFormula(a, world)),
        setOf(LabelledFormula(a, world))
    )

    val axiomK = Sequent(
        setOf(),
        setOf(
            LabelledFormula(
                Box(a impl b) impl (Box(a) impl Box(b)),
                world
            )
        )
    )

    val example1 = Sequent(
        setOf(),
        setOf(
            LabelledFormula(
                Box(a impl b) impl (Diamond(a) impl Diamond(b)),
                world
            )
        )
    )

    val example2 = Sequent(
        setOf(),
        setOf(
            LabelledFormula(
                Diamond(Box(a)) impl Box(Diamond(a)),
                world
            )
        )
    )

    printProofTree(findProof(initialSequent))
    printProofTree(findProof(axiomK))
    printProofTree(findProof(example1))
    printProofTree(findProof(example2))  // No solution (K not sufficient, need directedness of Kripke model)
}