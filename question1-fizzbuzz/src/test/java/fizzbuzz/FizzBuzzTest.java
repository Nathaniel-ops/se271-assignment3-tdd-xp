package fizzbuzz;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FizzBuzzTest {


    @Test
    public void one_isAnnouncedAsItself() {
        assertEquals("1", FizzBuzz.play(1));
    }
}
