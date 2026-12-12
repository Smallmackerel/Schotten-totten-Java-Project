package model.card.tacticCard.ruseCard;

import controller.communication.DeckState;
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

    @Override
    public boolean isPlayable(Player player, Game game) {
        int totalCards = 0;
        for (DeckState deckState : game.getDecksState()) {
            totalCards += deckState.getRemainingCards();
        }
        return totalCards >= 3;
    }
    
}
