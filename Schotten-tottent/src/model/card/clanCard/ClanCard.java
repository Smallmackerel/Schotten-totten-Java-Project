package model.card.clanCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import controller.communication.BoardState;
import controller.communication.Choice;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.game.Game;
import model.battlefield.Battlefield;
import model.card.Card;
import model.player.Player;
import model.player.PlayerSide;
import view.GameDisplay;

public class ClanCard extends Card {

    private int value;
    private Colors color;

    public ClanCard(String description, int value, Colors color) {
        super(description);
        this.value = value;
        this.color = color;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public Colors getColor() {
        return color;
    }

    public void setColor(Colors color) {
        this.color = color;
    }

    public String toString() {
        return color + " " + value;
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

        List<Player> players = game.getPlayers();
        Player opponent = players.get(0) == player ? players.get(1) : players.get(0);
        
        GameMessage request = new GameMessage(
            MessageType.REQUEST,
            "Please choose the battlefield where you want to place the card.",
            new BoardState(game.getBattlefields(), game.getDecksState()),
            GameDisplay.displayGame(game.getBattlefields(), player, opponent, game.getDecksState()), 
            player.getCards(),
            getChoices(game.getBattlefields(), player)
        );

        PlayerResponse response = player.receive(request);
        if (response == null || response.getChoice() == null) {
            throw new IllegalStateException("Invalid battlefield choice.");
        }

        Choice choice = response.getChoice();
        if (!choice.isAvailable()) {
            throw new IllegalStateException("This battlefield is full.");
        }

        Battlefield battlefield = game.getBattlefields().get(choice.getId()-1);
        battlefield.addCard(this, player);
    }


    private List<Choice> getChoices(List<Battlefield> battlefields, Player player) {
        PlayerSide side = player.getSide();
        List<Choice> choices = new ArrayList<>();

        for (Battlefield battlefield : battlefields) {
            boolean available;

            if (side == PlayerSide.NORTH) available = battlefield.getNorth().size() < battlefield.getMaxCardsPerSide();
            else available = battlefield.getSouth().size() < battlefield.getMaxCardsPerSide();
            
            choices.add(new Choice(
                battlefield.getId(),
                "Battlefield " + battlefield.getId(),
                "Place a card on battlefield " + battlefield.getId(),
                available
            ));
        }

        return choices;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ClanCard other)) {
            return false;
        }

        return this.value == other.value && this.color == other.color;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, color);
    }
}
