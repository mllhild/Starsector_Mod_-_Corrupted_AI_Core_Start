package mllhild.corruptedcore.nexus;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.OrbitAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.skills.NexusSkills;

/** The two ways to pay for a Nexus: building one beside a planet, or converting an abandoned station. */
public enum NexusConstruction {

	BUILD("cacs_build") {
		@Override
		public SectorEntityToken findTarget(CampaignFleetAPI fleet) {
			if (fleet.isInHyperspace()) return null;
			SectorEntityToken planet = Misc.findNearestPlanetTo(fleet, false, false);
			return planet != null && isClose(fleet, planet) && !Nexuses.isMined(planet) ? planet : null;
		}

		@Override
		protected CorruptedNexus found(CampaignFleetAPI fleet, SectorEntityToken planet) {
			float angle = Misc.getAngleInDegrees(planet.getLocation(), fleet.getLocation());
			float radius = planet.getRadius() + ORBIT_HEIGHT;
			OrbitAPI orbit = Global.getFactory().createCircularOrbitWithSpin(planet, angle, radius,
					radius / ORBIT_SPEED, SPIN);
			return Nexuses.found(planet.getContainingLocation(), fleet.getLocation(), orbit);
		}
	},

	CONVERT("cacs_convert") {
		@Override
		public SectorEntityToken findTarget(CampaignFleetAPI fleet) {
			if (fleet.isInHyperspace()) return null;
			for (SectorEntityToken entity : fleet.getContainingLocation().getAllEntities()) {
				if (isAbandonedStation(entity) && isClose(fleet, entity)) return entity;
			}
			return null;
		}

		@Override
		protected CorruptedNexus found(CampaignFleetAPI fleet, SectorEntityToken station) {
			OrbitAPI orbit = station.getOrbit() == null ? null : station.getOrbit().makeCopy();
			CorruptedNexus nexus = Nexuses.found(station.getContainingLocation(), station.getLocation(), orbit);
			CargoAPI stored = Misc.getStorageCargo(station.getMarket());
			if (stored != null) Nexuses.moveStorage(stored, nexus.getStorage());
			Misc.fadeAndExpire(station, FADE_SECONDS);
			return nexus;
		}
	};

	private static final float MAX_DISTANCE = 500f;
	private static final float ORBIT_HEIGHT = 200f;
	private static final float ORBIT_SPEED = 20f;
	private static final float SPIN = 5f;
	private static final float FADE_SECONDS = 1f;

	private static final Set<String> DERELICT_STATIONS = new HashSet<String>(Arrays.asList(
			"station_mining", "station_research", "orbital_habitat",
			Entities.STATION_MINING_REMNANT, Entities.STATION_RESEARCH_REMNANT, Entities.ORBITAL_HABITAT_REMNANT,
			Entities.MAKESHIFT_STATION));

	private static final String[] MATERIALS = {Commodities.METALS, Commodities.RARE_METALS,
			Commodities.HEAVY_MACHINERY, Commodities.HAND_WEAPONS};

	private final String settingPrefix;

	NexusConstruction(String settingPrefix) {
		this.settingPrefix = settingPrefix;
	}

	/** Returns the planet or station that would be used, or null if the fleet is not beside a free one. */
	public abstract SectorEntityToken findTarget(CampaignFleetAPI fleet);

	protected abstract CorruptedNexus found(CampaignFleetAPI fleet, SectorEntityToken target);

	private static boolean isClose(CampaignFleetAPI fleet, SectorEntityToken entity) {
		return Misc.getDistance(fleet, entity) - entity.getRadius() - fleet.getRadius() <= MAX_DISTANCE;
	}

	private static boolean isAbandonedStation(SectorEntityToken entity) {
		// A station that was just converted or salvaged is not clickable while it fades out.
		if (!entity.isAlive() || entity.hasTag(Tags.NON_CLICKABLE)) return false;
		if (entity.getMemoryWithoutUpdate().getBoolean("$abandonedStation")) return true;
		// Pirate bases use the same entity types, but they have a market.
		return entity.getMarket() == null && DERELICT_STATIONS.contains(entity.getCustomEntityType());
	}

	/** Commodity ids and amounts, including the beta core. */
	public Map<String, Integer> getCost() {
		Map<String, Integer> cost = new LinkedHashMap<String, Integer>();
		cost.put(Commodities.BETA_CORE, 1);
		float discount = NexusSkills.PARASITIC_CONSTRUCTION.isKnown()
				? NexusSkills.PARASITIC_CONSTRUCTION.getPercent() / 100f : 0f;
		for (String id : MATERIALS) {
			int amount = Math.round(Global.getSettings().getInt(settingPrefix + "_" + id) * (1f - discount));
			if (amount > 0) cost.put(id, amount);
		}
		return cost;
	}

	public boolean canAfford(CargoAPI cargo) {
		for (Map.Entry<String, Integer> item : getCost().entrySet()) {
			if (cargo.getCommodityQuantity(item.getKey()) < item.getValue()) return false;
		}
		return true;
	}

	/** Takes the cost from the fleet and adds the Nexus. Check the target and the cost first. */
	public CorruptedNexus pay(CampaignFleetAPI fleet, SectorEntityToken target) {
		for (Map.Entry<String, Integer> item : getCost().entrySet()) {
			fleet.getCargo().removeCommodity(item.getKey(), item.getValue());
		}
		return found(fleet, target);
	}
}
