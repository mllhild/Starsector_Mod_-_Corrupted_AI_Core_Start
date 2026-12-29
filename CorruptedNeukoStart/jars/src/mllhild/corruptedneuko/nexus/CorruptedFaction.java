package mllhild.corruptedneuko.nexus;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;

/** The faction that owns the player's Nexuses and their guards. */
public final class CorruptedFaction {

	public static final String ID = "cncs_corrupted";

	private static final float FRIENDLY = 1f;
	private static final float HOSTILE = -0.75f;

	private CorruptedFaction() {
	}

	/** The faction fights for the player and against everyone else. */
	public static void setRelations() {
		FactionAPI corrupted = Global.getSector().getFaction(ID);
		corrupted.setRelationship(Factions.PLAYER, FRIENDLY);
		for (FactionAPI other : Global.getSector().getAllFactions()) {
			if (other == corrupted || other.isPlayerFaction() || other.isNeutralFaction()) continue;
			if (corrupted.getRelationship(other.getId()) > HOSTILE) corrupted.setRelationship(other.getId(), HOSTILE);
		}
	}
}
