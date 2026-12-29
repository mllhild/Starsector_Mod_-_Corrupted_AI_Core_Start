package mllhild.corruptedneuko;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.voice.Texts;

/**
 * A dialog that only tells the player something and has no combat or rules behind it. The core speaks in lower case, like
 * the base game's damaged AI cores, and what the player has to know is added in plain words.
 */
public abstract class StoryDialog implements InteractionDialogPlugin {

	/** Gives the player a moment before nearby fleets can start a fight again. */
	private static final float SAFE_SECONDS = 3f;

	private static final float PICTURE_WIDTH = 480f;
	private static final float PICTURE_HEIGHT = 300f;
	private static final String LEAVE_OPTION = "leave";

	protected InteractionDialogAPI dialog;

	@Override
	public final void init(InteractionDialogAPI dialog) {
		this.dialog = dialog;
		showFirstPage();
	}

	protected abstract void showFirstPage();

	/** Opens this dialog as soon as no other screen is open. Several of them follow each other. */
	public final void showWhenFree() {
		Global.getSector().addTransientScript(new Opener(this));
	}

	/** Shows one of the pictures from data/config/settings.json. They have to be 480 by 300 pixels. */
	public final void showPicture(String id) {
		dialog.getVisualPanel().showImagePortion("illustrations", id, PICTURE_WIDTH, PICTURE_HEIGHT, 0f, 0f,
				PICTURE_WIDTH, PICTURE_HEIGHT);
	}

	/** Adds a text from data/strings/cncs_events.md. See Texts for the values. */
	public final void say(String id, String... values) {
		Texts.add(dialog.getTextPanel(), id, values);
	}

	/** Adds a small line about what has changed for the player. */
	public final void addOutcome(String text) {
		dialog.getTextPanel().setFontSmallInsignia();
		dialog.getTextPanel().addPara(text, Misc.getHighlightColor());
		dialog.getTextPanel().setFontInsignia();
	}

	/** Adds the only option of a screen, which closes it. */
	protected final void addLeaveOption(String text) {
		dialog.getOptionPanel().addOption(text, LEAVE_OPTION);
		dialog.getOptionPanel().setShortcut(LEAVE_OPTION, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	protected void leave() {
		dialog.dismiss();
		Global.getSector().getPlayerFleet().setNoEngaging(SAFE_SECONDS);
	}

	@Override
	public void optionMousedOver(String optionText, Object optionData) {
	}

	@Override
	public void advance(float amount) {
	}

	@Override
	public void backFromEngagement(EngagementResultAPI battleResult) {
	}

	@Override
	public Object getContext() {
		return null;
	}

	@Override
	public Map<String, MemoryAPI> getMemoryMap() {
		return null;
	}

	private static class Opener implements EveryFrameScript {

		private final StoryDialog dialog;
		private boolean done;

		Opener(StoryDialog dialog) {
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
