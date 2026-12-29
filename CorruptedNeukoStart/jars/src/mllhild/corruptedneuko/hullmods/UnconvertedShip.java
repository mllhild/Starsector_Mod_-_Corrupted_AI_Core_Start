package mllhild.corruptedneuko.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

import mllhild.corruptedneuko.CorruptedHulls;
import mllhild.corruptedneuko.CorruptedRules;

/** Marks a crewed ship in the player's fleet. CorruptedFleetScript adds and removes it. */
public class UnconvertedShip extends BaseHullMod {

	@Override
	public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
		// The refit screen can show a ship with the conversion before the script has removed this.
		if (stats.getVariant() != null && stats.getVariant().hasHullMod(CorruptedHulls.CONVERSION)) return;
		if (!isInPlayerFleet(stats) || !CorruptedRules.isActive()) return;

		stats.getMinCrewMod().modifyMult(id, 0f);
		stats.getMaxCrewMod().modifyMult(id, 0f);
		stats.getMaxCombatReadiness().modifyFlat(id, -1f, "No crew");
	}
}
