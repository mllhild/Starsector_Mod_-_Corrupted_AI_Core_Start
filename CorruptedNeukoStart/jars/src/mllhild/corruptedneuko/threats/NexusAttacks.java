package mllhild.corruptedneuko.threats;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.intel.bases.PirateBaseManager;
import com.fs.starfarer.api.impl.campaign.intel.group.GenericRaidFGI;
import com.fs.starfarer.api.impl.campaign.intel.group.GenericRaidFGI.GenericRaidParams;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;

import mllhild.corruptedneuko.nexus.CorruptedNexus;
import mllhild.corruptedneuko.nexus.Nexuses;

/** Decides when the human factions attack a Nexus, and which one. Only one attack happens at a time. */
public final class NexusAttacks {

	private static final String KEY = "cncs_nexusAttacks";
	/** Holds the attack while it lasts. */
	private static final String ATTACK_KEY = "$cncs_nexusAttack";
	private static final String[] ATTACKERS = {Factions.HEGEMONY, Factions.TRITACHYON, Factions.KOL};
	/** The base game's fleet sizes go from 1 to 10. */
	private static final int LARGEST_FLEET = 7;
	/** How much more likely a military base is to send the attack than another colony. */
	private static final float MILITARY_WEIGHT = 100f;
	private static final float RETRY_DAYS = 10f;
	private static final float FIGHT_DAYS = 30f;

	private float daysUntilNext = Threats.pickDays("cncs_firstAttackDays");

	private NexusAttacks() {
	}

	/** Returns null if the factions have not started to attack. */
	private static NexusAttacks get() {
		return (NexusAttacks) Global.getSector().getPersistentData().get(KEY);
	}

	private static NexusAttacks start() {
		Map<String, Object> data = Global.getSector().getPersistentData();
		if (!data.containsKey(KEY)) data.put(KEY, new NexusAttacks());
		return get();
	}

	static void advance(float days) {
		if (Nexuses.getCount() == 0) return;
		if (get() == null) {
			if (Nexuses.getCount() >= Threats.getSetting("cncs_attackNexuses")
					|| getDaysPlayed() >= Threats.getSetting("cncs_attackGraceDays")) start();
			return;
		}
		if (!isUnderAttack()) get().countDown(days);
	}

	private static float getDaysPlayed() {
		return PirateBaseManager.getInstance().getUnadjustedDaysSinceStart();
	}

	private static boolean isUnderAttack() {
		return GenericRaidFGI.get(ATTACK_KEY) != null;
	}

	private void countDown(float days) {
		daysUntilNext -= days;
		if (daysUntilNext <= 0f) launch();
	}

	/** Returns false if no Nexus is close enough or no faction can attack. */
	private boolean launch() {
		CorruptedNexus target = pickTarget();
		String factionId = target == null ? null : pickAttacker();
		if (factionId == null) {
			daysUntilNext = RETRY_DAYS;
			return false;
		}
		daysUntilNext = Threats.pickDays("cncs_attackDays");
		Global.getSector().getIntelManager().addIntel(new NexusAttackIntel(createParams(factionId, target)));
		return true;
	}

	/** The factions only reach Nexuses near the center of the map. */
	private static CorruptedNexus pickTarget() {
		List<CorruptedNexus> targets = new ArrayList<CorruptedNexus>();
		for (CorruptedNexus nexus : Nexuses.getAll()) {
			if (!(nexus.getStation().getContainingLocation() instanceof StarSystemAPI)) continue;
			float distance = Misc.getDistance(nexus.getStation().getLocationInHyperspace(), new Vector2f());
			if (distance <= Threats.getSetting("cncs_attackRadius")) targets.add(nexus);
		}
		return targets.isEmpty() ? null : targets.get(new Random().nextInt(targets.size()));
	}

	private static String pickAttacker() {
		List<String> able = new ArrayList<String>();
		for (String factionId : ATTACKERS) {
			if (pickSource(factionId) != null) able.add(factionId);
		}
		return able.isEmpty() ? null : able.get(new Random().nextInt(able.size()));
	}

	/** The colony the attack starts from. The Knights of Ludd can use one of the Church. Null if there is none. */
	private static MarketAPI pickSource(String factionId) {
		WeightedRandomPicker<MarketAPI> sources = new WeightedRandomPicker<MarketAPI>();
		addSources(sources, factionId);
		if (sources.isEmpty() && Factions.KOL.equals(factionId)) addSources(sources, Factions.LUDDIC_CHURCH);
		return sources.pick();
	}

	private static void addSources(WeightedRandomPicker<MarketAPI> sources, String factionId) {
		for (MarketAPI market : Misc.getFactionMarkets(factionId)) {
			if (market.isHidden() || market.getStarSystem() == null) continue;
			sources.add(market, market.getSize() * (Misc.isMilitary(market) ? MILITARY_WEIGHT : 1f));
		}
	}

	private static GenericRaidParams createParams(String factionId, CorruptedNexus target) {
		GenericRaidParams params = new GenericRaidParams(new Random(), true);
		params.factionId = factionId;
		params.source = pickSource(factionId);
		params.custom = target;
		params.prepDays = Threats.getSetting("cncs_attackWarningDays");
		params.payloadDays = FIGHT_DAYS;
		params.noun = "attack";
		params.forcesNoun = "attacking forces";
		params.memoryKey = ATTACK_KEY;

		int size = Math.min(Threats.getSetting("cncs_attackMaxSize"), Threats.getSetting("cncs_attackBaseSize")
				+ Nexuses.getCount() * Threats.getSetting("cncs_attackSizePerNexus"));
		int fleets = (size + LARGEST_FLEET - 1) / LARGEST_FLEET;
		for (int i = 0; i < fleets; i++) {
			// Spreads the size evenly.
			params.fleetSizes.add(size / fleets + (i < size % fleets ? 1 : 0));
		}
		return params;
	}

	/** For the console: starts an attack now. Returns what happened. */
	public static String hurry() {
		if (Nexuses.getCount() == 0) return "You have no Corrupted Nexus.";
		if (isUnderAttack()) return "An attack is already on its way.";
		return start().launch() ? "An attack is being prepared. See the intel screen."
				: "No Nexus is close enough to the center of the map, or none of the factions has a colony left.";
	}

	/** One line for the console. */
	public static String describe() {
		if (get() == null) {
			return "not started, " + Math.round(getDaysPlayed()) + " of " + Threats.getSetting("cncs_attackGraceDays")
					+ " days and " + Nexuses.getCount() + " of " + Threats.getSetting("cncs_attackNexuses") + " Nexuses";
		}
		return isUnderAttack() ? "attack in progress" : "next one in " + Math.round(get().daysUntilNext) + " days";
	}
}
