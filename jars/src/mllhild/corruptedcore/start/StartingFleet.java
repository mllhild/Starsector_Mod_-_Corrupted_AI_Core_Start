package mllhild.corruptedcore.start;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;

import mllhild.corruptedcore.Drones;

/** What the player owns at the start, and again after losing the whole fleet. The first ship is the flagship. */
final class StartingFleet {

	static final String[] SHIPS = {"cacs_glimmer_Start", "cacs_lumen_Start", "cacs_lumen_Start"};
	static final Map<String, Integer> CARGO;

	static {
		Map<String, Integer> cargo = new LinkedHashMap<String, Integer>();
		cargo.put(Drones.WORK_DRONE, 40);
		cargo.put(Commodities.SUPPLIES, 60);
		cargo.put(Commodities.FUEL, 120);
		CARGO = Collections.unmodifiableMap(cargo);
	}

	private StartingFleet() {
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
		for (Map.Entry<String, Integer> entry : CARGO.entrySet()) {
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
