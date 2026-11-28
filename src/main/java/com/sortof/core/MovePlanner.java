package com.sortof.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Works out the next drag from the live bank to the target layout. It is stateless: the plugin
 * calls {@link #next} after every bank change, so wrong drags, deposits and withdrawals mid-sort
 * are absorbed automatically.
 *
 * Order of work: release placeholders (if asked), then tab by tab from tab 1: pull the tab's items
 * in, push foreign items out, then order the tab. Extra tabs are emptied, and the main tab is
 * ordered last. Inside a tab, insert mode keeps the longest run of already-ordered items still
 * (longest increasing subsequence), so the number of drags is the minimum possible for insert moves.
 */
public final class MovePlanner
{
	private final boolean keepPlaceholders;

	public MovePlanner(boolean keepPlaceholders)
	{
		this.keepPlaceholders = keepPlaceholders;
	}

	/** Target tabs restricted to what's in the bank now; unknown items join the main tab. */
	static List<List<Integer>> resolve(BankState s, TargetLayout t, boolean keepPlaceholders)
	{
		Set<Integer> present = new HashSet<>(s.ids);
		Set<Integer> assigned = new HashSet<>();
		List<List<Integer>> tabs = new ArrayList<>();
		for (TargetLayout.Tab tab : t.tabs)
		{
			List<Integer> ids = new ArrayList<>();
			for (int id : tab.ids())
			{
				if (present.contains(id) && assigned.add(id))
				{
					ids.add(id);
				}
			}
			tabs.add(ids);
		}
		for (int id : s.ids)
		{
			if (!assigned.contains(id) && (keepPlaceholders || !s.placeholders.contains(id)))
			{
				tabs.get(0).add(id);
			}
		}
		// Drop numbered tabs that ended up empty, so tab numbers stay contiguous like the game's.
		List<List<Integer>> out = new ArrayList<>();
		out.add(tabs.get(0));
		for (int i = 1; i < tabs.size(); i++)
		{
			if (!tabs.get(i).isEmpty())
			{
				out.add(tabs.get(i));
			}
		}
		return out;
	}

	public Step next(BankState s, TargetLayout t)
	{
		if (!keepPlaceholders && !s.placeholders.isEmpty())
		{
			for (int id : s.ids)
			{
				if (s.placeholders.contains(id))
				{
					return Step.releasePlaceholders();
				}
			}
		}
		List<List<Integer>> want = resolve(s, t, keepPlaceholders);
		Map<Integer, Integer> targetTab = new HashMap<>();
		for (int i = 0; i < want.size(); i++)
		{
			for (int id : want.get(i))
			{
				targetTab.put(id, i);
			}
		}
		int k = want.size() - 1;

		for (int tab = 1; tab <= k; tab++)
		{
			int current = s.tabCount();
			List<Integer> w = want.get(tab);
			if (tab > current)
			{
				return Step.newTab(w.get(0), tab);
			}
			List<Integer> cur = s.tabItems(tab);
			Set<Integer> curSet = new HashSet<>(cur);
			for (int id : w)
			{
				if (!curSet.contains(id))
				{
					return Step.moveToTab(id, tab);
				}
			}
			Set<Integer> wSet = new HashSet<>(w);
			for (int id : cur)
			{
				if (!wSet.contains(id))
				{
					int dest = targetTab.getOrDefault(id, 0);
					return dest > tab && dest <= current ? Step.moveToTab(id, dest) : Step.moveToMain(id);
				}
			}
			Step r = reorder(cur, w, tab, s.insertMode);
			if (r != null)
			{
				return r;
			}
		}
		if (s.tabCount() > k)
		{
			return Step.moveToMain(s.tabItems(k + 1).get(0));
		}
		Step r = reorder(s.tabItems(0), want.get(0), 0, s.insertMode);
		return r != null ? r : Step.done();
	}

	/** Same set of items in both lists; returns the next drag to order {@code cur} like {@code want}. */
	static Step reorder(List<Integer> cur, List<Integer> want, int tab, boolean insertMode)
	{
		if (cur.equals(want))
		{
			return null;
		}
		if (!insertMode)
		{
			for (int p = 0; p < want.size(); p++)
			{
				if (!cur.get(p).equals(want.get(p)))
				{
					return Step.swap(want.get(p), tab, cur.get(p));
				}
			}
			return null;
		}
		Map<Integer, Integer> rank = new HashMap<>();
		for (int i = 0; i < want.size(); i++)
		{
			rank.put(want.get(i), i);
		}
		int[] seq = new int[cur.size()];
		for (int i = 0; i < cur.size(); i++)
		{
			seq[i] = rank.get(cur.get(i));
		}
		boolean[] inLis = lis(seq);
		Set<Integer> stable = new HashSet<>();
		for (int i = 0; i < seq.length; i++)
		{
			if (inLis[i])
			{
				stable.add(seq[i]);
			}
		}
		int r = 0;
		while (stable.contains(r))
		{
			r++;
		}
		int item = want.get(r);
		List<Integer> without = new ArrayList<>(cur);
		without.remove(Integer.valueOf(item));
		int p = r == 0 ? 0 : without.indexOf(want.get(r - 1)) + 1;
		return Step.insert(item, tab, p);
	}

	/** Marks one longest strictly increasing subsequence of seq. */
	static boolean[] lis(int[] seq)
	{
		int n = seq.length;
		int[] tailIdx = new int[n];
		int[] prev = new int[n];
		int len = 0;
		for (int i = 0; i < n; i++)
		{
			int lo = 0;
			int hi = len;
			while (lo < hi)
			{
				int mid = (lo + hi) >>> 1;
				if (seq[tailIdx[mid]] < seq[i])
				{
					lo = mid + 1;
				}
				else
				{
					hi = mid;
				}
			}
			prev[i] = lo > 0 ? tailIdx[lo - 1] : -1;
			tailIdx[lo] = i;
			if (lo == len)
			{
				len++;
			}
		}
		boolean[] in = new boolean[n];
		for (int i = len > 0 ? tailIdx[len - 1] : -1; i >= 0; i = prev[i])
		{
			in[i] = true;
		}
		return in;
	}

	/** Rough number of drags left, for the progress bar. */
	public int estimateRemaining(BankState s, TargetLayout t)
	{
		int steps = (!keepPlaceholders && !s.placeholders.isEmpty()) ? 1 : 0;
		List<List<Integer>> want = resolve(s, t, keepPlaceholders);
		for (int tab = 0; tab < want.size(); tab++)
		{
			List<Integer> w = want.get(tab);
			List<Integer> cur = tab <= s.tabCount() ? s.tabItems(tab) : new ArrayList<>();
			Set<Integer> wSet = new HashSet<>(w);
			List<Integer> common = new ArrayList<>();
			for (int id : cur)
			{
				if (wSet.contains(id))
				{
					common.add(id);
				}
			}
			steps += w.size() - common.size();
			if (s.insertMode)
			{
				Map<Integer, Integer> rank = new HashMap<>();
				for (int i = 0; i < w.size(); i++)
				{
					rank.put(w.get(i), i);
				}
				int[] seq = new int[common.size()];
				for (int i = 0; i < seq.length; i++)
				{
					seq[i] = rank.get(common.get(i));
				}
				int stable = 0;
				for (boolean b : lis(seq))
				{
					if (b)
					{
						stable++;
					}
				}
				steps += common.size() - stable;
			}
			else
			{
				for (int i = 0; i < Math.min(common.size(), w.size()); i++)
				{
					if (!common.get(i).equals(w.get(i)))
					{
						steps++;
					}
				}
			}
		}
		for (int tab = want.size(); tab <= s.tabCount(); tab++)
		{
			steps += s.tabItems(tab).size();
		}
		return steps;
	}
}
