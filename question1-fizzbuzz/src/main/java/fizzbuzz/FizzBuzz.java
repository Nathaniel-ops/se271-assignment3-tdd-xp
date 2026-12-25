package fizzbuzz;

import java.util.StringJoiner;

/** The FizzBuzz game: announces the numbers 1 to n, with Fizz, Buzz or FizzBuzz where the rules apply. */
public class FizzBuzz {

    /**
     * @param n the last number to announce, 1 to 100 inclusive
     * @return the announcements from 1 to n, separated by commas, without spaces or a trailing comma
     * @throws IllegalArgumentException if n is outside the range
     */
    public static String play(int n) {
        if (n < 1 || n > 100) {
            throw new IllegalArgumentException("n must be between 1 and 100, but was " + n);
        }
        StringJoiner announcements = new StringJoiner(",");
        for (int i = 1; i <= n; i++) {
            announcements.add(announce(i));
        }
        return announcements.toString();
    }

    private static String announce(int number) {
        if (number % 3 == 0 && number % 5 == 0) {
            return "FizzBuzz";
        }
        if (number % 3 == 0) {
            return "Fizz";
        }
        if (number % 5 == 0) {
            return "Buzz";
        }
        return String.valueOf(number);
    }
}
