package model.card.tacticCard.ruseCard;

import controller.game.Game;
import model.player.Player;

public class RecruiterCard extends RuseCard {

    public RecruiterCard() {
        super(
            "Draw three cards, then return two cards from your hand to the bottom of their respective decks.",
            "Recruiter"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
    
}
