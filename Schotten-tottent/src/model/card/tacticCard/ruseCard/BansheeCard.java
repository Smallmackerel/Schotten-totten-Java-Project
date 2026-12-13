package model.card.tacticCard.ruseCard;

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
import model.player.Player;
import model.player.PlayerSide;
import view.GameDisplay;

public class BansheeCard extends RuseCard {

    public BansheeCard() {
        super(
            "Discard one of your opponent's Clan cards from an unclaimed battlefield.",
            "Banshee"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {

        Player opponent = game.getPlayers().get(0) == player
                ? game.getPlayers().get(1)
                : game.getPlayers().get(0);

        PlayerSide opponentSide = opponent.getSide();

        // STEP 1: Choose a battlefield

        List<Choice> battlefieldChoices = new ArrayList<>();

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getOwner() != null) {
                continue;
            }

            List<Card> opponentCards = opponentSide == PlayerSide.NORTH
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

            boolean hasClanCard = false;

            for (Card card : opponentCards) {
                if (card instanceof ClanCard) {
                    hasClanCard = true;
                    break;
                }
            }

            if (hasClanCard) {
                battlefieldChoices.add(new Choice(
                    battlefield.getId(),
                    "Battlefield " + battlefield.getId(),
                    "Choose this battlefield.",
                    true
                ));
            }
        }

        GameMessage battlefieldRequest = new GameMessage(
            MessageType.REQUEST,
            "Choose a battlefield containing an opponent's Clan card.",
            new BoardState(game.getBattlefields(), game.getDecksState()),
            GameDisplay.displayGame(
                game.getBattlefields(), player, opponent, game.getDecksState()
            ),
            player.getCards(),
            battlefieldChoices
        );

        PlayerResponse battlefieldResponse = player.receive(battlefieldRequest);

        if (battlefieldResponse == null || battlefieldResponse.getChoice() == null) {
            throw new IllegalStateException("Invalid battlefield choice.");
        }

        int battlefieldId = battlefieldResponse.getChoice().getId();

        Battlefield selectedBattlefield = null;

        for (Battlefield battlefield : game.getBattlefields()) {
            if (battlefield.getId() == battlefieldId) {
                selectedBattlefield = battlefield;
                break;
            }
        }

        if (selectedBattlefield == null || selectedBattlefield.getOwner() != null) {
            throw new IllegalStateException("Invalid battlefield.");
        }

        // STEP 2: Choose a Clan card

        List<Card> opponentCards = opponentSide == PlayerSide.NORTH
                ? selectedBattlefield.getNorth()
                : selectedBattlefield.getSouth();

        List<Choice> cardChoices = new ArrayList<>();

        for (int i = 0; i < opponentCards.size(); i++) {

            Card card = opponentCards.get(i);

            if (card instanceof ClanCard) {
                cardChoices.add(new Choice(
                    i + 1,
                    card.toString(),
                    "Discard this Clan card.",
                    true
                ));
            }
        }

        GameMessage cardRequest = new GameMessage(
            MessageType.REQUEST,
            "Choose the Clan card you want to discard.",
            new BoardState(game.getBattlefields(), game.getDecksState()),
            GameDisplay.displayGame(
                game.getBattlefields(), player, opponent, game.getDecksState()
            ),
            player.getCards(),
            cardChoices
        );

        PlayerResponse cardResponse = player.receive(cardRequest);

        if (cardResponse == null || cardResponse.getChoice() == null) {
            throw new IllegalStateException("Invalid card choice.");
        }

        int cardIndex = cardResponse.getChoice().getId() - 1;

        if (cardIndex < 0 || cardIndex >= opponentCards.size()
                || !(opponentCards.get(cardIndex) instanceof ClanCard)) {
            throw new IllegalStateException("Invalid Clan card.");
        }

        // Remove the selected card
        opponentCards.remove(cardIndex);
    }

    @Override
    public boolean isPlayable(Player player, Game game) {

        PlayerSide opponentSide = player.getSide() == PlayerSide.NORTH
                ? PlayerSide.SOUTH
                : PlayerSide.NORTH;

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getOwner() != null) {
                continue;
            }

            List<Card> opponentCards;

            if (opponentSide == PlayerSide.NORTH) {
                opponentCards = battlefield.getNorth();
            } else {
                opponentCards = battlefield.getSouth();
            }

            for (Card card : opponentCards) {
                if (card instanceof ClanCard) {
                    return true;
                }
            }
        }

        return false;
    }
    
}
