package a2.model

/** A market's mean USD and local prices. */
final case class Q3Entry(market: String, averageUsdPrice: Double, averageLocalPrice: Double)

/** Markets meeting Q3's ranking and price conditions. */
final case class Q3Result(entries: Vector[Q3Entry]) extends Tabular:
  /** Supply the market and both averages to the formatter. */
  override def lines: Vector[Vector[Cell]] =
    entries.map(entry =>
      Vector(Text(entry.market), Num(entry.averageUsdPrice), Num(entry.averageLocalPrice))
    )
