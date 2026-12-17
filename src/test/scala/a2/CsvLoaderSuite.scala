package a2

import a2.io.CsvLoader
import a2.model.*
import a2.analysis.{Q1, Q2, Q3, Q4}

class CsvLoaderSuite extends munit.FunSuite:

  // ai-assisted: #3 (T) applies to the fixture data.
  private val path = "src/test/resources/fixtures/messy.csv"

  test("messy CSV data quality counts") {
    val result = CsvLoader.load(path, Columns.Required, Columns.Numeric)
      .fold(message => fail(message), identity)

    // Accepted records: 5
    // Rejected records: 4
    // Total read = 5 + 4

    assertEquals(result.accepted.size, 5)
    assertEquals(result.rejected.size, 4)
  }

  test("rejects invalid numeric values") {
    val result = CsvLoader.load(path, Columns.Required, Columns.Numeric)
      .fold(message => fail(message), identity)

    val errors = result.rejected.collect {
      case error: BadNumber => error
    }

    // Shandong Maize has "abc" in usdprice.
    // The value "abc" is not a valid number.
    // Total invalid numeric records = 1.
    assertEquals(errors.size, 1)
  }
  test("rejects missing required fields") {
    val result = CsvLoader.load(path, Columns.Required, Columns.Numeric)
      .fold(message => fail(message), identity)

    val errors = result.rejected.collect {
      case error: MissingField => error
    }

    // Row 8 has an empty market field.
    // Total missing field records = 1.
    assertEquals(errors.size, 1)
  }
  test("loads CSV with CRLF line endings") {
    val result = CsvLoader.load(
      "src/test/resources/fixtures/messy_crlf.csv",
      Columns.Required,
      Columns.Numeric
    ).fold(message => fail(message), identity)

    // Same records as the original messy.csv.
    // Only the line endings are different.
    assertEquals(result.accepted.size, 5)
    assertEquals(result.rejected.size, 4)
  }
  test("loads CSV with UTF-8 BOM") {
    val result = CsvLoader.load(
      "src/test/resources/fixtures/messy_bom.csv",
      Columns.Required,
      Columns.Numeric
    ).fold(message => fail(message), identity)

    // Same records as the original messy.csv.
    // Only the UTF-8 BOM is added.
    assertEquals(result.accepted.size, 5)
    assertEquals(result.rejected.size, 4)
  }

  test("Q1 sorts markets alphabetically when prices are equal") {
  val result = CsvLoader.load(
    "src/test/resources/fixtures/q1_tie.csv",
    Columns.Required,
    Columns.Numeric
  ).fold(message => fail(message), identity)

  val ranking = Q1.run(result.accepted)

  // Alpha = 0.50, Beta = 0.50, Gamma = 0.40
  // Alpha and Beta have the same average price.
  // Alpha comes first because of alphabetical order.

  assertEquals(
    ranking.entries.map(_.market),
    Vector("Alpha", "Beta", "Gamma")
  )
}
  test("rejects duplicate records") {
    val result = CsvLoader.load(path, Columns.Required, Columns.Numeric)
      .fold(message => fail(message), identity)

    val errors = result.rejected.collect {
      case error: DuplicateRecord => error
    }

    // Sijiazhuang appears twice with identical data.
    // The first record is accepted.
    // Duplicate records rejected = 2 - 1 = 1.
    assertEquals(errors.size, 1)
  }
  test("rejects records with wrong column count") {
    val result = CsvLoader.load(path, Columns.Required, Columns.Numeric)
      .fold(message => fail(message), identity)

    val errors = result.rejected.collect {
      case error: WrongColumnCount => error
    }

    // The header contains 16 columns.
    // The Jilin record contains only 5 columns.
    // Total records with wrong column count = 1.
    assertEquals(errors.size, 1)
  }
  test("Q2 calculates the average USD price for Wheat") {
    val result = CsvLoader.load(
      "src/test/resources/fixtures/q1_tie.csv",
      Columns.Required,
      Columns.Numeric
    ).fold(message => fail(message), identity)

    val analysis = Q2.run(result.accepted)

    // All 3 records belong to Wheat, so there is 1 commodity.
    // Total USD price = 0.50 + 0.50 + 0.40 = 1.40
    // Average USD price = 1.40 / 3 = 0.4666666...

    assertEquals(analysis.entries.size, 1)
    assertEquals(analysis.entries.head.commodity, "Wheat")
    assertEqualsDouble(analysis.entries.head.averageUsdPrice, 0.4666666, 0.000001)
  }
  test("Q3 selects top markets above the local price threshold") {
    val result = CsvLoader.load(
      "src/test/resources/fixtures/q1_tie.csv",
      Columns.Required,
      Columns.Numeric
    ).fold(message => fail(message), identity)

    val analysis = Q3.run(result.accepted)

    // Top 20% = 3 * 0.20 = 0.6, rounded up to 1.
    // Average local price = (3.00 + 3.00 + 2.40) / 3 = 2.80.
    // Alpha and Beta have the same USD price.
    // Alpha ranks first alphabetically and 3.00 > 2.80.

    assertEquals(analysis.entries.size, 1)
    assertEquals(analysis.entries.head.market, "Alpha")
  }
  test("Q4 calculates monthly percentage changes correctly") {
    val result = CsvLoader.load(path, Columns.Required, Columns.Numeric)
      .fold(message => fail(message), identity)

    val analysis = Q4.run(result.accepted)

    // January total = 0.44 + 0.36 = 0.80
    // February total = 0.37 + 0.42 = 0.79
    // March total = 0.40
    // 3 months produce 3 - 1 = 2 percentage changes.
    assertEquals(analysis.entries.size, 2)

    // January has no previous month.
    // February and March are the two comparison periods.
    assertEquals(
      analysis.entries.map(_.period),
      Vector("2014-02-15", "2014-03-15")
    )

    // February = (0.79 - 0.80) / 0.80 * 100 = -1.25
    assertEqualsDouble(
      analysis.entries(0).percentageChange.getOrElse(fail("Missing February change")),
      -1.25,
      0.000001
    )

    // March = (0.40 - 0.79) / 0.79 * 100 = -49.3670886
    assertEqualsDouble(
      analysis.entries(1).percentageChange.getOrElse(fail("Missing March change")),
      -49.3670886,
      0.000001
    )
  }
