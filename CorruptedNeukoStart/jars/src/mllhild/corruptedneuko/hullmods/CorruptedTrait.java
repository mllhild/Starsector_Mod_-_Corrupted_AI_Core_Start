package mllhild.corruptedneuko.hullmods;

import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponType;
import com.fs.starfarer.api.combat.listeners.WeaponBaseRangeModifier;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.skills.BaseSkillEffectDescription;
import com.fs.starfarer.api.impl.hullmods.EnergyBoltCoherer;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.AutomatedPoints;
import mllhild.corruptedneuko.CorruptedRules;

/** Replaces the base game's automated trait, so the ship needs no crew but the player can fly it. */
public class CorruptedTrait extends BaseHullMod {

	private static final String COHERER = "coherer";
	/** What the game gives every ship as "basic maintenance" before anything else changes it. */
	private static final float NORMAL_READINESS = 0.7f;

	@Override
	public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
		stats.getMinCrewMod().modifyMult(id, 0f);
		stats.getMaxCrewMod().modifyMult(id, 0f);

		if (!isInPlayerFleet(stats) || !CorruptedRules.isActive()) return;
		FleetDataAPI fleet = BaseSkillEffectDescription.getFleetData(stats);
		if (fleet == null) return;
		stats.getMaxCombatReadiness().modifyFlat(id, NORMAL_READINESS * (AutomatedPoints.getReadinessShare(fleet) - 1f),
				"Automated Ship Points");
	}

	@Override
	public void addPostDescriptionSection(TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width,
			boolean isForModSpec) {
		if (isForModSpec || !isInPlayerFleet(ship) || !CorruptedRules.isActive()) return;
		FleetMemberAPI member = ship.getFleetMember();
		FleetDataAPI fleet = BaseSkillEffectDescription.getFleetData(member.getStats());
		if (fleet == null) return;

		tooltip.addPara("This ship uses %s Automated Ship Points. The fleet uses %s of %s, so maximum combat "
				+ "readiness is %s before other bonuses.", 10f, Misc.getHighlightColor(),
				"" + AutomatedPoints.getCost(member), "" + AutomatedPoints.getUsed(fleet),
				"" + AutomatedPoints.getBudget(),
				Math.round(NORMAL_READINESS * AutomatedPoints.getReadinessShare(fleet) * 100f) + "%");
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
