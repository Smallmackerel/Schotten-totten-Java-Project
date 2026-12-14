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
import model.card.tacticCard.TacticCard;
import model.player.Player;
import model.player.PlayerSide;
import view.GameDisplay;

public class StrategistCard extends RuseCard {

    public StrategistCard() {
        super(
            "Move one of your Clan cards from an unclaimed battlefield to another unclaimed battlefield, or discard it.",
            "Strategist"
        );
    }

    
    @Override
    public void applyEffect(Player player, Game game) {

        Player opponent = game.getPlayers().get(0) == player
                ? game.getPlayers().get(1)
                : game.getPlayers().get(0);

        // STEP 1: Choose the source battlefield

        List<Choice> battlefieldChoices = new ArrayList<>();

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getOwner() != null) {
                continue;
            }

            List<Card> playerCards = player.getSide() == PlayerSide.NORTH
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

            boolean hasEligibleCard = false;

            for (Card card : playerCards) {
                if (card instanceof ClanCard || card instanceof TacticCard) {
                    hasEligibleCard = true;
                    break;
                }
            }

            if (hasEligibleCard) {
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
            "Choose a battlefield containing one of your Clan or Tactic cards.",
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

        Battlefield source = null;

        for (Battlefield battlefield : game.getBattlefields()) {
            if (battlefield.getId() == battlefieldId
                    && battlefield.getOwner() == null) {
                source = battlefield;
                break;
            }
        }

        if (source == null) {
            throw new IllegalStateException("Invalid source battlefield.");
        }

        // STEP 2: Choose the card to move

        List<Card> sourceCards = player.getSide() == PlayerSide.NORTH
                ? source.getNorth()
                : source.getSouth();

        List<Choice> cardChoices = new ArrayList<>();

        for (int i = 0; i < sourceCards.size(); i++) {

            Card card = sourceCards.get(i);

            if (card instanceof ClanCard || card instanceof TacticCard) {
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
            "Choose the card you want to move or discard.",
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

        if (cardIndex < 0 || cardIndex >= sourceCards.size()) {
            throw new IllegalStateException("Invalid card index.");
        }

        Card selectedCard = sourceCards.get(cardIndex);

        if (!(selectedCard instanceof ClanCard)
                && !(selectedCard instanceof TacticCard)) {
            throw new IllegalStateException("Invalid card type.");
        }

        // STEP 3: Choose a destination or discard

        List<Choice> destinationChoices = new ArrayList<>();

        destinationChoices.add(new Choice(
            -1,
            "Discard",
            "Discard the selected card.",
            true
        ));

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield == source || battlefield.getOwner() != null) {
                continue;
            }

            List<Card> destinationCards = player.getSide() == PlayerSide.NORTH
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

            if (destinationCards.size() < battlefield.getMaxCardsPerSide()) {
                destinationChoices.add(new Choice(
                    battlefield.getId(),
                    "Battlefield " + battlefield.getId(),
                    "Move the selected card to this battlefield.",
                    true
                ));
            }
        }

        GameMessage destinationRequest = new GameMessage(
            MessageType.REQUEST,
            "Choose another battlefield or enter -1 to discard the card.",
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

        // STEP 4: Remove the card from its source

        sourceCards.remove(cardIndex);

        // STEP 5: Discard or move the card

        if (destinationId == -1) {
            return;
        }

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getId() == destinationId
                    && battlefield.getOwner() == null
                    && battlefield != source) {

                if (!battlefield.addCard(selectedCard, player)) {
                    throw new IllegalStateException("Unable to move the card.");
                }

                return;
            }
        }

        throw new IllegalStateException("Invalid destination battlefield.");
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

            if (!playerCards.isEmpty()) {
                return true;
            }
        }

        return false;
    }
    
}
