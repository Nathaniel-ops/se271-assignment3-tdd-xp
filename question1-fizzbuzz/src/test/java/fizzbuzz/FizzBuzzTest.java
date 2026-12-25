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
}
