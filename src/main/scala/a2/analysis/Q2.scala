package a2.analysis

import a2.model.{Q2Entry, Q2Result, Row}

/** Calculate Group 12's mean USD price for each commodity. */
object Q2 extends Analysis[Q2Result]:
  /** Heading used by the report layer. */
  override val name: String = "Q2"

  // Step 1: calculate an average for every commodity.
  private val commodityAverages = Query[Seq[Row], Vector[Q2Entry]] { rows =>
    rows.groupBy(_.commodity).toVector.flatMap {
      case (commodity, commodityRows) =>
        Statistics.mean(commodityRows)(_.usdPrice).map { average =>
          Q2Entry(commodity, average)
        }
    }
  }

  // Step 2: order the commodity results by name.
  private val sortCommodities = Query[Vector[Q2Entry], Vector[Q2Entry]] { entries =>
    entries.sortBy(_.commodity)
  }

  private val pipeline: Query[Seq[Row], Q2Result] = commodityAverages
    .andThen(sortCommodities)
    .map(entries => Q2Result(entries))

  /** Execute the composed averaging, sorting and result-building queries. */
  override def run(rows: Seq[Row]): Q2Result = pipeline.run(rows)
