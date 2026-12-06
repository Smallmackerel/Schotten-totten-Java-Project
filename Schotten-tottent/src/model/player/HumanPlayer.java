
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

        // Vérifier que le message n'est pas null
        if (gameMessage == null) {
            throw new IllegalArgumentException("GameMessage ne peut pas être null.");
        }

        if (gameMessage.getType() == MessageType.REQUEST) {

            if (workflowId != gameMessage.getWorkflowId()) {
                workflowId = gameMessage.getWorkflowId();
                System.out.println(gameMessage.getBoardDisplay());
            }

            System.out.println(gameMessage.getDescription());

            List<Choice> choices = gameMessage.getPossibleChoices();

            // Vérifier que des choix sont disponibles
            if (choices == null || choices.isEmpty()) {
                throw new IllegalStateException("Aucun choix disponible.");
            }

            Choice choice = null;

            while (choice == null) {

                System.out.print("Votre choix : ");

                // Vérifier que la saisie est un entier
                if (!scanner.hasNextInt()) {
                    System.out.println("Veuillez saisir un nombre entier.");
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

        throw new IllegalArgumentException("Type de message inconnu.");
    }

    private Choice findChoiceById(List<Choice> choices, int id) {

        for (Choice choice : choices) {
            if (choice.getId() == id) {
                if (!choice.isAvailable()) {
                    System.out.println("Ce choix n'est pas disponible. Réessayez.");
                    return null;
                }

                return choice;
            }
        }

        System.out.println("Identifiant invalide. Réessayez.");
        return null;
    }
}
