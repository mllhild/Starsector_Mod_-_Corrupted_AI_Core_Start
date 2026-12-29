package mllhild.corruptedneuko.rulecmd;

import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;

import mllhild.corruptedneuko.voice.Texts;

/** Used by data/campaign/rules.csv. "CncsText someId" shows that text from data/strings/cncs_events.md. */
public class CncsText extends BaseCommandPlugin {

	@Override
	public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Token> params,
			Map<String, MemoryAPI> memoryMap) {
		if (dialog == null || dialog.getInteractionTarget() == null) return false;
		SectorEntityToken place = dialog.getInteractionTarget();
		Texts.add(dialog.getTextPanel(), params.get(0).getString(memoryMap),
				"name", place.getMarket() == null ? place.getName() : place.getMarket().getName());
		return true;
	}
}
