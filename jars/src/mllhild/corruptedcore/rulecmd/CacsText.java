package mllhild.corruptedcore.rulecmd;

import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;

import mllhild.corruptedcore.voice.Texts;

/** Used by data/campaign/rules.csv. "CacsText someId" shows that text from data/strings/cacs_events.md. */
public class CacsText extends BaseCommandPlugin {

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
