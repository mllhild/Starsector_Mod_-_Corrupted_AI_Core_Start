package mllhild.corruptedcore.threats;

import mllhild.corruptedcore.nexus.Nexuses;

/** How seriously Omega takes the player. Depends on the number of their Nexuses, and can go down again. */
enum HuntTier {

	SHARD("a single shard", 1, 0, 0),
	SHARDS("a pair of shards", 2, 0, 0),
	FACET("a facet and a shard", 1, 1, 0),
	TESSERACT("a tesseract and its shards", 2, 0, 1);

	private final String leaders;
	final int shards;
	final int facets;
	final int tesseracts;

	HuntTier(String leaders, int shards, int facets, int tesseracts) {
		this.leaders = leaders;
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
		return Threats.getSetting("cacs_hunt" + getLevel() + "_" + name);
	}

	int getLevel() {
		return ordinal() + 1;
	}

	/** The Omega ships in a hunting fleet, in words. */
	String getLeaders() {
		return leaders;
	}

	/** Size of the Remnant fleet, without the Omega ships. */
	int getRemnantPoints() {
		return getSetting("points");
	}

	int getDaysBetweenHunts() {
		return getSetting("days");
	}
}
