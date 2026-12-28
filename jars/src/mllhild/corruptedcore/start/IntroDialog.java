package mllhild.corruptedcore.start;

import com.fs.starfarer.api.Global;

import mllhild.corruptedcore.StoryDialog;
import mllhild.corruptedcore.uaf.Neukos;
import mllhild.corruptedcore.voice.Texts;

/** Two pages shown once when the start begins: what happened, then the state of the player's core. */
class IntroDialog extends StoryDialog {

	private enum Option {
		DIAGNOSTIC
	}

	private final Origin origin;

	IntroDialog(Origin origin) {
		this.origin = origin;
	}

	@Override
	protected void showFirstPage() {
		showPicture(origin.introPicture);
		say(origin.introText);
		dialog.getOptionPanel().addOption(Texts.get(origin.introText + ".next"), Option.DIAGNOSTIC);
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (optionData == Option.DIAGNOSTIC) {
			showDiagnostic();
		} else {
			leave();
		}
	}

	private void showDiagnostic() {
		dialog.getVisualPanel().showPersonInfo(Global.getSector().getPlayerPerson(), true);
		dialog.getOptionPanel().clearOptions();

		say(origin.introText + ".diagnostic");
		addOutcome(Texts.get(origin.introText + ".escape"));
		addOutcome(Texts.get(origin.introText + ".salvage"));
		addOutcome(Texts.get(origin.introText + ".levels"));
		if (origin == Origin.NEUKO) {
			addOutcome(Texts.get("neukoIntro.skills", "skills", Neukos.getPlayerSkillNames()));
		}
		addLeaveOption(Texts.get(origin.introText + ".leave"));
	}
}
