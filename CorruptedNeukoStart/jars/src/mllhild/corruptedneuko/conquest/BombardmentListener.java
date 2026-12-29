package mllhild.corruptedneuko.conquest;

import java.util.Collections;

import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.ColonyPlayerHostileActListener;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.MarketCMD.TempData;

import mllhild.corruptedneuko.uaf.Aer1a;
import mllhild.corruptedneuko.voice.Texts;

/** Notices colonies that the player destroys from orbit, without conquering them first. */
class BombardmentListener implements ColonyPlayerHostileActListener {

	@Override
	public void reportSaturationBombardmentFinished(InteractionDialogAPI dialog, MarketAPI market, TempData actionData) {
		// Larger colonies only shrink.
		if (market.isInEconomy()) return;
		Conquest.tell(market.getName(), market.getContainingLocation(),
				Collections.singletonList(Texts.get("colony.destroyed", "name", market.getName())));
		Aer1a.colonyDestroyed(market.getId());
	}

	@Override
	public void reportRaidForValuablesFinishedBeforeCargoShown(InteractionDialogAPI dialog, MarketAPI market,
			TempData actionData, CargoAPI cargo) {
	}

	@Override
	public void reportRaidToDisruptFinished(InteractionDialogAPI dialog, MarketAPI market, TempData actionData,
			Industry industry) {
	}

	@Override
	public void reportTacticalBombardmentFinished(InteractionDialogAPI dialog, MarketAPI market, TempData actionData) {
	}
}
