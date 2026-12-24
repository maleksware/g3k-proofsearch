fun main() {
    val world = World("x")
    val a = Atomic("A")
    val b = Atomic("B")
    val sequent = Sequent(
        setOf(),
        setOf(
            LabelledFormula(
                Box(a impl b) impl (Box(a) impl Box(b)),
                world
            )
        )
    )
    findProof(sequent)?.printTree()
}