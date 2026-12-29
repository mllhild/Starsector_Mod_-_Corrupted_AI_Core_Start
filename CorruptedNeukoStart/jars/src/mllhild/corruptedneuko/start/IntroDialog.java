package mllhild.corruptedneuko.start;

import com.fs.starfarer.api.Global;

import mllhild.corruptedneuko.StoryDialog;
import mllhild.corruptedneuko.uaf.Neukos;
import mllhild.corruptedneuko.voice.Texts;

/** Two pages shown once when the start begins: what happened, then the state of the player's core. */
class IntroDialog extends StoryDialog {

	private enum Option {
		DIAGNOSTIC
	}

	@Override
	protected void showFirstPage() {
		showPicture("cncs_birth");
		say("intro");
		dialog.getOptionPanel().addOption(Texts.get("intro.next"), Option.DIAGNOSTIC);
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

		say("intro.diagnostic");
		addOutcome(Texts.get("intro.escape"));
		addOutcome(Texts.get("intro.salvage"));
		addOutcome(Texts.get("intro.levels"));
		addOutcome(Texts.get("intro.skills", "skills", Neukos.getPlayerSkillNames()));
		addLeaveOption(Texts.get("intro.leave"));
	}
}
