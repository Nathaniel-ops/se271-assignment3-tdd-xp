package fizzbuzz;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FizzBuzzTest {


    @Test
    public void one_isAnnouncedAsItself() {
        assertEquals("1", FizzBuzz.play(1));
    }

    @Test
    public void announcementsAreSeparatedByCommas() {
        assertEquals("1,2", FizzBuzz.play(2));
    }

    @Test
    public void three_isFizz() {
        assertEquals("1,2,Fizz", FizzBuzz.play(3));
    }

    @Test
    public void five_isBuzz() {
        assertEquals("1,2,Fizz,4,Buzz", FizzBuzz.play(5));
    }

    @Test
    public void fifteen_isFizzBuzz() {
        assertEquals("1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,11,Fizz,13,14,FizzBuzz", FizzBuzz.play(15));
    }

    @Test(expected = IllegalArgumentException.class)
    public void zero_isRejected() {
        FizzBuzz.play(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void oneHundredAndOne_isRejected() {
        FizzBuzz.play(101);
    }
}
