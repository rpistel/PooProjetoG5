package org.example;

import exception.InvalidMoveException;
import model.Boss;
import model.Card;
import model.Difficulty;
import model.Element;
import model.GameState;
import model.Player;
import service.CombatService;
import service.DeckService;
import service.DiceService;
import service.GameEngine;
import service.ScoreService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== COMBO SHIFT ===");
        Difficulty difficulty = chooseDifficulty(scanner);
        if (difficulty == null) {
            System.out.println("No game started.");
            return;
        }

        Player player = new Player(100);
        int bossDamage = difficulty == Difficulty.HARD ? 22 : 16;
        Boss boss = new Boss(difficulty.getBossLife(), Element.WATER, bossDamage);
        GameState state = new GameState(player, boss, difficulty);
        GameEngine engine = new GameEngine(state, new DeckService(), new DiceService(),
                new CombatService(), new ScoreService());
        engine.startRound();

        while (!engine.checkEnd()) {
            printStatus(state, engine.getActionPoints());
            printMenu();
            if (!scanner.hasNextLine()) {
                System.out.println("\nInput ended before the game was complete.");
                return;
            }

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        printHand(state);
                        System.out.print("Card number: ");
                        Card card = readCard(scanner, state);
                        if (card != null) {
                            engine.playCard(card);
                            System.out.println(card + " added to the combo.");
                        }
                    }
                    case "2" -> {
                        printHand(state);
                        System.out.print("Card number: ");
                        Card card = readCard(scanner, state);
                        if (card != null) {
                            engine.discardCard(card);
                            System.out.println(card + " discarded.");
                        }
                    }
                    case "3" -> System.out.println("The boss takes " + engine.attack() + " damage!");
                    case "4" -> engine.endRound();
                    default -> System.out.println("Invalid choice.");
                }
            } catch (InvalidMoveException | NumberFormatException exception) {
                System.out.println("Move rejected: " + exception.getMessage());
            }
        }

        System.out.println("\n=== GAME OVER ===");
        if (state.getBoss().isAlive()) {
            System.out.println("The boss wins.");
        } else {
            System.out.println("You defeated the boss!");
        }
        ScoreService scoreService = new ScoreService();
        System.out.println("Score: " + scoreService.calculate(state));
        System.out.println("High score: " + scoreService.readHighScore());
    }

    private static Difficulty chooseDifficulty(Scanner scanner) {
        while (scanner.hasNextLine()) {
            System.out.println("Choose difficulty:");
            System.out.println("1 - Easy");
            System.out.println("2 - Medium");
            System.out.println("3 - Hard");
            System.out.print("Choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> { return Difficulty.EASY; }
                case "2" -> { return Difficulty.MEDIUM; }
                case "3" -> { return Difficulty.HARD; }
                default -> System.out.println("Invalid choice.");
            }
        }
        return null;
    }

    private static Card readCard(Scanner scanner, GameState state) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
        if (index < 0 || index >= state.getPlayer().getHand().size()) {
            System.out.println("Choose a card number from the displayed hand.");
            return null;
        }
        return state.getPlayer().getHand().get(index);
    }

    private static void printHand(GameState state) {
        System.out.println("Your hand:");
        for (int i = 0; i < state.getPlayer().getHand().size(); i++) {
            System.out.println((i + 1) + " - " + state.getPlayer().getHand().get(i));
        }
    }

    private static void printMenu() {
        System.out.println("1 - Play a card into the combo");
        System.out.println("2 - Discard a card and draw a replacement");
        System.out.println("3 - Attack with the combo (ends the round)");
        System.out.println("4 - End the round without attacking");
        System.out.print("Choice: ");
    }

    private static void printStatus(GameState state, int actionPoints) {
        System.out.println("\nRound " + state.getRound()
                + " | Actions " + actionPoints
                + " | Player " + state.getPlayer().getLife() + "/" + state.getPlayer().getLifeMax()
                + " | Boss " + state.getBoss().getLife() + "/" + state.getBoss().getLifeMax()
                + " (" + state.getBoss().getElement() + ")");
        System.out.println("Combo: " + state.getTable());
    }
}
