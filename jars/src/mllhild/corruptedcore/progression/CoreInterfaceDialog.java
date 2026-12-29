package mllhild.corruptedcore.progression;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.AutomatedPoints;
import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.Drones;
import mllhild.corruptedcore.StoryDialog;
import mllhild.corruptedcore.nexus.NexusConstruction;
import mllhild.corruptedcore.nexus.NexusFoundingDialog;
import mllhild.corruptedcore.voice.Texts;

/** Lets the player consume AI cores, turn them into officers, and build Nexuses and work drones. */
public class CoreInterfaceDialog extends StoryDialog {

	private static final String LEAVE = "leave";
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

	private void showState() {
		if (CoreProgression.isAtMaxLevel()) {
			say("cores.maxLevel", "level", "" + CoreProgression.getMaxLevel());
		} else {
			say("cores.level", "level", "" + Global.getSector().getPlayerStats().getLevel(),
					"points", "" + CoreProgression.getPoints(), "needed", "" + CoreProgression.getPointsForNextLevel());
		}
		say("cores.shipPoints", "used", "" + AutomatedPoints.getUsed(Global.getSector().getPlayerFleet().getFleetData()),
				"budget", "" + AutomatedPoints.getBudget());
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		boolean officersFull = fleet.getFleetData().getOfficersCopy().size()
				>= Global.getSector().getPlayerStats().getOfficerNumber().getModifiedInt();
		boolean anyCores = false;
		for (String coreId : CoreProgression.CORES) {
			int owned = (int) fleet.getCargo().getCommodityQuantity(coreId);
			if (owned < 1) continue;
			anyCores = true;

			Choice consume = new Choice(Action.CONSUME, coreId);
			options.addOption(Texts.get("cores.consume", "owned", "" + owned, "core", getName(coreId),
					"value", "" + CoreProgression.getCoreValue(coreId)), consume);
			if (CoreProgression.isAtMaxLevel()) {
				options.setEnabled(consume, false);
				options.setTooltip(consume, Texts.get("cores.consume.maxLevel"));
			}

			Choice corrupt = new Choice(Action.CORRUPT, coreId);
			options.addOption(Texts.get("cores.corrupt", "owned", "" + owned, "core", getName(coreId)), corrupt);
			if (officersFull) {
				options.setEnabled(corrupt, false);
				options.setTooltip(corrupt, Texts.get("cores.corrupt.full"));
			}
		}
		if (!anyCores) dialog.getTextPanel().addPara(Texts.get("cores.none"), Misc.getGrayColor());

		addDroneOption(options, fleet.getCargo());
		for (NexusConstruction way : NexusConstruction.values()) {
			addNexusOption(options, way, fleet);
		}

		options.addOption(Texts.get("cores.leave"), LEAVE);
		options.setShortcut(LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void addDroneOption(OptionPanelAPI options, CargoAPI cargo) {
		int metal = getDroneBatchCost("cacs_metalPerWorkDrone");
		int machinery = getDroneBatchCost("cacs_machineryPerWorkDrone");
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
		CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
		cargo.removeCommodity(Commodities.METALS, getDroneBatchCost("cacs_metalPerWorkDrone"));
		cargo.removeCommodity(Commodities.HEAVY_MACHINERY, getDroneBatchCost("cacs_machineryPerWorkDrone"));
		cargo.addCommodity(Drones.WORK_DRONE, DRONE_BATCH);
		say("cores.dronesBuilt", "amount", "" + DRONE_BATCH);
	}

	private void consume(String coreId) {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		int skillPoints = stats.getPoints();
		int storyPoints = stats.getStoryPoints();
		int budget = AutomatedPoints.getBudget();

		int levels = CoreProgression.consume(coreId);
		say("cores.consumed." + coreId);
		if (levels == 0) return;

		say("cores.levelUp", "level", "" + stats.getLevel(), "skill", "" + (stats.getPoints() - skillPoints),
				"story", "" + (stats.getStoryPoints() - storyPoints),
				"budget", "" + (AutomatedPoints.getBudget() - budget));
		Global.getSoundPlayer().playUISound("ui_char_level_up", 1f, 1f);
	}

	private void corrupt(String coreId) {
		PersonAPI officer = CoreOfficers.corruptFromCargo(coreId);
		if (officer == null) return;
		say("cores.corrupted", "officer", officer.getNameString(), "level", "" + officer.getStats().getLevel());
	}

	private static String getName(String coreId) {
		return Global.getSettings().getCommoditySpec(coreId).getName().toLowerCase();
	}
}
