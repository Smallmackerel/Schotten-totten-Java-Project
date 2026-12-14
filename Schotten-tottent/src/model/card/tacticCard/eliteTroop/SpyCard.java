package model.card.tacticCard.eliteTroop;

import java.util.ArrayList;
import java.util.List;

import controller.game.Game;
import model.card.clanCard.ClanCard;
import model.card.clanCard.Colors;
import model.player.Player;

public class SpyCard extends EliteTroopCard {

    public SpyCard() {
        super(
            "This card has a value of 7. Choose its color when claiming a battlefield.",
            "Spy"
        );
    }

    public List<ClanCard> getPossibleClanCards() {
        List<ClanCard> possibleCards = new ArrayList<>();

        for (Colors color : Colors.values()) {
            possibleCards.add(new ClanCard("Possible representation of the Spy card.",7, color));
        }

        return possibleCards;
    }
}
