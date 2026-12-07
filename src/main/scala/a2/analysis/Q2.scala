package a2.analysis

import a2.model.{Q2Entry, Q2Result, Row}

/** Calculate Group 12's mean USD price for each commodity. */
object Q2 extends Analysis[Q2Result]:
  /** Heading used by the report layer. */
  override val name: String = "Q2"

  /** Group by commodity, average prices and sort commodity names alphabetically. */
  override def run(rows: Seq[Row]): Q2Result =
    val entries = rows.groupBy(_.commodity).toVector.flatMap {
      case (commodity, commodityRows) =>
        Statistics.mean(commodityRows)(_.usdPrice).map { average =>
          Q2Entry(commodity, average)
        }
    }.sortBy(_.commodity)

    Q2Result(entries)
