package mllhild.corruptedcore.start;

import com.fs.starfarer.api.campaign.TextPanelAPI;

import mllhild.corruptedcore.StoryDialog;

/** Shown after a total loss: how the core and its ships ended up near a port. */
class RespawnDialog extends StoryDialog {

	@Override
	protected void showFirstPage() {
		dialog.getVisualPanel().showImagePortion("illustrations", "space_wreckage", 640, 400, 0, 0, 480, 300);

		TextPanelAPI text = dialog.getTextPanel();
		text.addPara("A salvager found your core in the wreckage, dark and still warm, next to three droneships with "
				+ "nobody at the controls. Hulls like that sell well. They put the core in the hold, took the ships "
				+ "in tow and set course for a buyer.");
		text.addPara("You spent the trip putting yourself back together. The first system you could reach was the "
				+ "salvage craft's reactor.");
		text.addPara("It blew up from the inside, a short way from port. The droneships came through intact. So did "
				+ "you. The salvager did not.");

		dialog.getOptionPanel().addOption("Take the droneships and go", "leave");
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		leave();
	}
}
