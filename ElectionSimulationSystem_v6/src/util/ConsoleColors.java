package util;

/**
 * Central place for ANSI color codes used to make console output
 * easier to read: green for success, red for errors, yellow for
 * warnings/prompts, cyan for headers/menus.
 *
 * Works in most terminals (Linux/Mac terminal, Git Bash, IntelliJ/Eclipse
 * console, VS Code terminal). On very old Windows CMD without ANSI support,
 * the codes may show as raw text instead of color.
 */
public class ConsoleColors {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";

    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    private ConsoleColors() {
        // utility class, no instances
    }

    public static String success(String text) {
        return GREEN + text + RESET;
    }

    public static String error(String text) {
        return RED + text + RESET;
    }

    public static String warning(String text) {
        return YELLOW + text + RESET;
    }

    public static String header(String text) {
        return BOLD + CYAN + text + RESET;
    }

    public static String info(String text) {
        return BLUE + text + RESET;
    }

    public static String prompt(String text) {
        return PURPLE + text + RESET;
    }
}
