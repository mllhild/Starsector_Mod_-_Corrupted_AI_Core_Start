package mllhild.corruptedneuko.nexus;

import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.BaseCampaignPlugin;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.SectorEntityToken;

/** Opens the Nexus menu when the player docks. */
class NexusCampaignPlugin extends BaseCampaignPlugin {

	@Override
	public String getId() {
		return "cncs_nexusCampaignPlugin";
	}

	@Override
	public boolean isTransient() {
		return true;
	}

	@Override
	public PluginPick<InteractionDialogPlugin> pickInteractionDialogPlugin(SectorEntityToken target) {
		CorruptedNexus nexus = Nexuses.find(target);
		// While the station fights, the base game's dialog lets the player join in.
		if (nexus == null || nexus.getStation().getBattle() != null) return null;
		return new PluginPick<InteractionDialogPlugin>(new NexusDialog(nexus), PickPriority.MOD_SPECIFIC);
	}
}
