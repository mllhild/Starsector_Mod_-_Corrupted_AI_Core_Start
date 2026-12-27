package mllhild.corruptedcore.nexus;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;

import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.StoryDialog;
import mllhild.corruptedcore.voice.Deed;

/** Asks which corrupted core should run a new Nexus. Opened from the Core Interface and from abandoned stations. */
public class NexusFoundingDialog extends StoryDialog {

	private static final String BACK = "back";

	private final NexusConstruction way;
	private final SectorEntityToken target;
	private final InteractionDialogPlugin previous;

	private NexusFoundingDialog(NexusConstruction way, SectorEntityToken target, InteractionDialogPlugin previous) {
		this.way = way;
		this.target = target;
		this.previous = previous;
	}

	/** Takes over an open dialog. Going back starts the dialog's own plugin again. */
	public static void open(InteractionDialogAPI dialog, NexusConstruction way, SectorEntityToken target) {
		NexusFoundingDialog founding = new NexusFoundingDialog(way, target, dialog.getPlugin());
		dialog.setPlugin(founding);
		founding.init(dialog);
	}

	@Override
	protected void showFirstPage() {
		showPicture("cacs_nexusMenu");
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		String obstacle = way.getObstacle(target);
		if (obstacle != null) {
			dialog.getTextPanel().addPara(obstacle);
		} else {
			say("scanning " + target.getName() + " // frame: [acceptable] // power: [acceptable] // mind: not found");
			say("a Nexus without a mind is only metal. one of us has to go in and stay in. there is no way back out.");
			addOutcome("The corrupted core you use leaves your officers for good.");
			addOutcome("Beta core: a damaged Nexus, without shields.");
			addOutcome("Alpha core: an intact Nexus with one more guard fleet.");
			showMaterials();
			addCoreOption(options, Commodities.BETA_CORE);
			addCoreOption(options, Commodities.ALPHA_CORE);
		}
		options.addOption("Go back", BACK);
		options.setShortcut(BACK, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void showMaterials() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		StringBuilder text = new StringBuilder("Materials:");
		String separator = " ";
		for (Map.Entry<String, Integer> item : way.getMaterials().entrySet()) {
			text.append(separator).append(item.getValue()).append(" ").append(NexusIntel.getCommodityName(item.getKey()))
					.append(" (you have ").append((int) fleet.getCargo().getCommodityQuantity(item.getKey())).append(")");
			separator = ", ";
		}
		dialog.getTextPanel().addPara(text.append(".").toString());
	}

	private void addCoreOption(OptionPanelAPI options, String coreId) {
		String name = NexusIntel.getCommodityName(coreId);
		options.addOption("Use a corrupted " + name, coreId);
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		PersonAPI core = CoreOfficers.find(coreId);
		if (core == null) {
			options.setEnabled(coreId, false);
			options.setTooltip(coreId, "None of your officers is a corrupted " + name
					+ ". Corrupt one in the Core Interface first.");
		} else if (!way.canAfford(fleet.getCargo())) {
			options.setEnabled(coreId, false);
			options.setTooltip(coreId, "You don't have all of the materials.");
		} else if (CoreOfficers.getShip(core) != null) {
			options.setTooltip(coreId, "It will leave the " + CoreOfficers.getShip(core).getShipName()
					+ " without a captain.");
		}
	}

	@Override
	public void optionSelected(String optionText, Object optionData) {
		if (BACK.equals(optionData)) {
			dialog.setPlugin(previous);
			dialog.getOptionPanel().clearOptions();
			previous.init(dialog);
		} else if (Commodities.BETA_CORE.equals(optionData) || Commodities.ALPHA_CORE.equals(optionData)) {
			found((String) optionData);
		} else {
			leave();
		}
	}

	private void found(String coreId) {
		CorruptedNexus nexus = way.pay(Global.getSector().getPlayerFleet(), target, coreId);
		Deed deed = nexus.hasAlphaCore() ? Deed.INTACT_NEXUS : Deed.DAMAGED_NEXUS;
		deed.commit(nexus.getSystemName()).show(this);
		addOutcome(nexus.hasAlphaCore() ? "You have a new Corrupted Nexus in " + nexus.getSystemName() + "."
				: "You have a new damaged Corrupted Nexus in " + nexus.getSystemName()
						+ ". A corrupted alpha core would repair it.");
		dialog.getOptionPanel().clearOptions();
		addLeaveOption("Leave it to its thoughts");
	}
}
