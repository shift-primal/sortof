package com.sortof.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Simulates how the game applies drags, to test that the planner converges. */
final class BankSim
{
	/** tabs.get(0) = main, 1..n numbered tabs. */
	final List<List<Integer>> tabs = new ArrayList<>();
	final Set<Integer> placeholders = new HashSet<>();
	final boolean insertMode;

	BankSim(boolean insertMode)
	{
		this.insertMode = insertMode;
		tabs.add(new ArrayList<>());
	}

	BankState state()
	{
		List<Integer> ids = new ArrayList<>();
		int[] counts = new int[10];
		for (int t = 1; t < tabs.size(); t++)
		{
			ids.addAll(tabs.get(t));
			counts[t] = tabs.get(t).size();
		}
		ids.addAll(tabs.get(0));
		return new BankState(ids, counts, placeholders, insertMode);
	}

	private int remove(int id)
	{
		for (int t = 0; t < tabs.size(); t++)
		{
			if (tabs.get(t).remove(Integer.valueOf(id)))
			{
				return t;
			}
		}
		throw new IllegalStateException("missing " + id);
	}

	private void compact()
	{
		for (int t = tabs.size() - 1; t >= 1; t--)
		{
			if (tabs.get(t).isEmpty())
			{
				tabs.remove(t);
			}
		}
	}

	void apply(Step s)
	{
		switch (s.type)
		{
			case RELEASE_PLACEHOLDERS:
				for (List<Integer> tab : tabs)
				{
					tab.removeAll(placeholders);
				}
				placeholders.clear();
				compact();
				break;
			case NEW_TAB:
				if (tabs.size() > 9)
				{
					throw new IllegalStateException("too many tabs");
				}
				remove(s.itemId);
				List<Integer> nt = new ArrayList<>();
				nt.add(s.itemId);
				tabs.add(nt);
				compact();
				break;
			case MOVE_TO_TAB:
			{
				List<Integer> target = tabs.get(s.tab);
				remove(s.itemId);
				target.add(s.itemId);
				compact();
				break;
			}
			case MOVE_TO_MAIN:
				remove(s.itemId);
				tabs.get(0).add(s.itemId);
				compact();
				break;
			case INSERT:
			{
				List<Integer> tab = tabs.get(s.tab);
				if (!tab.remove(Integer.valueOf(s.itemId)))
				{
					throw new IllegalStateException("insert from other tab");
				}
				tab.add(s.index, s.itemId);
				break;
			}
			case SWAP:
			{
				List<Integer> tab = tabs.get(s.tab);
				int a = tab.indexOf(s.itemId);
				int b = tab.indexOf(s.otherItemId);
				tab.set(a, s.otherItemId);
				tab.set(b, s.itemId);
				break;
			}
			default:
				break;
		}
	}
}
