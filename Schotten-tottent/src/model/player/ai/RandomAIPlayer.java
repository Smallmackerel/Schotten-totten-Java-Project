package model.player.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import controller.communication.Choice;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.communication.ResponseType;
import model.player.Player;
import model.player.PlayerSide;

public class RandomAIPlayer extends Player {

    private static final Random random = new Random();

    public RandomAIPlayer(String name, PlayerSide side) {
        super(name, side);
    }

    @Override
    public PlayerResponse receive(GameMessage gameMessage) {

        if (gameMessage == null) {
            throw new IllegalArgumentException("GameMessage cannot be null.");
        }

        if (gameMessage.getType() == MessageType.REQUEST) {

            List<Choice> choices = gameMessage.getPossibleChoices();

            if (choices == null || choices.isEmpty()) {
                throw new IllegalStateException("No choices available.");
            }

            List<Choice> availableChoices = new ArrayList<>();

            for (Choice choice : choices) {
                if (choice.isAvailable()) {
                    availableChoices.add(choice);
                }
            }

            if (availableChoices.isEmpty()) {
                throw new IllegalStateException("No available choices.");
            }

            int randomIndex = random.nextInt(availableChoices.size());
            Choice selectedChoice = availableChoices.get(randomIndex);

            return new PlayerResponse(ResponseType.RESPONSE, selectedChoice);
        }

        else if (gameMessage.getType() == MessageType.UPDATE) {
            return null;
        }

        throw new IllegalArgumentException("Unknown message type.");
    }
}