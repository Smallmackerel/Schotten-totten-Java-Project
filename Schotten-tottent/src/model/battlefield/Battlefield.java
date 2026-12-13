package model.battlefield;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import model.card.Card;
import model.card.tacticCard.TacticCard;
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
}
