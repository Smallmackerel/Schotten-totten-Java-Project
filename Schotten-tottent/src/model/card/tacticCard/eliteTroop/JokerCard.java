package model.card.tacticCard.eliteTroop;

import java.util.List;

import controller.game.Game;
import model.Battlefield;
import model.card.Card;
import model.player.Player;
import model.player.PlayerSide;

public class JokerCard extends EliteTroopCard {

    public JokerCard() {
        super(
            "Choose the color and value of this card when claiming a battlefield.",
            "Joker"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }

    @Override
    public boolean isPlayable(Player player, Game game) {

        // Vérifier si le joueur possède déjà un Joker sur le terrain
        for (Battlefield battlefield : game.getBattlefields()) {

            List<Card> playerCards;

            if (player.getSide() == PlayerSide.NORTH) {
                playerCards = battlefield.getNorth();
            } else {
                playerCards = battlefield.getSouth();
            }

            for (Card card : playerCards) {
                if (card instanceof JokerCard) {
                    return false;
                }
            }
        }

        // Vérifier s'il existe une borne disponible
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
