package model.card.tacticCard.eliteTroop;

import java.util.ArrayList;
import java.util.List;

import controller.game.Game;
import model.card.clanCard.ClanCard;
import model.card.clanCard.Colors;
import model.player.Player;

public class ShieldBearerCard extends EliteTroopCard {

    public ShieldBearerCard() {
        super(
            "Choose the color and a value between 1 and 3 when claiming a battlefield.",
            "Shield Bearer"
        );
    }

    public List<ClanCard> getPossibleClanCards() {
        List<ClanCard> possibleCards = new ArrayList<>();

        for (Colors color : Colors.values()) {
            for (int value = 1; value <= 3; value++) {
                possibleCards.add(new ClanCard(
                    "Possible representation of the Shield Bearer card.",
                    value,
                    color
                ));
            }
        }
        return possibleCards;
    }
}
