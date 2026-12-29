package mllhild.corruptedneuko.nexus;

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

import mllhild.corruptedneuko.CoreOfficers;
import mllhild.corruptedneuko.StoryDialog;
import mllhild.corruptedneuko.progression.CoreInterfaceDialog;
import mllhild.corruptedneuko.voice.Deed;
import mllhild.corruptedneuko.voice.Texts;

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
		showPicture("cncs_nexusMenu");
		say(nexus.hasAlphaCore() ? "nexusMenu.intact" : "nexusMenu.damaged");
		showState();
		showOptions();
	}

	private void showState() {
		StringBuilder goods = new StringBuilder();
		for (Map.Entry<String, Integer> entry : NexusEconomy.getMonthlyGoods(nexus.getPlanet()).entrySet()) {
			if (goods.length() > 0) goods.append(", ");
			goods.append(entry.getValue()).append(" ").append(NexusIntel.getCommodityName(entry.getKey()));
		}
		say("nexusMenu.output", "goods", goods.toString(),
				"credits", Misc.getDGSCredits(NexusEconomy.getIncomePerNexus()));
		say("nexusMenu.capacity", "capacity", Misc.getDGSCredits(Nexuses.getCapacity()));
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		// The same keys as at a colony.
		options.addOption(Texts.get("nexusMenu.storage"), Option.STORAGE);
		options.setShortcut(Option.STORAGE, Keyboard.KEY_I, false, false, false, true);
		options.addOption(Texts.get("nexusMenu.hangar"), Option.HANGAR);
		options.setShortcut(Option.HANGAR, Keyboard.KEY_F, false, false, false, true);
		options.addOption(Texts.get("nexusMenu.refit"), Option.REFIT);
		options.setShortcut(Option.REFIT, Keyboard.KEY_R, false, false, false, true);
		addRepairOption(options);
		options.setShortcut(Option.REPAIR, Keyboard.KEY_A, false, false, false, true);
		options.addOption(Texts.get("nexusMenu.order"), Option.ORDER);
		options.setTooltip(Option.ORDER, Texts.get("nexusMenu.order.tip"));

		if (!nexus.hasAlphaCore()) {
			options.addOption(Texts.get("nexusMenu.upgrade"), Option.UPGRADE);
			boolean ready = CoreOfficers.find(Commodities.ALPHA_CORE) != null;
			options.setEnabled(Option.UPGRADE, ready);
			options.setTooltip(Option.UPGRADE, Texts.get(ready ? "nexusMenu.upgrade.tip" : "nexusMenu.upgrade.noCore"));
		}
		options.addOption(Texts.get("nexusMenu.cores"), Option.CORES);
		options.addOption(Texts.get("nexusMenu.leave"), Option.LEAVE);
		options.setShortcut(Option.LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void addRepairOption(OptionPanelAPI options) {
		int needed = getRepairSupplies();
		options.addOption(needed > 0 ? Texts.get("nexusMenu.repair", "supplies", "" + needed)
				: Texts.get("nexusMenu.noRepair"), Option.REPAIR);
		if (needed <= 0) {
			options.setEnabled(Option.REPAIR, false);
			options.setTooltip(Option.REPAIR, Texts.get("nexusMenu.repair.notNeeded"));
		} else if (getAvailableSupplies() < needed) {
			options.setEnabled(Option.REPAIR, false);
			options.setTooltip(Option.REPAIR, Texts.get("nexusMenu.repair.noSupplies"));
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
			addOutcome(Texts.get("intactNexus.repaired", "limit", "" + nexus.getGuardFleetLimit()));
			addOutcome(Texts.get("intactNexus.officer"));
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
		say("nexusMenu.repaired", "supplies", "" + needed);
	}
}
