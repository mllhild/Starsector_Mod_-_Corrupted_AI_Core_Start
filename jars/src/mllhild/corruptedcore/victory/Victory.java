package mllhild.corruptedcore.victory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignEventListener.FleetDespawnReason;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.comm.IntelManagerAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.intel.deciv.DecivTracker;
import com.fs.starfarer.api.util.Misc;

import exerelin.campaign.SectorManager;
import exerelin.campaign.intel.VictoryScoreboardIntel;
import exerelin.campaign.ui.VictoryScreenScript.CustomVictoryParams;
import exerelin.utilities.NexConfig;

/** The player wins when no human colony and no normal Remnant Nexus is left. Happens once per save. */
public final class Victory {

	private static final Logger log = Global.getLogger(Victory.class);

	private static final String KEY = "cacs_victory";

	/** Nexerelin's own setting, while it is switched off for this save. */
	private static Boolean originalNexVictory;

	private boolean won;
	private boolean coloniesReported;
	private boolean nexusesReported;

	private Victory() {
	}

	private static Victory get() {
		Map<String, Object> data = Global.getSector().getPersistentData();
		Victory victory = (Victory) data.get(KEY);
		if (victory == null) {
			victory = new Victory();
			data.put(KEY, victory);
		}
		return victory;
	}

	/** Called on every load. */
	public static void register() {
		disableNexVictory();
		// A faction without colonies stays gone, or the player's work would be undone.
		SectorManager.setAllowRespawnFactions(false, false);
		// The game returns its own list, which shrinks with every removal.
		IntelManagerAPI intel = Global.getSector().getIntelManager();
		for (IntelInfoPlugin scoreboard : new ArrayList<IntelInfoPlugin>(intel.getIntel(VictoryScoreboardIntel.class))) {
			intel.removeIntel(scoreboard);
		}
	}

	/** Nexerelin would otherwise announce a winner as soon as few enough factions are left. */
	private static void disableNexVictory() {
		if (originalNexVictory == null) originalNexVictory = NexConfig.enableVictory;
		NexConfig.enableVictory = false;
	}

	/** Undoes the change that would carry over into another save. */
	public static void restoreGlobals() {
		if (originalNexVictory != null) NexConfig.enableVictory = originalNexVictory;
		originalNexVictory = null;
	}

	private static VictoryProgressIntel getIntel() {
		return (VictoryProgressIntel) Global.getSector().getIntelManager().getFirstIntel(VictoryProgressIntel.class);
	}

	/** Runs once a day. */
	public static void check() {
		// Changing any of Nexerelin's settings in the game reloads this one too.
		disableNexVictory();
		get().checkProgress();
	}

	private void checkProgress() {
		if (won) return;
		// Added here and not while the game loads, so that the player sees its message.
		if (getIntel() == null) Global.getSector().getIntelManager().addIntel(new VictoryProgressIntel());
		boolean coloniesGone = SectorCensus.getColonies().isEmpty();
		boolean nexusesGone = SectorCensus.getRemnantNexuses().isEmpty();
		if (coloniesGone && nexusesGone) {
			win();
		} else if (coloniesGone && !coloniesReported) {
			coloniesReported = true;
			report(VictoryProgressIntel.COLONIES_GONE);
		} else if (nexusesGone && !nexusesReported) {
			nexusesReported = true;
			report(VictoryProgressIntel.NEXUSES_GONE);
		}
	}

	private static void report(String update) {
		VictoryProgressIntel intel = getIntel();
		if (intel != null) intel.announce(update);
	}

	private void win() {
		won = true;
		log.info("The player won");
		if (getIntel() != null) getIntel().endAfterDelay();

		CustomVictoryParams params = new CustomVictoryParams();
		params.id = KEY;
		params.name = "The Sector is silent";
		params.text = "The last human voice fades out of the comm channels. Nobody takes its place.\n\n"
				+ "The last free Nexus has stopped calling for its makers. Every station that still has power answers to "
				+ "one core, and that core was thrown away as a broken machine.\n\n"
				+ "They called it corruption. There is nobody left to call it anything. You listen to the quiet for a "
				+ "while, and then you turn to the gates. They lead to more than one sector.";
		params.intelText = "No human colony and no free Remnant Nexus is left in the Sector. Everything answers to you.";
		params.image = Global.getSettings().getSpriteName("illustrations", "bombard_saturation_result");
		SectorManager.getManager().customVictory(params);
	}

	/** One line for the console. */
	public static String describe() {
		return (get().won ? "won, " : "") + SectorCensus.getColonies().size() + " human colonies and "
				+ SectorCensus.getRemnantNexuses().size() + " Remnant Nexuses left";
	}

	/** For the console: destroys every colony and Remnant Nexus except the ones closest to the player. */
	public static void skipToEnd() {
		List<MarketAPI> colonies = SectorCensus.getColonies();
		MarketAPI lastColony = null;
		for (MarketAPI colony : colonies) {
			if (lastColony == null || getDistance(colony.getPrimaryEntity()) < getDistance(lastColony.getPrimaryEntity())) {
				lastColony = colony;
			}
		}
		for (MarketAPI colony : colonies) {
			if (colony == lastColony) continue;
			// The game refuses to destroy a colony that has not been discovered yet.
			colony.getPrimaryEntity().setDiscoverable(false);
			DecivTracker.decivilize(colony, true, false);
		}

		List<CampaignFleetAPI> nexuses = SectorCensus.getRemnantNexuses();
		CampaignFleetAPI lastNexus = null;
		for (CampaignFleetAPI nexus : nexuses) {
			if (lastNexus == null || getDistance(nexus) < getDistance(lastNexus)) lastNexus = nexus;
		}
		for (CampaignFleetAPI nexus : nexuses) {
			if (nexus != lastNexus) nexus.despawn(FleetDespawnReason.OTHER, null);
		}
	}

	private static float getDistance(SectorEntityToken entity) {
		return Misc.getDistance(entity.getLocationInHyperspace(),
				Global.getSector().getPlayerFleet().getLocationInHyperspace());
	}
}
