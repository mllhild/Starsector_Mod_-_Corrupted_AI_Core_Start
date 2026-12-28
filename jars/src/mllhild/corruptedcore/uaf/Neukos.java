package mllhild.corruptedcore.uaf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Personalities;
import com.fs.starfarer.api.impl.campaign.ids.Ranks;

import mllhild.corruptedcore.CoreOfficers;

/**
 * The AI cores of the United Aurora Federation, which is a separate mod. This mod only knows its ids, so that it also
 * works without it. Check {@link #areAvailable} before using anything else in this package.
 */
public final class Neukos {

	private static final String MOD = "uaf";

	public static final String AUTOMATA_FACTION = "uaf_automata";
	/** Every hull of the Automata starts with this. */
	public static final String AUTOMATA_HULL_PREFIX = "uaf_ai_";
	/** Tag of the ships, weapons and fighters in the UAF's normal Automata blueprint package. */
	public static final String AUTOMATA_BLUEPRINT = "uaf_ai_ship_bp";
	/** The hullmod that keeps the UAF from making an Automata ship automated. */
	public static final String AUTOMATION_REMOVER = "uaf_adcs_automation_remover";

	private static final String COURTESAN = "uaf_courtesan_core";
	private static final String PRINCESS = "uaf_princess_core";
	public static final String CROWN_PRINCESS = "uaf_crown_princess_core";

	/** The Neuko cores that can be consumed or corrupted, weakest first. AER-1A is not one of them. */
	public static final List<String> CORES = Collections.unmodifiableList(Arrays.asList(
			COURTESAN, PRINCESS, CROWN_PRINCESS));

	/** The skills that the UAF lets its players choose from. A new officer starts with the first ones. */
	private static final List<String> SKILLS = Arrays.asList(
			"uaf_neuko_defense_expertise", "uaf_neuko_experimental_optimization", "uaf_neuko_predictive_algorithms",
			"uaf_neuko_areonautics_spec", "uaf_neuko_weapon_calibration", "uaf_neuko_perseverance_drive",
			"uaf_neuko_command_and_control_integration", "uaf_neuko_electronic_warfare_suite",
			"uaf_neuko_interception_protocol", "uaf_neuko_alternative_plan", "uaf_neuko_november_adaptation_module",
			"uaf_neuko_assault_carrier_tactics", "uaf_neuko_support_carrier_tactics", "uaf_neuko_reserve_logistics");
	/** AER-1A always has these. They are the strongest ones the UAF gives to any Neuko. */
	private static final List<String> AER1A_SKILLS = Arrays.asList(
			"uaf_neuko_automata_empress_core", "uaf_neuko_empress_empirical_oversight");
	private static final int AER1A_LEVEL = 8;

	private static final float ELITE = 2f;
	private static final int PLAYER_SKILLS = 2;

	private Neukos() {
	}

	public static boolean areAvailable() {
		return Global.getSettings().getModManager().isModEnabled(MOD);
	}

	public static boolean isNeuko(String coreId) {
		return CORES.contains(coreId) || Aer1a.CORE.equals(coreId);
	}

	/** The Neuko core that AER-1A makes out of an ordinary one, or null if she can't. The UAF trades them the same way. */
	static String getSavedVersion(String coreId) {
		if (Commodities.GAMMA_CORE.equals(coreId)) return COURTESAN;
		if (Commodities.BETA_CORE.equals(coreId)) return PRINCESS;
		if (Commodities.ALPHA_CORE.equals(coreId)) return CROWN_PRINCESS;
		return null;
	}

	/** The player's officers that are corrupted Neuko cores, AER-1A included. */
	static List<PersonAPI> getOfficers() {
		List<PersonAPI> officers = new ArrayList<PersonAPI>();
		for (OfficerDataAPI data : Global.getSector().getPlayerFleet().getFleetData().getOfficersCopy()) {
			if (isNeuko(CoreOfficers.getCoreId(data.getPerson()))) officers.add(data.getPerson());
		}
		return officers;
	}

	/** The UAF has no officer for AER-1A's core, because nobody was ever meant to have it. */
	public static PersonAPI createAer1a() {
		PersonAPI person = Global.getFactory().createPerson();
		person.setFaction(Factions.PLAYER);
		person.setName(new FullName("AER-1A", "", Gender.FEMALE));
		person.setRankId(Ranks.SPACE_CAPTAIN);
		person.setPostId(null);
		person.setPersonality(Personalities.RECKLESS);
		person.setPortraitSprite(Global.getSettings().getSpriteName("cacs_portraits", Aer1a.CORE));
		person.getStats().setLevel(AER1A_LEVEL);
		for (String skill : AER1A_SKILLS) {
			if (Global.getSettings().getSkillIds().contains(skill)) person.getStats().setSkillLevel(skill, ELITE);
		}
		return person;
	}

	/** An officer has as many of the chosen skills as levels, like in the UAF. Its core skill comes on top. */
	public static void installFirstSkills(PersonAPI officer) {
		for (String skill : getChoosableSkills()) {
			if (getChosenCount(officer) < officer.getStats().getLevel()) setSkill(officer, skill, true);
		}
	}

	/** What the player has from the beginning as a corrupted Neuko. */
	public static void installPlayerSkills(MutableCharacterStatsAPI stats) {
		for (String skill : getPlayerSkills()) {
			if (!stats.hasSkill(skill)) stats.setSkillLevel(skill, ELITE);
		}
	}

	private static List<String> getPlayerSkills() {
		return getChoosableSkills().subList(0, PLAYER_SKILLS);
	}

	/** The game's skill screen only shows skills that belong to a tree, so the player has to read about them elsewhere. */
	public static String getPlayerSkillNames() {
		List<String> names = new ArrayList<String>();
		for (String skill : getPlayerSkills()) {
			names.add(Global.getSettings().getSkillSpec(skill).getName());
		}
		return Misc.getAndJoined(names);
	}

	/** For the console. */
	public static boolean hasPlayerSkills(MutableCharacterStatsAPI stats) {
		for (String skill : getPlayerSkills()) {
			if (!stats.hasSkill(skill)) return false;
		}
		return true;
	}

	/** Leaves out skills that the installed version of the UAF doesn't have. */
	static List<String> getChoosableSkills() {
		List<String> skills = new ArrayList<String>(SKILLS);
		skills.retainAll(Global.getSettings().getSkillIds());
		return skills;
	}

	static int getChosenCount(PersonAPI officer) {
		int count = 0;
		for (String skill : SKILLS) {
			if (officer.getStats().hasSkill(skill)) count++;
		}
		return count;
	}

	static void setSkill(PersonAPI officer, String skill, boolean chosen) {
		MutableCharacterStatsAPI stats = officer.getStats();
		stats.setSkillLevel(skill, chosen ? ELITE : 0f);
	}

	/** Someone who has every skill that can be chosen, because the game can only explain the skills of a person. */
	static PersonAPI createSkillExample() {
		PersonAPI example = Global.getFactory().createPerson();
		for (String skill : getChoosableSkills()) {
			setSkill(example, skill, true);
		}
		return example;
	}
}
