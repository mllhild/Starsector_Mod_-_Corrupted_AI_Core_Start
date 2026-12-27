package mllhild.corruptedcore.voice;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;

/**
 * What the core has something to say about. Every deed is counted, and the more often the core does it, the less sane
 * its monologue is. The monologues are in data/strings/strings.json, and the pictures in data/config/settings.json.
 */
public enum Deed {

	/** A human colony fell, by conquest or by bombardment. */
	COLONY("colony", 12, 4),
	/** The player destroyed a Remnant Nexus. */
	REMNANT_NEXUS("remnantNexus", 8, 3),
	/** The player put a beta core into a new Nexus. */
	DAMAGED_NEXUS("damagedNexus", 3, 1),
	/** The player put an alpha core into a Nexus. */
	INTACT_NEXUS("intactNexus", 3, 1);

	private static final String CATEGORY = "cacs_monologues";

	private final String id;
	private final int monologues;
	/** Once all monologues were shown, this many of the last ones repeat. */
	private final int repeated;

	Deed(String id, int monologues, int repeated) {
		this.id = id;
		this.monologues = monologues;
		this.repeated = repeated;
	}

	private String getKey() {
		return "$cacs_deeds_" + id;
	}

	public int getCount() {
		return Global.getSector().getMemoryWithoutUpdate().getInt(getKey());
	}

	/** Counts the deed, and returns what the core says about it. The place is the name of a colony or star system. */
	public Monologue commit(String place) {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.set(getKey(), getCount() + 1);
		return getMonologue(pickMonologue(getCount()), place);
	}

	public int getMonologues() {
		return monologues;
	}

	/** The first monologue has number 1. This does not count as a deed. */
	public Monologue getMonologue(int number, String place) {
		String text = Global.getSettings().getString(CATEGORY, id + "_" + number);
		return new Monologue("cacs_" + id + "_" + number, text.replace("$name", place));
	}

	private int pickMonologue(int count) {
		if (count <= monologues) return count;
		return monologues - repeated + 1 + (count - monologues - 1) % repeated;
	}
}
