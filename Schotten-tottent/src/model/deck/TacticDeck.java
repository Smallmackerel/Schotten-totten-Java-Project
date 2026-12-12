package model.deck;

import controller.communication.DeckState;

import model.card.tacticCard.combatMode.BlindMansBluffCard;
import model.card.tacticCard.combatMode.MudFightCard;

import model.card.tacticCard.eliteTroop.JokerCard;
import model.card.tacticCard.eliteTroop.SpyCard;
import model.card.tacticCard.eliteTroop.ShieldBearerCard;

import model.card.tacticCard.ruseCard.RecruiterCard;
import model.card.tacticCard.ruseCard.StrategistCard;
import model.card.tacticCard.ruseCard.BansheeCard;
import model.card.tacticCard.ruseCard.TraitorCard;

public class TacticDeck extends Deck {

    public TacticDeck() {
        super();
        initialize();
        shuffle();
    }

    @Override
    protected void initialize() {

        // Elite troops
        addCard(new JokerCard());
        addCard(new JokerCard());
        addCard(new SpyCard());
        addCard(new ShieldBearerCard());

        // Combat modes
        addCard(new BlindMansBluffCard());
        addCard(new MudFightCard());

        // Ruses
        addCard(new RecruiterCard());
        addCard(new StrategistCard());
        addCard(new BansheeCard());
        addCard(new TraitorCard());
    }

    public DeckState getDeckState() {
        return new DeckState("Tactic Deck", getRemainingCards());
    }
}