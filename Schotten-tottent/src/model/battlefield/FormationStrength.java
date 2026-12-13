package model.battlefield;

import java.util.ArrayList;
import java.util.List;

import model.card.clanCard.ClanCard;

public class FormationStrength {

    private FormationType type;
    private int sum;
    private List<ClanCard> cards;

    public FormationStrength(
            FormationType type,
            int sum,
            List<ClanCard> cards) {

        this.type = type;
        this.sum = sum;
        this.cards = new ArrayList<>(cards);
    }

    public FormationType getType() {
        return type;
    }

    public int getSum() {
        return sum;
    }

    public List<ClanCard> getCards() {
        return new ArrayList<>(cards);
    }
}