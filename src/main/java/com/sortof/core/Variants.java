package com.sortof.core;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fuzzy variant handling: maps "Amulet of glory(4)", "Ahrim's hood 75", "Berserker ring (i)",
 * "Abyssal tentacle (or)" etc. to one base name, and ranks variants so the best one comes first.
 *
 * The plugin additionally merges ids through RuneLite's ItemVariationMapping; this class covers
 * what name rules can catch, and is what rules match against.
 */
public final class Variants
{
	private Variants()
	{
	}

	// Trailing variant markers, applied repeatedly. Order matters only for readability.
	private static final Pattern[] SUFFIXES = {
		Pattern.compile("\\s*\\((\\d+)\\)$"),                     // doses / charges: (4), (8)
		Pattern.compile("\\s+(100|75|50|25|0)$"),                  // degradable: Ahrim's hood 75
		Pattern.compile("\\s*\\((i|ei|u|t|g|h\\d|or|cr|l|e|f|p|p\\+|p\\+\\+|kp|nz|s|deg|broken|uncharged|charged|empty|full|inactive|active|unf|bh|sb|a)\\)$",
			Pattern.CASE_INSENSITIVE),
		Pattern.compile("\\s*\\((last man standing|lms|beta|historical|blessed|trouver|novice|tradeable)\\)$",
			Pattern.CASE_INSENSITIVE),
	};

	private static final Pattern NUMBER_SUFFIX = Pattern.compile("(?:\\((\\d+)\\)|\\s(\\d+))$");

	/** Base name used for grouping and matching, e.g. "Amulet of glory(4)" -> "Amulet of glory". */
	public static String baseName(String name)
	{
		if (name == null)
		{
			return "";
		}
		String s = name.trim();
		boolean changed = true;
		while (changed)
		{
			changed = false;
			for (Pattern p : SUFFIXES)
			{
				Matcher m = p.matcher(s);
				if (m.find())
				{
					s = s.substring(0, m.start()).trim();
					changed = true;
				}
			}
		}
		return s;
	}

	/** Lowercase base name, the key used to treat variants as one item. */
	public static String key(String name)
	{
		return baseName(name).toLowerCase(Locale.ROOT);
	}

	/**
	 * Higher is "better/fuller": more doses or charges, less degraded, imbued and ornamented
	 * beat plain. Used to order variants of the same base item (best first).
	 */
	public static int variantRank(String name)
	{
		if (name == null)
		{
			return 0;
		}
		String lower = name.toLowerCase(Locale.ROOT).trim();
		int rank = 0;
		if (lower.endsWith("(uncharged)") || lower.endsWith("(empty)") || lower.endsWith("(broken)")
			|| lower.endsWith("(inactive)") || lower.endsWith(" 0"))
		{
			rank -= 1000;
		}
		if (lower.contains("(i)") || lower.contains("(ei)"))
		{
			rank += 500;
		}
		if (lower.contains("(or)") || lower.contains("(g)") || lower.contains("(t)") || lower.contains("(cr)"))
		{
			rank += 100;
		}
		// Undegraded barrows item has no number; treat as 101 so it beats "100".
		Matcher m = NUMBER_SUFFIX.matcher(lower);
		if (m.find())
		{
			String n = m.group(1) != null ? m.group(1) : m.group(2);
			try
			{
				rank += Math.min(Integer.parseInt(n), 999) - 200;
			}
			catch (NumberFormatException ignored)
			{
			}
		}
		return rank;
	}

	/** The dose/charge number on the name, or -1. */
	public static int doses(String name)
	{
		Matcher m = Pattern.compile("\\((\\d+)\\)$").matcher(name == null ? "" : name.trim());
		return m.find() ? Integer.parseInt(m.group(1)) : -1;
	}
}
