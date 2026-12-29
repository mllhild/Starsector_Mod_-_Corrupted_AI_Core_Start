package mllhild.corruptedneuko.threats;

import mllhild.corruptedneuko.nexus.Nexuses;
import mllhild.corruptedneuko.voice.Texts;

/** How seriously Omega takes the player. Depends on the number of their Nexuses, and can go down again. */
enum HuntTier {

	SHARD(1, 0, 0),
	SHARDS(2, 0, 0),
	FACET(1, 1, 0),
	TESSERACT(2, 0, 1);

	final int shards;
	final int facets;
	final int tesseracts;

	HuntTier(int shards, int facets, int tesseracts) {
		this.shards = shards;
		this.facets = facets;
		this.tesseracts = tesseracts;
	}

	static HuntTier getCurrent() {
		HuntTier current = SHARD;
		for (HuntTier tier : values()) {
			if (Nexuses.getCount() >= tier.getSetting("nexuses")) current = tier;
		}
		return current;
	}

	private int getSetting(String name) {
		return Threats.getSetting("cncs_hunt" + getLevel() + "_" + name);
	}

	int getLevel() {
		return ordinal() + 1;
	}

	/** The Omega ships in a hunting fleet, in words. */
	String getLeaders() {
		return Texts.get("omegaHunt.leaders_" + getLevel());
	}

	/** Size of the Remnant fleet, without the Omega ships. */
	int getRemnantPoints() {
		return getSetting("points");
	}

	int getDaysBetweenHunts() {
		return getSetting("days");
	}
}
