package a2

import a2.analysis.Query

class QuerySuite extends munit.FunSuite:
  private trait Animal:
    def name: String

  private final case class Dog(name: String) extends Animal

  test("run executes the wrapped function and map transforms its answer") {
    val double = Query[Int, Int](number => number * 2)
    // 3 * 2 = 6; mapping adds 1, giving 7.
    assertEquals(double.run(3), 6)
    assertEquals(double.map(_ + 1).run(3), 7)
  }

  test("andThen passes the first answer into the second query") {
    val addOne = Query[Int, Int](_ + 1)
    val double = Query[Int, Int](_ * 2)
    // (3 + 1) * 2 = 8; reversing the queries gives (3 * 2) + 1 = 7.
    assertEquals(addOne.andThen(double).run(3), 8)
    assertEquals(double.andThen(addOne).run(3), 7)
  }

  test("filter represents passing and failing outputs with Option") {
    val double = Query[Int, Int](_ * 2).filter(_ > 5)
    // 3 * 2 = 6 > 5; 2 * 2 = 4 <= 5, so the latter is rejected.
    assertEquals(double.run(3), Some(6))
    assertEquals(double.run(2), None)
  }

  test("filter results can be transformed and composed safely") {
    val positive = Query[Int, Int](number => number).filter(_ > 0)
    val describe = Query[Option[Int], String](_.fold("missing")(_.toString))
    // A positive 2 survives; zero is rejected and uses the fallback text.
    assertEquals(positive.andThen(describe).run(2), "2")
    assertEquals(positive.map(_.getOrElse(0)).run(0), 0)
  }

  test("contravariance allows an Animal-input query where Dog input is required") {
    val animalName: Query[Animal, String] = Query(_.name)
    val dogName: Query[Dog, String] = animalName
    // A Dog is an Animal, so the broader-input query can read its name.
    assertEquals(dogName.run(Dog("Rex")), "Rex")
  }

  test("covariance allows a Dog-output query where Animal output is required") {
    val makeDog: Query[String, Dog] = Query(name => Dog(name))
    val makeAnimal: Query[String, Animal] = makeDog
    // The returned Dog satisfies the Animal contract and preserves its name.
    assertEquals(makeAnimal.run("Rex").name, "Rex")
  }
