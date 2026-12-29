package mllhild.corruptedneuko.threats;

import com.fs.starfarer.api.Global;

/** Everything that comes after the player: the Omega hunt and the attacks on their Nexuses. */
public final class Threats {

	private Threats() {
	}

	/** Called on every load, because the listener is not saved. */
	public static void register() {
		Global.getSector().addTransientListener(new ThreatListener());
	}

	/** Runs while the game is not paused. */
	public static void advance(float days) {
		OmegaHunt.advance(days);
		NexusAttacks.advance(days);
	}

	static int getSetting(String key) {
		return Global.getSettings().getInt(key);
	}

	/** A random number from the two settings that end in Min and Max. */
	static float pickDays(String prefix) {
		int min = getSetting(prefix + "Min");
		int max = getSetting(prefix + "Max");
		return min + (float) Math.random() * (max - min);
	}
}
