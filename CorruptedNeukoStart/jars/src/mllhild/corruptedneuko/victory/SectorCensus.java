package mllhild.corruptedneuko.victory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;

import exerelin.utilities.NexUtilsMarket;

/** Finds what the player still has to destroy to win. */
final class SectorCensus {

	private static final List<String> MACHINES = Arrays.asList(Factions.REMNANTS, Factions.OMEGA, Factions.DERELICT,
			"nex_derelict");

	private SectorCensus() {
	}

	/**
	 * Every colony of a human faction that can be invaded. Hidden pirate and Luddic Path bases don't count, because the
	 * game keeps making new ones.
	 */
	static List<MarketAPI> getColonies() {
		List<MarketAPI> colonies = new ArrayList<MarketAPI>();
		for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
			if (NexUtilsMarket.canBeInvaded(market, true) && !MACHINES.contains(market.getFactionId())) {
				colonies.add(market);
			}
		}
		return colonies;
	}

	/** Every Nexus that belongs to the normal Remnants. The player's own have another faction. */
	static List<CampaignFleetAPI> getRemnantNexuses() {
		List<CampaignFleetAPI> nexuses = new ArrayList<CampaignFleetAPI>();
		for (LocationAPI location : Global.getSector().getAllLocations()) {
			for (CampaignFleetAPI fleet : location.getFleets()) {
				if (fleet.isStationMode() && fleet.isAlive() && Factions.REMNANTS.equals(fleet.getFaction().getId())
						// Set on the orbital station of a colony.
						&& !fleet.getMemoryWithoutUpdate().contains(MemFlags.STATION_MARKET)) {
					nexuses.add(fleet);
				}
			}
		}
		return nexuses;
	}
}
