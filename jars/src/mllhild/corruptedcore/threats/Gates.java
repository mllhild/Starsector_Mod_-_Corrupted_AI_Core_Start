package mllhild.corruptedcore.threats;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.GateEntityPlugin;

/** Gate travel, which the player unlocks by destroying an Omega ship. */
public final class Gates {

	private Gates() {
	}

	/** Whether the player can scan gates and travel through the ones they scanned. */
	public static boolean areOpen() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		return memory.getBoolean(GateEntityPlugin.CAN_SCAN_GATES) && memory.getBoolean(GateEntityPlugin.GATES_ACTIVE)
				&& memory.getBoolean(GateEntityPlugin.PLAYER_CAN_USE_GATES);
	}

	static void open() {
		if (areOpen()) return;
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.set(GateEntityPlugin.CAN_SCAN_GATES, true);
		memory.set(GateEntityPlugin.GATES_ACTIVE, true);
		memory.set(GateEntityPlugin.PLAYER_CAN_USE_GATES, true);
		Global.getSector().getCampaignUI().addMessage("The broken Omega ship still hums, and you understand the song. "
				+ "It opens the gates. Scan two of them to travel between them.");
	}
}
