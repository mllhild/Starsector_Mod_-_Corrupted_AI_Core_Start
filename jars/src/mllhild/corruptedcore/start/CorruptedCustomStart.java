package mllhild.corruptedcore.start;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.Script;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI.CargoItemType;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemKeys;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.CharacterCreationData;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.rulecmd.AddRemoveCommodity;

import exerelin.campaign.ExerelinSetupData;
import exerelin.campaign.PlayerFactionStore;
import exerelin.campaign.customstart.CustomStart;
import exerelin.utilities.StringHelper;

import mllhild.corruptedcore.CorruptedHulls;

/**
 * The entry in Nexerelin's custom start menu, listed in data/config/exerelin/customStarts.json. It only picks
 * the fleet and marks the new save. CorruptedStart does the rest once the sector exists.
 */
public class CorruptedCustomStart extends CustomStart {

	protected Origin getOrigin() {
		return Origin.REMNANT;
	}

	@Override
	public void execute(InteractionDialogAPI dialog, Map<String, MemoryAPI> memoryMap) {
		final Origin origin = getOrigin();
		CharacterCreationData data = (CharacterCreationData) memoryMap.get(MemKeys.LOCAL).get("$characterData");

		PlayerFactionStore.setPlayerFactionIdNGC(Factions.PLAYER);
		ExerelinSetupData setup = ExerelinSetupData.getInstance();
		setup.freeStart = true;
		setup.numStartingOfficers = 0;
		setup.numStartingOperatives = 0;
		// Character backgrounds are about human captains, so this start skips that step.
		setup.backgroundId = null;
		setup.selectedFactionForBackground = null;

		data.getPerson().setPortraitSprite(Global.getSettings().getSpriteName("cacs_portraits", origin.portrait));

		CampaignFleetAPI preview = FleetFactoryV3.createEmptyFleet(Factions.PLAYER, FleetTypes.PATROL_SMALL, null);
		for (String variant : origin.ships) {
			data.addStartingFleetMember(variant, FleetMemberType.SHIP);
			FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP, variant);
			if (origin == Origin.NEUKO) CorruptedHulls.corruptAutomata(member);
			preview.getFleetData().addFleetMember(member);
			AddRemoveCommodity.addFleetMemberGainText(member.getVariant(), dialog.getTextPanel());
		}
		FleetMemberAPI flagship = preview.getFleetData().getMembersListCopy().get(0);
		preview.getFleetData().setFlagship(flagship);
		flagship.setCaptain(data.getPerson());
		StartingFleet.restoreReadiness(preview);
		preview.forceSync();

		for (Map.Entry<String, Integer> entry : StartingFleet.getCargo(origin).entrySet()) {
			data.getStartingCargo().addItems(CargoItemType.RESOURCES, entry.getKey(), entry.getValue());
			AddRemoveCommodity.addCommodityGainText(entry.getKey(), entry.getValue(), dialog.getTextPanel());
		}

		data.addScriptBeforeTimePass(new Script() {
			@Override
			public void run() {
				CorruptedStart.markNewSave(origin);
			}
		});

		dialog.getVisualPanel().showFleetInfo(StringHelper.getString("exerelin_ngc", "playerFleet", true),
				preview, null, null);
		dialog.getOptionPanel().addOption(StringHelper.getString("done", true), "nex_NGCDone");
		dialog.getOptionPanel().addOption(StringHelper.getString("back", true), "nex_NGCStartBack");
		dialog.getOptionPanel().setShortcut("nex_NGCStartBack", Keyboard.KEY_ESCAPE, false, false, false, false);
	}
}
