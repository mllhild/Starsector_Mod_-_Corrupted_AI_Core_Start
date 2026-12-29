package mllhild.corruptedneuko.nexus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.OrbitAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

import mllhild.corruptedneuko.skills.NexusSkills;
import mllhild.corruptedneuko.voice.Notice;
import mllhild.corruptedneuko.voice.Texts;

/** All of the player's Corrupted Nexuses, and what they share. */
public final class Nexuses {

	private static final String LIST_KEY = "cncs_nexuses";
	private static final String CAPACITY_KEY = "$cncs_productionCapacity";

	private Nexuses() {
	}

	/** Called on every load, because the listeners are not saved. */
	public static void register() {
		CorruptedFaction.setRelations();
		Global.getSector().registerPlugin(new NexusCampaignPlugin());
		Global.getSector().addTransientListener(new NexusBattleListener());
		Global.getSector().getListenerManager().addListener(new NexusEconomy(), true);
		for (CorruptedNexus nexus : getList()) {
			nexus.matchStationToCore();
		}
		restoreIntel();
	}

	/** The intel screen is the only place that lists the Nexuses, so none of them may be missing there. */
	private static void restoreIntel() {
		List<CorruptedNexus> missing = getAll();
		for (IntelInfoPlugin intel : Global.getSector().getIntelManager().getIntel(NexusIntel.class)) {
			missing.remove(((NexusIntel) intel).getNexus());
		}
		for (CorruptedNexus nexus : missing) {
			Global.getSector().getIntelManager().addIntel(new NexusIntel(nexus), true);
		}
	}

	@SuppressWarnings("unchecked")
	private static List<CorruptedNexus> getList() {
		Map<String, Object> data = Global.getSector().getPersistentData();
		List<CorruptedNexus> list = (List<CorruptedNexus>) data.get(LIST_KEY);
		if (list == null) {
			list = new ArrayList<CorruptedNexus>();
			data.put(LIST_KEY, list);
		}
		return list;
	}

	public static List<CorruptedNexus> getAll() {
		return new ArrayList<CorruptedNexus>(getList());
	}

	public static int getCount() {
		return getList().size();
	}

	/** False once the Nexus was destroyed. */
	public static boolean exists(CorruptedNexus nexus) {
		return getList().contains(nexus);
	}

	/** Returns the Nexus that this station or dock belongs to, or null. */
	static CorruptedNexus find(SectorEntityToken entity) {
		for (CorruptedNexus nexus : getList()) {
			if (nexus.is(entity)) return nexus;
		}
		return null;
	}

	static boolean isMined(SectorEntityToken planet) {
		for (CorruptedNexus nexus : getList()) {
			if (nexus.getPlanet() == planet) return true;
		}
		return false;
	}

	/** Whether one of the Nexuses is in orbit around this planet. */
	static boolean isOrbited(SectorEntityToken planet) {
		if (!(planet instanceof PlanetAPI) || ((PlanetAPI) planet).isStar()) return false;
		for (CorruptedNexus nexus : getList()) {
			if (nexus.getStation().getOrbitFocus() == planet) return true;
		}
		return false;
	}

	/** Adds a Nexus with its first month of goods and production capacity. The orbit may be null. */
	public static CorruptedNexus found(LocationAPI location, Vector2f position, OrbitAPI orbit) {
		CorruptedNexus nexus = new CorruptedNexus(location, position, orbit);
		getList().add(nexus);
		location.addScript(new NexusFleetManager(nexus.getStation()));
		Global.getSector().getIntelManager().addIntel(new NexusIntel(nexus));
		NexusEconomy.produceGoods(nexus);
		addCapacity(NexusEconomy.getCapacityPerNexus());
		Global.getSector().getPlayerFleet().getFleetData().setSyncNeeded();
		return nexus;
	}

	/** Removes a destroyed Nexus. Its storage moves to another one if there is one. */
	static void lose(CorruptedNexus nexus) {
		getList().remove(nexus);
		boolean saved = !getList().isEmpty();
		if (saved) moveStorage(nexus.getStorage(), getList().get(0).getStorage());
		nexus.removeDock();
		Global.getSector().getPlayerFleet().getFleetData().setSyncNeeded();
		Notice.send(Texts.get("nexusLost.notice", "name", nexus.getSystemName()),
				Texts.get("nexusLost.destroyed", "name", nexus.getSystemName()),
				saved ? Texts.get("nexusLost.moved", "other", getList().get(0).getSystemName())
						: Texts.get("nexusLost.nothing"));
	}

	static void moveStorage(CargoAPI from, CargoAPI to) {
		to.addAll(from);
		if (from.getMothballedShips() == null) return;
		for (FleetMemberAPI member : from.getMothballedShips().getMembersListCopy()) {
			from.getMothballedShips().removeFleetMember(member);
			to.getMothballedShips().addFleetMember(member);
		}
	}

	/** Automated Ship Points from all Nexuses. */
	public static int getShipPoints() {
		String setting = NexusSkills.CHORUS.isKnown() ? "cncs_chorusPointsPerNexus" : "cncs_shipPointsPerNexus";
		return getCount() * Global.getSettings().getInt(setting);
	}

	/** Credits' worth of ships and weapons that can be ordered now. */
	public static int getCapacity() {
		return Global.getSector().getMemoryWithoutUpdate().getInt(CAPACITY_KEY);
	}

	static void addCapacity(int amount) {
		int limit = Math.round(getCount() * NexusEconomy.getCapacityPerNexus()
				* Global.getSettings().getFloat("cncs_productionMonthsStored"));
		int capacity = Math.max(0, Math.min(limit, getCapacity() + amount));
		Global.getSector().getMemoryWithoutUpdate().set(CAPACITY_KEY, capacity);
	}
}
