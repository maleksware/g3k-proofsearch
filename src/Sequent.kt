class Sequent(val premises: Set<Proposition>, val conclusions: Set<Proposition>) {
    fun isInitial(): Boolean {
        return premises.any {
            it is LabelledFormula
            && it.formula is Atomic
            && it in conclusions
        }
    }

    override fun toString(): String {
        return ("{"
                + premises.joinToString(", ")
                + " |- "
                + conclusions.joinToString(", ")
                + "}"
        )
    }
}

interface Proposition {
    fun getAllWorlds(): Set<World>
}

class Absurd: Formula() {
    override fun toString(): String = "⊥"
    override fun equals(other: Any?): Boolean {
        return other is Absurd
    }

    override fun hashCode(): Int {
        return javaClass.hashCode()
    }
}

class Atomic(val name: String): Formula() {
    override fun toString(): String = name
    override fun equals(other: Any?): Boolean {
        if (other is Atomic) return other.name == name
        return false
    }

    override fun hashCode(): Int {
        return name.hashCode()
    }
}

abstract class BinaryConnective(val left: Formula, val right: Formula, val symbol: String): Formula() {
    override fun toString(): String {
        return "($left $symbol $right)"
    }

    override fun equals(other: Any?): Boolean {
        if (other is BinaryConnective) return left == other.left && right == other.right && symbol == other.symbol
        return false
    }

    override fun hashCode(): Int {
        var result = left.hashCode()
        result = 31 * result + right.hashCode()
        result = 31 * result + symbol.hashCode()
        return result
    }
}

abstract class UnaryConnective(val formula: Formula, val symbol: String): Formula() {
    override fun toString(): String {
        return "$symbol$formula"
    }

    override fun equals(other: Any?): Boolean {
        if (other is UnaryConnective) return formula == other.formula && symbol == other.symbol
        return false
    }

    override fun hashCode(): Int {
        var result = formula.hashCode()
        result = 31 * result + symbol.hashCode()
        return result
    }
}

sealed class Formula

class LabelledFormula(val formula: Formula, var world: World): Proposition {
    override fun toString(): String {
        return "$world: $formula"
    }

    override fun equals(other: Any?): Boolean {
        if (other !is LabelledFormula) return false
        return other.formula == formula && other.world == world
    }

    fun extractFormulaeWithWorld(): List<LabelledFormula> {
        return when (formula) {
            is Atomic -> listOf(LabelledFormula(formula, world))
            is Absurd -> listOf(LabelledFormula(formula, world))
            is UnaryConnective -> listOf(LabelledFormula(formula.formula, world))
            is BinaryConnective -> listOf(
                LabelledFormula(formula.left, world),
                LabelledFormula(formula.right, world),
            )
        }
    }

    override fun getAllWorlds(): Set<World> {
        return setOf(world)
    }

    override fun hashCode(): Int {
        var result = formula.hashCode()
        result = 31 * result + world.hashCode()
        return result
    }
}

class Implication(left: Formula, right: Formula):
    BinaryConnective(left, right, "->")

class Conjunction(left: Formula, right: Formula):
    BinaryConnective(left, right, "&")

class Disjunction(left: Formula, right: Formula):
    BinaryConnective(left, right, "|")

class Box(formula: Formula):
    UnaryConnective(formula, "N")

class Diamond(formula: Formula):
    UnaryConnective(formula, "P")

class Relation(val left: World, val right: World): Proposition {
    override fun getAllWorlds(): Set<World> {
        return setOf(left, right)
    }

    override fun toString(): String {
        return "${left}R${right}"
    }

    override fun equals(other: Any?): Boolean {
        if (other is Relation) return left == other.left && right == other.right
        return false
    }

    override fun hashCode(): Int {
        var result = left.hashCode()
        result = 31 * result + right.hashCode()
        return result
    }
}

class World(val name: String) {
    override fun toString(): String = name
    override fun equals(other: Any?): Boolean {
        if (other is World) return other.name == name
        return false
    }

    override fun hashCode(): Int {
        return name.hashCode()
    }
}

fun getFreshWorld(sequent: Sequent): World {
    val existingWorldNames = (
            sequent.premises.flatMap {it.getAllWorlds()}
            union sequent.conclusions.flatMap {it.getAllWorlds()}
    ).map {it.name}
    val candidateNames = "xyzuvwabcdef"  // alphabet not good enough, want to not repeat typical atomic names
    for (c in candidateNames) {
        if (c.toString() !in existingWorldNames) return World(c.toString())
    }
    // try adding numbers
    var number = 1
    while (true) {
        for (c in existingWorldNames) {
            if (c + number.toString() !in candidateNames) return World(c)
        }
        number++
    }
}

// Helper functions for connectives
infix fun Formula.and(right: Formula): Formula = Conjunction(this, right)
infix fun Formula.or(right: Formula): Formula = Disjunction(this, right)
infix fun Formula.impl(right: Formula): Formula = Implication(this, right)
fun neg(formula: Formula) = Implication(formula, Absurd())
