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

public class TraitorCard extends RuseCard {

    public TraitorCard() {
        super(
            "Take one of your opponent's Clan cards from an unclaimed battlefield and place it on one of your unclaimed battlefields.",
            "Traitor"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {

        Player opponent = game.getPlayers().get(0) == player ? game.getPlayers().get(1) : game.getPlayers().get(0);

        PlayerSide opponentSide = opponent.getSide();

        // STEP 1: Choose the source battlefield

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

        int sourceId = battlefieldResponse.getChoice().getId();

        Battlefield source = null;

        for (Battlefield battlefield : game.getBattlefields()) {
            if (battlefield.getId() == sourceId
                    && battlefield.getOwner() == null) {
                source = battlefield;
                break;
            }
        }

        if (source == null) {
            throw new IllegalStateException("Invalid source battlefield.");
        }

        // STEP 2: Choose the opponent's Clan card

        List<Card> opponentCards = opponentSide == PlayerSide.NORTH
                ? source.getNorth()
                : source.getSouth();

        List<Choice> cardChoices = new ArrayList<>();

        for (int i = 0; i < opponentCards.size(); i++) {

            Card card = opponentCards.get(i);

            if (card instanceof ClanCard) {
                cardChoices.add(new Choice(
                    i + 1,
                    card.toString(),
                    card.getDescription(),
                    true
                ));
            }
        }

        GameMessage cardRequest = new GameMessage(
            MessageType.REQUEST,
            "Choose the opponent's Clan card you want to take.",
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

        Card selectedCard = opponentCards.get(cardIndex);

        // STEP 3: Choose the destination battlefield

        List<Choice> destinationChoices = new ArrayList<>();

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield == source || battlefield.getOwner() != null) {
                continue;
            }

            List<Card> playerCards = player.getSide() == PlayerSide.NORTH
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

            if (playerCards.size() < battlefield.getMaxCardsPerSide()) {
                destinationChoices.add(new Choice(
                    battlefield.getId(),
                    "Battlefield " + battlefield.getId(),
                    "Place the captured Clan card here.",
                    true
                ));
            }
        }

        GameMessage destinationRequest = new GameMessage(
            MessageType.REQUEST,
            "Choose another unclaimed battlefield to place the Clan card.",
            new BoardState(game.getBattlefields(), game.getDecksState()),
            GameDisplay.displayGame(
                game.getBattlefields(), player, opponent, game.getDecksState()
            ),
            player.getCards(),
            destinationChoices
        );

        PlayerResponse destinationResponse = player.receive(destinationRequest);

        if (destinationResponse == null || destinationResponse.getChoice() == null) {
            throw new IllegalStateException("Invalid destination choice.");
        }

        int destinationId = destinationResponse.getChoice().getId();

        Battlefield destination = null;

        for (Battlefield battlefield : game.getBattlefields()) {
            if (battlefield.getId() == destinationId
                    && battlefield.getOwner() == null
                    && battlefield != source) {
                destination = battlefield;
                break;
            }
        }

        if (destination == null) {
            throw new IllegalStateException("Invalid destination battlefield.");
        }

        // STEP 4: Move the card

        List<Card> playerCards = player.getSide() == PlayerSide.NORTH
                ? destination.getNorth()
                : destination.getSouth();

        if (playerCards.size() >= destination.getMaxCardsPerSide()) {
            throw new IllegalStateException("Destination battlefield is full.");
        }

        opponentCards.remove(cardIndex);

        if (!destination.addCard(selectedCard, player)) {
            opponentCards.add(cardIndex, selectedCard);
            throw new IllegalStateException("Unable to move the Clan card.");
        }
    }


    @Override
    public boolean isPlayable(Player player, Game game) {

        for (Battlefield source : game.getBattlefields()) {

            if (source.getOwner() != null) {
                continue;
            }

            List<Card> opponentCards;

            if (player.getSide() == PlayerSide.NORTH) {
                opponentCards = source.getSouth();
            } else {
                opponentCards = source.getNorth();
            }

            boolean hasClanCard = false;

            for (Card card : opponentCards) {
                if (card instanceof ClanCard) {
                    hasClanCard = true;
                    break;
                }
            }

            if (!hasClanCard) {
                continue;
            }

            for (Battlefield destination : game.getBattlefields()) {

                if (destination == source || destination.getOwner() != null) {
                    continue;
                }

                List<Card> playerCards;

                if (player.getSide() == PlayerSide.NORTH) {
                    playerCards = destination.getNorth();
                } else {
                    playerCards = destination.getSouth();
                }

                if (playerCards.size() < destination.getMaxCardsPerSide()) {
                    return true;
                }
            }
        }

        return false;
    }
    
}
