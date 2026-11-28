package com.sortof.core;

/**
 * Assigns each item exactly one {@link Category}. Name lists win over stats, so a glory is a
 * teleport and a dragon pickaxe is a tool even though both have combat bonuses.
 */
public final class Categorizer
{
	/** Tradeable unclassified items worth at least this (per item) go to LOOT, cheaper ones to JUNK. */
	private final long lootUnitThreshold;
	/** ...or when the whole stack is worth at least this. */
	private final long lootStackThreshold;

	public Categorizer()
	{
		this(1_000, 100_000);
	}

	public Categorizer(long lootUnitThreshold, long lootStackThreshold)
	{
		this.lootUnitThreshold = lootUnitThreshold;
		this.lootStackThreshold = lootStackThreshold;
	}

	public Category categorize(ItemInfo item)
	{
		String n = item.name;
		String key = Variants.key(n);

		if (ItemLists.COINS.contains(key))
		{
			return Category.COINS;
		}
		if (ItemLists.any(ItemLists.PET, n))
		{
			return Category.PET;
		}
		if (ItemLists.any(ItemLists.FLEX_CAPE, n))
		{
			return Category.FLEX_CAPE;
		}
		if (ItemLists.any(ItemLists.TELEPORT, n))
		{
			return Category.TELEPORT;
		}
		if (ItemLists.any(ItemLists.CLUE, n))
		{
			return Category.CLUE;
		}
		if (!item.isEquipable() && ItemLists.any(ItemLists.RUNE, n))
		{
			return Category.RUNE;
		}
		if (!item.isEquipable() && isPotion(n))
		{
			return Category.POTION;
		}
		if (ItemLists.any(ItemLists.FOOD, n))
		{
			return Category.FOOD;
		}
		if (ItemLists.any(ItemLists.TOOL, n))
		{
			return Category.TOOL;
		}
		if (ItemLists.any(ItemLists.SKILLING_OUTFIT, n))
		{
			return Category.SKILLING_OUTFIT;
		}
		if (ItemLists.any(ItemLists.CURRENCY, n))
		{
			return Category.CURRENCY;
		}
		if (ItemLists.any(ItemLists.COSMETIC, n))
		{
			return Category.COSMETIC;
		}
		if (!item.isEquipable() && ItemLists.any(ItemLists.RESOURCE, n))
		{
			return Category.RESOURCE;
		}
		if (item.isEquipable())
		{
			return gearCategory(item);
		}
		if (!item.tradeable)
		{
			return Category.QUEST;
		}
		long unit = item.price;
		long stack = unit * Math.max(1, item.quantity);
		return unit >= lootUnitThreshold || stack >= lootStackThreshold ? Category.LOOT : Category.JUNK;
	}

	static boolean isPotion(String name)
	{
		int d = Variants.doses(name);
		return d >= 1 && d <= 4;
	}

	/** Combat style of an equipable item, from its bonuses. */
	public static Category gearCategory(ItemInfo item)
	{
		ItemInfo.Bonuses b = item.bonuses;
		if (item.slot == EquipSlot.AMMO)
		{
			return b.rstr > 0 || b.arange > 0 ? Category.AMMO : Category.GEAR_UTILITY;
		}
		int melee = b.meleeOffence();
		int ranged = b.rangedOffence();
		int magic = b.magicOffence();
		int best = Math.max(melee, Math.max(ranged, magic));
		if (best > 0)
		{
			if (best == melee)
			{
				return Category.GEAR_MELEE;
			}
			return best == ranged ? Category.GEAR_RANGED : Category.GEAR_MAGIC;
		}
		// Pure defence: plate armour penalises magic, d'hide and robes don't.
		if (b.defenceTotal() > 0)
		{
			if (b.amagic <= -5)
			{
				return b.arange < 0 ? Category.GEAR_MELEE : Category.GEAR_RANGED;
			}
			return b.dmagic > b.dstab ? Category.GEAR_MAGIC : Category.GEAR_MELEE;
		}
		return b.prayer > 0 ? Category.GEAR_MELEE : Category.GEAR_UTILITY;
	}

	/** Rough "how good is this" score for ordering gear best-first. */
	public static int tierScore(ItemInfo item)
	{
		ItemInfo.Bonuses b = item.bonuses;
		Category c = gearCategory(item);
		int off;
		switch (c)
		{
			case GEAR_RANGED:
			case AMMO:
				off = b.rangedOffence();
				break;
			case GEAR_MAGIC:
				off = b.magicOffence();
				break;
			default:
				off = b.meleeOffence();
		}
		return off * 3 + b.defenceTotal() / 5 + b.prayer * 2;
	}
}
