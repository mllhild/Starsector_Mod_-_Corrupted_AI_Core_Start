package mllhild.corruptedcore.progression;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.PersistentUIDataAPI.AbilitySlotAPI;
import com.fs.starfarer.api.campaign.PersistentUIDataAPI.AbilitySlotsAPI;
import com.fs.starfarer.api.impl.campaign.abilities.BaseDurationAbility;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

/** The button on the ability bar that opens the core interface. */
public class CoreInterfaceAbility extends BaseDurationAbility {

	private static final String ID = "cacs_core_interface";
	private static final int ABILITY_BARS = 5;

	/** Gives the player the ability and puts it in the first free slot, unless they have it already. */
	public static void grant(CampaignFleetAPI fleet) {
		if (!Global.getSector().getCharacterData().getAbilities().contains(ID)) {
			Global.getSector().getCharacterData().addAbility(ID);
			putInFreeSlot();
		}
		if (!fleet.hasAbility(ID)) fleet.addAbility(ID);
	}

	private static void putInFreeSlot() {
		AbilitySlotsAPI slots = Global.getSector().getUIData().getAbilitySlotsAPI();
		int shownBar = slots.getCurrBarIndex();
		boolean placed = false;
		for (int bar = 0; bar < ABILITY_BARS && !placed; bar++) {
			slots.setCurrBarIndex(bar);
			for (AbilitySlotAPI slot : slots.getCurrSlotsCopy()) {
				if (slot.getAbilityId() != null) continue;
				slot.setAbilityId(ID);
				placed = true;
				break;
			}
		}
		slots.setCurrBarIndex(shownBar);
	}

	@Override
	protected void activateImpl() {
		if (!entity.isPlayerFleet()) return;
		Global.getSector().getCampaignUI().showInteractionDialog(new CoreInterfaceDialog(), entity);
	}

	@Override
	public void createTooltip(TooltipMakerAPI tooltip, boolean expanded) {
		tooltip.addTitle(spec.getName());
		tooltip.addPara("Consume AI cores to gain levels, or corrupt them so they can command ships. Also builds "
				+ "Corrupted Nexuses and work drones.", 10f);
		if (Global.CODEX_TOOLTIP_MODE) return;
		if (CoreProgression.isAtMaxLevel()) {
			tooltip.addPara("You are at the maximum level.", 10f);
		} else {
			tooltip.addPara("%s of %s points towards the next level.", 10f, Misc.getHighlightColor(),
					"" + CoreProgression.getPoints(), "" + CoreProgression.getPointsForNextLevel());
		}
	}

	@Override
	protected void applyEffect(float amount, float level) {
	}

	@Override
	protected void deactivateImpl() {
	}

	@Override
	protected void cleanupImpl() {
	}
}
