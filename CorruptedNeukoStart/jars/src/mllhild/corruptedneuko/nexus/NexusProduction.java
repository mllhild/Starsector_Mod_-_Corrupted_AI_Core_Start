package mllhild.corruptedneuko.nexus;

import java.util.Set;
import java.util.TreeSet;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomProductionPickerDelegateImpl;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.FactionProductionAPI;
import com.fs.starfarer.api.campaign.FactionProductionAPI.ItemInProductionAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.skills.NexusSkills;
import mllhild.corruptedneuko.voice.Texts;

/**
 * Orders on the game's own production screen, for every blueprint the player knows. Orders are finished at once, because
 * the production capacity already took time to build up.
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
		return new TreeSet<String>(Global.getSector().getPlayerFaction().getKnownShips());
	}

	@Override
	public Set<String> getAvailableFighters() {
		return new TreeSet<String>(Global.getSector().getPlayerFaction().getKnownFighters());
	}

	@Override
	public Set<String> getAvailableWeapons() {
		return new TreeSet<String>(Global.getSector().getPlayerFaction().getKnownWeapons());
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
		Texts.add(dialog.getTextPanel(), "nexusMenu.ordered", "credits", Misc.getDGSCredits(cost));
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
