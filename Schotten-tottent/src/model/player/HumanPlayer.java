
package model.player;

import java.util.List;
import java.util.Scanner;

import controller.communication.Choice;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.communication.ResponseType;

public class HumanPlayer extends Player {

    protected static final Scanner scanner = new Scanner(System.in);
    private int workflowId = 0;

    public HumanPlayer(String name, PlayerSide side) {
        super(name, side);
    }

    @Override
    public PlayerResponse receive(GameMessage gameMessage) {

        // Check that the message is not null
        if (gameMessage == null) {
            throw new IllegalArgumentException("GameMessage cannot be null.");
        }

        if (gameMessage.getType() == MessageType.REQUEST) {

            if (workflowId != gameMessage.getWorkflowId()) {
                workflowId = gameMessage.getWorkflowId();
                System.out.println(gameMessage.getBoardDisplay());
            }

            System.out.println(gameMessage.getDescription());

            List<Choice> choices = gameMessage.getPossibleChoices();

            // Check that choices are available
            if (choices == null || choices.isEmpty()) {
                throw new IllegalStateException("No choices available.");
            }

            Choice choice = null;

            while (choice == null) {

                System.out.print("Your choice: ");

                // Check that the input is an integer
                if (!scanner.hasNextInt()) {
                    System.out.println("Please enter an integer.");
                    scanner.nextLine();
                    continue;
                }

                int id = scanner.nextInt();
                choice = findChoiceById(choices, id);
            }

            return new PlayerResponse(ResponseType.RESPONSE, choice);
        }

        else if (gameMessage.getType() == MessageType.UPDATE) {
            return null;
        }

        throw new IllegalArgumentException("Unknown message type.");
    }

    private Choice findChoiceById(List<Choice> choices, int id) {

        for (Choice choice : choices) {
            if (choice.getId() == id) {
                if (!choice.isAvailable()) {
                    System.out.println("This choice is not available. Try again.");
                    return null;
                }

                return choice;
            }
        }

        System.out.println("Invalid ID. Try again.");
        return null;
    }
}
