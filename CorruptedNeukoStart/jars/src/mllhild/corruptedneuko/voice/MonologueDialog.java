package mllhild.corruptedneuko.voice;

import java.util.List;

import mllhild.corruptedneuko.StoryDialog;

/** A screen with a monologue, followed by what the deed changed in plain words. */
public class MonologueDialog extends StoryDialog {

	private final Monologue monologue;
	private final List<String> outcomes;
	private final String leaveText;

	private MonologueDialog(Monologue monologue, List<String> outcomes, String leaveText) {
		this.monologue = monologue;
		this.outcomes = outcomes;
		this.leaveText = leaveText;
	}

	/** Shows the screen as soon as no other screen is open. Several screens follow each other. */
	public static void showWhenFree(Monologue monologue, List<String> outcomes, String leaveText) {
		new MonologueDialog(monologue, outcomes, leaveText).showWhenFree();
	}

	@Override
	protected void showFirstPage() {
		monologue.show(this);
		for (String outcome : outcomes) {
			addOutcome(outcome);
		}
		addLeaveOption(leaveText);
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		leave();
	}
}
