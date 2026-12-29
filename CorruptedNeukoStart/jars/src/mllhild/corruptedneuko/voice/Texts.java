package mllhild.corruptedneuko.voice;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.json.JSONException;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

/**
 * Everything the events say. The texts are in data/strings/cncs_events.md, which also documents the events and explains
 * the format. Values are passed as pairs: the name that stands in curly brackets in the text, and what replaces it.
 */
public final class Texts {

	private static final Logger log = Global.getLogger(Texts.class);

	private static final String MOD = "mllhild_corruptedneuko";
	private static final String FILE = "data/strings/cncs_events.md";

	/** A heading that ends with an id starts a text of one or more paragraphs. */
	private static final Pattern HEADING = Pattern.compile("#+ .*`([\\w.]+)`");
	/** A list item that starts with an id is a text of a single line. */
	private static final Pattern LIST_ITEM = Pattern.compile("[-*] `([\\w.]+)`:?(.*)");
	private static final String HIGHLIGHT = "**";

	private static Map<String, String> texts = new HashMap<String, String>();

	private Texts() {
	}

	/** Reads the file again, so that changes to it show without restarting the game. */
	public static void load() {
		try {
			texts = parse(Global.getSettings().loadText(FILE, MOD));
		} catch (IOException e) {
			throw new RuntimeException("Could not read " + FILE, e);
		} catch (JSONException e) {
			throw new RuntimeException("Could not read " + FILE, e);
		}
	}

	private static Map<String, String> parse(String file) {
		Map<String, StringBuilder> found = new HashMap<String, StringBuilder>();
		StringBuilder current = null;
		for (String rawLine : file.split("\r?\n")) {
			String line = rawLine.trim();
			Matcher heading = HEADING.matcher(line);
			Matcher item = LIST_ITEM.matcher(line);
			if (heading.matches()) {
				current = new StringBuilder();
				found.put(heading.group(1), current);
			} else if (item.matches()) {
				current = null;
				found.put(item.group(1), new StringBuilder(item.group(2)));
			} else if (line.startsWith("#")) {
				current = null;
			} else if (current != null && !line.startsWith(">") && !line.startsWith("![")) {
				// Markdown needs the backslash to show a line break inside of a paragraph.
				current.append(line.endsWith("\\") ? line.substring(0, line.length() - 1).trim() : line).append('\n');
			}
		}
		Map<String, String> result = new HashMap<String, String>();
		for (Map.Entry<String, StringBuilder> text : found.entrySet()) {
			result.put(text.getKey(), text.getValue().toString().trim());
		}
		return result;
	}

	/** The text without highlights. */
	public static String get(String id, String... values) {
		return fill(id, values).replace(HIGHLIGHT, "");
	}

	private static String fill(String id, String... values) {
		String text = texts.get(id);
		if (text == null) {
			log.error("There is no text \"" + id + "\" in " + FILE);
			return "[missing text: " + id + "]";
		}
		for (int i = 0; i + 1 < values.length; i += 2) {
			text = text.replace("{" + values[i] + "}", values[i + 1]);
		}
		return text;
	}

	/** Adds each paragraph of the text to a dialog. */
	public static void add(TextPanelAPI panel, String id, String... values) {
		for (Paragraph paragraph : getParagraphs(id, values)) {
			if (paragraph.highlights.length == 0) {
				panel.addPara(paragraph.plain);
			} else {
				panel.addPara(paragraph.format, Misc.getHighlightColor(), paragraph.highlights);
			}
		}
	}

	/** Adds each paragraph of the text to a tooltip or an intel entry. */
	public static void add(TooltipMakerAPI info, float pad, String id, String... values) {
		add(info, pad, Misc.getTextColor(), id, values);
	}

	/** The color is for everything that is not highlighted. */
	public static void add(TooltipMakerAPI info, float pad, Color color, String id, String... values) {
		for (Paragraph paragraph : getParagraphs(id, values)) {
			if (paragraph.highlights.length == 0) {
				info.addPara(paragraph.plain, color, pad);
			} else {
				info.addPara(paragraph.format, pad, color, Misc.getHighlightColor(), paragraph.highlights);
			}
		}
	}

	private static List<Paragraph> getParagraphs(String id, String... values) {
		List<Paragraph> paragraphs = new ArrayList<Paragraph>();
		for (String paragraph : fill(id, values).split("\n\n+")) {
			paragraphs.add(new Paragraph(paragraph));
		}
		return paragraphs;
	}

	/** Splits a paragraph into the form that the game's own methods for highlights expect. */
	private static final class Paragraph {
		final String plain;
		final String format;
		final String[] highlights;

		Paragraph(String text) {
			plain = text.replace(HIGHLIGHT, "");
			String[] parts = text.split(Pattern.quote(HIGHLIGHT), -1);
			StringBuilder format = new StringBuilder();
			List<String> highlights = new ArrayList<String>();
			for (int i = 0; i < parts.length; i++) {
				// Every second part is between two marks. A mark without a partner does nothing.
				if (i % 2 == 1 && i < parts.length - 1) {
					format.append("%s");
					highlights.add(parts[i]);
				} else {
					format.append(parts[i].replace("%", "%%"));
				}
			}
			this.format = format.toString();
			this.highlights = highlights.toArray(new String[0]);
		}
	}
}
