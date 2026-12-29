package mllhild.corruptedneuko.nexus;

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

import mllhild.corruptedneuko.CoreOfficers;
import mllhild.corruptedneuko.StoryDialog;
import mllhild.corruptedneuko.voice.Deed;
import mllhild.corruptedneuko.voice.Texts;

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
		showPicture("cncs_nexusMenu");
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();

		String obstacle = way.getObstacle(target);
		if (obstacle != null) {
			dialog.getTextPanel().addPara(obstacle);
		} else {
			say("founding", "target", target.getName());
			addOutcome(Texts.get("founding.core"));
			addOutcome(Texts.get("founding.beta"));
			addOutcome(Texts.get("founding.alpha"));
			showMaterials();
			addCoreOption(options, Commodities.BETA_CORE);
			addCoreOption(options, Commodities.ALPHA_CORE);
		}
		options.addOption(Texts.get("founding.back"), BACK);
		options.setShortcut(BACK, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void showMaterials() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		StringBuilder materials = new StringBuilder();
		for (Map.Entry<String, Integer> item : way.getMaterials().entrySet()) {
			if (materials.length() > 0) materials.append(", ");
			materials.append(Texts.get("founding.material", "amount", "" + item.getValue(),
					"material", NexusIntel.getCommodityName(item.getKey()),
					"owned", "" + (int) fleet.getCargo().getCommodityQuantity(item.getKey())));
		}
		say("founding.materials", "materials", materials.toString());
	}

	private void addCoreOption(OptionPanelAPI options, String coreId) {
		String name = NexusIntel.getCommodityName(coreId);
		options.addOption(Texts.get("founding.use", "core", name), coreId);
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		PersonAPI core = CoreOfficers.find(coreId);
		if (core == null) {
			options.setEnabled(coreId, false);
			options.setTooltip(coreId, Texts.get("founding.noCore", "core", name));
		} else if (!way.canAfford(fleet.getCargo())) {
			options.setEnabled(coreId, false);
			options.setTooltip(coreId, Texts.get("founding.noMaterials"));
		} else if (CoreOfficers.getShip(core) != null) {
			options.setTooltip(coreId, Texts.get("founding.captain", "ship",
					CoreOfficers.getShip(core).getShipName()));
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
		addOutcome(Texts.get(nexus.hasAlphaCore() ? "intactNexus.done" : "damagedNexus.done",
				"name", nexus.getSystemName()));
		dialog.getOptionPanel().clearOptions();
		addLeaveOption(Texts.get("founding.leave"));
	}
}
