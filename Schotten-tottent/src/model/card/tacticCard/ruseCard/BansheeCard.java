package model.card.tacticCard.ruseCard;

import java.util.List;

import controller.game.Game;
import model.Battlefield;
import model.card.Card;
import model.card.clanCard.ClanCard;
import model.player.Player;
import model.player.PlayerSide;

public class BansheeCard extends RuseCard {

    public BansheeCard() {
        super(
            "Discard one of your opponent's Clan cards from an unclaimed battlefield.",
            "Banshee"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }

    @Override
    public boolean isPlayable(Player player, Game game) {

        PlayerSide opponentSide = player.getSide() == PlayerSide.NORTH
                ? PlayerSide.SOUTH
                : PlayerSide.NORTH;

        for (Battlefield battlefield : game.getBattlefields()) {

            if (battlefield.getOwner() != null) {
                continue;
            }

            List<Card> opponentCards;

            if (opponentSide == PlayerSide.NORTH) {
                opponentCards = battlefield.getNorth();
            } else {
                opponentCards = battlefield.getSouth();
            }

            for (Card card : opponentCards) {
                if (card instanceof ClanCard) {
                    return true;
                }
            }
        }

        return false;
    }
    
}
