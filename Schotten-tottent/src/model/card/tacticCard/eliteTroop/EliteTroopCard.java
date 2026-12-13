package model.card.tacticCard.eliteTroop;

import java.util.ArrayList;
import java.util.List;

import controller.communication.BoardState;
import controller.communication.Choice;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.game.Game;
import model.battlefield.Battlefield;
import model.card.Card;
import model.card.clanCard.ClanCard;
import model.card.tacticCard.TacticCard;
import model.player.Player;
import model.player.PlayerSide;
import view.GameDisplay;

public abstract class EliteTroopCard extends TacticCard {

    public EliteTroopCard(String description, String name) {
        super(description, name);
    }

    @Override
    public boolean isPlayable(Player player, Game game) {

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getOwner() != null) {
                continue;
            }

            List<Card> playerCards;

            if (player.getSide() == PlayerSide.NORTH) {
                playerCards = battlefield.getNorth();
            } else {
                playerCards = battlefield.getSouth();
            }

            if (playerCards.size() < battlefield.getMaxCardsPerSide()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void applyEffect(Player player, Game game) {

        Player opponent = game.getPlayers().get(0) == player ? game.getPlayers().get(1) : game.getPlayers().get(0);

        // STEP 1: Choose a battlefield

        List<Choice> choices = new ArrayList<>();

        for (Battlefield battlefield : game.getBattlefields()) {

            List<Card> playerCards = player.getSide() == PlayerSide.NORTH
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

            boolean available = battlefield.getOwner() == null
                    && playerCards.size() < battlefield.getMaxCardsPerSide();

            choices.add(new Choice(
                battlefield.getId(),
                "Battlefield " + battlefield.getId(),
                "Place " + getName() + " on this battlefield.",
                available
            ));
        }

        GameMessage request = new GameMessage(
            MessageType.REQUEST,
            "Choose the battlefield where you want to place " + getName() + ".",
            new BoardState(game.getBattlefields(), game.getDecksState()),
            GameDisplay.displayGame(
                game.getBattlefields(), player, opponent, game.getDecksState()
            ),
            player.getCards(),
            choices
        );

        PlayerResponse response = player.receive(request);

        if (response == null || response.getChoice() == null) {
            throw new IllegalStateException("Invalid battlefield choice.");
        }

        Choice choice = response.getChoice();

        if (!choice.isAvailable()) {
            throw new IllegalStateException("This battlefield is not available.");
        }

        // STEP 2: Find the selected battlefield

        Battlefield selectedBattlefield = null;

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getId() == choice.getId()
                    && battlefield.getOwner() == null) {

                selectedBattlefield = battlefield;
                break;
            }
        }

        if (selectedBattlefield == null) {
            throw new IllegalStateException("Battlefield not found.");
        }

        // STEP 3: Place the card

        if (!selectedBattlefield.addCard(this, player)) {
            throw new IllegalStateException("Unable to place the card.");
        }
    }
    
    public abstract List<ClanCard> getPossibleClanCards();
}
