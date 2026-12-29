package mllhild.corruptedneuko;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

import mllhild.corruptedneuko.nexus.Nexuses;

/** The points that limit how many corrupted ships the player can keep at normal combat readiness. */
public final class AutomatedPoints {

	/** Dynamic stat that skills use to raise the budget. */
	public static final String BUDGET_MOD = "cncs_ship_points";
	/** Dynamic stat that skills use to lower the multiplier of installed cores. */
	public static final String CORE_MULTIPLIER_MOD = "cncs_core_multiplier";

	private static final String CACHE_KEY = "cncs_readiness_share";

	private AutomatedPoints() {
	}

	public static int getBudget() {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		float base = Global.getSettings().getFloat("cncs_startingShipPoints")
				+ (stats.getLevel() - 1) * Global.getSettings().getFloat("cncs_shipPointsPerLevel")
				+ Nexuses.getShipPoints();
		return Math.round(stats.getDynamic().getMod(BUDGET_MOD).computeEffective(base));
	}

	/** The points one corrupted ship uses: its deployment points times the multiplier of the core commanding it. */
	public static int getCost(FleetMemberAPI member) {
		return Math.round(member.getDeploymentPointsCost() * getCoreMultiplier(member.getCaptain()));
	}

	/** The player's own core counts as no core, so the flagship always costs 1x. */
	private static float getCoreMultiplier(PersonAPI captain) {
		if (!CoreOfficers.isCorruptedCore(captain)) return 1f;
		float multiplier = 1f + (float) Math.ceil(captain.getStats().getLevel() / 2f);
		multiplier = Global.getSector().getPlayerStats().getDynamic().getMod(CORE_MULTIPLIER_MOD)
				.computeEffective(multiplier);
		return Math.max(1f, multiplier);
	}

	/** Mothballed ships are free, and so are ships that aren't converted, because neither can fight. */
	public static int getUsed(FleetDataAPI fleet) {
		int used = 0;
		for (FleetMemberAPI member : fleet.getMembersListCopy()) {
			if (!member.isMothballed() && CorruptedHulls.isCorrupted(member)) used += getCost(member);
		}
		return used;
	}

	/**
	 * The part of normal combat readiness that ships can reach: budget divided by use, from 0 to 1. The cache is
	 * cleared whenever the game updates the fleet.
	 */
	public static float getReadinessShare(FleetDataAPI fleet) {
		Float cached = (Float) fleet.getCacheClearedOnSync().get(CACHE_KEY);
		if (cached != null) return cached;

		int used = getUsed(fleet);
		float share = used <= 0 ? 1f : Math.min(1f, (float) getBudget() / used);
		fleet.getCacheClearedOnSync().put(CACHE_KEY, share);
		return share;
	}
}
