package mllhild.corruptedneuko.voice;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.comm.CommMessageAPI.MessageClickAction;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.impl.campaign.intel.MessageIntel;
import com.fs.starfarer.api.util.Misc;

/** A notification with an icon, like the ones the game shows for intel. It isn't kept on the intel screen. */
public final class Notice {

	private Notice() {
	}

	/** The title is what the core says, and the lines are the facts. */
	public static void send(String title, String... lines) {
		MessageIntel message = new MessageIntel(title, Misc.getBasePlayerColor());
		for (String line : lines) {
			message.addLine(BaseIntelPlugin.BULLET + line);
		}
		message.setIcon(Global.getSettings().getSpriteName("intel", "remnant_nexus"));
		message.setSound(BaseIntelPlugin.getSoundMinorMessage());
		Global.getSector().getCampaignUI().addMessage(message, MessageClickAction.NOTHING);
	}
}
