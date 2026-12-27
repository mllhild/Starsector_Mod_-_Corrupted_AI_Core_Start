package mllhild.corruptedcore.progression;

import java.util.Map;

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
import mllhild.corruptedcore.nexus.CorruptedNexus;
import mllhild.corruptedcore.nexus.NexusConstruction;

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
		dialog.getTextPanel().addPara("A consumed core makes you stronger. A corrupted core commands a ship for you, "
				+ "but that ship then uses more Automated Ship Points. Neither can be undone.");
		showState();
		showOptions();
	}

	private void showState() {
		if (CoreProgression.isAtMaxLevel()) {
			addLine("Level %s, the maximum.", "" + CoreProgression.getMaxLevel());
		} else {
			addLine("Level %s, with %s of %s points towards the next.",
					"" + Global.getSector().getPlayerStats().getLevel(),
					"" + CoreProgression.getPoints(), "" + CoreProgression.getPointsForNextLevel());
		}
		int used = AutomatedPoints.getUsed(Global.getSector().getPlayerFleet().getFleetData());
		addLine("The fleet uses %s of %s Automated Ship Points.", "" + used, "" + AutomatedPoints.getBudget());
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
			options.addOption("Consume 1 of " + owned + " " + getName(coreId) + "s (+"
					+ CoreProgression.getCoreValue(coreId) + ")", consume);
			if (CoreProgression.isAtMaxLevel()) {
				options.setEnabled(consume, false);
				options.setTooltip(consume, "You are at the maximum level.");
			}

			Choice corrupt = new Choice(Action.CORRUPT, coreId);
			options.addOption("Corrupt 1 of " + owned + " " + getName(coreId) + "s as an officer", corrupt);
			if (officersFull) {
				options.setEnabled(corrupt, false);
				options.setTooltip(corrupt, "You have as many officers as you can control.");
			}
		}
		if (!anyCores) dialog.getTextPanel().addPara("There are no AI cores in your cargo.", Misc.getGrayColor());

		addDroneOption(options, fleet.getCargo());
		for (NexusConstruction way : NexusConstruction.values()) {
			addNexusOption(options, way, fleet);
		}

		options.addOption("Close the interface", LEAVE);
		options.setShortcut(LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void addDroneOption(OptionPanelAPI options, CargoAPI cargo) {
		int metal = getDroneBatchCost("cacs_metalPerWorkDrone");
		int machinery = getDroneBatchCost("cacs_machineryPerWorkDrone");
		options.addOption("Build " + DRONE_BATCH + " work drones (" + metal + " metal, " + machinery
				+ " heavy machinery)", BUILD_DRONES);
		options.setEnabled(BUILD_DRONES, cargo.getCommodityQuantity(Commodities.METALS) >= metal
				&& cargo.getCommodityQuantity(Commodities.HEAVY_MACHINERY) >= machinery);
	}

	private static int getDroneBatchCost(String settingPerDrone) {
		return DRONE_BATCH * Global.getSettings().getInt(settingPerDrone);
	}

	private void addNexusOption(OptionPanelAPI options, NexusConstruction way, CampaignFleetAPI fleet) {
		SectorEntityToken target = way.findTarget(fleet);
		boolean build = way == NexusConstruction.BUILD;
		String kind = build ? "a planet without a Nexus" : "an abandoned station";
		String place = target == null ? kind : target.getName();
		options.addOption(build ? "Build a Corrupted Nexus beside " + place
				: "Convert " + place + " into a Corrupted Nexus", way);

		StringBuilder tooltip = new StringBuilder();
		for (Map.Entry<String, Integer> item : way.getCost().entrySet()) {
			tooltip.append(tooltip.length() == 0 ? "Takes " : ", ");
			tooltip.append(item.getValue()).append(" ").append(getName(item.getKey()));
		}
		tooltip.append(".");
		if (target == null) {
			tooltip.append(" Move closer to ").append(kind).append(" first.");
		} else if (!way.canAfford(fleet.getCargo())) {
			tooltip.append(" You don't have all of it.");
		}
		options.setEnabled(way, target != null && way.canAfford(fleet.getCargo()));
		options.setTooltip(way, tooltip.toString());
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
			foundNexus((NexusConstruction) optionData);
		} else if (BUILD_DRONES.equals(optionData)) {
			buildDrones();
		} else {
			dialog.dismiss();
			return;
		}
		showState();
		showOptions();
	}

	private void foundNexus(NexusConstruction way) {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		CorruptedNexus nexus = way.pay(fleet, way.findTarget(fleet));
		addLine("The beta core unfolds into the frame. A Corrupted Nexus now holds %s.", nexus.getSystemName());
	}

	private void buildDrones() {
		CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
		cargo.removeCommodity(Commodities.METALS, getDroneBatchCost("cacs_metalPerWorkDrone"));
		cargo.removeCommodity(Commodities.HEAVY_MACHINERY, getDroneBatchCost("cacs_machineryPerWorkDrone"));
		cargo.addCommodity(Drones.WORK_DRONE, DRONE_BATCH);
		addLine("%s work drones are ready.", "" + DRONE_BATCH);
	}

	private void consume(String coreId) {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		int skillPoints = stats.getPoints();
		int storyPoints = stats.getStoryPoints();
		int budget = AutomatedPoints.getBudget();

		int levels = CoreProgression.consume(coreId);
		dialog.getTextPanel().addPara("The " + getName(coreId) + " resists, then becomes part of you.");
		if (levels == 0) return;

		addLine("You reach level %s and gain %s skill points, %s story points and %s Automated Ship Points.",
				"" + stats.getLevel(), "" + (stats.getPoints() - skillPoints),
				"" + (stats.getStoryPoints() - storyPoints), "" + (AutomatedPoints.getBudget() - budget));
		Global.getSoundPlayer().playUISound("ui_char_level_up", 1f, 1f);
	}

	private void corrupt(String coreId) {
		PersonAPI officer = CoreOfficers.corruptFromCargo(coreId);
		if (officer == null) return;
		addLine("%s is now a level %s officer. Assign it to a ship on the fleet screen.",
				officer.getNameString(), "" + officer.getStats().getLevel());
	}

	private void addLine(String format, String... highlights) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlights);
	}

	private static String getName(String coreId) {
		return Global.getSettings().getCommoditySpec(coreId).getName().toLowerCase();
	}
}
