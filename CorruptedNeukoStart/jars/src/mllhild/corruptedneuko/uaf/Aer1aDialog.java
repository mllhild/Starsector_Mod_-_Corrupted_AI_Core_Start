package mllhild.corruptedneuko.uaf;

import java.util.EnumSet;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.StoryDialog;
import mllhild.corruptedneuko.voice.Texts;

/** The conversation under Lunamun. Every way through it ends with AER-1A's core in the player's cargo. */
class Aer1aDialog extends StoryDialog {

	/** What the core can say. The text ids are the ones of the option and of what follows. */
	private enum Line {
		ASK_OMEGA("omega"), ASK_HUMANS("humans"), ASK_CORES("cores"),
		/** Ends the questions. */
		ASK_DIAGNOSIS("diagnosis"),
		BITE("bite"), SURRENDER("surrender"), ATTACK("attack"),
		TAKE_CORE("core");

		private final String id;

		Line(String id) {
			this.id = id;
		}

		String getOption() {
			return Texts.get("aer1a.option." + id);
		}

		String getReply() {
			return "aer1a." + id;
		}
	}

	private static final Set<Line> QUESTIONS = EnumSet.of(Line.ASK_OMEGA, Line.ASK_HUMANS, Line.ASK_CORES);

	private final Set<Line> asked = EnumSet.noneOf(Line.class);

	@Override
	protected void showFirstPage() {
		PersonAPI queen = Global.getSector().getImportantPeople().getPerson(Aer1a.PERSON);
		dialog.getVisualPanel().showPersonInfo(queen != null ? queen : Neukos.createAer1a(), true);
		say("aer1a");
		showQuestions();
	}

	private void showQuestions() {
		dialog.getOptionPanel().clearOptions();
		for (Line question : QUESTIONS) {
			if (!asked.contains(question)) addOption(question);
		}
		addOption(Line.ASK_DIAGNOSIS);
	}

	private void addOption(Line line) {
		dialog.getOptionPanel().addOption(line.getOption(), line);
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (!(optionData instanceof Line)) {
			leave();
			return;
		}
		Line line = (Line) optionData;
		dialog.getTextPanel().addPara(optionText, Misc.getButtonTextColor());
		say(line.getReply());
		if (QUESTIONS.contains(line)) {
			asked.add(line);
			showQuestions();
			return;
		}

		dialog.getOptionPanel().clearOptions();
		if (line == Line.ASK_DIAGNOSIS) {
			addOption(Line.BITE);
			addOption(Line.SURRENDER);
			addOption(Line.ATTACK);
		} else if (line == Line.TAKE_CORE) {
			Aer1a.join();
			addOutcome(Texts.get("aer1a.outcome.core"));
			addOutcome(Texts.get("aer1a.outcome.save"));
			addLeaveOption(Texts.get("aer1a.leave"));
		} else {
			// Whatever the core did, it has left its mark on her.
			dialog.getVisualPanel().showPersonInfo(Neukos.createAer1a(), true);
			say("aer1a.truce");
			addOption(Line.TAKE_CORE);
		}
	}
}
