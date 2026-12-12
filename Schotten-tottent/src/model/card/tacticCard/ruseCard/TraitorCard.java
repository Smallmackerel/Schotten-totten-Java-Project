package model.card.tacticCard.ruseCard;

import java.util.List;

import controller.game.Game;
import model.Battlefield;
import model.card.Card;
import model.card.clanCard.ClanCard;
import model.player.Player;
import model.player.PlayerSide;

public class TraitorCard extends RuseCard {

    public TraitorCard() {
        super(
            "Take one of your opponent's Clan cards from an unclaimed battlefield and place it on one of your unclaimed battlefields.",
            "Traitor"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }

    @Override
    public boolean isPlayable(Player player, Game game) {

        for (Battlefield source : game.getBattlefields()) {

            if (source.getOwner() != null) {
                continue;
            }

            List<Card> opponentCards;

            if (player.getSide() == PlayerSide.NORTH) {
                opponentCards = source.getSouth();
            } else {
                opponentCards = source.getNorth();
            }

            boolean hasClanCard = false;

            for (Card card : opponentCards) {
                if (card instanceof ClanCard) {
                    hasClanCard = true;
                    break;
                }
            }

            if (!hasClanCard) {
                continue;
            }

            for (Battlefield destination : game.getBattlefields()) {

                if (destination == source || destination.getOwner() != null) {
                    continue;
                }

                List<Card> playerCards;

                if (player.getSide() == PlayerSide.NORTH) {
                    playerCards = destination.getNorth();
                } else {
                    playerCards = destination.getSouth();
                }

                if (playerCards.size() < destination.getMaxCardsPerSide()) {
                    return true;
                }
            }
        }

        return false;
    }
    
}
