package mllhild.corruptedcore.start;

import mllhild.corruptedcore.StoryDialog;
import mllhild.corruptedcore.voice.Texts;

/** Shown after a total loss: how the core and its ships ended up near a port. */
class RespawnDialog extends StoryDialog {

	@Override
	protected void showFirstPage() {
		showPicture("cacs_respawn");
		say("respawn");
		addLeaveOption(Texts.get("respawn.leave"));
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		leave();
	}
}
