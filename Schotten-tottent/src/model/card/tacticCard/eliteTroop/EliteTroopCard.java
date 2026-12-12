package model.card.tacticCard.eliteTroop;

import java.util.List;

import controller.game.Game;
import model.Battlefield;
import model.card.Card;
import model.card.tacticCard.TacticCard;
import model.player.Player;
import model.player.PlayerSide;

public abstract class EliteTroopCard extends TacticCard {

    public EliteTroopCard(String description, String name) {
        super(description, name);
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
    
}
