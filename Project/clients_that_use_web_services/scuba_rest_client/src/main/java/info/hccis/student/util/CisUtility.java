package info.hccis.student.util;

import java.util.Scanner;

/**
 * Console input methods for the client.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class CisUtility {

    private static final Scanner input = new Scanner(System.in);

    /**
     * Get a String from the user.
     *
     * @param prompt Prompt for the user
     * @return The text entered
     */
    public static String getInputString(String prompt) {
        System.out.print(prompt + " --> ");
        return input.nextLine().trim();
    }

    /**
     * Keep asking until the user enters a whole number.
     *
     * @param prompt Prompt for the user
     * @return The number entered
     */
    public static int getInputInt(String prompt) {
        while (true) {
            String entered = getInputString(prompt);
            try {
                return Integer.parseInt(entered);
            } catch (NumberFormatException e) {
                System.out.println("'" + entered + "' is not a valid whole number.");
            }
        }
    }

    /**
     * Keep asking until the user enters a number.  The range is not checked here
     * so the REST service validation can be demonstrated (400 Bad Request).
     *
     * @param prompt Prompt for the user
     * @return The number entered
     */
    public static double getInputDouble(String prompt) {
        while (true) {
            String entered = getInputString(prompt);
            try {
                return Double.parseDouble(entered);
            } catch (NumberFormatException e) {
                System.out.println("'" + entered + "' is not a valid number.");
            }
        }
    }

    /**
     * Get a String and keep the current value when the user just presses enter.
     *
     * @param prompt Prompt for the user
     * @param current The current value
     * @return The new value or the current value
     */
    public static String getInputString(String prompt, String current) {
        String entered = getInputString(prompt + " [" + current + "]");
        return entered.isEmpty() ? current : entered;
    }

    /**
     * Get a number and keep the current value when the user just presses enter.
     *
     * @param prompt Prompt for the user
     * @param current The current value
     * @return The new value or the current value
     */
    public static double getInputDouble(String prompt, Double current) {
        while (true) {
            String entered = getInputString(prompt + " [" + current + "]");
            if (entered.isEmpty() && current != null) {
                return current;
            }
            try {
                return Double.parseDouble(entered);
            } catch (NumberFormatException e) {
                System.out.println("'" + entered + "' is not a valid number.");
            }
        }
    }
}
