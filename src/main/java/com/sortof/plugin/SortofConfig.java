package com.sortof.plugin;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(SortofConfig.GROUP)
public interface SortofConfig extends Config
{
	String GROUP = "sortof";

	enum Preset
	{
		CLASSIC("classic"),
		CATEGORIES("categories"),
		COMBAT_STYLES("combat-styles"),
		SKILLER("skiller"),
		CUSTOM(null);

		public final String id;

		Preset(String id)
		{
			this.id = id;
		}
	}

	@ConfigItem(
		keyName = "preset",
		name = "Layout",
		description = "Starting layout. CUSTOM uses the layout saved from the web editor.",
		position = 0
	)
	default Preset preset()
	{
		return Preset.CLASSIC;
	}

	@ConfigItem(
		keyName = "keepPlaceholders",
		name = "Keep placeholders",
		description = "Off: the guide starts by releasing placeholders so the layout is packed tight. On: placeholders are sorted like items.",
		position = 1
	)
	default boolean keepPlaceholders()
	{
		return false;
	}

	@ConfigItem(
		keyName = "reserveSlots",
		name = "Show reserved slots",
		description = "Show items a layout reserves but you don't own as faded ghosts in the preview. Never uses bank fillers.",
		position = 2
	)
	default boolean reserveSlots()
	{
		return false;
	}

	@ConfigItem(
		keyName = "customLayout",
		name = "",
		description = "",
		hidden = true
	)
	default String customLayout()
	{
		return "";
	}
}
