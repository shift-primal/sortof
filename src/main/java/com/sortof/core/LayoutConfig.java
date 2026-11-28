package com.sortof.core;

import java.util.ArrayList;
import java.util.List;

/**
 * A layout: a main tab plus up to 9 numbered tabs, each a list of rules. This is the JSON shape
 * shared by the plugin, the presets and the web editor.
 *
 * <pre>
 * {
 *   "name": "Kasper's layout",
 *   "main": { "name": "Main", "rules": [ { "category": ["COINS"] } ] },
 *   "tabs": [ { "name": "Combat", "flow": "columns",
 *               "rules": [ { "category": ["GEAR_MELEE","GEAR_RANGED","GEAR_MAGIC","AMMO"],
 *                            "sort": ["set","tier","slot"] } ] } ],
 *   "fallbackTab": 7
 * }
 * </pre>
 */
public class LayoutConfig
{
	public int version = 1;
	public String name;
	public String description;
	public TabSpec main;
	public List<TabSpec> tabs = new ArrayList<>();
	/** Where items no rule claims go: 0 = main tab, 1..9 = numbered tab. */
	public int fallbackTab = 0;

	public static class TabSpec
	{
		public String name;
		/** Item name to use as the tab icon (informational; the game picks the first item). */
		public String icon;
		/** "rows" (default, reads left-to-right) or "columns" (reads top-to-bottom, column by column). */
		public String flow = "rows";
		public List<Rule> rules = new ArrayList<>();
	}

	/**
	 * An item matches when every given condition holds: name matches any of {@code match}
	 * (globs, variant-aware), category is in {@code category}, and no {@code exclude} glob matches.
	 * Rules with a {@code match} list are checked before category-only rules, everywhere in the
	 * layout, so specific rules always win over broad ones.
	 */
	public static class Rule
	{
		public List<String> match;
		public List<String> category;
		public List<String> exclude;
		/** Sort keys, applied in order: set, slot, tier, value, price, name, quantity, category, manual. */
		public List<String> sort;
		/** Items to show as reserved (overlay-only ghosts) when you don't own them. */
		public List<String> reserve;
	}
}
