package com.sortof.core;

import com.google.gson.Gson;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bundled starting layouts. Users pick one, then tweak it in the editor. */
public final class Presets
{
	public static final String DEFAULT = "classic";
	public static final List<String> IDS = Collections.unmodifiableList(
		java.util.Arrays.asList("classic", "categories", "combat-styles", "skiller"));

	private Presets()
	{
	}

	public static LayoutConfig load(Gson gson, String id)
	{
		String path = "/com/sortof/presets/" + id + ".json";
		try (InputStream in = Presets.class.getResourceAsStream(path))
		{
			if (in == null)
			{
				throw new IllegalArgumentException("Unknown preset: " + id);
			}
			return gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), LayoutConfig.class);
		}
		catch (java.io.IOException e)
		{
			throw new IllegalStateException(e);
		}
	}

	public static Map<String, LayoutConfig> all(Gson gson)
	{
		Map<String, LayoutConfig> m = new LinkedHashMap<>();
		for (String id : IDS)
		{
			m.put(id, load(gson, id));
		}
		return m;
	}

	public static List<String> names(Gson gson)
	{
		List<String> n = new ArrayList<>();
		for (LayoutConfig c : all(gson).values())
		{
			n.add(c.name);
		}
		return n;
	}
}
