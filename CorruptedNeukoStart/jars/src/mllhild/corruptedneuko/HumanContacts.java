package mllhild.corruptedneuko;

import java.util.ArrayList;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.intel.contacts.ContactIntel;

/** Nobody human works for the player. Nexerelin adds contacts, for example when the Galatia quests are skipped. */
final class HumanContacts {

	private HumanContacts() {
	}

	/** Safe to repeat. The entries disappear from the intel screen without a message. */
	static void remove() {
		// The game returns its own list, which can shrink with every removal.
		for (IntelInfoPlugin intel : new ArrayList<IntelInfoPlugin>(
				Global.getSector().getIntelManager().getIntel(ContactIntel.class))) {
			ContactIntel contact = (ContactIntel) intel;
			if (!contact.isEnded() && isHuman(contact.getPerson())) contact.endImmediately();
		}
	}

	private static boolean isHuman(PersonAPI person) {
		return !person.isAICore() && !Factions.REMNANTS.equals(person.getFaction().getId());
	}
}
