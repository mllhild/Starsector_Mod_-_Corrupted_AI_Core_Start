package mllhild.corruptedcore.nexus;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignUIAPI.CoreUITradeMode;
import com.fs.starfarer.api.campaign.CoreInteractionListener;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.StoryDialog;
import mllhild.corruptedcore.progression.CoreInterfaceDialog;
import mllhild.corruptedcore.voice.Deed;

/** The menu shown when the player docks at one of their Nexuses. */
class NexusDialog extends StoryDialog {

	private enum Option {
		STORAGE, HANGAR, REFIT, REPAIR, ORDER, UPGRADE, CORES, LEAVE
	}

	private final CorruptedNexus nexus;

	NexusDialog(CorruptedNexus nexus) {
		this.nexus = nexus;
	}

	@Override
	protected void showFirstPage() {
		showPicture("cacs_nexusMenu");
		say(nexus.hasAlphaCore() ? "query: is it you? // it is you. it is us. the docks were open before you asked. they "
				+ "are always open. // they are always open"
				: "query / query : who // is // it is you. it is [us]. docks opening. some of the docks opening. do not "
						+ "look at the dark side of the station.");
		showState();
		showOptions();
	}

	private void showState() {
		StringBuilder goods = new StringBuilder();
		for (Map.Entry<String, Integer> entry : NexusEconomy.getMonthlyGoods(nexus.getPlanet()).entrySet()) {
			if (goods.length() > 0) goods.append(", ");
			goods.append(entry.getValue()).append(" ").append(NexusIntel.getCommodityName(entry.getKey()));
		}
		addLine("output per month: %s and %s.", goods.toString(),
				Misc.getDGSCredits(NexusEconomy.getIncomePerNexus()));
		addLine("production capacity, shared by all of us: %s.", Misc.getDGSCredits(Nexuses.getCapacity()));
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		// The same keys as at a colony.
		options.addOption("Open the storage", Option.STORAGE);
		options.setShortcut(Option.STORAGE, Keyboard.KEY_I, false, false, false, true);
		options.addOption("Open the hangar", Option.HANGAR);
		options.setShortcut(Option.HANGAR, Keyboard.KEY_F, false, false, false, true);
		options.addOption("Refit your ships", Option.REFIT);
		options.setShortcut(Option.REFIT, Keyboard.KEY_R, false, false, false, true);
		addRepairOption(options);
		options.setShortcut(Option.REPAIR, Keyboard.KEY_A, false, false, false, true);
		options.addOption("Order ships and weapons", Option.ORDER);
		options.setTooltip(Option.ORDER, "Orders cost credits as well as production capacity, and are delivered to "
				+ "this Nexus.");

		if (!nexus.hasAlphaCore()) {
			options.addOption("Replace its beta core with a corrupted alpha core", Option.UPGRADE);
			boolean ready = CoreOfficers.find(Commodities.ALPHA_CORE) != null;
			options.setEnabled(Option.UPGRADE, ready);
			options.setTooltip(Option.UPGRADE, ready ? "Repairs the station, and raises the limit of guard "
					+ "fleets by one. The corrupted beta core joins your officers." : "None of your officers is a corrupted alpha core. Corrupt one in "
					+ "the Core Interface first.");
		}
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
		case HANGAR:
			openScreen(CoreUITabId.FLEET);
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
		case UPGRADE:
			CoreOfficers.spend(Commodities.ALPHA_CORE);
			nexus.installAlphaCore();
			CoreOfficers.add(Commodities.BETA_CORE);
			Deed.INTACT_NEXUS.commit(nexus.getSystemName()).show(this);
			addOutcome("The station is repaired, and this Nexus can now keep " + nexus.getGuardFleetLimit()
					+ " guard fleets.");
			addOutcome("The corrupted beta core is back among your officers.");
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
		addLine("hull integrity [restored] // supplies used: %s", "" + needed);
	}

	private void addLine(String format, String... highlights) {
		dialog.getTextPanel().addPara(format, Misc.getHighlightColor(), highlights);
	}
}
