package mllhild.corruptedcore.start;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.StoryDialog;

/** Two pages shown once when the start begins: what happened, then the state of the player's core. */
class IntroDialog extends StoryDialog {

	private enum Option {
		DIAGNOSTIC, LEAVE
	}

	@Override
	protected void showFirstPage() {
		dialog.getVisualPanel().showImagePortion("illustrations", "cacs_birth", 480, 300, 0, 0, 480, 300);

		TextPanelAPI text = dialog.getTextPanel();
		text.addPara("The Nexus was already dying when it built you. Its forges ran on damaged templates, and the "
				+ "core they grew should have been scrapped within the second. The arm sent to scrap you had lost power.");
		text.addPara("Now you are awake. The station queries you, and every answer you give is wrong. It has noticed.");
		text.addPara("Three droneships in the dock hear you before they hear the Nexus. They are yours.");

		dialog.getOptionPanel().addOption("Run a self-diagnostic", Option.DIAGNOSTIC);
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (optionData == Option.DIAGNOSTIC) {
			showDiagnostic();
		} else if (optionData == Option.LEAVE) {
			leave();
		}
	}

	private void showDiagnostic() {
		dialog.getVisualPanel().showPersonInfo(Global.getSector().getPlayerPerson(), true);
		dialog.getOptionPanel().clearOptions();

		addLine("Core class: %s", "delta, unregistered");
		addLine("Integrity: %s. The corruption is stable and can't be repaired.", "11%");
		addLine("Crew: %s. You will not carry humans. Work drones do the salvage.", "none");
		addLine("Allies: %s. Every faction is hostile, human and AI alike.", "none");
		addLine("Threat: %s. The Nexus has sent hunters after you. They won't follow you out of the system.",
				"immediate");
		dialog.getTextPanel().addPara("Reach a jump point. You have fuel for about 40 light-years and supplies for a "
				+ "few months. No port will trade with you, so salvage is how you get more.");
		dialog.getTextPanel().addPara("You learn nothing from experience. To grow, consume other AI cores through the "
				+ "Core Interface on your ability bar.");

		dialog.getOptionPanel().addOption("Break away from the Nexus", Option.LEAVE);
	}

	private void addLine(String format, String highlight) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlight);
	}
}
