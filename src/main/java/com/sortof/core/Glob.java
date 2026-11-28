package com.sortof.core;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Case-insensitive name patterns with '*' wildcards, like Bank Tags.
 * A pattern matches if it matches the full item name or its variant base name, so
 * "Amulet of glory" matches every charge, and "Amulet of glory*" matches "(t)" versions too.
 */
public final class Glob
{
	private final Pattern pattern;

	public Glob(String glob)
	{
		String[] parts = glob.trim().toLowerCase(Locale.ROOT).split("\\*", -1);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < parts.length; i++)
		{
			if (i > 0)
			{
				sb.append(".*");
			}
			if (!parts[i].isEmpty())
			{
				sb.append(Pattern.quote(parts[i]));
			}
		}
		this.pattern = Pattern.compile(sb.toString());
	}

	public boolean matches(String name)
	{
		String lower = name.toLowerCase(Locale.ROOT).trim();
		return pattern.matcher(lower).matches() || pattern.matcher(Variants.key(name)).matches();
	}
}
