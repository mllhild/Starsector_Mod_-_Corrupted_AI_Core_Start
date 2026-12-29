package mllhild.corruptedneuko;

import data.scripts.crewReplacer_Main;

/** Registers the drones as replacements for crew, heavy machinery and marines in Crew Replacer. */
public final class Drones {

	public static final String WORK_DRONE = "cncs_work_drone";
	public static final String MARINE_DRONE = "cncs_marine_drone";

	public static final float WORK_DRONE_POWER = 10f;
	public static final float MARINE_DRONE_POWER = 1f;

	public static final String[] WORK_JOBS = {
			"salvage_crew", "salvage_heavyMachinery", "survey_crew", "survey_heavyMachinery"
	};
	/** Heavy armaments are not replaced: a marine drone carries them, like a marine does. */
	public static final String[] MARINE_JOBS = {
			"raiding_marines", "Mission_hijack_marines", "nex_groundBattle_marines", "nex_groundBattle_tankCrew"
	};

	private static final float PRIORITY = 5f;

	private Drones() {
	}

	public static void register() {
		for (String job : WORK_JOBS) {
			crewReplacer_Main.getJob(job).addNewCrew(WORK_DRONE, WORK_DRONE_POWER, PRIORITY);
		}
		for (String job : MARINE_JOBS) {
			crewReplacer_Main.getJob(job).addNewCrew(MARINE_DRONE, MARINE_DRONE_POWER, PRIORITY);
		}
	}
}
