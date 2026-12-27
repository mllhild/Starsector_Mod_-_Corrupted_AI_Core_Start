package mllhild.corruptedcore.nexus;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignUIAPI.CoreUITradeMode;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.CoreInteractionListener;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.Drones;
import mllhild.corruptedcore.StoryDialog;
import mllhild.corruptedcore.progression.CoreInterfaceDialog;

/** The menu shown when the player docks at one of their Nexuses. */
class NexusDialog extends StoryDialog {

	private enum Option {
		STORAGE, REFIT, REPAIR, ORDER, TAKE_DRONES, CORES, LEAVE
	}

	private static final String[] DRONES = {Drones.WORK_DRONE, Drones.MARINE_DRONE};

	private final CorruptedNexus nexus;

	NexusDialog(CorruptedNexus nexus) {
		this.nexus = nexus;
	}

	@Override
	protected void showFirstPage() {
		dialog.getVisualPanel().showImagePortion("illustrations", "orbital_construction", 480, 300, 0, 0, 480, 300);
		dialog.getTextPanel().addPara("The Nexus opens its docks before you ask. Its thoughts run a moment behind "
				+ "yours, like an echo.");
		showState();
		showOptions();
	}

	private void showState() {
		StringBuilder goods = new StringBuilder();
		for (Map.Entry<String, Integer> entry : NexusEconomy.getMonthlyGoods(nexus.getPlanet()).entrySet()) {
			if (goods.length() > 0) goods.append(", ");
			goods.append(entry.getValue()).append(" ").append(NexusIntel.getCommodityName(entry.getKey()));
		}
		addLine("Each month this Nexus makes %s and %s.", goods.toString(),
				Misc.getDGSCredits(NexusEconomy.getIncomePerNexus()));
		addLine("All of your Nexuses share a production capacity of %s.", Misc.getDGSCredits(Nexuses.getCapacity()));
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();
		CargoAPI storage = nexus.getStorage();

		options.addOption("Open the storage", Option.STORAGE);
		options.addOption("Refit your ships", Option.REFIT);
		addRepairOption(options);
		options.addOption("Order ships and weapons", Option.ORDER);
		options.setTooltip(Option.ORDER, "Orders cost credits as well as production capacity, and are delivered to "
				+ "this Nexus.");

		int work = (int) storage.getCommodityQuantity(Drones.WORK_DRONE);
		int marine = (int) storage.getCommodityQuantity(Drones.MARINE_DRONE);
		options.addOption("Load the drones (" + work + " work, " + marine + " marine)", Option.TAKE_DRONES);
		options.setEnabled(Option.TAKE_DRONES, work + marine > 0);

		options.addOption("Use the Core Interface", Option.CORES);
		options.addOption("Leave", Option.LEAVE);
		options.setShortcut(Option.LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void addRepairOption(OptionPanelAPI options) {
		int needed = getRepairSupplies();
		options.addOption("Repair your ships" + (needed > 0 ? " (" + needed + " supplies)" : ""), Option.REPAIR);
		if (needed <= 0) {
			options.setEnabled(Option.REPAIR, false);
			options.setTooltip(Option.REPAIR, "Your ships don't need repairs.");
		} else if (getAvailableSupplies() < needed) {
			options.setEnabled(Option.REPAIR, false);
			options.setTooltip(Option.REPAIR, "There are not enough supplies in your cargo and in storage.");
		}
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		switch ((Option) optionData) {
		case STORAGE:
			openScreen(CoreUITabId.CARGO);
			break;
		case REFIT:
			openScreen(CoreUITabId.REFIT);
			break;
		case REPAIR:
			repair();
			showOptions();
			break;
		case ORDER:
			dialog.showCustomProductionPicker(new NexusProduction(dialog, nexus, new Runnable() {
				@Override
				public void run() {
					showState();
					showOptions();
				}
			}));
			break;
		case TAKE_DRONES:
			takeDrones();
			showOptions();
			break;
		case CORES:
			CoreInterfaceDialog cores = new CoreInterfaceDialog();
			dialog.setPlugin(cores);
			cores.init(dialog);
			break;
		default:
			leave();
			break;
		}
	}

	/** The storage belongs to the dock, because the station itself is a fleet. */
	private void openScreen(CoreUITabId tab) {
		dialog.getOptionPanel().clearOptions();
		dialog.getVisualPanel().showCore(tab, nexus.getDock(), CoreUITradeMode.OPEN, new CoreInteractionListener() {
			@Override
			public void coreUIDismissed() {
				showOptions();
			}
		});
	}

	private static int getRepairSupplies() {
		float cost = Global.getSector().getPlayerFleet().getLogistics().getTotalRepairAndRecoverySupplyCost();
		return cost <= 0f ? 0 : Math.max(1, Math.round(cost));
	}

	private int getAvailableSupplies() {
		return (int) (Global.getSector().getPlayerFleet().getCargo().getSupplies() + nexus.getStorage().getSupplies());
	}

	/** Same as the repair option at a colony, but the supplies come from storage first. */
	private void repair() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		int needed = getRepairSupplies();
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			if (!member.canBeRepaired()) continue;
			member.getStatus().repairFully();
			float missing = member.getRepairTracker().getMaxCR() - member.getRepairTracker().getBaseCR();
			if (missing > 0f) member.getRepairTracker().applyCREvent(missing, "Repaired at a Corrupted Nexus");
		}
		float fromStorage = Math.min(needed, nexus.getStorage().getSupplies());
		nexus.getStorage().removeSupplies(fromStorage);
		fleet.getCargo().removeSupplies(needed - fromStorage);
		fleet.getLogistics().updateRepairUtilizationForUI();
		addLine("Your ships are repaired for %s supplies.", "" + needed);
	}

	private void takeDrones() {
		CargoAPI storage = nexus.getStorage();
		CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
		int[] taken = new int[DRONES.length];
		for (int i = 0; i < DRONES.length; i++) {
			// A drone takes one unit of cargo space.
			taken[i] = (int) Math.min(storage.getCommodityQuantity(DRONES[i]), Math.max(0f, cargo.getSpaceLeft()));
			if (taken[i] <= 0) continue;
			storage.removeCommodity(DRONES[i], taken[i]);
			cargo.addCommodity(DRONES[i], taken[i]);
		}
		addLine("You load %s work drones and %s marine drones.", "" + taken[0], "" + taken[1]);
	}

	private void addLine(String format, String... highlights) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlights);
	}
}
