package mllhild.corruptedneuko.threats;

import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;

import mllhild.corruptedneuko.voice.Texts;

/** Remnant fleets led by Omega that come after the player, one at a time. Starts once and never ends. */
public final class OmegaHunt {

	private static final String KEY = "cncs_omegaHunt";
	private static final float RETRY_DAYS = 1f;

	private final String reason;
	private float daysUntilNext;
	/** Null between two hunts. */
	private CampaignFleetAPI hunters;

	private OmegaHunt(String reason) {
		this.reason = reason;
		daysUntilNext = Threats.pickDays("cncs_firstHuntDays");
	}

	/** Returns null if the hunt has not started. */
	static OmegaHunt get() {
		return (OmegaHunt) Global.getSector().getPersistentData().get(KEY);
	}

	/** Does nothing if the hunt is already on. The reason is a full sentence for the intel screen. */
	static void start(String reason) {
		if (get() != null) return;
		Map<String, Object> data = Global.getSector().getPersistentData();
		data.put(KEY, new OmegaHunt(reason));
		Global.getSector().getIntelManager().addIntel(new OmegaHuntIntel());
	}

	static void advance(float days) {
		if (get() == null) {
			int level = Threats.getSetting("cncs_huntLevel");
			if (Global.getSector().getPlayerStats().getLevel() >= level) start(Texts.get("omegaHunt.cause.level", "level", "" + level));
			return;
		}
		get().advanceHunters(days);
	}

	private void advanceHunters(float days) {
		if (hunters != null) {
			if (hunters.isAlive() && hunters.hasScriptOfClass(HunterAI.class)) return;
			hunters = null;
			daysUntilNext = HuntTier.getCurrent().getDaysBetweenHunts();
		}
		daysUntilNext -= days;
		if (daysUntilNext <= 0f) sendHunters();
	}

	private boolean sendHunters() {
		CampaignFleetAPI player = Global.getSector().getPlayerFleet();
		hunters = OmegaHunters.spawn(player, HuntTier.getCurrent());
		if (hunters == null) {
			daysUntilNext = RETRY_DAYS;
			return false;
		}
		OmegaHuntIntel intel = (OmegaHuntIntel) Global.getSector().getIntelManager().getFirstIntel(OmegaHuntIntel.class);
		if (intel != null) intel.announceHunters();
		return true;
	}

	/**
	 * For the console: starts the hunt if necessary and sends a fleet now. False if one is already on its way, or if
	 * the game could not create one.
	 */
	public static boolean hurry() {
		start(Texts.get("omegaHunt.cause.console"));
		return !get().isFleetHunting() && get().sendHunters();
	}

	String getReason() {
		return reason;
	}

	boolean isFleetHunting() {
		return hunters != null && hunters.isAlive();
	}

	/** One line for the console. */
	public static String describe() {
		OmegaHunt hunt = get();
		if (hunt == null) return "not started";
		HuntTier tier = HuntTier.getCurrent();
		return "started (" + hunt.reason + ") tier " + tier.getLevel() + ", " + (hunt.isFleetHunting()
				? "hunters in " + hunt.hunters.getContainingLocation().getName()
				: "next fleet in " + Math.round(hunt.daysUntilNext) + " days");
	}
}
