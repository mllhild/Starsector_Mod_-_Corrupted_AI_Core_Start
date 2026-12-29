package mllhild.corruptedneuko.hullmods;

import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.CorruptedHulls;

/** Gives a crewed ship the corrupted trait, for ordnance points. */
public class CorruptedConversion extends CorruptedTrait {

	@Override
	public boolean isApplicableToShip(ShipAPI ship) {
		return getUnapplicableReason(ship) == null;
	}

	@Override
	public String getUnapplicableReason(ShipAPI ship) {
		if (ship == null) return null;
		if (ship.getVariant().hasHullMod(CorruptedHulls.TRAIT)) return "This ship is already corrupted";
		if (Misc.isAutomated(ship)) return "Can't be installed on automated ships";
		return null;
	}
}
