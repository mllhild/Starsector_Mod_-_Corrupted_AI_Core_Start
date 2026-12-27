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

import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.skills.NexusSkills;

/** The two ways to make a Nexus: building one beside a planet, or converting an abandoned station. */
public enum NexusConstruction {

	BUILD("cacs_build") {
		@Override
		public SectorEntityToken findTarget(CampaignFleetAPI fleet) {
			if (fleet.isInHyperspace()) return null;
			SectorEntityToken planet = Misc.findNearestPlanetTo(fleet, false, false);
			return planet != null && isClose(fleet, planet) ? planet : null;
		}

		@Override
		public String getObstacle(SectorEntityToken planet) {
			if (Nexuses.isMined(planet) || Nexuses.isOrbited(planet)) {
				return planet.getName() + " already has a Corrupted Nexus.";
			}
			for (SectorEntityToken entity : planet.getContainingLocation().getAllEntities()) {
				if (entity.getOrbitFocus() == planet && isAbandonedStation(entity)) {
					return "There is an abandoned station in orbit around " + planet.getName()
							+ ". Convert that one instead.";
				}
			}
			return null;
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
		public String getObstacle(SectorEntityToken station) {
			SectorEntityToken planet = station.getOrbitFocus();
			return Nexuses.isOrbited(planet) ? planet.getName() + " already has a Corrupted Nexus, and one is all it "
					+ "can hold." : null;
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

	/** Returns the planet or station that would be used, or null if the fleet is not beside one. */
	public abstract SectorEntityToken findTarget(CampaignFleetAPI fleet);

	/** Says why this planet or station can't get a Nexus. Null if it can. */
	public abstract String getObstacle(SectorEntityToken target);

	protected abstract CorruptedNexus found(CampaignFleetAPI fleet, SectorEntityToken target);

	private static boolean isClose(CampaignFleetAPI fleet, SectorEntityToken entity) {
		return Misc.getDistance(fleet, entity) - entity.getRadius() - fleet.getRadius() <= MAX_DISTANCE;
	}

	public static boolean isAbandonedStation(SectorEntityToken entity) {
		// A station that was just converted or salvaged is not clickable while it fades out.
		if (!entity.isAlive() || entity.hasTag(Tags.NON_CLICKABLE)) return false;
		if (entity.getMemoryWithoutUpdate().getBoolean("$abandonedStation")) return true;
		// Pirate bases use the same entity types, but they have a market.
		return entity.getMarket() == null
				&& (isStoryWreck(entity) || DERELICT_STATIONS.contains(entity.getCustomEntityType()));
	}

	/**
	 * A few stations in the core worlds, such as Telepylus Station at Penelope's Star, are only scenery to the game: they
	 * have the look of a colony's station, but nothing marks them as abandoned.
	 */
	public static boolean isStoryWreck(SectorEntityToken entity) {
		return entity.isAlive() && !entity.hasTag(Tags.NON_CLICKABLE) && entity.getMarket() == null
				&& entity.hasTag(Tags.STATION) && !entity.hasTag(Tags.SALVAGEABLE)
				&& entity.getFaction().isNeutralFaction();
	}

	/** Commodity ids and amounts. The corrupted core comes on top. */
	public Map<String, Integer> getMaterials() {
		Map<String, Integer> cost = new LinkedHashMap<String, Integer>();
		float discount = NexusSkills.PARASITIC_CONSTRUCTION.isKnown()
				? NexusSkills.PARASITIC_CONSTRUCTION.getPercent() / 100f : 0f;
		for (String id : MATERIALS) {
			int amount = Math.round(Global.getSettings().getInt(settingPrefix + "_" + id) * (1f - discount));
			if (amount > 0) cost.put(id, amount);
		}
		return cost;
	}

	public boolean canAfford(CargoAPI cargo) {
		for (Map.Entry<String, Integer> item : getMaterials().entrySet()) {
			if (cargo.getCommodityQuantity(item.getKey()) < item.getValue()) return false;
		}
		return true;
	}

	/** Takes the materials and one corrupted core of this kind, and adds the Nexus. Check that all of it is there. */
	CorruptedNexus pay(CampaignFleetAPI fleet, SectorEntityToken target, String coreId) {
		for (Map.Entry<String, Integer> item : getMaterials().entrySet()) {
			fleet.getCargo().removeCommodity(item.getKey(), item.getValue());
		}
		CoreOfficers.spend(coreId);
		CorruptedNexus nexus = found(fleet, target);
		if (Commodities.ALPHA_CORE.equals(coreId)) nexus.installAlphaCore();
		return nexus;
	}
}
