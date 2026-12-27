package mllhild.corruptedcore.voice;

import mllhild.corruptedcore.StoryDialog;

/** One picture and what the core says beside it. */
public final class Monologue {

	private final String id;
	private final String place;

	Monologue(String id, String place) {
		this.id = id;
		this.place = place;
	}

	/** Adds the monologue to an open dialog. */
	public void show(StoryDialog dialog) {
		dialog.showPicture("cacs_" + id);
		dialog.say(id, "name", place);
	}
}
