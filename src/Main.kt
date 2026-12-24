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

    findProof(axiomK)?.printTree()
    findProof(example1)?.printTree()
}