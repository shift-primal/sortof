package com.sortof.plugin;

import com.sortof.core.BankState;
import com.sortof.core.ItemInfo;
import com.sortof.core.Step;
import com.sortof.core.TargetLayout;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Singleton;

/** State of one guided sort, shared by the overlay and the panel. Written on the client thread. */
@Singleton
final class SortSession
{
	volatile TargetLayout target;
	volatile BankState state;
	volatile Step step;
	volatile int initialEstimate;
	volatile int remaining;
	final Map<Integer, String> names = new HashMap<>();

	int progressPercent()
	{
		if (initialEstimate <= 0)
		{
			return step != null && step.type == Step.Type.DONE ? 100 : 0;
		}
		int done = Math.max(0, initialEstimate - remaining);
		return Math.min(100, done * 100 / initialEstimate);
	}

	void rememberNames(Iterable<ItemInfo> items)
	{
		for (ItemInfo i : items)
		{
			names.put(i.id, i.name);
		}
	}

	String name(int id)
	{
		return names.getOrDefault(id, "item " + id);
	}

	String tabLabel(int tab)
	{
		if (tab == 0)
		{
			return "the main tab (∞)";
		}
		String n = target != null && tab < target.tabs.size() ? target.tabs.get(tab).name : null;
		return n == null ? "tab " + tab : "tab " + tab + " (" + n + ")";
	}

	/** Human instruction for the current step. */
	String describe()
	{
		Step s = step;
		if (s == null)
		{
			return "Open your bank and press Sort.";
		}
		switch (s.type)
		{
			case RELEASE_PLACEHOLDERS:
				return "Bank settings (bottom right) → Release all placeholders.";
			case NEW_TAB:
				return "Drag " + name(s.itemId) + " onto the new tab (+) slot to create " + tabLabel(s.tab) + ".";
			case MOVE_TO_TAB:
				return "Drag " + name(s.itemId) + " onto " + tabLabel(s.tab) + ".";
			case MOVE_TO_MAIN:
				return "Drag " + name(s.itemId) + " onto " + tabLabel(0) + ".";
			case INSERT:
				return "Drag " + name(s.itemId) + " to the highlighted slot in " + tabLabel(s.tab) + ".";
			case SWAP:
				return "Drag " + name(s.itemId) + " onto " + name(s.otherItemId) + ".";
			case DONE:
				return "Done. Your bank matches the layout.";
			default:
				return "";
		}
	}
}
