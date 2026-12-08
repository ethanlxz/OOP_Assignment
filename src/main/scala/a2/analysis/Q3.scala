package a2.analysis

import a2.model.{Q3Entry, Q3Result, Row}

/** Select top USD-price markets whose local-price mean exceeds the market-wide threshold. */
object Q3 extends Analysis[Q3Result]:
  private val TopPercent = 20
  private val PercentScale = 100.0
  private val DecimalPlaces = 2

  /** Heading used by the report layer. */
  override val name: String = "Q3"

  // Step 1: calculate both averages for each market.
  private val marketAverages = Query[Seq[Row], Vector[Q3Entry]] { rows =>
    rows.groupBy(_.market).toVector.flatMap {
      case (market, marketRows) =>
        for
          usdMean <- Statistics.mean(marketRows)(_.usdPrice)
          localMean <- Statistics.mean(marketRows)(_.price)
        yield Q3Entry(market, usdMean, localMean)
    }
  }

  // Step 2: rank by the USD average, using the market name to break rounded ties.
  private val rankMarkets = Query[Vector[Q3Entry], Vector[Q3Entry]] { averages =>
    averages.sortBy { entry =>
      val roundedUsdMean = BigDecimal.decimal(entry.averageUsdPrice)
        .setScale(DecimalPlaces, BigDecimal.RoundingMode.HALF_UP)
      (-roundedUsdMean, entry.market)
    }
  }

  // Step 3: preserve the threshold over ALL markets before selecting candidates.
  private val selectMarkets = Query[Vector[Q3Entry], Vector[Q3Entry]] { averages =>
    // Each market contributes one average, regardless of its number of records.
    Statistics.mean(averages)(_.averageLocalPrice) match
      case None => Vector.empty
      case Some(threshold) =>
        val numberToTake = math.ceil(TopPercent / PercentScale * averages.size).toInt

        // Taking the top markets must happen BEFORE filtering on local price.
        // map filters the collection's elements; Query.filter tests a whole output.
        val selection = rankMarkets
          .map(_.take(numberToTake))
          .map(_.filter(_.averageLocalPrice > threshold))

        selection.run(averages)
  }

  private val pipeline: Query[Seq[Row], Q3Result] = marketAverages
    .andThen(selectMarkets)
    .map(entries => Q3Result(entries))

  /** Execute the composed averaging, selection and result-building queries. */
  override def run(rows: Seq[Row]): Q3Result = pipeline.run(rows)
