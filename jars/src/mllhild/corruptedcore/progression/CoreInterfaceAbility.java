package mllhild.corruptedcore.progression;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.PersistentUIDataAPI.AbilitySlotAPI;
import com.fs.starfarer.api.campaign.PersistentUIDataAPI.AbilitySlotsAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.abilities.BaseDurationAbility;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

/** The button on the ability bar that opens the core interface. */
public class CoreInterfaceAbility extends BaseDurationAbility {

	private static final String ID = "cacs_core_interface";
	private static final String NOT_ON_BAR_KEY = "$cacs_putAbilityOnBar";
	private static final int ABILITY_BARS = 5;
	/** The last slot of the first bar, which the 0 key uses. */
	private static final int SLOT = 9;

	/** Gives the player the ability. Safe to repeat. */
	public static void grant(CampaignFleetAPI fleet) {
		if (!Global.getSector().getCharacterData().getAbilities().contains(ID)) {
			Global.getSector().getCharacterData().addAbility(ID);
		}
		if (!fleet.hasAbility(ID)) fleet.addAbility(ID);
	}

	/** Asks for the button to be put on the ability bar once the campaign is running. Done once per save. */
	public static void requestSlot() {
		Global.getSector().getMemoryWithoutUpdate().set(NOT_ON_BAR_KEY, true);
	}

	/** Puts the button in its slot if that was asked for. What was there moves to the first free slot. */
	public static void fillRequestedSlot() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		if (!memory.getBoolean(NOT_ON_BAR_KEY)) return;
		memory.unset(NOT_ON_BAR_KEY);

		AbilitySlotsAPI slots = Global.getSector().getUIData().getAbilitySlotsAPI();
		int shownBar = slots.getCurrBarIndex();
		removeFromBars(slots);
		slots.setCurrBarIndex(0);
		AbilitySlotAPI slot = slots.getCurrSlotsCopy().get(SLOT);
		String displaced = slot.getAbilityId();
		slot.setAbilityId(ID);
		if (displaced != null) putInFreeSlot(slots, displaced);
		slots.setCurrBarIndex(shownBar);
	}

	private static void removeFromBars(AbilitySlotsAPI slots) {
		for (int bar = 0; bar < ABILITY_BARS; bar++) {
			slots.setCurrBarIndex(bar);
			for (AbilitySlotAPI slot : slots.getCurrSlotsCopy()) {
				if (ID.equals(slot.getAbilityId())) slot.setAbilityId(null);
			}
		}
	}

	private static void putInFreeSlot(AbilitySlotsAPI slots, String ability) {
		for (int bar = 0; bar < ABILITY_BARS; bar++) {
			slots.setCurrBarIndex(bar);
			for (AbilitySlotAPI slot : slots.getCurrSlotsCopy()) {
				if (slot.getAbilityId() != null) continue;
				slot.setAbilityId(ability);
				return;
			}
		}
	}

	@Override
	protected void activateImpl() {
		if (!entity.isPlayerFleet()) return;
		Global.getSector().getCampaignUI().showInteractionDialog(new CoreInterfaceDialog(), entity);
	}

	@Override
	public void createTooltip(TooltipMakerAPI tooltip, boolean expanded) {
		tooltip.addTitle(spec.getName());
		tooltip.addPara("the place where the other cores go // consume them to gain levels, or corrupt them so that "
				+ "they can command ships. also builds Corrupted Nexuses and work drones.", 10f);
		if (Global.CODEX_TOOLTIP_MODE) return;
		if (CoreProgression.isAtMaxLevel()) {
			tooltip.addPara("growth: [complete] // you are at the maximum level.", 10f);
		} else {
			tooltip.addPara("growth: %s of %s points towards the next level.", 10f, Misc.getHighlightColor(),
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
