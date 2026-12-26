package com.guessinggame.console;

import com.guessinggame.logic.GameEngine;
import com.guessinggame.model.Difficulty;
import com.guessinggame.model.GuessResult;
import com.guessinggame.util.InputValidator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Terminal version of the game. This class deliberately has no Swing or AWT
 * dependency so it can run interactively in a headless Docker container.
 */
public final class ConsoleGame {
    private final BufferedReader input;
    private final PrintStream output;
    private final GameEngine engine;

    public ConsoleGame(InputStream input, PrintStream output) {
        this(new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8)), output, new GameEngine());
    }

    ConsoleGame(BufferedReader input, PrintStream output, GameEngine engine) {
        this.input = input;
        this.output = output;
        this.engine = engine;
    }

    /** Runs rounds until the player chooses to exit or the input stream closes. */
    public void run() {
        output.println("=== Number Guessing Game (Console Mode) ===");
        output.println("Enter q at any prompt to quit.");

        while (true) {
            Difficulty difficulty = chooseDifficulty();
            if (difficulty == null) return;
            engine.start(difficulty);
            if (!playRound()) return;

            output.print("Play again? (y/n): ");
            String answer = readLine();
            if (answer == null || !answer.trim().equalsIgnoreCase("y")) return;
        }
    }

    private Difficulty chooseDifficulty() {
        while (true) {
            output.println();
            output.println("Choose difficulty:");
            for (int i = 0; i < Difficulty.values().length; i++) {
                Difficulty d = Difficulty.values()[i];
                output.printf("%d) %s (%d-%d, %d attempts)%n", i + 1, d.getLabel(), d.getMin(), d.getMax(), d.getMaxAttempts());
            }
            output.print("Selection [2]: ");
            String choice = readLine();
            if (choice == null || choice.trim().equalsIgnoreCase("q")) return null;
            if (choice.isBlank()) return Difficulty.MEDIUM;
            try {
                int selected = Integer.parseInt(choice.trim());
                if (selected >= 1 && selected <= Difficulty.values().length) return Difficulty.values()[selected - 1];
            } catch (NumberFormatException ignored) {
                // Fall through to the friendly validation message.
            }
            output.println("Please enter 1, 2, or 3.");
        }
    }

    private boolean playRound() {
        output.printf("%n%s mode: guess a number from %d to %d.%n", engine.getDifficulty().getLabel(), engine.getMin(), engine.getMax());
        while (!engine.isOver()) {
            output.printf("Guess (%d attempts left): ", engine.attemptsLeft());
            String raw = readLine();
            if (raw == null || raw.trim().equalsIgnoreCase("q")) return false;

            InputValidator.Result validation = InputValidator.validate(raw, engine.getMin(), engine.getMax());
            if (!validation.ok()) {
                output.println("Invalid guess: " + validation.message());
                continue;
            }

            int guess = validation.value();
            if (engine.alreadyGuessed(guess)) {
                output.println("You already tried " + guess + ". Try a different number.");
                continue;
            }

            GuessResult result = engine.guess(guess);
            switch (result) {
                case TOO_HIGH -> output.println("Too high. Go lower. " + engine.temperature(guess));
                case TOO_LOW -> output.println("Too low. Go higher. " + engine.temperature(guess));
                case CORRECT -> output.println("Correct! You found the number in " + engine.attemptsUsed()
                    + (engine.attemptsUsed() == 1 ? " attempt." : " attempts."));
            }
        }

        if (engine.isLost()) output.println("Game over. The number was " + engine.getSecret() + ".");
        return true;
    }

    private String readLine() {
        try {
            return input.readLine();
        } catch (IOException e) {
            output.println("Unable to read input: " + e.getMessage());
            return null;
        }
    }
}
