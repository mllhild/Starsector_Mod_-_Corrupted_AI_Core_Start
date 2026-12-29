package mllhild.corruptedneuko;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.SkillSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Skills;

import mllhild.corruptedneuko.conquest.Conquest;
import mllhild.corruptedneuko.nexus.Nexuses;
import mllhild.corruptedneuko.progression.CoreInterfaceAbility;
import mllhild.corruptedneuko.threats.Threats;
import mllhild.corruptedneuko.victory.Victory;

/**
 * Turns the corrupted core rules on and off. Whether they are on is stored in the save, but the settings
 * and skill tags they change are global, so they are undone before another save is used.
 */
public final class CorruptedRules {

	private static final String ACTIVE_KEY = "$cncs_active";
	/** Set by the base game once the player has named their faction. */
	private static final String FACTION_NAMED_KEY = "$shownFactionConfigDialog";
	private static final String OFFICER_LIMIT_ID = "cncs_core_officers";
	private static final float EXTRA_OFFICERS = 20f;

	private static final List<String> CORRUPTED_APTITUDES = Arrays.asList(
			"cncs_aptitude_direct_control", "cncs_aptitude_swarm_protocols", "cncs_aptitude_nexus_dominion",
			"cncs_aptitude_scavenger");

	private static final Map<String, Float> originalSettings = new HashMap<String, Float>();
	private static final List<SkillSpecAPI> hiddenAptitudes = new ArrayList<SkillSpecAPI>();

	private CorruptedRules() {
	}

	public static boolean isActive() {
		return Global.getSector() != null && Global.getSector().getMemoryWithoutUpdate().getBoolean(ACTIVE_KEY);
	}

	public static void activate() {
		Global.getSector().getMemoryWithoutUpdate().set(ACTIVE_KEY, true);
		CoreInterfaceAbility.requestSlot();
		apply();
	}

	static void apply() {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		stats.getOfficerNumber().modifyFlat(OFFICER_LIMIT_ID, EXTRA_OFFICERS, "Corrupted cores");

		Global.getSector().getCharacterData().addHullMod(CorruptedHulls.CONVERSION);
		CoreInterfaceAbility.grant(Global.getSector().getPlayerFleet());
		// The player never keeps a colony, so the game should not ask them to name a faction after the first one.
		Global.getSector().getMemoryWithoutUpdate().set(FACTION_NAMED_KEY, true);
		Nexuses.register();
		Conquest.register();
		Threats.register();
		Victory.register();
	}

	/**
	 * Call once per load, but not before the campaign runs. The mod "Corrupted AI Core Start" changes the same settings,
	 * and puts the normal ones back while a game loads. If this ran earlier, that could undo it.
	 */
	static void changeGlobals() {
		override("xpGainMult", 0f);
		lockLevel(Global.getSector().getPlayerStats().getLevel());
		override("officerSalaryBase", 0f);
		override("officerSalaryPerLevel", 0f);
		hideOtherAptitudes();
		Victory.changeGlobals();
	}

	/** XP is taken back by CorruptedFleetScript, but must not cause a level-up before that. */
	public static void lockLevel(int level) {
		override("playerMaxLevel", (float) level);
	}

	static void restoreGlobals() {
		Victory.restoreGlobals();
		for (Map.Entry<String, Float> entry : originalSettings.entrySet()) {
			Global.getSettings().setFloat(entry.getKey(), entry.getValue());
		}
		originalSettings.clear();

		for (SkillSpecAPI aptitude : hiddenAptitudes) {
			aptitude.getTags().remove(Skills.TAG_NPC_ONLY);
		}
		hiddenAptitudes.clear();
		for (String id : CORRUPTED_APTITUDES) {
			Global.getSettings().getSkillSpec(id).addTag(Skills.TAG_NPC_ONLY);
		}
	}

	private static void override(String key, float value) {
		SettingsAPI settings = Global.getSettings();
		if (!originalSettings.containsKey(key)) {
			originalSettings.put(key, settings.getFloat(key));
		}
		settings.setFloat(key, value);
	}

	/** The character screen skips a skill tree whose aptitude is tagged npc_only. */
	private static void hideOtherAptitudes() {
		for (String id : Global.getSettings().getSkillIds()) {
			SkillSpecAPI spec = Global.getSettings().getSkillSpec(id);
			if (!spec.isAptitudeEffect()) continue;
			if (CORRUPTED_APTITUDES.contains(id)) {
				spec.getTags().remove(Skills.TAG_NPC_ONLY);
			} else if (!spec.hasTag(Skills.TAG_NPC_ONLY)) {
				spec.addTag(Skills.TAG_NPC_ONLY);
				hiddenAptitudes.add(spec);
			}
		}
	}

	/** Names of the skill trees the character screen should currently show. */
	public static List<String> getVisibleAptitudes() {
		List<String> visible = new ArrayList<String>();
		for (String id : Global.getSettings().getSkillIds()) {
			SkillSpecAPI spec = Global.getSettings().getSkillSpec(id);
			if (spec.isAptitudeEffect() && !spec.hasTag(Skills.TAG_NPC_ONLY)) {
				visible.add(spec.getGoverningAptitudeName());
			}
		}
		return visible;
	}
}
