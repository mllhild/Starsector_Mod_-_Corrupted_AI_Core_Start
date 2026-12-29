package mllhild.corruptedneuko.threats;

import java.awt.Color;
import java.util.Set;

import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.impl.campaign.intel.group.FGAction;
import com.fs.starfarer.api.impl.campaign.intel.group.GenericRaidFGI;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.nexus.CorruptedNexus;
import mllhild.corruptedneuko.nexus.NexusIntel;
import mllhild.corruptedneuko.nexus.Nexuses;
import mllhild.corruptedneuko.voice.Texts;

/** One attack by a human faction on a Nexus, from its preparation until the fleets are home again. */
public class NexusAttackIntel extends GenericRaidFGI {

	/** Between these ratios of attack to defense, the outcome is open. */
	private static final float CLEARLY_WEAKER = 0.75f;
	private static final float CLEARLY_STRONGER = 1.25f;

	/** The params must hold the Nexus as their custom object. */
	NexusAttackIntel(GenericRaidParams params) {
		super(params);
	}

	private CorruptedNexus getNexus() {
		return (CorruptedNexus) params.custom;
	}

	/** Called by the base class's constructor, before this class could set any fields. */
	@Override
	protected GenericPayloadAction createPayloadAction() {
		return new NexusAttackAction(getNexus(), params.payloadDays);
	}

	/** Strength of the attackers, as the base game measures it for battles nobody watches. */
	float getStrength() {
		if (!isSpawnedFleets()) return getRoute().getExtra().getStrengthModifiedByDamage();
		float strength = 0f;
		for (CampaignFleetAPI fleet : getFleets()) {
			strength += fleet.getEffectiveStrength();
		}
		return strength;
	}

	/** Called off if the target is lost to someone else, or if the colony that prepares the attack is. */
	@Override
	protected boolean shouldAbort() {
		FGAction current = getCurrentAction();
		if (current == null) return false;
		boolean preparing = PREPARE_ACTION.equals(current.getId());
		if (preparing && !params.source.isInEconomy()) return true;
		return (preparing || TRAVEL_ACTION.equals(current.getId())) && !Nexuses.exists(getNexus());
	}

	@Override
	public String getBaseName() {
		return Texts.get("attack.title", "faction", Misc.ucFirst(getFaction().getPersonNamePrefix()));
	}

	@Override
	protected void addBasicDescription(TooltipMakerAPI info, float width, float height, float opad) {
		info.addImage(getFaction().getLogo(), width, 128f, opad);
		String faction = getFaction().getPersonNamePrefix();
		for (String paragraph : Texts.get("attack", "a", Misc.ucFirst(getFaction().getPersonNamePrefixAOrAn()),
				"faction", faction, "name", getTargetSystem().getNameWithLowercaseTypeShort()).split("\n\n+")) {
			LabelAPI label = info.addPara(paragraph, opad);
			label.setHighlight(faction, "Corrupted Nexus");
			label.setHighlightColors(getFaction().getBaseUIColor(), raidAction.getSystemNameHighlightColor());
		}
	}

	@Override
	protected void addAssessmentSection(TooltipMakerAPI info, float width, float height, float opad) {
		if (isEnding() || isSucceeded() || isFailed() || !Nexuses.exists(getNexus())) return;
		info.addSectionHeading(Texts.get("attack.heading"), getFaction().getBaseUIColor(), getFaction().getDarkUIColor(),
				Alignment.MID, opad);

		float strength = getStrength();
		float defense = getNexus().getDefenseStrength();
		String outcome;
		Color color;
		if (strength < defense * CLEARLY_WEAKER) {
			outcome = Texts.get("attack.safe");
			color = Misc.getPositiveHighlightColor();
		} else if (strength < defense * CLEARLY_STRONGER) {
			outcome = Texts.get("attack.risky");
			color = Misc.getHighlightColor();
		} else {
			outcome = Texts.get("attack.lost");
			color = Misc.getNegativeHighlightColor();
		}
		String attackers = Misc.getStrengthDesc(strength);
		LabelAPI label = info.addPara(Texts.get("attack.assessment", "strength", attackers,
				"fleets", "" + getApproximateNumberOfFleets(), "outcome", outcome), opad);
		label.setHighlight(attackers, outcome);
		label.setHighlightColors(Misc.getHighlightColor(), color);
	}

	@Override
	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
		tags.add(NexusIntel.TAG);
		return tags;
	}
}
