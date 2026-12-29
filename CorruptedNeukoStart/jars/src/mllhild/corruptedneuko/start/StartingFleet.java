package mllhild.corruptedneuko.start;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;

import mllhild.corruptedneuko.CorruptedHulls;
import mllhild.corruptedneuko.Drones;

/** What the player owns at the start, and again after losing the whole fleet. The first ship is the flagship. */
final class StartingFleet {

	static final String[] SHIPS = {"uaf_ai_nakiha_standard", "uaf_ai_rama_corvette_standard",
			"uaf_ai_rama_corvette_standard"};

	private StartingFleet() {
	}

	static Map<String, Integer> getCargo() {
		Map<String, Integer> cargo = new LinkedHashMap<String, Integer>();
		cargo.put(Drones.WORK_DRONE, Global.getSettings().getInt("cncs_startingWorkDrones"));
		cargo.put(Commodities.SUPPLIES, Global.getSettings().getInt("cncs_startingSupplies"));
		cargo.put(Commodities.FUEL, Global.getSettings().getInt("cncs_startingFuel"));
		return cargo;
	}

	/** Replaces the ships, crew, supplies and fuel of the fleet the game hands out after a total loss. */
	static void replace(CampaignFleetAPI fleet) {
		fleet.getFleetData().clear();
		for (String variant : SHIPS) {
			fleet.getFleetData().addFleetMember(variant);
		}
		damageAutomata(fleet);
		FleetMemberAPI flagship = fleet.getFleetData().getMembersListCopy().get(0);
		fleet.getFleetData().setFlagship(flagship);
		flagship.setCaptain(fleet.getCommander());

		CargoAPI cargo = fleet.getCargo();
		cargo.removeCrew(cargo.getCrew());
		cargo.removeMarines(cargo.getMarines());
		cargo.removeSupplies(cargo.getSupplies());
		cargo.removeFuel(cargo.getFuel());
		for (Map.Entry<String, Integer> entry : getCargo().entrySet()) {
			cargo.addCommodity(entry.getKey(), entry.getValue());
		}
		restoreReadiness(fleet);
	}

	/** Corrupts the ships and leaves the marks of the lost battle on them. */
	static void damageAutomata(CampaignFleetAPI fleet) {
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			// This also gives the ship a variant of its own.
			CorruptedHulls.corruptAutomata(member);
			ShipVariantAPI variant = member.getVariant();
			DModManager.setDHull(variant);
			DModManager.addDMods(variant, false, Global.getSettings().getInt("cncs_startingDmods"), null);
			member.setVariant(variant, false, true);
		}
	}

	static void restoreReadiness(CampaignFleetAPI fleet) {
		fleet.getFleetData().setSyncNeeded();
		fleet.getFleetData().syncIfNeeded();
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			member.getRepairTracker().setCR(member.getRepairTracker().getMaxCR());
		}
	}
}
