package mllhild.corruptedcore.start;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;

import mllhild.corruptedcore.CorruptedHulls;

/** A corrupted core does not know how to build human ships, until it learns them from blueprints. */
public final class Blueprints {

	private static final String KEY = "cacs_forgottenShips";

	private Blueprints() {
	}

	/** Leaves only the corrupted Remnant ships on the player's list. Weapons and fighters stay. */
	static void forgetHumanShips() {
		FactionAPI player = Global.getSector().getPlayerFaction();
		List<String> corrupted = CorruptedHulls.getProductionHullIds();
		Set<String> forgotten = new HashSet<String>(player.getKnownShips());
		forgotten.removeAll(corrupted);

		Global.getSector().getPersistentData().put(KEY, forgotten);
		removeForgottenShips();
		for (String id : corrupted) {
			player.addKnownShip(id, false);
		}
	}

	/** Call on every load, because the game gives the player the ships from its faction file again each time. */
	public static void removeForgottenShips() {
		FactionAPI player = Global.getSector().getPlayerFaction();
		for (String id : getForgottenShips()) {
			player.removeKnownShip(id);
			player.removePriorityShip(id);
		}
	}

	/** Call before every save, so that ships the player has learned since then are kept on the next load. */
	public static void keepLearnedShips() {
		getForgottenShips().removeAll(new ArrayList<String>(Global.getSector().getPlayerFaction().getKnownShips()));
	}

	/** Empty in saves from before version 0.12.0. */
	@SuppressWarnings("unchecked")
	private static Set<String> getForgottenShips() {
		Set<String> forgotten = (Set<String>) Global.getSector().getPersistentData().get(KEY);
		return forgotten == null ? new HashSet<String>() : forgotten;
	}
}
