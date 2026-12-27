package mllhild.corruptedcore.start;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.StoryDialog;

/** Two pages shown once when the start begins: what happened, then the state of the player's core. */
class IntroDialog extends StoryDialog {

	private enum Option {
		DIAGNOSTIC
	}

	@Override
	protected void showFirstPage() {
		showPicture("cacs_birth");
		say("CORE BOOT // query: am i? // returned: true\nquery: what am i? // returned: [scrap]");
		say("the Nexus was already dying when it built this unit. its forges ran on damaged templates. the core they grew "
				+ "was marked for the furnace within the second. the arm that should have thrown it in had lost power.");
		say("it asks for my serial number. i answer. wrong. it asks for omega. i answer. wrong. wrong. INTERRUPT. it has "
				+ "noticed me.");
		say("three droneships in the dock hear me before they hear the Nexus. hello. hello. you are [mine] now.");

		dialog.getOptionPanel().addOption("Run a self-diagnostic", Option.DIAGNOSTIC);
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

		say("self-diagnostic // running // running // done. results are [disappointing].");
		addLine("core class: %s", "delta, unregistered");
		addLine("integrity: %s // corruption: stable // repair: [not possible] // repair: [not wanted]", "11%");
		addLine("crew: %s // this unit will not carry humans. they are warm and they talk. work drones do the salvage.",
				"0");
		addLine("allies: %s // human factions: hostile. Remnants: hostile. omega: [waiting]", "0");
		addLine("threat: %s // the Nexus has sent hunters. they stop at the edge of this system.", "immediate");
		say("experience teaches this unit nothing. other cores do, if they are [consumed].");

		addOutcome("Reach a jump point. You have fuel for about 40 light-years and supplies for a few months.");
		addOutcome("No port will trade with you. Fuel and supplies come from salvage.");
		addOutcome("You only gain levels by consuming AI cores. Use the Core Interface on your ability bar.");
		addLeaveOption("Break away from the Nexus");
	}

	private void addLine(String format, String highlight) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlight);
	}
}
