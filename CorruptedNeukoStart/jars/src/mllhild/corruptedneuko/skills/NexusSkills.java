package mllhild.corruptedneuko.skills;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.CharacterStatsSkillEffect;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;

/**
 * The Nexus Dominion tree. The nexus package asks whether a skill is known when it needs to, so the effect classes
 * that the .skill files name only hold the descriptions.
 */
public enum NexusSkills {

	RAPID_ASSEMBLY("cncs_rapid_assembly", "cncs_rapidAssemblyPercent"),
	DEEP_EXTRACTION("cncs_deep_extraction", "cncs_deepExtractionPercent"),
	DRONE_FOUNDRY("cncs_drone_foundry", "cncs_droneFoundryStoragePercent"),
	ENDLESS_LABOR("cncs_endless_labor", "cncs_endlessLaborStoragePercent"),
	ROOTED_DEFENSES("cncs_rooted_defenses", "cncs_rootedDefensesPercent"),
	SLEEPLESS_WATCH("cncs_sleepless_watch", null),
	FALSE_LEDGERS("cncs_false_ledgers", "cncs_falseLedgersPercent"),
	PARASITIC_CONSTRUCTION("cncs_parasitic_construction", "cncs_parasiticConstructionPercent"),
	PERFECT_REPLICATION("cncs_perfect_replication", "cncs_perfectReplicationPercent"),
	CHORUS("cncs_chorus", null);

	private final String id;
	private final String percentSetting;

	NexusSkills(String id, String percentSetting) {
		this.id = id;
		this.percentSetting = percentSetting;
	}

	public boolean isKnown() {
		return Global.getSector().getPlayerStats().hasSkill(id);
	}

	/** The size of the skill's bonus or discount. */
	public int getPercent() {
		return Global.getSettings().getInt(percentSetting);
	}

	private abstract static class Description implements CharacterStatsSkillEffect {
		@Override
		public void apply(MutableCharacterStatsAPI stats, String id, float level) {
		}

		@Override
		public void unapply(MutableCharacterStatsAPI stats, String id) {
		}

		@Override
		public String getEffectPerLevelDescription() {
			return null;
		}

		@Override
		public ScopeDescription getScopeDescription() {
			return ScopeDescription.FLEET;
		}
	}

	public static class RapidAssembly extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "+" + RAPID_ASSEMBLY.getPercent() + "% ship production capacity from every Corrupted Nexus";
		}
	}

	public static class DeepExtraction extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "+" + DEEP_EXTRACTION.getPercent() + "% supplies, fuel, metal and transplutonics from every "
					+ "Corrupted Nexus";
		}
	}

	public static class DroneFoundry extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Marine drones are built twice as fast, and every Corrupted Nexus stores "
					+ DRONE_FOUNDRY.getPercent() + "% more of them";
		}
	}

	public static class EndlessLabor extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Work drones are built twice as fast, and every Corrupted Nexus stores "
					+ ENDLESS_LABOR.getPercent() + "% more of them";
		}
	}

	public static class RootedDefenses extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Fleets that guard a Corrupted Nexus are " + ROOTED_DEFENSES.getPercent() + "% larger";
		}
	}

	public static class SleeplessWatch extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Destroyed guard fleets of a Corrupted Nexus are replaced twice as fast";
		}
	}

	public static class FalseLedgers extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "+" + FALSE_LEDGERS.getPercent() + "% credits from every Corrupted Nexus";
		}
	}

	public static class ParasiticConstruction extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Building or converting a Corrupted Nexus takes " + PARASITIC_CONSTRUCTION.getPercent()
					+ "% less material, but still a corrupted core";
		}
	}

	public static class PerfectReplication extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Ships and weapons from a Corrupted Nexus cost " + PERFECT_REPLICATION.getPercent()
					+ "% less credits and production capacity";
		}
	}

	public static class Chorus extends Description {
		@Override
		public String getEffectDescription(float level) {
			return "Every Corrupted Nexus gives " + Global.getSettings().getInt("cncs_chorusPointsPerNexus")
					+ " Automated Ship Points instead of " + Global.getSettings().getInt("cncs_shipPointsPerNexus");
		}
	}
}
