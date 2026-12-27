package mllhild.corruptedcore.nexus;

import java.util.Set;
import java.util.TreeSet;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomProductionPickerDelegateImpl;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.FactionProductionAPI;
import com.fs.starfarer.api.campaign.FactionProductionAPI.ItemInProductionAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.combat.WeaponAPI.AIHints;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.CorruptedHulls;
import mllhild.corruptedcore.skills.NexusSkills;

/**
 * Orders on the game's own production screen: the corrupted ship line, Remnant weapons and fighters, and every
 * blueprint the player knows. Orders are finished at once, because the production capacity already took time to build up.
 */
class NexusProduction extends BaseCustomProductionPickerDelegateImpl {

	private static final String HULL_VARIANT_SUFFIX = "_Hull";

	private final InteractionDialogAPI dialog;
	private final CorruptedNexus nexus;
	private final Runnable onOrdered;

	NexusProduction(InteractionDialogAPI dialog, CorruptedNexus nexus, Runnable onOrdered) {
		this.dialog = dialog;
		this.nexus = nexus;
		this.onOrdered = onOrdered;
	}

	@Override
	public Set<String> getAvailableShipHulls() {
		Set<String> hulls = new TreeSet<String>(CorruptedHulls.getProductionHullIds());
		hulls.addAll(Global.getSector().getPlayerFaction().getKnownShips());
		return hulls;
	}

	@Override
	public Set<String> getAvailableFighters() {
		Set<String> fighters = new TreeSet<String>(getRemnants().getKnownFighters());
		fighters.addAll(Global.getSector().getPlayerFaction().getKnownFighters());
		return fighters;
	}

	@Override
	public Set<String> getAvailableWeapons() {
		Set<String> weapons = new TreeSet<String>();
		for (String id : getRemnants().getKnownWeapons()) {
			WeaponSpecAPI spec = Global.getSettings().getWeaponSpec(id);
			if (!spec.hasTag(Tags.RESTRICTED) && !spec.getAIHints().contains(AIHints.SYSTEM)) weapons.add(id);
		}
		weapons.addAll(Global.getSector().getPlayerFaction().getKnownWeapons());
		return weapons;
	}

	private static FactionAPI getRemnants() {
		return Global.getSector().getFaction(Factions.REMNANTS);
	}

	@Override
	public float getCostMult() {
		return NexusSkills.PERFECT_REPLICATION.isKnown()
				? 1f - NexusSkills.PERFECT_REPLICATION.getPercent() / 100f : 1f;
	}

	/** Orders cost both credits and production capacity, so the smaller of the two is the limit. */
	@Override
	public float getMaximumValue() {
		return Math.min(Nexuses.getCapacity(), Global.getSector().getPlayerFleet().getCargo().getCredits().get());
	}

	@Override
	public void notifyProductionSelected(FactionProductionAPI production) {
		int cost = production.getTotalCurrentCost();
		if (cost <= 0) return;
		Global.getSector().getPlayerFleet().getCargo().getCredits().subtract(cost);
		Nexuses.addCapacity(-cost);
		deliver(production);
		dialog.getTextPanel().addPara("order accepted // cost: %s // it was finished before you asked. it waits in storage.",
				Misc.getHighlightColor(), Misc.getDGSCredits(cost));
		onOrdered.run();
	}

	private void deliver(FactionProductionAPI production) {
		CargoAPI storage = nexus.getStorage();
		// Ships only get names from a fleet, so they pass through a temporary one.
		CampaignFleetAPI yard = Global.getFactory().createEmptyFleet(CorruptedFaction.ID, "temp", true);
		for (ItemInProductionAPI item : production.getCurrent()) {
			switch (item.getType()) {
			case SHIP:
				for (int i = 0; i < item.getQuantity(); i++) {
					yard.getFleetData().addFleetMember(item.getSpecId() + HULL_VARIANT_SUFFIX);
				}
				break;
			case FIGHTER:
				storage.addFighters(item.getSpecId(), item.getQuantity());
				break;
			case WEAPON:
				storage.addWeapons(item.getSpecId(), item.getQuantity());
				break;
			default:
				break;
			}
		}
		for (FleetMemberAPI member : yard.getFleetData().getMembersListCopy()) {
			yard.getFleetData().removeFleetMember(member);
			storage.getMothballedShips().addFleetMember(member);
		}
	}
}
