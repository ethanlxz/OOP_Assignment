package a2.model

/** Header names used by the analyses and declared in `submission.json`. */
object Columns:
  val Date: String = "date"
  val Market: String = "market"
  val Commodity: String = "commodity"
  val Price: String = "price"
  val UsdPrice: String = "usdprice"
  val Required: Vector[String] = Vector(Date, Market, Commodity, Price, UsdPrice)
  /** Columns validated as finite numbers by the loader. */
  val Numeric: Vector[String] = Vector(Price, UsdPrice)

/** A validated food price observation from the CSV file. */
case class Row(date: String, market: String, commodity: String, price: Double, usdPrice: Double)

/** Construction helpers for validated rows. */
object Row:
  /** Builds a row from trimmed text and parsed numbers indexed by header name. */
  def from(text: Map[String, String], numbers: Map[String, Double]): Row =
    Row(
      text.getOrElse(Columns.Date, ""),
      text.getOrElse(Columns.Market, ""),
      text.getOrElse(Columns.Commodity, ""),
      numbers.getOrElse(Columns.Price, 0.0),
      numbers.getOrElse(Columns.UsdPrice, 0.0)
    )
