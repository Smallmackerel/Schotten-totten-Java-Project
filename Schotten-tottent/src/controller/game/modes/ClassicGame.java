package controller.game.modes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import controller.communication.BoardState;
import controller.communication.Choice;
import controller.communication.DeckState;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.game.Game;
import controller.game.factory.GameMode;
import model.Battlefield;
import model.card.Card;
import model.card.clanCard.ClanCard;
import model.card.clanCard.Colors;
import model.deck.ClanDeck;
import model.player.Player;
import model.player.PlayerSide;
import view.GameDisplay;

public class ClassicGame extends Game{

    private static final int BATTLEFIELD_COUN = 9;
    private static final int INITIAL_HAND_SIZE = 6;
    private final ClanDeck clanDeck = new ClanDeck();

    public ClassicGame(List<Player> players) {
        super(GameMode.CLASSIC, players);

        // Initialize battlefields
        for (int i = 0; i < BATTLEFIELD_COUN; i++) {
            battlefields.add(new Battlefield());
        }

        // Deal initial cards
        for (Player player : players) {
            for (int i = 0; i < INITIAL_HAND_SIZE; i++) {
                player.addCard(clanDeck.drawCard());
            }
        }
    }

    public void play() {
        while(!isGameOver()){
            for (Player player : players) {
                Player playerAdverse = players.get(0) == player ? players.get(1) : players.get(0);

                GameMessage request = new GameMessage(
                    MessageType.REQUEST,
                    "Veuillez choisir la carte que vous souhaitez jouer.",
                    new BoardState(battlefields, getDecksState()),
                    GameDisplay.displayGame(battlefields, player, playerAdverse, getDecksState()), 
                    player.getCards(), 
                    getChoices(player)
                );

                PlayerResponse response = player.receive(request);

                if (response == null || response.getChoice() == null) {
                    throw new IllegalStateException(
                        "Réponse du joueur invalide."
                    );
                }

                Choice choice = response.getChoice();

                Card card = player.getCardById(choice.getId());

                if (card == null) {
                    throw new IllegalStateException(
                        "Carte introuvable dans la main du joueur."
                    );
                }
                
                player.removeCard(card);

                card.applyEffect(player, this);

                // Piocher une nouvelle carte si le paquet n'est pas vide
                Card drawnCard = clanDeck.drawCard();

                if (drawnCard != null) {
                    player.addCard(drawnCard);
                }

                verifyAllClaims();

                GameMessage.incrementWorkflowId();
            }
        }
    }

    public List<DeckState> getDecksState() {
        List<DeckState> decksState = new ArrayList<>();

        decksState.add(clanDeck.getDeckState());

        return decksState;
    }

    private List<Choice> getChoices(Player player) {
        List<Choice> choices = new ArrayList<>();
        int i = 1;
        for ( Card card : player.getCards()) {
            choices.add(new Choice(i++, card.toString(), card.getDescription(), true));
        }
        return choices;
    }

    private void verifyAllClaims() {

        for (Battlefield battlefield : battlefields) {
            verifyClaim(battlefield);
        }
    }

    private Player verifyClaim(Battlefield battlefield) {

        // Vérifier si la borne est déjà réclamée
        if (battlefield.getOwner() != null) {
            return null;
        }

        int maxCards = battlefield.getMaxCardsPerSide();

        List<Card> north = battlefield.getNorth();
        List<Card> south = battlefield.getSouth();

        boolean northFull = north.size() == maxCards;
        boolean southFull = south.size() == maxCards;

        // Aucun côté n'est complet
        if (!northFull && !southFull) {
            return null;
        }

        // Les deux côtés sont complets : réclamation normale
        if (northFull && southFull) {

            int[] northStrength = getFormationStrength(north);
            int[] southStrength = getFormationStrength(south);

            Player winner = null;

            if (northStrength[0] > southStrength[0]) {
                winner = getPlayerBySide(PlayerSide.NORTH);
            } else if (northStrength[0] < southStrength[0]) {
                winner = getPlayerBySide(PlayerSide.SOUTH);
            } else if (northStrength[1] > southStrength[1]) {
                winner = getPlayerBySide(PlayerSide.NORTH);
            } else if (northStrength[1] < southStrength[1]) {
                winner = getPlayerBySide(PlayerSide.SOUTH);
            } else {
                winner = battlefield.getFirstCompletedSide();
            }

            battlefield.setOwner(winner);
            return winner;
        }

        // Un seul côté est complet : réclamation anticipée
        return claimEarly(battlefield);
    }

    private Player getPlayerBySide(PlayerSide side) {
        for (Player player : players) {
            if (player.getSide() == side) {
                return player;
            }
        }
        return null;
    }

    private int[] getFormationStrength(List<Card> cards) {

        if (cards == null || cards.isEmpty()) {
            throw new IllegalArgumentException("La formation est vide.");
        }

        List<ClanCard> clanCards = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        int sum = 0;

        // Vérification des types et récupération des valeurs
        for (Card card : cards) {

            if (!(card instanceof ClanCard clanCard)) {
                throw new IllegalArgumentException(
                    "Une carte non ClanCard est présente en mode Classic."
                );
            }

            clanCards.add(clanCard);
            values.add(clanCard.getValue());
            sum += clanCard.getValue();
        }

        // Trier les valeurs dans l'ordre croissant
        Collections.sort(values);

        // Vérifier si toutes les cartes ont la même couleur
        boolean sameColor = true;
        Colors firstColor = clanCards.get(0).getColor();

        for (ClanCard card : clanCards) {
            if (card.getColor() != firstColor) {
                sameColor = false;
                break;
            }
        }

        // Vérifier si toutes les cartes ont la même valeur
        boolean sameValue = true;
        int firstValue = values.get(0);

        for (int value : values) {
            if (value != firstValue) {
                sameValue = false;
                break;
            }
        }

        // Vérifier si les valeurs sont consécutives
        boolean straight = true;

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) != values.get(i - 1) + 1) {
                straight = false;
                break;
            }
        }

        // Déterminer le rang de la formation
        int rank;

        if (sameColor && straight) {
            rank = 5; // Suite couleur
        } else if (sameValue) {
            rank = 4; // Brelan
        } else if (sameColor) {
            rank = 3; // Couleur
        } else if (straight) {
            rank = 2; // Suite
        } else {
            rank = 1; // Somme
        }

        return new int[]{rank, sum};
    }

    private Player claimEarly(Battlefield battlefield) {

        List<Card> north = battlefield.getNorth();
        List<Card> south = battlefield.getSouth();

        int maxCards = battlefield.getMaxCardsPerSide();

        Player claimant = null;
        List<Card> claimantCards;
        List<Card> opponentCards;

        // Déterminer quel côté a terminé sa formation
        if (north.size() == maxCards && south.size() < maxCards) {

            claimant = getPlayerBySide(PlayerSide.NORTH);
            claimantCards = north;
            opponentCards = south;

        } else if (south.size() == maxCards && north.size() < maxCards) {

            claimant = getPlayerBySide(PlayerSide.SOUTH);
            claimantCards = south;
            opponentCards = north;

        } else {
            return null;
        }

        int[] claimantStrength = getFormationStrength(claimantCards);

        List<ClanCard> unseenCards = getUnseenClanCards();

        boolean opponentCanBeat = canOpponentBeat(
            new ArrayList<>(opponentCards),
            unseenCards,
            maxCards - opponentCards.size(),
            0,
            claimantStrength
        );

        if (!opponentCanBeat) {
            battlefield.setOwner(claimant);
            return claimant;
        }

        return null;
    }

    private List<ClanCard> getUnseenClanCards() {

        Set<ClanCard> unavailableCards = new HashSet<>();

        // Cartes déjà placées sur toutes les bornes
        for (Battlefield battlefield : battlefields) {

            for (Card card : battlefield.getNorth()) {
                if (card instanceof ClanCard clanCard) {
                    unavailableCards.add(clanCard);
                }
            }

            for (Card card : battlefield.getSouth()) {
                if (card instanceof ClanCard clanCard) {
                    unavailableCards.add(clanCard);
                }
            }
        }

        List<ClanCard> unseenCards = new ArrayList<>();

        // Générer les 54 cartes possibles
        for (Colors color : Colors.values()) {
            for (int value = 1; value <= 9; value++) {

                ClanCard card = new ClanCard("", value, color);

                if (!unavailableCards.contains(card)) {
                    unseenCards.add(card);
                }
            }
        }

        return unseenCards;
    }

    
    private boolean canOpponentBeat(
        List<Card> opponentCards,
        List<ClanCard> unseenCards,
        int neededCards,
        int startIndex,
        int[] playerStrength
    ) {

        // L'adversaire a maintenant une formation complète
        if (neededCards == 0) {

            int[] opponentStrength = getFormationStrength(opponentCards);

            // Comparer les rangs
            if (opponentStrength[0] > playerStrength[0]) {
                return true;
            }

            if (opponentStrength[0] < playerStrength[0]) {
                return false;
            }

            // Comparer les sommes
            return opponentStrength[1] > playerStrength[1];
        }

        for (int i = startIndex; i <= unseenCards.size() - neededCards; i++) {

            opponentCards.add(unseenCards.get(i));

            if (canOpponentBeat(
                opponentCards,
                unseenCards,
                neededCards - 1,
                i + 1,
                playerStrength
            )) {
                opponentCards.remove(opponentCards.size() - 1);
                return true;
            }

            opponentCards.remove(opponentCards.size() - 1);
        }

        return false;
    }

    private boolean isGameOver() {
        for (Player player : players) {
            int claimedCount = 0;
            int consecutiveCount = 0;

            for (Battlefield battlefield : battlefields) {
                if (battlefield.getOwner() == player) {
                    claimedCount++;
                    consecutiveCount++;
                } else {
                    consecutiveCount = 0;
                }

                // Condition 1 : posséder 5 Battlefields
                if (claimedCount >= 5) {
                    System.out.println("Le joueur " + player.getName() + " a gagné !");
                    return true;
                }

                // Condition 2 : posséder 3 Battlefields consécutifs
                if (consecutiveCount >= 3) {
                    System.out.println("Le joueur " + player.getName() + " a gagné !");
                    return true;
                }
            }
        }

        return false;
    }

}
