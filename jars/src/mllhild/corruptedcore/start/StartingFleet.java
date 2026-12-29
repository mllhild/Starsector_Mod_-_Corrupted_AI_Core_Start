package mllhild.corruptedcore.start;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;

import mllhild.corruptedcore.Drones;

/** What the player owns at the start, and again after losing the whole fleet. The first ship is the flagship. */
final class StartingFleet {

	static final String[] SHIPS = {"cacs_glimmer_Start", "cacs_lumen_Start", "cacs_lumen_Start"};

	private StartingFleet() {
	}

	static Map<String, Integer> getCargo() {
		Map<String, Integer> cargo = new LinkedHashMap<String, Integer>();
		cargo.put(Drones.WORK_DRONE, Global.getSettings().getInt("cacs_startingWorkDrones"));
		cargo.put(Commodities.SUPPLIES, Global.getSettings().getInt("cacs_startingSupplies"));
		cargo.put(Commodities.FUEL, Global.getSettings().getInt("cacs_startingFuel"));
		return cargo;
	}

	/** Replaces the ships, crew, supplies and fuel of the fleet the game hands out after a total loss. */
	static void replace(CampaignFleetAPI fleet) {
		fleet.getFleetData().clear();
		for (String variant : SHIPS) {
			fleet.getFleetData().addFleetMember(variant);
		}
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

	static void restoreReadiness(CampaignFleetAPI fleet) {
		fleet.getFleetData().setSyncNeeded();
		fleet.getFleetData().syncIfNeeded();
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			member.getRepairTracker().setCR(member.getRepairTracker().getMaxCR());
		}
	}
}
