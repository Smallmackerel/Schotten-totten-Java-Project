
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import controller.game.Game;
import controller.game.factory.GameFactory;
import controller.game.factory.GameMode;
import model.player.HumanPlayer;
import model.player.Player;
import model.player.PlayerSide;
import model.player.ai.RandomAIPlayer;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       SCHOTTEN TOTTEN");
        System.out.println("================================\n");

        // Select game mode
        GameMode gameMode = selectGameMode();

        // Select opponent type
        int opponentType = selectOpponentType();

        // Create players
        List<Player> players = createPlayers(opponentType);

        // Create and start the game
        Game game = GameFactory.createGame(gameMode, players);

        System.out.println("\nStarting game...\n");
        game.play();
    }

    private static GameMode selectGameMode() {

        System.out.println("Select game mode:");
        System.out.println("1. Classic");
        System.out.println("2. Tactic");
        System.out.println("3. Expert");

        int choice = readChoice(1, 3);

        switch (choice) {
            case 1:
                return GameMode.CLASSIC;
            case 2:
                return GameMode.TACTIC;
            case 3:
                return GameMode.EXPERT;
            default:
                throw new IllegalStateException("Invalid game mode.");
        }
    }

    private static int selectOpponentType() {

        System.out.println("\nChoose your opponent:");
        System.out.println("1. Human");
        System.out.println("2. Random AI");

        return readChoice(1, 2);
    }

    private static List<Player> createPlayers(int opponentType) {

        List<Player> players = new ArrayList<>();

        System.out.print("\nEnter your name: ");
        String humanName = scanner.nextLine().trim();

        if (humanName.isEmpty()) {
            humanName = "Player 1";
        }

        players.add(new HumanPlayer(humanName, PlayerSide.NORTH));

        if (opponentType == 1) {

            System.out.print("Enter opponent's name: ");
            String opponentName = scanner.nextLine().trim();

            if (opponentName.isEmpty()) {
                opponentName = "Player 2";
            }

            players.add(new HumanPlayer(opponentName, PlayerSide.SOUTH));

        } else {

            players.add(new RandomAIPlayer("Random AI", PlayerSide.SOUTH));
        }

        return players;
    }

    private static int readChoice(int min, int max) {

        while (true) {

            System.out.print("Your choice: ");

            String input = scanner.nextLine().trim();

            try {
                int choice = Integer.parseInt(input);

                if (choice >= min && choice <= max) {
                    return choice;
                }

            } catch (NumberFormatException ignored) {
                // Invalid input
            }

            System.out.println(
                "Invalid choice. Please enter a number between "
                + min + " and " + max + "."
            );
        }
    }
}
