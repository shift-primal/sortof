package com.sortof.core;

import java.util.ArrayList;
import java.util.List;

/** The computed result: index 0 is the main tab, then the non-empty numbered tabs in order. */
public final class TargetLayout
{
	public final List<Tab> tabs = new ArrayList<>();

	public Tab main()
	{
		return tabs.get(0);
	}

	/** Number of numbered tabs (excluding main). */
	public int tabCount()
	{
		return tabs.size() - 1;
	}

	/** 0 for main, 1..n for numbered tabs, -1 if the item isn't in the layout. */
	public int tabOf(int itemId)
	{
		for (int i = 0; i < tabs.size(); i++)
		{
			for (ItemInfo it : tabs.get(i).items)
			{
				if (it.id == itemId)
				{
					return i;
				}
			}
		}
		return -1;
	}

	public static final class Tab
	{
		public final String name;
		public final String icon;
		public final List<ItemInfo> items;
		/** Names of reserved (not owned) items, shown as ghosts only. */
		public final List<String> reserved;

		public Tab(String name, String icon, List<ItemInfo> items, List<String> reserved)
		{
			this.name = name;
			this.icon = icon;
			this.items = items;
			this.reserved = reserved;
		}

		public List<Integer> ids()
		{
			List<Integer> ids = new ArrayList<>(items.size());
			for (ItemInfo it : items)
			{
				ids.add(it.id);
			}
			return ids;
		}
	}
}
