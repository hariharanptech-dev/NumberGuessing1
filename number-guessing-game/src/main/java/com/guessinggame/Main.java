package com.guessinggame;

import com.guessinggame.console.ConsoleGame;

/** Entry point for the desktop Swing application and the Docker-safe console mode. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        if (isConsoleMode(args)) {
            new ConsoleGame(System.in, System.out).run();
            return;
        }

        // Swing is loaded only for the normal desktop mode. Console mode does not
        // initialize AWT, which makes it suitable for headless Docker containers.
        javax.swing.SwingUtilities.invokeLater(() -> new com.guessinggame.ui.AppFrame().setVisible(true));
    }

    private static boolean isConsoleMode(String[] args) {
        for (String arg : args) {
            if ("--console".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) return true;
        }
        return "console".equalsIgnoreCase(System.getenv("NUMBER_GUESSING_MODE"));
    }
}
