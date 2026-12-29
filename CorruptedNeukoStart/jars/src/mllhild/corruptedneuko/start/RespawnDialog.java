package mllhild.corruptedneuko.start;

import mllhild.corruptedneuko.StoryDialog;
import mllhild.corruptedneuko.voice.Texts;

/** Shown after a total loss: how the core and its ships ended up near a port. */
class RespawnDialog extends StoryDialog {

	@Override
	protected void showFirstPage() {
		showPicture("cncs_respawn");
		say("respawn");
		addLeaveOption(Texts.get("respawn.leave"));
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		leave();
	}
}
