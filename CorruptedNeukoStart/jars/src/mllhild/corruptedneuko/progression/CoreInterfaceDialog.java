package mllhild.corruptedneuko.progression;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.Drones;
import mllhild.corruptedneuko.nexus.NexusConstruction;
import mllhild.corruptedneuko.nexus.NexusFoundingDialog;
import mllhild.corruptedneuko.uaf.NeukoDialog;
import mllhild.corruptedneuko.voice.Texts;

/** Lets the player consume AI cores, turn them into officers, and build Nexuses and work drones. */
public class CoreInterfaceDialog extends CoreDialog {

	private static final String LEAVE = "leave";
	private static final String NEUKOS = "neukos";
	private static final String BUILD_DRONES = "buildDrones";
	private static final int DRONE_BATCH = 10;

	private enum Action {
		CONSUME, CORRUPT
	}

	private static final class Choice {
		final Action action;
		final String coreId;

		Choice(Action action, String coreId) {
			this.action = action;
			this.coreId = coreId;
		}
	}

	@Override
	protected void showFirstPage() {
		dialog.getVisualPanel().showPersonInfo(Global.getSector().getPlayerPerson(), true);
		say("cores");
		addOutcome(Texts.get("cores.consumeHint"));
		addOutcome(Texts.get("cores.corruptHint"));
		addOutcome(Texts.get("cores.forever"));
		showState();
		showOptions();
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		boolean anyCores = false;
		for (String coreId : CoreProgression.CORES) {
			int owned = getOwned(coreId);
			if (owned < 1) continue;
			anyCores = true;

			addConsumeOption(Texts.get("cores.consume", "owned", "" + owned, "core", getName(coreId),
					"value", "" + CoreProgression.getCoreValue(coreId)), new Choice(Action.CONSUME, coreId));
			addCorruptOption(Texts.get("cores.corrupt", "owned", "" + owned, "core", getName(coreId)),
					new Choice(Action.CORRUPT, coreId));
		}
		if (!anyCores) dialog.getTextPanel().addPara(Texts.get("cores.none"), Misc.getGrayColor());
		if (NeukoDialog.hasContent()) options.addOption(Texts.get("cores.neukos"), NEUKOS);

		addDroneOption(options, fleet.getCargo());
		for (NexusConstruction way : NexusConstruction.values()) {
			addNexusOption(options, way, fleet);
		}

		options.addOption(Texts.get("cores.leave"), LEAVE);
		options.setShortcut(LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void addDroneOption(OptionPanelAPI options, CargoAPI cargo) {
		int metal = getDroneBatchCost("cncs_metalPerWorkDrone");
		int machinery = getDroneBatchCost("cncs_machineryPerWorkDrone");
		options.addOption(Texts.get("cores.drones", "amount", "" + DRONE_BATCH, "metal", "" + metal,
				"machinery", "" + machinery), BUILD_DRONES);
		options.setEnabled(BUILD_DRONES, cargo.getCommodityQuantity(Commodities.METALS) >= metal
				&& cargo.getCommodityQuantity(Commodities.HEAVY_MACHINERY) >= machinery);
	}

	private static int getDroneBatchCost(String settingPerDrone) {
		return DRONE_BATCH * Global.getSettings().getInt(settingPerDrone);
	}

	private void addNexusOption(OptionPanelAPI options, NexusConstruction way, CampaignFleetAPI fleet) {
		SectorEntityToken target = way.findTarget(fleet);
		boolean build = way == NexusConstruction.BUILD;
		String kind = Texts.get(build ? "cores.anyPlanet" : "cores.anyStation");
		String place = target == null ? kind : target.getName();
		options.addOption(Texts.get(build ? "cores.build" : "cores.convert", "place", place), way);

		String obstacle = target == null ? Texts.get("cores.tooFar", "place", kind) : way.getObstacle(target);
		options.setEnabled(way, obstacle == null);
		if (obstacle != null) options.setTooltip(way, obstacle);
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (optionData instanceof Choice) {
			Choice choice = (Choice) optionData;
			if (choice.action == Action.CONSUME) {
				consume(choice.coreId);
			} else {
				corrupt(choice.coreId);
			}
		} else if (optionData instanceof NexusConstruction) {
			NexusConstruction way = (NexusConstruction) optionData;
			NexusFoundingDialog.open(dialog, way, way.findTarget(Global.getSector().getPlayerFleet()));
			return;
		} else if (NEUKOS.equals(optionData)) {
			NeukoDialog.open(dialog);
			return;
		} else if (BUILD_DRONES.equals(optionData)) {
			buildDrones();
		} else {
			dialog.dismiss();
			return;
		}
		showState();
		showOptions();
	}

	private void buildDrones() {
		CargoAPI cargo = getCargo();
		cargo.removeCommodity(Commodities.METALS, getDroneBatchCost("cncs_metalPerWorkDrone"));
		cargo.removeCommodity(Commodities.HEAVY_MACHINERY, getDroneBatchCost("cncs_machineryPerWorkDrone"));
		cargo.addCommodity(Drones.WORK_DRONE, DRONE_BATCH);
		say("cores.dronesBuilt", "amount", "" + DRONE_BATCH);
	}
}
