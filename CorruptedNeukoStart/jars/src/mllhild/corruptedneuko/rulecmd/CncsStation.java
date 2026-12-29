package mllhild.corruptedneuko.rulecmd;

import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;

import mllhild.corruptedneuko.nexus.NexusConstruction;
import mllhild.corruptedneuko.nexus.NexusFoundingDialog;

/**
 * Used by data/campaign/rules.csv. "CncsStation isAbandoned" checks the station the player docked at, "CncsStation
 * isStoryWreck" does the same for the ones that have no menu of their own, and "CncsStation convert" asks how to turn it
 * into a Nexus.
 */
public class CncsStation extends BaseCommandPlugin {

	@Override
	public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Token> params,
			Map<String, MemoryAPI> memoryMap) {
		if (dialog == null || dialog.getInteractionTarget() == null) return false;
		String action = params.get(0).getString(memoryMap);
		if ("isAbandoned".equals(action)) return NexusConstruction.isAbandonedStation(dialog.getInteractionTarget());
		if ("isStoryWreck".equals(action)) return NexusConstruction.isStoryWreck(dialog.getInteractionTarget());
		NexusFoundingDialog.open(dialog, NexusConstruction.CONVERT, dialog.getInteractionTarget());
		return true;
	}
}
