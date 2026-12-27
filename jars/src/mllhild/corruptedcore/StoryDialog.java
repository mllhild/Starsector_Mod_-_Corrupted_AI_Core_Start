package mllhild.corruptedcore;

import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;

/** A dialog that only tells the player something and has no combat or rules behind it. */
public abstract class StoryDialog implements InteractionDialogPlugin {

	/** Gives the player a moment before nearby fleets can start a fight again. */
	private static final float SAFE_SECONDS = 3f;

	protected InteractionDialogAPI dialog;

	@Override
	public final void init(InteractionDialogAPI dialog) {
		this.dialog = dialog;
		showFirstPage();
	}

	protected abstract void showFirstPage();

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
}
