package com.example

import com.example.math.MathParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testSimpleArithmetic() {
    assertEquals(15.0, MathParser.evaluate("5 + 10"), 0.001)
    assertEquals(20.0, MathParser.evaluate("100 - 80"), 0.001)
    assertEquals(18.0, MathParser.evaluate("6 × 3"), 0.001)
    assertEquals(4.5, MathParser.evaluate("9 ÷ 2"), 0.001)
  }

  @Test
  fun testOperatorPrecedence() {
    // Multiplication & division are calculated before addition/subtraction
    assertEquals(17.0, MathParser.evaluate("5 + 4 × 3"), 0.001)
    assertEquals(2.0, MathParser.evaluate("10 - 24 ÷ 3"), 0.001)
  }

  @Test
  fun testDecimals() {
    assertEquals(5.75, MathParser.evaluate("2.5 + 3.25"), 0.001)
    assertEquals(3.0, MathParser.evaluate("10 × 0.3"), 0.001)
  }

  @Test
  fun testPercentages() {
    assertEquals(0.2, MathParser.evaluate("20%"), 0.001)
    assertEquals(5.1, MathParser.evaluate("5 + 10%"), 0.001)
    assertEquals(1.5, MathParser.evaluate("150 × 1%"), 0.001)
  }

  @Test
  fun testNegativeNumbers() {
    assertEquals(-5.0, MathParser.evaluate("-5"), 0.001)
    assertEquals(15.0, MathParser.evaluate("20 + -5"), 0.001)
  }
}

