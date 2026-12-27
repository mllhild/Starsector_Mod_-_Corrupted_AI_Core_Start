package mllhild.corruptedcore.uaf;

import java.util.List;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;

import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.progression.CoreDialog;
import mllhild.corruptedcore.progression.CoreProgression;
import mllhild.corruptedcore.voice.Texts;

/** The part of the Core Interface for Neuko cores: consume and corrupt them, choose their skills, and make new ones. */
public class NeukoDialog extends CoreDialog {

	private static final int LINES_PER_PAGE = 7;
	private static final float ICON_SIZE = 48f;

	private enum Action {
		/** Opens the page of one kind of core. The id is the core's. */
		OPEN_CORE, CONSUME, CORRUPT, SAVE,
		OPEN_OFFICERS,
		/** Opens the skill page. The id is the officer's. */
		OPEN_SKILLS,
		/** Adds or removes a skill. The id is the skill's. */
		TOGGLE_SKILL,
		NEXT_PAGE, FINISH_SKILLS, SHOW_MAIN, GO_BACK
	}

	private static final class Choice {
		final Action action;
		final String id;

		Choice(Action action, String id) {
			this.action = action;
			this.id = id;
		}
	}

	private final InteractionDialogPlugin previous;

	/** The officer whose skills are being chosen. */
	private PersonAPI officer;
	/** The first line of a list that is too long for one page. */
	private int firstLine;

	private NeukoDialog(InteractionDialogPlugin previous) {
		this.previous = previous;
	}

	/** False without the UAF, or if there is nothing to do here. */
	public static boolean hasContent() {
		if (!Neukos.areAvailable()) return false;
		for (String coreId : Neukos.CORES) {
			if (getOwned(coreId) >= 1) return true;
		}
		return Aer1a.isWithPlayer() || !Neukos.getOfficers().isEmpty();
	}

	/** Takes over an open dialog. Going back starts the dialog's own plugin again. */
	public static void open(InteractionDialogAPI dialog) {
		NeukoDialog neukos = new NeukoDialog(dialog.getPlugin());
		dialog.setPlugin(neukos);
		neukos.init(dialog);
	}

	@Override
	protected void showFirstPage() {
		say("neukos");
		if (Aer1a.isWithPlayer()) {
			dialog.getVisualPanel().showPersonInfo(Neukos.createAer1a(), true);
			say("neukos.aer1a");
			addOutcome(Texts.get("neukos.saveHint"));
		}
		addOutcome(Texts.get("neukos.hint"));
		showMain();
	}

	private void showMain() {
		dialog.getOptionPanel().clearOptions();
		for (String coreId : Neukos.CORES) {
			int owned = getOwned(coreId);
			if (owned < 1) continue;
			addOption(Texts.get("neukos.core", "owned", "" + owned, "core", getName(coreId)), Action.OPEN_CORE, coreId);
		}
		if (getOwned(Aer1a.CORE) >= 1) addOption(Texts.get("neukos.core.aer1a"), Action.OPEN_CORE, Aer1a.CORE);
		if (Aer1a.isWithPlayer()) {
			for (String coreId : CoreProgression.CORES) {
				int owned = getOwned(coreId);
				if (owned < 1 || Neukos.getSavedVersion(coreId) == null) continue;
				addOption(Texts.get("neukos.save", "owned", "" + owned, "core", getName(coreId)), Action.SAVE, coreId);
			}
		}
		if (!Neukos.getOfficers().isEmpty()) addOption(Texts.get("neukos.skills"), Action.OPEN_OFFICERS, null);
		addEscapeOption(Texts.get("neukos.back"), Action.GO_BACK);
	}

	private Choice addOption(String text, Action action, String id) {
		Choice choice = new Choice(action, id);
		dialog.getOptionPanel().addOption(text, choice);
		return choice;
	}

	private void addEscapeOption(String text, Action action) {
		dialog.getOptionPanel().setShortcut(addOption(text, action, null), Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void showCore(String coreId) {
		int owned = getOwned(coreId);
		if (owned < 1) {
			showMain();
			return;
		}
		dialog.getOptionPanel().clearOptions();
		String value = "" + CoreProgression.getCoreValue(coreId);
		Choice consume = new Choice(Action.CONSUME, coreId);
		Choice corrupt = new Choice(Action.CORRUPT, coreId);
		if (Aer1a.CORE.equals(coreId)) {
			addCorruptOption(Texts.get("neukos.corrupt.aer1a"), corrupt);
			addConsumeOption(Texts.get("neukos.consume.aer1a", "value", value), consume);
			dialog.getOptionPanel().addOptionConfirmation(consume, Texts.get("neukos.consume.aer1a.question"),
					Texts.get("neukos.consume.aer1a.yes"), Texts.get("neukos.consume.aer1a.no"));
		} else {
			addConsumeOption(Texts.get("cores.consume", "owned", "" + owned, "core", getName(coreId), "value", value),
					consume);
			addCorruptOption(Texts.get("cores.corrupt", "owned", "" + owned, "core", getName(coreId)), corrupt);
		}
		addEscapeOption(Texts.get("neukos.back"), Action.SHOW_MAIN);
	}

	private void showOfficers() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();
		List<PersonAPI> officers = Neukos.getOfficers();
		for (int i = firstLine; i < Math.min(firstLine + LINES_PER_PAGE, officers.size()); i++) {
			PersonAPI person = officers.get(i);
			FleetMemberAPI ship = CoreOfficers.getShip(person);
			addOption(ship == null ? Texts.get("neukos.officer.idle", "officer", person.getNameString())
					: Texts.get("neukos.officer", "officer", person.getNameString(), "ship", ship.getShipName()),
					Action.OPEN_SKILLS, person.getId());
		}
		addNextPageOption(officers.size());
		addEscapeOption(Texts.get("neukos.back"), Action.SHOW_MAIN);
	}

	private void addNextPageOption(int lines) {
		if (lines > LINES_PER_PAGE) addOption(Texts.get("neukos.next"), Action.NEXT_PAGE, null);
	}

	private void startSkills(PersonAPI person) {
		officer = person;
		firstLine = 0;
		say("neukos.choose", "officer", officer.getNameString(), "level", "" + officer.getStats().getLevel());
		dialog.getTextPanel().addSkillPanel(Neukos.createSkillExample(), false);
		showSkills();
	}

	private void showSkills() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();
		List<String> skills = Neukos.getChoosableSkills();
		boolean full = Neukos.getChosenCount(officer) >= officer.getStats().getLevel();
		for (String skill : skills.subList(firstLine, Math.min(firstLine + LINES_PER_PAGE, skills.size()))) {
			boolean chosen = officer.getStats().hasSkill(skill);
			String name = Global.getSettings().getSkillSpec(skill).getName();
			Choice toggle = addOption(Texts.get(chosen ? "neukos.skill.chosen" : "neukos.skill.free", "skill", name),
					Action.TOGGLE_SKILL, skill);
			if (chosen || !full) continue;
			options.setEnabled(toggle, false);
			options.setTooltip(toggle, Texts.get("neukos.skill.full"));
		}
		addNextPageOption(skills.size());
		addEscapeOption(Texts.get("neukos.skills.done", "chosen", "" + Neukos.getChosenCount(officer),
				"level", "" + officer.getStats().getLevel()), Action.FINISH_SKILLS);
	}

	private void showNextPage() {
		int lines = officer == null ? Neukos.getOfficers().size() : Neukos.getChoosableSkills().size();
		firstLine += LINES_PER_PAGE;
		if (firstLine >= lines) firstLine = 0;
		if (officer == null) {
			showOfficers();
		} else {
			showSkills();
		}
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (!(optionData instanceof Choice)) {
			goBack();
			return;
		}
		Choice choice = (Choice) optionData;
		switch (choice.action) {
		case OPEN_CORE:
			showState();
			showCore(choice.id);
			break;
		case CONSUME:
			consume(choice.id);
			showState();
			showCore(choice.id);
			break;
		case CORRUPT:
			corruptNeuko(choice.id);
			break;
		case SAVE:
			save(choice.id);
			showMain();
			break;
		case OPEN_OFFICERS:
			officer = null;
			firstLine = 0;
			showOfficers();
			break;
		case OPEN_SKILLS:
			for (PersonAPI person : Neukos.getOfficers()) {
				if (person.getId().equals(choice.id)) startSkills(person);
			}
			break;
		case TOGGLE_SKILL:
			Neukos.setSkill(officer, choice.id, !officer.getStats().hasSkill(choice.id));
			showSkills();
			break;
		case NEXT_PAGE:
			showNextPage();
			break;
		case FINISH_SKILLS:
			finishSkills();
			break;
		case SHOW_MAIN:
			showMain();
			break;
		default:
			goBack();
			break;
		}
	}

	private void corruptNeuko(String coreId) {
		PersonAPI created = corrupt(coreId);
		if (created == null) {
			showMain();
			return;
		}
		// AER-1A can say something about herself, and all others say the same.
		String reply = Aer1a.CORE.equals(coreId) ? "neukos.corrupted.aer1a" : "neukos.corrupted";
		TooltipMakerAPI panel = dialog.getTextPanel().beginTooltip();
		TooltipMakerAPI text = panel.beginImageWithText(Global.getSettings().getSpriteName("cacs_cores", coreId), ICON_SIZE);
		Texts.add(text, 0f, reply);
		panel.addImageWithText(0f);
		dialog.getTextPanel().addTooltip();
		startSkills(created);
	}

	private void save(String coreId) {
		String saved = Neukos.getSavedVersion(coreId);
		getCargo().removeCommodity(coreId, 1f);
		getCargo().addCommodity(saved, 1f);
		say("neukos.saved." + coreId);
		addOutcome(Texts.get("neukos.saved", "core", getName(saved)));
	}

	private void finishSkills() {
		say("neukos.skills.result", "officer", officer.getNameString());
		dialog.getTextPanel().addSkillPanel(officer, false);
		// Some of the skills change deployment points, which count towards the Automated Ship Points.
		Global.getSector().getPlayerFleet().getFleetData().setSyncNeeded();
		officer = null;
		showMain();
	}

	private void goBack() {
		dialog.setPlugin(previous);
		dialog.getOptionPanel().clearOptions();
		previous.init(dialog);
	}
}
