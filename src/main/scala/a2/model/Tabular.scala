package a2.model

/** A single value in a report row. */
sealed trait Cell

/** A text field such as a market name or date. */
case class Text(value: String) extends Cell

/** A decimal value formatted by the report layer. */
case class Num(value: Double) extends Cell

/** A whole number such as a record count or rank. */
case class Count(value: Long) extends Cell

/** An analysis result that can be rendered as rows of cells. */
trait Tabular:
  /** Returns the rows and their cells in report order. */
  def lines: Vector[Vector[Cell]]
