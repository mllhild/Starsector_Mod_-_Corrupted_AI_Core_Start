package mllhild.corruptedneuko.skills;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.CharacterStatsSkillEffect;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;

import mllhild.corruptedneuko.AutomatedPoints;

/** New effects in the Swarm Protocols tree. The .skill files name these classes. */
public final class SwarmSkills {

	private SwarmSkills() {
	}

	private abstract static class MorePoints implements CharacterStatsSkillEffect {

		private final String setting;

		MorePoints(String setting) {
			this.setting = setting;
		}

		private int getPoints() {
			return Global.getSettings().getInt(setting);
		}

		@Override
		public void apply(MutableCharacterStatsAPI stats, String id, float level) {
			stats.getDynamic().getMod(AutomatedPoints.BUDGET_MOD).modifyFlat(id, getPoints());
		}

		@Override
		public void unapply(MutableCharacterStatsAPI stats, String id) {
			stats.getDynamic().getMod(AutomatedPoints.BUDGET_MOD).unmodify(id);
		}

		@Override
		public String getEffectDescription(float level) {
			return "+" + getPoints() + " Automated Ship Points";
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

	public static class ExpandedBandwidth extends MorePoints {
		public ExpandedBandwidth() {
			super("cncs_expandedBandwidthPoints");
		}
	}

	public static class HiveMind extends MorePoints {
		public HiveMind() {
			super("cncs_hiveMindPoints");
		}
	}

	public static class CoreKinship implements CharacterStatsSkillEffect {
		@Override
		public void apply(MutableCharacterStatsAPI stats, String id, float level) {
			stats.getDynamic().getMod(AutomatedPoints.CORE_MULTIPLIER_MOD).modifyFlat(id, -1f);
		}

		@Override
		public void unapply(MutableCharacterStatsAPI stats, String id) {
			stats.getDynamic().getMod(AutomatedPoints.CORE_MULTIPLIER_MOD).unmodify(id);
		}

		@Override
		public String getEffectDescription(float level) {
			return "Ships commanded by corrupted cores use fewer Automated Ship Points: 2x for a gamma core instead "
					+ "of 3x, 3x for beta, 4x for alpha and 5x for omega";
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
