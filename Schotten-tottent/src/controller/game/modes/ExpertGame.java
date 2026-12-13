package controller.game.modes;

import java.util.List;

import controller.communication.DeckState;
import controller.game.Game;
import controller.game.factory.GameMode;
import model.battlefield.Battlefield;
import model.card.Card;
import model.player.Player;

public class ExpertGame extends Game{

    public ExpertGame(List<Player> players) {
        super(GameMode.EXPERT, players);
        //TODO Auto-generated constructor stub
    }

    @Override
    public void play() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'play'");
    }

    @Override
    public List<DeckState> getDecksState() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getDecksState'");
    }

    @Override
    protected Player verifyClaim(Battlefield battlefield) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'verifyClaim'");
    }

    @Override
    protected int[] getFormationStrength(List<Card> cards) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFormationStrength'");
    }

    @Override
    protected Player claimEarly(Battlefield battlefield) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'claimEarly'");
    }

    @Override
    protected void drawCard(Player player) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'drawCard'");
    }

    @Override
    protected boolean playCard(Player player) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'playCard'");
    }

    @Override
    public Card drawCardFromDeck(int deckId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'drawCardFromDeck'");
    }

    @Override
    public void returnCardToBottom(Card card) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'returnCardToBottom'");
    }
    
}
