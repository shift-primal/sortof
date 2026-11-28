package com.sortof.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Turns a {@link LayoutConfig} plus the items you own into a {@link TargetLayout}. */
public final class LayoutEngine
{
	public static final int BANK_WIDTH = 8;
	private static final int MIN_SET_SIZE = 3;

	private static final Set<String> NOT_SET_WORDS = new HashSet<>(java.util.Arrays.asList(
		"amulet", "ring", "necklace", "cape", "bracelet", "boots", "gloves", "book", "ava's", "mage's", "the",
		"holy", "unholy", "god", "fire", "infernal", "salve", "berserker", "warrior", "archers", "seers",
		"occult", "imbued", "spirit", "bonecrusher", "barrows", "slayer", "black", "explorer's", "climbing"));

	public static final class Options
	{
		public boolean keepPlaceholders = false;
		public boolean reserveSlots = false;
		public Categorizer categorizer = new Categorizer();
	}

	private final Options options;

	public LayoutEngine(Options options)
	{
		this.options = options;
	}

	public LayoutEngine()
	{
		this(new Options());
	}

	private static final class CompiledRule
	{
		final int tab; // 0 main, 1..n config tab index + 1
		final LayoutConfig.Rule rule;
		final List<Glob> match = new ArrayList<>();
		final List<Glob> exclude = new ArrayList<>();
		final Set<Category> categories = new HashSet<>();
		final List<ItemInfo> bucket = new ArrayList<>();

		CompiledRule(int tab, LayoutConfig.Rule rule)
		{
			this.tab = tab;
			this.rule = rule;
			if (rule.match != null)
			{
				for (String m : rule.match)
				{
					match.add(new Glob(m));
				}
			}
			if (rule.exclude != null)
			{
				for (String m : rule.exclude)
				{
					exclude.add(new Glob(m));
				}
			}
			if (rule.category != null)
			{
				for (String c : rule.category)
				{
					categories.add(Category.valueOf(c.trim().toUpperCase(Locale.ROOT)));
				}
			}
		}

		boolean matches(ItemInfo item, Category cat)
		{
			if (!match.isEmpty() && !ItemLists.any(match, item.name))
			{
				return false;
			}
			if (!categories.isEmpty() && !categories.contains(cat))
			{
				return false;
			}
			if (match.isEmpty() && categories.isEmpty())
			{
				return false;
			}
			return exclude.isEmpty() || !ItemLists.any(exclude, item.name);
		}

		int manualIndex(ItemInfo item)
		{
			for (int i = 0; i < match.size(); i++)
			{
				if (match.get(i).matches(item.name))
				{
					return i;
				}
			}
			return Integer.MAX_VALUE;
		}
	}

	public TargetLayout build(LayoutConfig config, List<ItemInfo> bank)
	{
		List<LayoutConfig.TabSpec> specs = new ArrayList<>();
		specs.add(config.main != null ? config.main : new LayoutConfig.TabSpec());
		if (config.tabs != null)
		{
			specs.addAll(config.tabs.subList(0, Math.min(9, config.tabs.size())));
		}

		List<CompiledRule> specific = new ArrayList<>();
		List<CompiledRule> broad = new ArrayList<>();
		Map<Integer, List<CompiledRule>> byTab = new HashMap<>();
		for (int t = 0; t < specs.size(); t++)
		{
			List<CompiledRule> list = new ArrayList<>();
			if (specs.get(t).rules != null)
			{
				for (LayoutConfig.Rule r : specs.get(t).rules)
				{
					CompiledRule cr = new CompiledRule(t, r);
					list.add(cr);
					(cr.match.isEmpty() ? broad : specific).add(cr);
				}
			}
			byTab.put(t, list);
		}
		List<CompiledRule> order = new ArrayList<>(specific);
		order.addAll(broad);

		int fallback = config.fallbackTab >= 0 && config.fallbackTab < specs.size() ? config.fallbackTab : 0;
		List<ItemInfo> unclaimed = new ArrayList<>();

		for (ItemInfo item : bank)
		{
			if (item.placeholder && !options.keepPlaceholders)
			{
				continue;
			}
			Category cat = options.categorizer.categorize(item);
			boolean placed = false;
			for (CompiledRule cr : order)
			{
				if (cr.matches(item, cat))
				{
					cr.bucket.add(item);
					placed = true;
					break;
				}
			}
			if (!placed)
			{
				unclaimed.add(item);
			}
		}

		TargetLayout out = new TargetLayout();
		for (int t = 0; t < specs.size(); t++)
		{
			LayoutConfig.TabSpec spec = specs.get(t);
			List<ItemInfo> items = new ArrayList<>();
			List<String> reserved = new ArrayList<>();
			Set<String> ownedKeys = new HashSet<>();
			for (CompiledRule cr : byTab.get(t))
			{
				items.addAll(sort(cr, cr.bucket));
			}
			if (t == fallback)
			{
				List<ItemInfo> rest = new ArrayList<>(unclaimed);
				rest.sort(Comparator.comparing((ItemInfo i) -> Variants.key(i.name)).thenComparing(i -> i.id));
				items.addAll(regroupVariants(rest));
			}
			for (ItemInfo it : items)
			{
				ownedKeys.add(Variants.key(it.name));
			}
			if (options.reserveSlots)
			{
				for (CompiledRule cr : byTab.get(t))
				{
					if (cr.rule.reserve != null)
					{
						for (String r : cr.rule.reserve)
						{
							if (!ownedKeys.contains(Variants.key(r)))
							{
								reserved.add(r);
							}
						}
					}
				}
			}
			if ("columns".equalsIgnoreCase(spec.flow))
			{
				items = columnFlow(items);
			}
			// Main always exists; numbered tabs only when they hold something.
			if (t == 0 || !items.isEmpty())
			{
				out.tabs.add(new TargetLayout.Tab(spec.name == null ? (t == 0 ? "Main" : "Tab " + t) : spec.name,
					spec.icon, items, reserved));
			}
		}
		return out;
	}

	// ---- sorting ----

	List<ItemInfo> sort(CompiledRule cr, List<ItemInfo> items)
	{
		List<String> keys = cr.rule.sort == null ? Collections.singletonList("name") : cr.rule.sort;
		List<String> norm = new ArrayList<>();
		for (String k : keys)
		{
			norm.add(k.trim().toLowerCase(Locale.ROOT));
		}
		Comparator<ItemInfo> cmp = comparator(cr, norm);

		if (!norm.contains("set"))
		{
			List<ItemInfo> sorted = new ArrayList<>(items);
			sorted.sort(cmp);
			return regroupVariants(sorted);
		}

		// Group gear into sets (3+ pieces sharing a name prefix), best set first.
		Map<String, List<ItemInfo>> sets = new LinkedHashMap<>();
		List<ItemInfo> loose = new ArrayList<>();
		for (ItemInfo it : items)
		{
			String k = setKey(it);
			if (k != null)
			{
				sets.computeIfAbsent(k, x -> new ArrayList<>()).add(it);
			}
			else
			{
				loose.add(it);
			}
		}
		List<List<ItemInfo>> groups = new ArrayList<>();
		for (List<ItemInfo> g : sets.values())
		{
			if (g.size() >= MIN_SET_SIZE)
			{
				g.sort(Comparator.comparing((ItemInfo i) -> slotOrder(i))
					.thenComparing(Comparator.comparingInt(Categorizer::tierScore).reversed())
					.thenComparing(i -> Variants.key(i.name))
					.thenComparing(Comparator.comparingInt((ItemInfo i) -> Variants.variantRank(i.name)).reversed()));
				groups.add(g);
			}
			else
			{
				loose.addAll(g);
			}
		}
		boolean byTier = norm.contains("tier");
		groups.sort((a, b) -> byTier
			? Double.compare(avgTier(b), avgTier(a))
			: Variants.key(a.get(0).name).compareTo(Variants.key(b.get(0).name)));

		List<ItemInfo> out = new ArrayList<>();
		for (List<ItemInfo> g : groups)
		{
			out.addAll(g);
		}
		loose.sort(cmp);
		out.addAll(regroupVariants(loose));
		return out;
	}

	private Comparator<ItemInfo> comparator(CompiledRule cr, List<String> keys)
	{
		Comparator<ItemInfo> cmp = (a, b) -> 0;
		for (String k : keys)
		{
			switch (k)
			{
				case "slot":
					cmp = cmp.thenComparing(LayoutEngine::slotOrder);
					break;
				case "tier":
					cmp = cmp.thenComparing(Comparator.comparingInt(Categorizer::tierScore).reversed());
					break;
				case "value":
					cmp = cmp.thenComparing(Comparator.comparingLong((ItemInfo i) -> i.price * Math.max(1, i.quantity)).reversed());
					break;
				case "price":
					cmp = cmp.thenComparing(Comparator.comparingLong((ItemInfo i) -> i.price).reversed());
					break;
				case "quantity":
					cmp = cmp.thenComparing(Comparator.comparingInt((ItemInfo i) -> i.quantity).reversed());
					break;
				case "category":
					cmp = cmp.thenComparing(i -> options.categorizer.categorize(i));
					break;
				case "manual":
					cmp = cmp.thenComparingInt(cr::manualIndex);
					break;
				case "style":
					cmp = cmp.thenComparing(Categorizer::gearCategory);
					break;
				case "name":
				case "set":
				default:
					break;
			}
		}
		return cmp.thenComparing(i -> Variants.key(i.name))
			.thenComparing(Comparator.comparingInt((ItemInfo i) -> Variants.variantRank(i.name)).reversed())
			.thenComparingInt(i -> i.id);
	}

	/** Pull every variant of an item next to its first occurrence, best variant first. */
	static List<ItemInfo> regroupVariants(List<ItemInfo> sorted)
	{
		Map<String, List<ItemInfo>> groups = new LinkedHashMap<>();
		for (ItemInfo it : sorted)
		{
			groups.computeIfAbsent(Variants.key(it.name), k -> new ArrayList<>()).add(it);
		}
		List<ItemInfo> out = new ArrayList<>(sorted.size());
		for (List<ItemInfo> g : groups.values())
		{
			g.sort(Comparator.comparingInt((ItemInfo i) -> Variants.variantRank(i.name)).reversed()
				.thenComparingInt(i -> i.id));
			out.addAll(g);
		}
		return out;
	}

	static int slotOrder(ItemInfo i)
	{
		return i.slot == null ? EquipSlot.values().length : i.slot.ordinal();
	}

	private static double avgTier(List<ItemInfo> g)
	{
		double s = 0;
		for (ItemInfo i : g)
		{
			s += Categorizer.tierScore(i);
		}
		return s / g.size();
	}

	/** Set name for gear, e.g. "Dharok's platebody 75" -> "dharok's"; null when it isn't set-like. */
	static String setKey(ItemInfo item)
	{
		if (!item.isEquipable())
		{
			return null;
		}
		String[] words = Variants.key(item.name).split("\\s+");
		if (words.length < 2)
		{
			return null;
		}
		String first = words[0];
		if (first.equals("elite") || first.equals("void"))
		{
			return "void";
		}
		if (NOT_SET_WORDS.contains(first))
		{
			return null;
		}
		return first + "|" + Categorizer.gearCategory(item);
	}

	/** Reorder so the bank (8 wide, filled row by row) reads top-to-bottom, column by column. */
	static List<ItemInfo> columnFlow(List<ItemInfo> items)
	{
		int n = items.size();
		if (n <= BANK_WIDTH)
		{
			return items;
		}
		int h = (n + BANK_WIDTH - 1) / BANK_WIDTH;
		int fullCols = n - (h - 1) * BANK_WIDTH;
		ItemInfo[] out = new ItemInfo[n];
		int k = 0;
		for (int c = 0; c < BANK_WIDTH; c++)
		{
			int height = c < fullCols ? h : h - 1;
			for (int r = 0; r < height; r++)
			{
				out[r * BANK_WIDTH + c] = items.get(k++);
			}
		}
		List<ItemInfo> list = new ArrayList<>(n);
		Collections.addAll(list, out);
		return list;
	}
}
