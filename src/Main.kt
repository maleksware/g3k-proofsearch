fun main() {
    val world = World("x")
    val a = Atomic("A")
    val b = Atomic("B")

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

    findProof(axiomK).printTree()
    findProof(example1).printTree()
    findProof(example2).printTree() // No solution (K not sufficient, need directedness of Kripke model)
}