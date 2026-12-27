package mllhild.corruptedcore.nexus;

import java.util.Random;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.OrbitAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.ids.Abilities;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.util.Misc;

/** One of the player's stations: a station fleet that can fight, and an invisible dock that holds its storage. */
public class CorruptedNexus {

	private static final String VARIANT = "remnant_station2_Standard";
	private static final String DOCK_TYPE = "cacs_nexus_dock";
	private static final String NAME = "Corrupted Nexus";
	private static final float DOCK_ORBIT_DAYS = 100f;
	private static final float EXTRA_DETECTED_RANGE = 1000f;

	private final CampaignFleetAPI station;
	private final SectorEntityToken dock;
	private final PlanetAPI planet;
	/** A Nexus runs on a beta core until it gets an alpha core. */
	private boolean alphaCore;

	/** The orbit may be null, and the station then stays where it is. */
	CorruptedNexus(LocationAPI location, Vector2f position, OrbitAPI orbit) {
		station = createStation();
		location.addEntity(station);
		station.setLocation(position.x, position.y);
		if (orbit != null) {
			station.setOrbit(orbit);
			orbit.updateLocation();
		}

		dock = location.addCustomEntity(null, NAME, DOCK_TYPE, CorruptedFaction.ID);
		dock.setCircularOrbit(station, 0f, 0f, DOCK_ORBIT_DAYS);
		Misc.setAbandonedStationMarket("cacs_nexus_" + dock.getId(), dock);

		planet = findPlanet();
	}

	/** Built the way the base game builds a Remnant Nexus. */
	private static CampaignFleetAPI createStation() {
		CampaignFleetAPI fleet = FleetFactoryV3.createEmptyFleet(CorruptedFaction.ID, FleetTypes.BATTLESTATION, null);
		fleet.setName("Nexus");
		FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP, VARIANT);
		fleet.getFleetData().addFleetMember(member);

		fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE, true);
		fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_NO_JUMP, true);
		fleet.addTag(Tags.NEUTRINO_HIGH);
		fleet.setStationMode(true);
		fleet.setAI(null);
		fleet.clearAbilities();
		fleet.addAbility(Abilities.TRANSPONDER);
		fleet.getAbility(Abilities.TRANSPONDER).activate();
		fleet.getDetectedRangeMod().modifyFlat("cacs_nexus", EXTRA_DETECTED_RANGE);

		PersonAPI commander = Misc.getAICoreOfficerPlugin(Commodities.ALPHA_CORE)
				.createPerson(Commodities.ALPHA_CORE, CorruptedFaction.ID, new Random());
		fleet.setCommander(commander);
		fleet.getFlagship().setCaptain(commander);
		member.getRepairTracker().setCR(member.getRepairTracker().getMaxCR());
		return fleet;
	}

	/** The planet it orbits, or the nearest one if it orbits something else. Null if the system has no planets. */
	private PlanetAPI findPlanet() {
		SectorEntityToken focus = station.getOrbitFocus();
		if (focus instanceof PlanetAPI && !((PlanetAPI) focus).isStar()) return (PlanetAPI) focus;
		return (PlanetAPI) Misc.findNearestPlanetTo(station, false, false);
	}

	public CampaignFleetAPI getStation() {
		return station;
	}

	SectorEntityToken getDock() {
		return dock;
	}

	PlanetAPI getPlanet() {
		return planet;
	}

	boolean hasAlphaCore() {
		return alphaCore;
	}

	void installAlphaCore() {
		alphaCore = true;
	}

	public int getGuardFleetLimit() {
		return Global.getSettings().getInt("cacs_guardFleetsPerNexus")
				+ (alphaCore ? Global.getSettings().getInt("cacs_guardFleetsForAlphaCore") : 0);
	}

	public CargoAPI getStorage() {
		CargoAPI storage = Misc.getStorageCargo(dock.getMarket());
		if (storage.getMothballedShips() == null) storage.initMothballedShips(CorruptedFaction.ID);
		return storage;
	}

	public String getSystemName() {
		return station.getContainingLocation().getNameWithNoType();
	}

	boolean is(SectorEntityToken entity) {
		return entity == station || entity == dock;
	}

	void removeDock() {
		if (dock.getContainingLocation() != null) dock.getContainingLocation().removeEntity(dock);
	}
}
