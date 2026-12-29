package mllhild.corruptedneuko.skills;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.CharacterStatsSkillEffect;
import com.fs.starfarer.api.characters.FleetStatsSkillEffect;
import com.fs.starfarer.api.characters.LevelBasedEffect;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.fleet.MutableFleetStatsAPI;
import com.fs.starfarer.api.impl.campaign.ids.Skills;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.campaign.skills.HullRestoration;

/** New effects in the Scavenger tree. The .skill files name these classes. */
public final class ScavengerSkills {

	private static final String HULL_RECLAMATION = "cncs_hull_reclamation";

	private ScavengerSkills() {
	}

	/**
	 * The base game's script for repairing d-mods looks for its own Hull Restoration skill, so the player gets that
	 * skill along with Hull Reclamation. It is in a hidden tree, and all the effects come from it.
	 */
	public static void matchHullRestoration(MutableCharacterStatsAPI stats) {
		float level = stats.getSkillLevel(HULL_RECLAMATION) > 0f ? 1f : 0f;
		if (stats.getSkillLevel(Skills.HULL_RESTORATION) != level) {
			stats.setSkillLevel(Skills.HULL_RESTORATION, level);
		}
	}

	private abstract static class FleetEffect implements FleetStatsSkillEffect {
		@Override
		public String getEffectPerLevelDescription() {
			return null;
		}

		@Override
		public ScopeDescription getScopeDescription() {
			return ScopeDescription.FLEET;
		}
	}

	private abstract static class FewerLosses extends FleetEffect {

		private final String stat;

		FewerLosses(String stat) {
			this.stat = stat;
		}

		static int getReduction() {
			return Global.getSettings().getInt("cncs_droneLossReductionPercent");
		}

		@Override
		public void apply(MutableFleetStatsAPI stats, String id, float level) {
			stats.getDynamic().getStat(stat).modifyMult(id, 1f - getReduction() / 100f, "Self-Repairing Drones");
		}

		@Override
		public void unapply(MutableFleetStatsAPI stats, String id) {
			stats.getDynamic().getStat(stat).unmodify(id);
		}
	}

	public static class FewerSalvageLosses extends FewerLosses {
		public FewerSalvageLosses() {
			super(Stats.NON_COMBAT_CREW_LOSS_MULT);
		}

		@Override
		public String getEffectDescription(float level) {
			return "-" + getReduction() + "% work drones lost in salvage operations";
		}
	}

	public static class FewerRaidLosses extends FewerLosses {
		public FewerRaidLosses() {
			super(Stats.PLANETARY_OPERATIONS_CASUALTIES_MULT);
		}

		@Override
		public String getEffectDescription(float level) {
			return "-" + getReduction() + "% marine drones lost in raids and ground battles";
		}
	}

	public static class StrongerRaids extends FleetEffect {

		private static int getBonus() {
			return Global.getSettings().getInt("cncs_raidStrengthPercent");
		}

		@Override
		public void apply(MutableFleetStatsAPI stats, String id, float level) {
			stats.getDynamic().getMod(Stats.PLANETARY_OPERATIONS_MOD).modifyPercent(id, getBonus(), "Boarding Swarm");
		}

		@Override
		public void unapply(MutableFleetStatsAPI stats, String id) {
			stats.getDynamic().getMod(Stats.PLANETARY_OPERATIONS_MOD).unmodify(id);
		}

		@Override
		public String getEffectDescription(float level) {
			return "+" + getBonus() + "% marine drone strength in raids and ground battles";
		}
	}

	/** Only describes what the skill does, see {@link ScavengerSkills#matchHullRestoration}. */
	public static class HullReclamation implements CharacterStatsSkillEffect {
		@Override
		public void apply(MutableCharacterStatsAPI stats, String id, float level) {
		}

		@Override
		public void unapply(MutableCharacterStatsAPI stats, String id) {
		}

		@Override
		public String getEffectDescription(float level) {
			LevelBasedEffect[] effects = {
					new HullRestoration.Level1(), new HullRestoration.Level2(), new HullRestoration.Level4A(),
					new HullRestoration.Level4B(), new HullRestoration.Level1B(), new HullRestoration.Level3B()
			};
			StringBuilder text = new StringBuilder();
			for (LevelBasedEffect effect : effects) {
				String line = effect.getEffectDescription(level);
				if (line == null) continue;
				if (text.length() > 0) text.append("\n");
				text.append(line);
			}
			return text.toString();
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
}
