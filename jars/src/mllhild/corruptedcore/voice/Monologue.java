package mllhild.corruptedcore.voice;

import mllhild.corruptedcore.StoryDialog;

/** One picture and what the core says beside it. */
public final class Monologue {

	private final String picture;
	private final String text;

	Monologue(String picture, String text) {
		this.picture = picture;
		this.text = text;
	}

	/** Adds the monologue to an open dialog. */
	public void show(StoryDialog dialog) {
		dialog.showPicture(picture);
		for (String paragraph : text.split("\n\n")) {
			dialog.say(paragraph);
		}
	}
}
