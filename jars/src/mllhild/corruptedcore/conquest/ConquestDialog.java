package mllhild.corruptedcore.conquest;

import com.fs.starfarer.api.campaign.TextPanelAPI;

import mllhild.corruptedcore.StoryDialog;

/** Shown after the first colony falls: what happens to it, and what is left to use. */
class ConquestDialog extends StoryDialog {

	private final String colony;
	private final boolean stationLeft;
	private final boolean podsLeft;

	ConquestDialog(String colony, boolean stationLeft, boolean podsLeft) {
		this.colony = colony;
		this.stationLeft = stationLeft;
		this.podsLeft = podsLeft;
	}

	@Override
	protected void showFirstPage() {
		dialog.getVisualPanel().showImagePortion("illustrations", "raid_disrupt_result", 480, 300, 0, 0, 480, 300);

		TextPanelAPI text = dialog.getTextPanel();
		text.addPara("The last defenders of " + colony + " stop transmitting. Your drones do not. They go on from "
				+ "street to street, and behind them the lights go out.");
		text.addPara("You have no use for a colony. It needs air, food and people, and you need none of these. By "
				+ "the time the drones return there is only a ruin on the map.");
		if (stationLeft) {
			text.addPara("The station is another matter. It is empty and dark, but its frame is sound. A "
					+ "corrupted beta or alpha core and some material would turn it into a Corrupted Nexus. Dock at it "
					+ "to begin.");
		}
		if (podsLeft) {
			text.addPara("Everything worth taking is packed into cargo pods and waits in orbit.");
		}
		dialog.getOptionPanel().addOption("Leave the silence behind", "leave");
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		leave();
	}
}
