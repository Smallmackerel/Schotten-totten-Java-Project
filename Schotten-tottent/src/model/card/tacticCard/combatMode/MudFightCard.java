package model.card.tacticCard.combatMode;

import java.util.ArrayList;
import java.util.List;

import controller.communication.BoardState;
import controller.communication.Choice;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.game.Game;
import model.battlefield.Battlefield;
import model.player.Player;
import view.GameDisplay;

public class MudFightCard extends CombatModeCard {

    public MudFightCard() {
        super(
            "Each player must play four cards on this battlefield instead of three.",
            "Mud Fight"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {

        Player opponent = game.getPlayers().get(0) == player ? game.getPlayers().get(1) : game.getPlayers().get(0);

        List<Choice> choices = new ArrayList<>();

        for (Battlefield battlefield : game.getBattlefields()) {

            boolean available = battlefield.getOwner() == null;

            choices.add(new Choice(
                battlefield.getId(),
                "Battlefield " + battlefield.getId(),
                "Apply Mud Fight to this battlefield.",
                available
            ));
        }

        GameMessage request = new GameMessage(
            MessageType.REQUEST,
            "Choose a battlefield for Mud Fight.",
            new BoardState(game.getBattlefields(), game.getDecksState()),
            GameDisplay.displayGame(
                game.getBattlefields(),
                player,
                opponent,
                game.getDecksState()
            ),
            player.getCards(),
            choices
        );

        PlayerResponse response = player.receive(request);

        if (response == null || response.getChoice() == null) {
            throw new IllegalStateException("Invalid player response.");
        }

        Choice choice = response.getChoice();

        if (!choice.isAvailable()) {
            throw new IllegalStateException("This battlefield cannot be selected.");
        }

        Battlefield selectedBattlefield = null;

        for (Battlefield battlefield : game.getBattlefields()) {
            if (battlefield.getId() == choice.getId()) {
                selectedBattlefield = battlefield;
                break;
            }
        }

        if (selectedBattlefield == null) {
            throw new IllegalStateException("Battlefield not found.");
        }

        selectedBattlefield.setMaxCardsPerSide(4);
        selectedBattlefield.addCardsOnBattlefield(this);
    }
}
