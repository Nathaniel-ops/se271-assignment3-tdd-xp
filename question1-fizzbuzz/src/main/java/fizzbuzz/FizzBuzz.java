package fizzbuzz;

import java.util.StringJoiner;

public class FizzBuzz {

    public static String play(int n) {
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
