package a2.analysis

/** A reusable calculation from input A to output B.
  *
  * A is contravariant: a query accepting any Animal can accept a Dog.
  * B is covariant: a query producing a Dog can supply an Animal.
  * Combinators build queries; the calculation executes when run is called.
  */
trait Query[-A, +B]:
  /** Execute this calculation on the supplied input. */
  def run(input: A): B

  /** Transform this query's output, leaving its input type unchanged. */
  def map[C](transform: B => C): Query[A, C] =
    Query(input => transform(run(input)))

  /** Keep the entire output if it passes the condition, otherwise return None.
    * This tests B itself; it does not filter individual elements inside B.
    * For element filtering, use map with a collection's filter method.
    */
  def filter(condition: B => Boolean): Query[A, Option[B]] =
    Query { input =>
      val result = run(input)
      Option.when(condition(result))(result)
    }

  /** Feed this query's output into the next query. */
  def andThen[C](next: Query[B, C]): Query[A, C] =
    Query(input => next.run(run(input)))

/** Construct queries from ordinary functions. */
object Query:
  /** Wrap a function without executing it until the query is run. */
  def apply[A, B](calculate: A => B): Query[A, B] =
    new Query[A, B]:
      override def run(input: A): B = calculate(input)
