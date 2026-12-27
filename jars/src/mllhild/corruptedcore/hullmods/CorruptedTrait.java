package mllhild.corruptedcore.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponType;
import com.fs.starfarer.api.combat.listeners.WeaponBaseRangeModifier;
import com.fs.starfarer.api.impl.hullmods.EnergyBoltCoherer;

/** Replaces the base game's automated trait, so the ship needs no crew but the player can fly it. */
public class CorruptedTrait extends BaseHullMod {

	private static final String COHERER = "coherer";

	@Override
	public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
		stats.getMinCrewMod().modifyMult(id, 0f);
		stats.getMaxCrewMod().modifyMult(id, 0f);
	}

	@Override
	public void applyEffectsAfterShipCreation(ShipAPI ship, String id) {
		if (ship.getVariant().hasHullMod(COHERER)) {
			ship.addListener(new FullCohererRange());
		}
	}

	/** The Energy Bolt Coherer on the Fulgent and Apex is weaker on ships without the automated trait. */
	public static class FullCohererRange implements WeaponBaseRangeModifier {
		@Override
		public float getWeaponBaseRangePercentMod(ShipAPI ship, WeaponAPI weapon) {
			return 0f;
		}

		@Override
		public float getWeaponBaseRangeMultMod(ShipAPI ship, WeaponAPI weapon) {
			return 1f;
		}

		@Override
		public float getWeaponBaseRangeFlatMod(ShipAPI ship, WeaponAPI weapon) {
			if (weapon.isBeam()) return 0f;
			if (weapon.getType() != WeaponType.ENERGY && weapon.getType() != WeaponType.HYBRID) return 0f;
			return EnergyBoltCoherer.RANGE_BONUS - EnergyBoltCoherer.CREWED_RANGE_BONUS;
		}
	}
}
