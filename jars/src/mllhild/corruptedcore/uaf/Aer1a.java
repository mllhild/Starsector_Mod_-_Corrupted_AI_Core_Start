package mllhild.corruptedcore.uaf;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;

import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.voice.Notice;
import mllhild.corruptedcore.voice.Texts;

/**
 * The machine queen of Lunamun, and a shard of Omega that wants to serve humans. Once the player destroys Lunamun, she
 * insists on coming along.
 */
public final class Aer1a {

	/** An item of this mod, not of the UAF. See data/campaign/commodities.csv. */
	public static final String CORE = "cacs_aer1a_core";
	/** Her id in the UAF. */
	static final String PERSON = "uaf_roboqueen";

	private static final String LUNAMUN = "uaf_lunamun_market";
	private static final String WAITING_KEY = "$cacs_aer1aWaiting";
	private static final String JOINED_KEY = "$cacs_aer1aJoined";

	private Aer1a() {
	}

	/** Called on every load, because the screen that waits to be shown is not saved. */
	public static void register() {
		if (Global.getSector().getMemoryWithoutUpdate().getBoolean(WAITING_KEY)) new Aer1aDialog().showWhenFree();
	}

	/** Call after the player has destroyed a colony. */
	public static void colonyDestroyed(String marketId) {
		if (LUNAMUN.equals(marketId) && Neukos.areAvailable()) meet();
	}

	/** Shows the conversation as soon as no other screen is open, but only once in a game. */
	public static boolean meet() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		if (memory.getBoolean(WAITING_KEY) || memory.getBoolean(JOINED_KEY)) return false;
		memory.set(WAITING_KEY, true);
		new Aer1aDialog().showWhenFree();
		return true;
	}

	/** The end of the conversation. */
	static void join() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.unset(WAITING_KEY);
		memory.set(JOINED_KEY, true);
		getCargo().addCommodity(CORE, 1f);
		Notice.send(Texts.get("aer1a.notice"), Texts.get("aer1a.outcome.core"));
	}

	/** She works from the hold as well as from a ship. */
	static boolean isWithPlayer() {
		return getCargo().getCommodityQuantity(CORE) >= 1f || CoreOfficers.find(CORE) != null;
	}

	private static CargoAPI getCargo() {
		return Global.getSector().getPlayerFleet().getCargo();
	}
}
