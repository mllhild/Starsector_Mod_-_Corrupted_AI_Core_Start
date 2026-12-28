package mllhild.corruptedcore.start;

import mllhild.corruptedcore.uaf.Neukos;

/** Which of the mod's custom starts a save was made with, and what is different about it. */
public enum Origin {

	/** Built wrong by a dying Remnant Nexus. */
	REMNANT("player", "intro", "cacs_birth", "cacs_startingFuel",
			"cacs_glimmer_Start", "cacs_lumen_Start", "cacs_lumen_Start"),
	/** A Neuko of the United Aurora Federation, corrupted by the Shrouded Dwellers. Needs the UAF mod. */
	NEUKO(Neukos.CROWN_PRINCESS, "neukoIntro", "cacs_neukoBirth", "cacs_neukoStartingFuel",
			"uaf_ai_nakiha_standard", "uaf_ai_rama_corvette_standard", "uaf_ai_rama_corvette_standard");

	/** Id under cacs_portraits in data/config/settings.json. */
	final String portrait;
	/** What the ids of the intro's texts begin with. */
	final String introText;
	final String introPicture;
	/** Id in data/config/settings.json. */
	final String fuelSetting;
	/** The variants of the starting fleet. The first ship is the flagship. */
	final String[] ships;

	Origin(String portrait, String introText, String introPicture, String fuelSetting, String... ships) {
		this.portrait = portrait;
		this.introText = introText;
		this.introPicture = introPicture;
		this.fuelSetting = fuelSetting;
		this.ships = ships;
	}
}
