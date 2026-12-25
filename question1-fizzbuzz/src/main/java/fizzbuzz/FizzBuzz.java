package fizzbuzz;

public class FizzBuzz {

    public static String play(int n) {
        String result = "1";
        for (int i = 2; i <= n; i++) {
            if (i % 3 == 0) {
                result += ",Fizz";
            } else if (i % 5 == 0) {
                result += ",Buzz";
            } else {
                result += "," + i;
            }
        }
        return result;
    }
}
