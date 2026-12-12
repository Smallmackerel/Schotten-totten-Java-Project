package model.card.tacticCard.ruseCard;

import java.util.List;

import controller.game.Game;
import model.Battlefield;
import model.card.Card;
import model.player.Player;
import model.player.PlayerSide;

public class StrategistCard extends RuseCard {

    public StrategistCard() {
        super(
            "Move one of your Clan cards from an unclaimed battlefield to another unclaimed battlefield, or discard it.",
            "Strategist"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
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
