package org.lazywizard.console;

/** Compile-time stand-in for the Console Commands mod. Not included in the jar. */
public interface BaseCommand {
	enum CommandContext {
		CAMPAIGN_MAP;

		public boolean isInCampaign() {
			throw new UnsupportedOperationException();
		}
	}

	enum CommandResult {
		SUCCESS, BAD_SYNTAX, WRONG_CONTEXT, ERROR
	}

	CommandResult runCommand(String args, CommandContext context);
}
