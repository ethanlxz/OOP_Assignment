package a2.model

/** A market and its average USD price, ordered by rank. */
final case class Q1Entry(rank: Int, market: String, averageUsdPrice: Double)

/** Ranked markets returned by Q1, ready for the report layer. */
final case class Q1Result(entries: Vector[Q1Entry]) extends Tabular:
  /** Represent ranks as integers, names as text and averages as decimals. */
  override def lines: Vector[Vector[Cell]] =
    entries.map(entry =>
      Vector(Count(entry.rank.toLong), Text(entry.market), Num(entry.averageUsdPrice))
    )
