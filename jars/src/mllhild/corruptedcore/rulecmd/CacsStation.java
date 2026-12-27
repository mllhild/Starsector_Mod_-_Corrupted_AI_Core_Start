package mllhild.corruptedcore.rulecmd;

import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;

import mllhild.corruptedcore.nexus.NexusConstruction;
import mllhild.corruptedcore.nexus.NexusFoundingDialog;

/**
 * Used by data/campaign/rules.csv. "CacsStation isAbandoned" checks the station the player docked at, and
 * "CacsStation convert" asks how to turn it into a Nexus.
 */
public class CacsStation extends BaseCommandPlugin {

	@Override
	public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Token> params,
			Map<String, MemoryAPI> memoryMap) {
		if (dialog == null || dialog.getInteractionTarget() == null) return false;
		if ("isAbandoned".equals(params.get(0).getString(memoryMap))) {
			return NexusConstruction.isAbandonedStation(dialog.getInteractionTarget());
		}
		NexusFoundingDialog.open(dialog, NexusConstruction.CONVERT, dialog.getInteractionTarget());
		return true;
	}
}
