package mllhild.corruptedneuko.progression;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;

import mllhild.corruptedneuko.CorruptedRules;

/** The player's level, which only rises by consuming AI cores. */
public final class CoreProgression {

	/** The base game's cores that can be consumed or corrupted, weakest first. Neuko cores have their own screen. */
	public static final List<String> CORES = Collections.unmodifiableList(Arrays.asList(
			Commodities.GAMMA_CORE, Commodities.BETA_CORE, Commodities.ALPHA_CORE, Commodities.OMEGA_CORE));

	/** Points gained towards the next level. */
	private static final String POINTS_KEY = "$cncs_corePoints";

	private CoreProgression() {
	}

	public static int getMaxLevel() {
		return Global.getSettings().getInt("cncs_maxLevel");
	}

	public static boolean isAtMaxLevel() {
		return Global.getSector().getPlayerStats().getLevel() >= getMaxLevel();
	}

	public static int getCoreValue(String coreId) {
		return Global.getSettings().getInt("cncs_corePoints_" + coreId);
	}

	public static int getPoints() {
		return Global.getSector().getMemoryWithoutUpdate().getInt(POINTS_KEY);
	}

	/** Going from level N to N+1 costs N points. */
	public static int getPointsForNextLevel() {
		return Global.getSector().getPlayerStats().getLevel();
	}

	/** Consumes one core from the player's cargo. Returns the number of levels gained. */
	public static int consume(String coreId) {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (isAtMaxLevel() || fleet.getCargo().getCommodityQuantity(coreId) < 1f) return 0;
		fleet.getCargo().removeCommodity(coreId, 1f);

		int points = getPoints() + getCoreValue(coreId);
		int levels = 0;
		while (!isAtMaxLevel() && points >= getPointsForNextLevel()) {
			points -= getPointsForNextLevel();
			gainLevel();
			levels++;
		}
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.set(POINTS_KEY, isAtMaxLevel() ? 0 : points);

		// Combat readiness depends on the point budget, which depends on the level.
		if (levels > 0) fleet.getFleetData().setSyncNeeded();
		return levels;
	}

	private static void gainLevel() {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		int level = stats.getLevel() + 1;
		int skillPoints = stats.getPoints();
		int storyPoints = stats.getStoryPoints();

		CorruptedRules.lockLevel(level);
		stats.setLevel(level);
		matchXP();
		stats.setPoints(skillPoints + 1);
		stats.setStoryPoints(storyPoints + Global.getSettings().getInt("cncs_storyPointsPerLevel"));
	}

	/** Holds XP at the start of the current level, so XP from salvage, raids and missions has no effect. */
	public static void matchXP() {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		long xp = Global.getSettings().getLevelupPlugin().getXPForLevel(stats.getLevel());
		if (stats.getXP() != xp) stats.setXP(xp);
	}
}
