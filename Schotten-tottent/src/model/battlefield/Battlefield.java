package model.battlefield;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import model.card.Card;
import model.card.clanCard.ClanCard;
import model.card.clanCard.Colors;
import model.card.tacticCard.TacticCard;
import model.card.tacticCard.eliteTroop.EliteTroopCard;
import model.player.Player;
import model.player.PlayerSide;

public class Battlefield {

    private static int counter = 0;

    private final int id;
    private List<Card> north = new ArrayList<>();
    private List<Card> south = new ArrayList<>();

    private List<TacticCard> cardsOnBattlefield = new ArrayList<>();

    private int maxCardsPerSide = 3;
    private List<FormationType> formationRanking = new ArrayList<>(
        Arrays.asList(
            FormationType.STRAIGHT_FLUSH,
            FormationType.THREE_OF_A_KIND,
            FormationType.FLUSH,
            FormationType.STRAIGHT,
            FormationType.SUM
        )
    );


    private Player owner;
    private Player firstCompletedSide;

    public Battlefield(){
        this.id = ++counter; 
    }

    public int getId() {
        return id;
    }

    public List<Card> getNorth() {
        return north;
    }

    public List<Card> getSouth() {
        return south;
    }

    public List<TacticCard> getCardsOnBattlefield() {
        return cardsOnBattlefield;
    }

    public void addCardsOnBattlefield(TacticCard card) {
        cardsOnBattlefield.add(card);
    }

    public Player getOwner() {
        return owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
    }

    public int getMaxCardsPerSide() {
        return maxCardsPerSide;
    }

    public void setMaxCardsPerSide(int maxCardsPerSide) {
        this.maxCardsPerSide = maxCardsPerSide;
    }

    public List<FormationType> getFormationRanking() {
        return formationRanking;
    }

    public void setFormationRanking(List<FormationType> formationRanking) {
        this.formationRanking = new ArrayList<>(formationRanking);
    }

    public boolean addCard(Card card, Player player) {

        PlayerSide side = player.getSide();

        List<Card> cards;

        if (side == PlayerSide.NORTH) {
            cards = north;
        } else if (side == PlayerSide.SOUTH) {
            cards = south;
        } else {
            return false;
        }

        if (cards.size() >= maxCardsPerSide) {
            return false;
        }

        cards.add(card);

        // Record the first player to complete their formation
        if (cards.size() == maxCardsPerSide) {
            setFirstCompletedSide(player);
        }

        return true;
    }

    public void setFirstCompletedSide(Player player) {
        if (this.firstCompletedSide == null) {
            this.firstCompletedSide = player;
        }
    }

    public Player getFirstCompletedSide() {
        return firstCompletedSide;
    }

    public FormationStrength getFormationStrength(PlayerSide side) {

        List<Card> cards;

        if (side == PlayerSide.NORTH) {
            cards = north;
        } else {
            cards = south;
        }

        return calculateBestFormation(cards);
    }

    private FormationStrength calculateBestFormation(List<Card> cards) {

        List<List<ClanCard>> combinations =
                generateCombinations(cards, 0, new ArrayList<>());

        FormationStrength bestFormation = null;

        for (List<ClanCard> combination : combinations) {

            FormationType type = getFormationType(combination);
            int sum = getSum(combination);

            FormationStrength currentFormation =
                    new FormationStrength(type, sum, combination);

            if (bestFormation == null ||
                    compareFormationStrength(currentFormation, bestFormation) > 0) {

                bestFormation = currentFormation;
            }
        }

        return bestFormation;
    }

    private List<List<ClanCard>> generateCombinations(
            List<Card> cards,
            int index,
            List<ClanCard> currentCombination) {

        List<List<ClanCard>> combinations = new ArrayList<>();

        if (index == cards.size()) {
            combinations.add(new ArrayList<>(currentCombination));
            return combinations;
        }

        Card card = cards.get(index);

        // Carte Clan normale
        if (card instanceof ClanCard) {

            currentCombination.add((ClanCard) card);

            combinations.addAll(
                    generateCombinations(cards, index + 1, currentCombination)
            );

            currentCombination.remove(currentCombination.size() - 1);
        }

        // Carte Elite Troop
        else if (card instanceof EliteTroopCard) {

            EliteTroopCard eliteCard = (EliteTroopCard) card;

            for (ClanCard possibleCard : eliteCard.getPossibleClanCards()) {

                currentCombination.add(possibleCard);

                combinations.addAll(
                        generateCombinations(cards, index + 1, currentCombination)
                );

                currentCombination.remove(currentCombination.size() - 1);
            }
        }

        return combinations;
    }

    private FormationType getFormationType(List<ClanCard> cards) {

        for (FormationType type : formationRanking) {

            if (type == FormationType.STRAIGHT_FLUSH
                    && isStraightFlush(cards)) {
                return type;
            }

            if (type == FormationType.THREE_OF_A_KIND
                    && areAllCardsSameValue(cards)) {
                return type;
            }

            if (type == FormationType.FLUSH
                    && isFlush(cards)) {
                return type;
            }

            if (type == FormationType.STRAIGHT
                    && isStraight(cards)) {
                return type;
            }

            if (type == FormationType.SUM) {
                return type;
            }
        }

        return FormationType.SUM;
    }

    private boolean isFlush(List<ClanCard> cards) {

        Colors color = cards.get(0).getColor();

        for (ClanCard card : cards) {
            if (card.getColor() != color) {
                return false;
            }
        }

        return true;
    }

    private boolean areAllCardsSameValue(List<ClanCard> cards) {

        if (cards.isEmpty()) {
            return false;
        }

        int value = cards.get(0).getValue();

        for (ClanCard card : cards) {
            if (card.getValue() != value) {
                return false;
            }
        }

        return true;
    }

    private boolean isStraight(List<ClanCard> cards) {

        List<Integer> values = new ArrayList<>();

        for (ClanCard card : cards) {
            values.add(card.getValue());
        }

        values.sort(null);

        for (int i = 1; i < values.size(); i++) {

            if (values.get(i) != values.get(i - 1) + 1) {
                return false;
            }
        }

        return true;
    }

    private boolean isStraightFlush(List<ClanCard> cards) {

        return isFlush(cards) && isStraight(cards);
    }

    private int getSum(List<ClanCard> cards) {

        int sum = 0;

        for (ClanCard card : cards) {
            sum += card.getValue();
        }

        return sum;
    }

    private int compareFormationStrength(
            FormationStrength formation1,
            FormationStrength formation2) {

        int rank1 = formationRanking.indexOf(formation1.getType());
        int rank2 = formationRanking.indexOf(formation2.getType());

        if (rank1 != rank2) {
            return Integer.compare(rank2, rank1);
        }

        return Integer.compare(
                formation1.getSum(),
                formation2.getSum()
        );
    }

    public Player determineWinner(Player player1, Player player2) {

        FormationStrength northStrength =
                getFormationStrength(PlayerSide.NORTH);

        FormationStrength southStrength =
                getFormationStrength(PlayerSide.SOUTH);

        int result = compareFormationStrength(northStrength, southStrength);

        if (result > 0) {
            return player1.getSide() == PlayerSide.NORTH ? player1 : player2;
        }

        if (result < 0) {
            return player1.getSide() == PlayerSide.SOUTH ? player1 : player2;
        }

        // Égalité : le premier joueur à avoir complété sa formation gagne.
        return firstCompletedSide;
    }

    public Player determineEarlyWinner(
            Player claimant,
            List<Card> availableCards) {

        if (claimant == null || availableCards == null) {
            return null;
        }

        List<Card> claimantCards =
            claimant.getSide() == PlayerSide.NORTH ? north : south;

        if (claimantCards.size() != maxCardsPerSide) {
            return null;
        }

        FormationStrength claimantStrength =
            getFormationStrength(claimant.getSide());

        PlayerSide opponentSide =
            claimant.getSide() == PlayerSide.NORTH
                ? PlayerSide.SOUTH
                : PlayerSide.NORTH;

        List<Card> opponentCards =
            opponentSide == PlayerSide.NORTH ? north : south;

        int missingCards =
            maxCardsPerSide - opponentCards.size();

        boolean opponentCanWin = canOpponentBeat(
            new ArrayList<>(opponentCards),
            availableCards,
            missingCards,
            0,
            claimantStrength
        );

        if (!opponentCanWin) {
            return claimant;
        }

        return null;
    }

    private boolean canOpponentBeat(
            List<Card> opponentCards,
            List<Card> availableCards,
            int missingCards,
            int startIndex,
            FormationStrength claimantStrength) {

        if (missingCards == 0) {

            FormationStrength opponentStrength =
                calculateBestFormation(opponentCards);

            if (opponentStrength == null) {
                return false;
            }

            return compareFormationStrength(
                opponentStrength,
                claimantStrength
            ) > 0;
        }

        if (availableCards.size() - startIndex < missingCards) {
            return false;
        }

        for (int i = startIndex; i <= availableCards.size() - missingCards; i++) {

            opponentCards.add(availableCards.get(i));

            boolean canWin = canOpponentBeat(
                opponentCards,
                availableCards,
                missingCards - 1,
                i + 1,
                claimantStrength
            );

            opponentCards.remove(opponentCards.size() - 1);

            if (canWin) {
                return true;
            }
        }

        return false;
    }

    public boolean isReadyToDetermineWinner() {
        return north.size() == maxCardsPerSide
                && south.size() == maxCardsPerSide;
    }

}
