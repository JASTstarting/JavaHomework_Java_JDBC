package javahomework.java.jdbc;

import java.util.Scanner;

public class IO {
    private static final Scanner scanner = new Scanner(System.in);

    public static String readln(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public static int readInt(String prompt) {
        return Integer.parseInt(readln(prompt));
    }

    public static double readDouble(String prompt) {
        return Double.parseDouble(readln(prompt));
    }
}