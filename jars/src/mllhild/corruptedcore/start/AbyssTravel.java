package mllhild.corruptedcore.start;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.util.Misc;

/** The Abyss slows a Neuko that the Dwellers corrupted less than other fleets. */
public final class AbyssTravel {

	private static final String ID = "cacs_abyss_travel";
	/** The game's own slowdown lasts as long after leaving the Abyss. */
	private static final float DAYS = 0.1f;

	private AbyssTravel() {
	}

	/** Call every frame. Takes back a part of the slowdown that the game applies at the same place. */
	public static void apply(CampaignFleetAPI fleet) {
		if (CorruptedStart.getOrigin() != Origin.NEUKO) return;
		float depth = Misc.getAbyssalDepth(fleet);
		if (depth <= 0f) return;

		float slowdown = (1f - HyperspaceTerrainPlugin.ABYSS_BURN_MULT) * depth;
		float share = Global.getSettings().getFloat("cacs_neukoAbyssSlowdownPercent") / 100f;
		fleet.getStats().addTemporaryModMult(DAYS, ID, "Corrupted by the Dwellers",
				(1f - slowdown * share) / (1f - slowdown), fleet.getStats().getFleetwideMaxBurnMod());
	}
}
