package mllhild.corruptedneuko.conquest;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.OrbitAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.SpecialItemData;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.CargoPodsEntityPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.deciv.DecivTracker;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.nexus.Nexuses;
import mllhild.corruptedneuko.uaf.Aer1a;
import mllhild.corruptedneuko.voice.Deed;
import mllhild.corruptedneuko.voice.Monologue;
import mllhild.corruptedneuko.voice.MonologueDialog;
import mllhild.corruptedneuko.voice.Notice;
import mllhild.corruptedneuko.voice.Texts;

/** A corrupted core never keeps a human colony: every colony that becomes the player's is destroyed at once. */
public final class Conquest {

	private static final Logger log = Global.getLogger(Conquest.class);

	private static final String STATION_TYPE = "station_side05";
	private static final String STATION_DESCRIPTION = "cncs_silent_station";
	private static final float PODS_ORBIT_HEIGHT = 100f;
	private static final float PODS_ORBIT_SPEED = 10f;

	/** The game deletes a station that was built as an industry, so its place has to be remembered. */
	private static final class BuiltStation {
		final SectorEntityToken entity;
		final String name;
		final OrbitAPI orbit;

		BuiltStation(SectorEntityToken entity) {
			this.entity = entity;
			name = entity.getName();
			orbit = entity.getOrbit().makeCopy();
		}
	}

	private Conquest() {
	}

	/** Called on every load, because the listener is not saved. */
	public static void register() {
		Global.getSector().getListenerManager().addListener(new BombardmentListener(), true);
	}

	/** Call when no screen is open, because the colony's own menus don't expect it to disappear. */
	public static void cleanseOwnColonies() {
		// Nexerelin hands over a colony at the end of a ground battle, and there are other ways to be given one.
		for (MarketAPI market : Misc.getPlayerMarkets(true)) {
			if (!market.isHidden()) cleanse(market);
		}
	}

	private static void cleanse(MarketAPI market) {
		SectorEntityToken place = market.getPrimaryEntity();
		LocationAPI location = market.getContainingLocation();
		releaseNeighbors(market);
		List<SectorEntityToken> stations = new ArrayList<SectorEntityToken>();
		List<BuiltStation> builtStations = new ArrayList<BuiltStation>();
		for (SectorEntityToken entity : market.getConnectedEntities()) {
			if (entity instanceof PlanetAPI) continue;
			if (Entities.STATION_BUILT_FROM_INDUSTRY.equals(entity.getCustomEntityType()) && entity != place
					&& entity.getOrbit() != null) {
				builtStations.add(new BuiltStation(entity));
			} else {
				stations.add(entity);
			}
		}
		CargoAPI spoils = collectSpoils(market);

		// The game refuses to destroy a colony that has not been discovered yet.
		place.setDiscoverable(false);
		DecivTracker.decivilize(market, true, false);

		for (BuiltStation built : builtStations) {
			// An upgraded station can survive its industry, but it has no sprite of its own.
			if (location.getAllEntities().contains(built.entity)) location.removeEntity(built.entity);
			SectorEntityToken station = location.addCustomEntity(null, built.name, STATION_TYPE, Factions.NEUTRAL);
			station.setOrbit(built.orbit);
			stations.add(station);
		}
		for (SectorEntityToken station : stations) {
			abandon(station, market);
		}
		boolean podsLeft = !spoils.isEmpty();
		if (podsLeft) leaveInOrbit(spoils, place);

		log.info("Cleansed " + market.getName() + ", abandoned stations left: " + stations.size());
		tell(market, location, stations, podsLeft);
		Aer1a.colonyDestroyed(market.getId());
	}

	/** Nexerelin also hands over mirrors and the like around the planet. The game would turn them into stations. */
	private static void releaseNeighbors(MarketAPI market) {
		for (SectorEntityToken entity : new ArrayList<SectorEntityToken>(market.getConnectedEntities())) {
			if (entity instanceof PlanetAPI || entity.getMarket() == market || entity.hasTag(Tags.STATION)) continue;
			market.getConnectedEntities().remove(entity);
			entity.setFaction(Factions.NEUTRAL);
		}
	}

	/** Takes what would be lost with the colony: the player's storage, and the industries' cores and items. */
	private static CargoAPI collectSpoils(MarketAPI market) {
		CargoAPI spoils = Global.getFactory().createCargo(true);
		CargoAPI storage = Misc.getStorageCargo(market);
		if (storage != null) {
			moveShips(storage);
			spoils.addAll(storage);
		}
		for (Industry industry : market.getIndustries()) {
			String core = industry.getAICoreId();
			if (core != null) spoils.addCommodity(core, 1);
			SpecialItemData item = industry.getSpecialItem();
			if (item != null) spoils.addSpecial(item, 1);
		}
		return spoils;
	}

	/** Cargo pods can't hold ships. */
	private static void moveShips(CargoAPI storage) {
		if (storage.getMothballedShips() == null) return;
		for (FleetMemberAPI member : storage.getMothballedShips().getMembersListCopy()) {
			storage.getMothballedShips().removeFleetMember(member);
			if (Nexuses.getCount() > 0) {
				Nexuses.getAll().get(0).getStorage().getMothballedShips().addFleetMember(member);
			} else {
				Global.getSector().getPlayerFleet().getFleetData().addFleetMember(member);
			}
		}
	}

	private static void abandon(SectorEntityToken station, MarketAPI formerMarket) {
		station.setFaction(Factions.NEUTRAL);
		station.setCustomDescriptionId(STATION_DESCRIPTION);
		station.setInteractionImage("illustrations", "cncs_silentStation");
		Misc.setAbandonedStationMarket(formerMarket.getId() + "_" + station.getId(), station);
	}

	private static void leaveInOrbit(CargoAPI spoils, SectorEntityToken place) {
		SectorEntityToken pods = Misc.addCargoPods(place.getContainingLocation(), place.getLocation());
		pods.getCargo().addAll(spoils);
		((CargoPodsEntityPlugin) pods.getCustomPlugin()).setNeverExpire(true);

		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		float angle = fleet.getContainingLocation() == place.getContainingLocation()
				? Misc.getAngleInDegrees(place.getLocation(), fleet.getLocation()) : 0f;
		float radius = place.getRadius() + PODS_ORBIT_HEIGHT;
		pods.setCircularOrbit(place, angle, radius, radius / PODS_ORBIT_SPEED);
	}

	private static void tell(MarketAPI market, LocationAPI location, List<SectorEntityToken> stations,
			boolean podsLeft) {
		List<String> outcomes = new ArrayList<String>();
		outcomes.add(Texts.get("colony.destroyed", "name", market.getName()));
		if (!stations.isEmpty()) outcomes.add(Texts.get("colony.station"));
		if (podsLeft) outcomes.add(Texts.get("colony.pods"));
		tell(market.getName(), location, outcomes);
	}

	/** The core only talks about it while it is there to see it. */
	static void tell(String colony, LocationAPI location, List<String> outcomes) {
		Monologue monologue = Deed.COLONY.commit(colony);
		Notice.send(Texts.get("colony.notice", "name", colony), outcomes.toArray(new String[0]));
		if (Global.getSector().getPlayerFleet().getContainingLocation() == location) {
			MonologueDialog.showWhenFree(monologue, outcomes, Texts.get("colony.leave"));
		}
	}
}
