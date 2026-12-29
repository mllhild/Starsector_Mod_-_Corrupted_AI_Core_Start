package mllhild.corruptedneuko;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;

import mllhild.corruptedneuko.start.Blueprints;
import mllhild.corruptedneuko.start.CorruptedStart;
import mllhild.corruptedneuko.uaf.Aer1a;
import mllhild.corruptedneuko.voice.Texts;

public class CorruptedNeukoModPlugin extends BaseModPlugin {

	@Override
	public void onApplicationLoad() {
		// The codex shows some of them before a game is loaded.
		Texts.load();
		// Crew Replacer sorts its jobs when a game loads, so drones only have to be registered before that.
		Drones.register();
	}

	@Override
	public void onGameLoad(boolean newGame) {
		Texts.load();
		// Settings and skill tags outlive a save, so always undo the previous save's changes first.
		CorruptedRules.restoreGlobals();
		if (newGame && CorruptedStart.isActive()) {
			CorruptedStart.begin();
		} else if (CorruptedRules.isActive()) {
			CorruptedRules.apply();
			Blueprints.removeForgotten();
			Aer1a.register();
		}
		Global.getSector().addTransientScript(new CorruptedFleetScript());
	}

	@Override
	public void beforeGameSave() {
		Blueprints.keepLearned();
	}
}
