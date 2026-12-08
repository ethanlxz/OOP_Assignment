package a2.analysis

import a2.model.{Q1Entry, Q1Result, Row}

/** Find Group 12's five markets with the highest mean USD price. */
object Q1 extends Analysis[Q1Result]:
  private val TopN = 5
  private val DecimalPlaces = 2

  /** Heading used by the report layer. */
  override val name: String = "Q1"

  // Step 1: turn the accepted rows into one average per market.
  private val marketAverages = Query[Seq[Row], Vector[(String, Double)]] { rows =>
    // Store only a sum and count for each market, rather than groups of rows.
    val totals = rows.groupMapReduce(_.market)(row => (row.usdPrice, 1L)) {
      case ((leftSum, leftCount), (rightSum, rightCount)) =>
        (leftSum + rightSum, leftCount + rightCount)
    }

    totals.iterator.map { case (market, (sum, count)) =>
      (market, sum / count.toDouble)
    }.toVector
  }

  // Step 2: rank markets by their rounded average, then alphabetically for ties.
  private val rankMarkets = Query[Vector[(String, Double)], Vector[(String, Double)]] { averages =>
    averages.sortBy { case (market, average) =>
      val rounded = BigDecimal.decimal(average)
        .setScale(DecimalPlaces, BigDecimal.RoundingMode.HALF_UP)
      (-rounded, market)
    }
  }

  // Connect the queries, then transform the selected markets into result entries.
  private val pipeline: Query[Seq[Row], Q1Result] = marketAverages
    .andThen(rankMarkets)
    .map(_.take(TopN))
    .map { markets =>
      val entries = markets.zipWithIndex.map { case ((market, average), index) =>
        Q1Entry(index + 1, market, average)
      }
      Q1Result(entries)
    }

  /** Execute the composed average, ranking and result-building queries. */
  override def run(rows: Seq[Row]): Q1Result = pipeline.run(rows)
