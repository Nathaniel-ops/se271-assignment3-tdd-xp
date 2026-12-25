package fizzbuzz;

public class FizzBuzz {

    public static String play(int n) {
        String result = "1";
        for (int i = 2; i <= n; i++) {
            result += "," + i;
        }
        return result;
    }
}
