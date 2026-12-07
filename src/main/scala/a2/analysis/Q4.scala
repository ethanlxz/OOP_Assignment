package a2.analysis

import a2.model.{Q4Entry, Q4Result, Row}

/** Calculate Group 12's percentage change in total USD price between periods. */
object Q4 extends Analysis[Q4Result]:
  private val PercentScale = 100.0

  /** Heading used by the report layer. */
  override val name: String = "Q4"

  /** Sum prices by date, sort dates as text and compare neighbouring totals. */
  override def run(rows: Seq[Row]): Q4Result =
    val periodTotals = rows
      .groupMapReduce(_.date)(_.usdPrice)(_ + _)
      .toVector
      .sortBy(_._1)

    // Pair the first period with the second, the second with the third, etc.
    val entries = periodTotals.zip(periodTotals.drop(1)).map {
      case ((_, previousTotal), (period, currentTotal)) =>
        val change =
          if previousTotal == 0.0 then None
          else Some((currentTotal - previousTotal) / previousTotal * PercentScale)

        Q4Entry(period, change)
    }

    Q4Result(entries)
