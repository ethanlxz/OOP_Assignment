package a2.model

/** A commodity and its mean USD price. */
final case class Q2Entry(commodity: String, averageUsdPrice: Double)

/** Commodity averages, ordered alphabetically. */
final case class Q2Result(entries: Vector[Q2Entry]) extends Tabular:
  /** Supply values to the formatter without printing them. */
  override def lines: Vector[Vector[Cell]] =
    entries.map(entry => Vector(Text(entry.commodity), Num(entry.averageUsdPrice)))
