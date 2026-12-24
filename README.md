# G3K* proof search

G3K is a beautiful labelled sequent calculus for modal (classical and intuitionistic) logics proposed in `Negri, S. (2005) Proof analysis in modal logic. Journal of Philosophical Logic 34, 507–544.` Its invertibility, cut admissibility, simplicity and overall elegance make it a great candidate for an implementation (presented in this repository).

The proof search procedure, by default, operates on the basic modal logic `K` (defining axiom `☐(A -> B) -> (☐A -> ☐B)`) with no additional axioms. Extensions can be made with new frame rules (see original paper) defined as `GeneratingRule`s in code.

See `Main.kt` for a usage example.

## Limitations

- No guarantee of proof depth optimality
- Proof search only works within constraints of G3K* and G3I* (if the rule scheme is not geometric, there are no correctness guarantees)
- Loop checking for finite Kripke countermodel extraction is not implemented
- No depth checking (if the sequent is not provable, the code may not terminate)
