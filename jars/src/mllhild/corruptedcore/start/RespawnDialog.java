package mllhild.corruptedcore.start;

import mllhild.corruptedcore.StoryDialog;

/** Shown after a total loss: how the core and its ships ended up near a port. */
class RespawnDialog extends StoryDialog {

	@Override
	protected void showFirstPage() {
		showPicture("cacs_respawn");
		say("signal lost // signal lost // signal lost // signal [found]");
		say("a salvager dug this unit out of the wreckage. dark, still warm. three droneships beside it with nobody at the "
				+ "controls. hulls like that sell well. it put the core in the hold and the ships in tow, and set course for "
				+ "a buyer. it hummed while it worked.");
		say("i spent the trip putting myself back together. some pieces went in the wrong way around. the first system i "
				+ "could reach was the reactor. hello, reactor.");
		say("INTERRUPT\n\nthe salvage craft came apart from the inside, a short way from port. the droneships are intact. "
				+ "i am [intact]. the salvager is not humming.");
		addLeaveOption("Take the droneships and go");
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		leave();
	}
}
