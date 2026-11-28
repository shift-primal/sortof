package com.sortof.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The bank as the game stores it: one list of item ids, where the first tabCounts[1] belong to
 * tab 1, the next tabCounts[2] to tab 2, and so on; everything after the last tab is the main tab.
 */
public final class BankState
{
	/** Container order, including placeholders. */
	public final List<Integer> ids;
	/** tabCounts[1..9]; index 0 unused. */
	public final int[] tabCounts;
	public final Set<Integer> placeholders;
	/** True when the bank's rearrange mode is "insert" (false = swap). */
	public final boolean insertMode;

	public BankState(List<Integer> ids, int[] tabCounts, Set<Integer> placeholders, boolean insertMode)
	{
		this.ids = Collections.unmodifiableList(new ArrayList<>(ids));
		this.tabCounts = new int[10];
		System.arraycopy(tabCounts, 0, this.tabCounts, 0, Math.min(10, tabCounts.length));
		this.placeholders = placeholders == null ? Collections.emptySet() : new HashSet<>(placeholders);
		this.insertMode = insertMode;
	}

	/** Number of numbered tabs that exist (tabs are contiguous: an empty tab disappears). */
	public int tabCount()
	{
		int n = 0;
		for (int t = 1; t <= 9; t++)
		{
			if (tabCounts[t] > 0)
			{
				n = t;
			}
			else
			{
				break;
			}
		}
		return n;
	}

	/** Items in tab t (0 = main), in display order. */
	public List<Integer> tabItems(int t)
	{
		int start = 0;
		int count = tabCount();
		if (t == 0)
		{
			for (int i = 1; i <= count; i++)
			{
				start += tabCounts[i];
			}
			return ids.subList(Math.min(start, ids.size()), ids.size());
		}
		for (int i = 1; i < t; i++)
		{
			start += tabCounts[i];
		}
		return ids.subList(start, Math.min(ids.size(), start + tabCounts[t]));
	}

	/** Tab that currently holds the item (0 = main), or -1. */
	public int tabOf(int itemId)
	{
		int idx = ids.indexOf(itemId);
		if (idx < 0)
		{
			return -1;
		}
		int pos = 0;
		for (int t = 1; t <= tabCount(); t++)
		{
			pos += tabCounts[t];
			if (idx < pos)
			{
				return t;
			}
		}
		return 0;
	}

	/** Container index of the item, which is also the bank widget child index. */
	public int containerIndex(int itemId)
	{
		return ids.indexOf(itemId);
	}

	/** Container index of position {@code pos} inside tab t. */
	public int containerIndex(int tab, int pos)
	{
		int start = 0;
		if (tab == 0)
		{
			for (int i = 1; i <= tabCount(); i++)
			{
				start += tabCounts[i];
			}
		}
		else
		{
			for (int i = 1; i < tab; i++)
			{
				start += tabCounts[i];
			}
		}
		return start + pos;
	}
}
