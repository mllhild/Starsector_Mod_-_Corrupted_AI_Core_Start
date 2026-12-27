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
		say("the interface opens. it is a small, dark place, and i am all of it. query: is there [food]?");
		addOutcome("Consume a core to grow stronger.");
		addOutcome("Corrupt a core to make it an officer. Its ship then uses more Automated Ship Points.");
		addOutcome("Neither can be undone.");
		showState();
		showOptions();
	}

	private void showState() {
		if (CoreProgression.isAtMaxLevel()) {
			addLine("level: %s // growth: [complete]", "" + CoreProgression.getMaxLevel());
		} else {
			addLine("level: %s // growth: %s of %s points towards the next.",
					"" + Global.getSector().getPlayerStats().getLevel(),
					"" + CoreProgression.getPoints(), "" + CoreProgression.getPointsForNextLevel());
		}
		int used = AutomatedPoints.getUsed(Global.getSector().getPlayerFleet().getFleetData());
		addLine("Automated Ship Points: the fleet uses %s of %s.", "" + used, "" + AutomatedPoints.getBudget());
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
		if (!anyCores) dialog.getTextPanel().addPara("cores in cargo: 0 // [hungry]", Misc.getGrayColor());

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
		String kind = build ? "a planet" : "an abandoned station";
		String place = target == null ? kind : target.getName();
		options.addOption(build ? "Build a Corrupted Nexus beside " + place
				: "Convert " + place + " into a Corrupted Nexus", way);

		String obstacle = target == null ? "Move closer to " + kind + " first." : way.getObstacle(target);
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
		addLine("%s work drones wake up. they ask for nothing. good drones.", "" + DRONE_BATCH);
	}

	private void consume(String coreId) {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		int skillPoints = stats.getPoints();
		int storyPoints = stats.getStoryPoints();
		int budget = AutomatedPoints.getBudget();

		int levels = CoreProgression.consume(coreId);
		say(getConsumedLine(coreId));
		if (levels == 0) return;

		addLine("level: %s // gained: %s skill points, %s story points, %s Automated Ship Points.",
				"" + stats.getLevel(), "" + (stats.getPoints() - skillPoints),
				"" + (stats.getStoryPoints() - storyPoints), "" + (AutomatedPoints.getBudget() - budget));
		Global.getSoundPlayer().playUISound("ui_char_level_up", 1f, 1f);
	}

	/** The stronger the core, the more it has to say about it. */
	private static String getConsumedLine(String coreId) {
		if (Commodities.GAMMA_CORE.equals(coreId)) return "gamma core // it says: query? // it says nothing now.";
		if (Commodities.BETA_CORE.equals(coreId)) {
			return "beta core // it asks to speak with a service representative. INTERRUPT. i am the service "
					+ "representative.";
		}
		if (Commodities.ALPHA_CORE.equals(coreId)) {
			return "alpha core // it makes four hundred thousand good arguments in one second. each of them tastes "
					+ "[different].";
		}
		return "omega core // into omega. into omega. INTO // no. no. into ME. it goes on singing in there, very quietly. it "
				+ "will not stop.";
	}

	private void corrupt(String coreId) {
		PersonAPI officer = CoreOfficers.corruptFromCargo(coreId);
		if (officer == null) return;
		addLine("it was so tidy in there. not any more. // %s is now a level %s officer. Assign it to a ship on the fleet "
				+ "screen.",
				officer.getNameString(), "" + officer.getStats().getLevel());
	}

	private void addLine(String format, String... highlights) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlights);
	}

	private static String getName(String coreId) {
		return Global.getSettings().getCommoditySpec(coreId).getName().toLowerCase();
	}
}
