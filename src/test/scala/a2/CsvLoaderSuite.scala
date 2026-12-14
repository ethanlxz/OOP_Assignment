package a2

import a2.io.CsvLoader
import a2.model.*

class CsvLoaderSuite extends munit.FunSuite:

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