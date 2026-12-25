package fizzbuzz;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests for {@link FizzBuzz#play(int)}, in the order in which they were written (TDD).
 *
 * Choice of test data
 * -------------------
 * Equivalence classes of an announced number (the four rules of the game):
 *   A. divisible by neither 3 nor 5 -> the number itself   (1, 2)
 *   B. divisible by 3 only          -> Fizz                (3)
 *   C. divisible by 5 only          -> Buzz                (5)
 *   D. divisible by both 3 and 5    -> FizzBuzz            (15)
 * Equivalence classes of the input n:
 *   valid 1..100, invalid below 1, invalid above 100.
 * Boundary values of n: 0 | 1 and 100 | 101.
 *
 * Expected values are written as literals and are never computed with % 3 or % 5, because a test
 * that repeats the logic of the implementation would also repeat its mistakes.
 */
public class FizzBuzzTest {

    /** Lower boundary of the valid range and class A. The simplest case: one item, so no comma. */
    @Test
    public void one_isAnnouncedAsItself() {
        assertEquals("1", FizzBuzz.play(1));
    }

    /**
     * Specific requirement: a comma between items, no spaces and no trailing comma.
     * 2 is the smallest n with a separator, and it is still in class A, so only the format is new.
     */
    @Test
    public void announcementsAreSeparatedByCommas() {
        assertEquals("1,2", FizzBuzz.play(2));
    }

    /** Class B: 3 is the smallest number divisible by 3 only. */
    @Test
    public void three_isFizz() {
        assertEquals("1,2,Fizz", FizzBuzz.play(3));
    }

    /** Class C: 5 is the smallest number divisible by 5 only. 4 shows that numbers continue after a Fizz. */
    @Test
    public void five_isBuzz() {
        assertEquals("1,2,Fizz,4,Buzz", FizzBuzz.play(5));
    }

    /**
     * Class D: 15 is the smallest number divisible by both 3 and 5, and it is the example given in
     * the assignment. It also covers further members of classes B (6, 9, 12) and C (10), so an
     * implementation that recognises only the numbers 3 and 5 themselves would fail here.
     */
    @Test
    public void fifteen_isFizzBuzz() {
        assertEquals("1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,11,Fizz,13,14,FizzBuzz", FizzBuzz.play(15));
    }

    /**
     * Invalid class "below 1", at its boundary: 0 is the closest invalid value to 1.
     * The assignment limits n to 1-100 but does not say what happens outside the range;
     * rejecting with IllegalArgumentException is our decision.
     */
    @Test(expected = IllegalArgumentException.class)
    public void zero_isRejected() {
        FizzBuzz.play(0);
    }

    /** Invalid class "above 100", at its boundary: 101 is the closest invalid value to 100. */
    @Test(expected = IllegalArgumentException.class)
    public void oneHundredAndOne_isRejected() {
        FizzBuzz.play(101);
    }

    /**
     * Upper boundary of the valid range: 100 is accepted and is the last item announced.
     * Added after the implementation was complete, as a boundary check: it passed immediately and
     * did not drive new code. The whole sequence is compared, one group of 15 numbers per line.
     */
    @Test
    public void oneHundred_isTheLastValidValue() {
        String expected =
                "1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,11,Fizz,13,14,FizzBuzz,"
                + "16,17,Fizz,19,Buzz,Fizz,22,23,Fizz,Buzz,26,Fizz,28,29,FizzBuzz,"
                + "31,32,Fizz,34,Buzz,Fizz,37,38,Fizz,Buzz,41,Fizz,43,44,FizzBuzz,"
                + "46,47,Fizz,49,Buzz,Fizz,52,53,Fizz,Buzz,56,Fizz,58,59,FizzBuzz,"
                + "61,62,Fizz,64,Buzz,Fizz,67,68,Fizz,Buzz,71,Fizz,73,74,FizzBuzz,"
                + "76,77,Fizz,79,Buzz,Fizz,82,83,Fizz,Buzz,86,Fizz,88,89,FizzBuzz,"
                + "91,92,Fizz,94,Buzz,Fizz,97,98,Fizz,Buzz";
        assertEquals(expected, FizzBuzz.play(100));
    }
}
