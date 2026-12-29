package mllhild.corruptedneuko.progression;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.PersonAPI;

import mllhild.corruptedneuko.AutomatedPoints;
import mllhild.corruptedneuko.CoreOfficers;
import mllhild.corruptedneuko.StoryDialog;
import mllhild.corruptedneuko.voice.Texts;

/** What the screens for consuming and corrupting cores have in common. */
public abstract class CoreDialog extends StoryDialog {

	protected static CargoAPI getCargo() {
		return Global.getSector().getPlayerFleet().getCargo();
	}

	protected static int getOwned(String coreId) {
		return (int) getCargo().getCommodityQuantity(coreId);
	}

	/** In lower case, for use in a sentence. */
	protected static String getName(String coreId) {
		return Global.getSettings().getCommoditySpec(coreId).getName().toLowerCase();
	}

	protected final void showState() {
		if (CoreProgression.isAtMaxLevel()) {
			say("cores.maxLevel", "level", "" + CoreProgression.getMaxLevel());
		} else {
			say("cores.level", "level", "" + Global.getSector().getPlayerStats().getLevel(),
					"points", "" + CoreProgression.getPoints(), "needed", "" + CoreProgression.getPointsForNextLevel());
		}
		say("cores.shipPoints", "used", "" + AutomatedPoints.getUsed(Global.getSector().getPlayerFleet().getFleetData()),
				"budget", "" + AutomatedPoints.getBudget());
	}

	protected final void addConsumeOption(String text, Object option) {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.addOption(text, option);
		if (!CoreProgression.isAtMaxLevel()) return;
		options.setEnabled(option, false);
		options.setTooltip(option, Texts.get("cores.consume.maxLevel"));
	}

	protected final void addCorruptOption(String text, Object option) {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.addOption(text, option);
		boolean full = Global.getSector().getPlayerFleet().getFleetData().getOfficersCopy().size()
				>= Global.getSector().getPlayerStats().getOfficerNumber().getModifiedInt();
		if (!full) return;
		options.setEnabled(option, false);
		options.setTooltip(option, Texts.get("cores.corrupt.full"));
	}

	protected final void consume(String coreId) {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		int skillPoints = stats.getPoints();
		int storyPoints = stats.getStoryPoints();
		int budget = AutomatedPoints.getBudget();

		int levels = CoreProgression.consume(coreId);
		say("cores.consumed." + coreId);
		if (levels == 0) return;

		say("cores.levelUp", "level", "" + stats.getLevel(), "skill", "" + (stats.getPoints() - skillPoints),
				"story", "" + (stats.getStoryPoints() - storyPoints),
				"budget", "" + (AutomatedPoints.getBudget() - budget));
		Global.getSoundPlayer().playUISound("ui_char_level_up", 1f, 1f);
	}

	/** Returns the new officer, or null if there was no core. */
	protected final PersonAPI corrupt(String coreId) {
		PersonAPI officer = CoreOfficers.corruptFromCargo(coreId);
		if (officer != null) {
			say("cores.corrupted", "officer", officer.getNameString(), "level", "" + officer.getStats().getLevel());
		}
		return officer;
	}
}
