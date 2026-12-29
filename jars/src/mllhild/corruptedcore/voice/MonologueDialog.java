package mllhild.corruptedcore.voice;

import java.util.List;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;

import mllhild.corruptedcore.StoryDialog;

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
		Global.getSector().addTransientScript(new Opener(new MonologueDialog(monologue, outcomes, leaveText)));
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

	private static class Opener implements EveryFrameScript {

		private final MonologueDialog dialog;
		private boolean done;

		Opener(MonologueDialog dialog) {
			this.dialog = dialog;
		}

		@Override
		public void advance(float amount) {
			if (done || Global.getSector().getCampaignUI().isShowingDialog()
					|| Global.getSector().getCampaignUI().isShowingMenu()) return;
			done = Global.getSector().getCampaignUI().showInteractionDialog(dialog,
					Global.getSector().getPlayerFleet());
		}

		@Override
		public boolean isDone() {
			return done;
		}

		@Override
		public boolean runWhilePaused() {
			return true;
		}
	}
}
