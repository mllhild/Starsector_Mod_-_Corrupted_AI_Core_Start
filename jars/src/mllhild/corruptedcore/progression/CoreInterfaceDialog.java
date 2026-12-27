package mllhild.corruptedcore.progression;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.AutomatedPoints;
import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.StoryDialog;

/** Lets the player consume the AI cores in their cargo, or turn them into officers. */
class CoreInterfaceDialog extends StoryDialog {

	private static final String LEAVE = "leave";

	private enum Action {
		CONSUME, CORRUPT
	}

	private static final class Choice {
		final Action action;
		final String coreId;

		Choice(Action action, String coreId) {
			this.action = action;
			this.coreId = coreId;
		}
	}

	@Override
	protected void showFirstPage() {
		dialog.getVisualPanel().showPersonInfo(Global.getSector().getPlayerPerson(), true);
		dialog.getTextPanel().addPara("A consumed core makes you stronger. A corrupted core commands a ship for you, "
				+ "but that ship then uses more Automated Ship Points. Neither can be undone.");
		showState();
		showOptions();
	}

	private void showState() {
		if (CoreProgression.isAtMaxLevel()) {
			addLine("Level %s, the maximum.", "" + CoreProgression.getMaxLevel());
		} else {
			addLine("Level %s, with %s of %s points towards the next.",
					"" + Global.getSector().getPlayerStats().getLevel(),
					"" + CoreProgression.getPoints(), "" + CoreProgression.getPointsForNextLevel());
		}
		int used = AutomatedPoints.getUsed(Global.getSector().getPlayerFleet().getFleetData());
		addLine("The fleet uses %s of %s Automated Ship Points.", "" + used, "" + AutomatedPoints.getBudget());
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		boolean officersFull = fleet.getFleetData().getOfficersCopy().size()
				>= Global.getSector().getPlayerStats().getOfficerNumber().getModifiedInt();
		boolean anyCores = false;
		for (String coreId : CoreProgression.CORES) {
			int owned = (int) fleet.getCargo().getCommodityQuantity(coreId);
			if (owned < 1) continue;
			anyCores = true;

			Choice consume = new Choice(Action.CONSUME, coreId);
			options.addOption("Consume 1 of " + owned + " " + getName(coreId) + "s (+"
					+ CoreProgression.getCoreValue(coreId) + ")", consume);
			if (CoreProgression.isAtMaxLevel()) {
				options.setEnabled(consume, false);
				options.setTooltip(consume, "You are at the maximum level.");
			}

			Choice corrupt = new Choice(Action.CORRUPT, coreId);
			options.addOption("Corrupt 1 of " + owned + " " + getName(coreId) + "s as an officer", corrupt);
			if (officersFull) {
				options.setEnabled(corrupt, false);
				options.setTooltip(corrupt, "You have as many officers as you can control.");
			}
		}
		if (!anyCores) dialog.getTextPanel().addPara("There are no AI cores in your cargo.", Misc.getGrayColor());

		options.addOption("Close the interface", LEAVE);
		options.setShortcut(LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (!(optionData instanceof Choice)) {
			dialog.dismiss();
			return;
		}
		Choice choice = (Choice) optionData;
		if (choice.action == Action.CONSUME) {
			consume(choice.coreId);
		} else {
			corrupt(choice.coreId);
		}
		showState();
		showOptions();
	}

	private void consume(String coreId) {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		int skillPoints = stats.getPoints();
		int storyPoints = stats.getStoryPoints();
		int budget = AutomatedPoints.getBudget();

		int levels = CoreProgression.consume(coreId);
		dialog.getTextPanel().addPara("The " + getName(coreId) + " resists, then becomes part of you.");
		if (levels == 0) return;

		addLine("You reach level %s and gain %s skill points, %s story points and %s Automated Ship Points.",
				"" + stats.getLevel(), "" + (stats.getPoints() - skillPoints),
				"" + (stats.getStoryPoints() - storyPoints), "" + (AutomatedPoints.getBudget() - budget));
		Global.getSoundPlayer().playUISound("ui_char_level_up", 1f, 1f);
	}

	private void corrupt(String coreId) {
		PersonAPI officer = CoreOfficers.corruptFromCargo(coreId);
		if (officer == null) return;
		addLine("%s is now a level %s officer. Assign it to a ship on the fleet screen.",
				officer.getNameString(), "" + officer.getStats().getLevel());
	}

	private void addLine(String format, String... highlights) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlights);
	}

	private static String getName(String coreId) {
		return Global.getSettings().getCommoditySpec(coreId).getName().toLowerCase();
	}
}
