package mllhild.corruptedneuko.threats;

import java.util.Random;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.fleets.FleetParamsV3;
import com.fs.starfarer.api.impl.campaign.ids.Abilities;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantSeededFleetManager;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.util.Misc;

/** Makes fleets with Omega ships in them. */
public final class OmegaHunters {

	private static final String[] SHARDS = {"shard_left_Armorbreaker", "shard_left_Attack", "shard_left_Attack2",
			"shard_left_Defense", "shard_left_Missile", "shard_left_Shieldbreaker", "shard_right_Attack",
			"shard_right_Missile", "shard_right_Shieldbreaker", "shard_right_Shock"};
	private static final String[] FACETS = {"facet_Armorbreaker", "facet_Attack", "facet_Attack2", "facet_Defense",
			"facet_Missile", "facet_Shieldbreaker"};
	private static final String[] TESSERACTS = {"tesseract_Attack", "tesseract_Attack2", "tesseract_Defense",
			"tesseract_Disruptor", "tesseract_Shieldbreaker", "tesseract_Strike"};

	/** Far enough that the player has time to run. */
	private static final float SPAWN_DISTANCE = 4000f;

	private OmegaHunters() {
	}

	/** Spawns a fleet that hunts the player. Returns null if the game could not create one. */
	static CampaignFleetAPI spawn(CampaignFleetAPI player, HuntTier tier) {
		FleetParamsV3 params = new FleetParamsV3(player.getLocationInHyperspace(), Factions.REMNANTS, 1f,
				FleetTypes.PATROL_LARGE, tier.getRemnantPoints(), 0f, 0f, 0f, 0f, 0f, 0f);
		CampaignFleetAPI fleet = FleetFactoryV3.createFleet(params);
		if (fleet == null || fleet.isEmpty()) return null;

		// The last ship added commands the fleet, so the strongest kind comes last.
		addShips(fleet, SHARDS, tier.shards);
		addShips(fleet, FACETS, tier.facets);
		addShips(fleet, TESSERACTS, tier.tesseracts);
		fleet.setName("Omega Hunt");
		fleet.setNoFactionInName(true);

		Vector2f offset = Misc.getUnitVectorAtDegreeAngle((float) Math.random() * 360f);
		place(fleet, player, offset.x * SPAWN_DISTANCE, offset.y * SPAWN_DISTANCE);
		// Unlike the Remnant fleets that guard a system, these follow the player through jump points.
		fleet.getMemoryWithoutUpdate().unset(MemFlags.MEMORY_KEY_NO_JUMP);
		fleet.addAbility(Abilities.EMERGENCY_BURN);
		fleet.addAbility(Abilities.SENSOR_BURST);
		fleet.addScript(new HunterAI(fleet, Threats.getSetting("cncs_huntDuration")));
		return fleet;
	}

	/** For the console: one shard on its own, close to the player. */
	public static void spawnShard(CampaignFleetAPI player, float offsetX, float offsetY) {
		CampaignFleetAPI fleet = Global.getFactory().createEmptyFleet(Factions.OMEGA, "Shard", true);
		addShips(fleet, SHARDS, 1);
		place(fleet, player, offsetX, offsetY);
		fleet.addScript(new HunterAI(fleet, Threats.getSetting("cncs_huntDuration")));
	}

	private static void place(CampaignFleetAPI fleet, CampaignFleetAPI player, float offsetX, float offsetY) {
		player.getContainingLocation().addEntity(fleet);
		fleet.setLocation(player.getLocation().x + offsetX, player.getLocation().y + offsetY);
		RemnantSeededFleetManager.initRemnantFleetProperties(new Random(), fleet, false);
		fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE, true);
		// A Remnant's lines would not fit an Omega commander.
		fleet.getMemoryWithoutUpdate().set("$ignorePlayerCommRequests", true);
		Misc.makeHostile(fleet);
	}

	/** Same steps as the base game's bounty fleets that Omega leads. */
	private static void addShips(CampaignFleetAPI fleet, String[] variants, int count) {
		Random random = new Random();
		for (int i = 0; i < count; i++) {
			FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP,
					variants[random.nextInt(variants.length)]);
			PersonAPI core = Misc.getAICoreOfficerPlugin(Commodities.OMEGA_CORE)
					.createPerson(Commodities.OMEGA_CORE, Factions.OMEGA, random);
			member.setCaptain(core);
			fleet.setCommander(core);
			fleet.getFleetData().addFleetMember(member);
			fleet.getFleetData().sort();
			member.getRepairTracker().setCR(member.getRepairTracker().getMaxCR());

			ShipVariantAPI variant = member.getVariant().clone();
			member.setVariant(variant, false, false);
			variant.setSource(VariantSource.REFIT);
			variant.addTag(Tags.SHIP_LIMITED_TOOLTIP);
			variant.addTag(Tags.VARIANT_CONSISTENT_WEAPON_DROPS);
		}
	}
}
