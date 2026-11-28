package com.sortof.core;

/**
 * Everything the sorter knows about one bank stack. Built by the plugin from the client
 * (ItemComposition, ItemStats, prices) and kept free of RuneLite types so the core is testable.
 */
public final class ItemInfo
{
	public final int id;
	public final String name;
	public final int quantity;
	public final boolean placeholder;
	public final boolean tradeable;
	/** GE price per item (0 if unknown/untradeable). */
	public final long price;
	/** Null when the item is not equipable. */
	public final EquipSlot slot;
	/** Equipment bonuses; all zero when not equipable. */
	public final Bonuses bonuses;

	public ItemInfo(int id, String name, int quantity, boolean placeholder, boolean tradeable, long price,
		EquipSlot slot, Bonuses bonuses)
	{
		this.id = id;
		this.name = name == null ? "" : name;
		this.quantity = quantity;
		this.placeholder = placeholder;
		this.tradeable = tradeable;
		this.price = price;
		this.slot = slot;
		this.bonuses = bonuses == null ? Bonuses.NONE : bonuses;
	}

	public boolean isEquipable()
	{
		return slot != null;
	}

	/** Convenience for tests and non-equipable items. */
	public static ItemInfo simple(int id, String name)
	{
		return new ItemInfo(id, name, 1, false, true, 0, null, null);
	}

	public static ItemInfo gear(int id, String name, EquipSlot slot, Bonuses b)
	{
		return new ItemInfo(id, name, 1, false, true, 0, slot, b);
	}

	@Override
	public String toString()
	{
		return name + "#" + id;
	}

	public static final class Bonuses
	{
		public static final Bonuses NONE = new Bonuses(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

		public final int astab, aslash, acrush, amagic, arange;
		public final int dstab, dslash, dcrush, dmagic, drange;
		public final int str, rstr, prayer;
		/** Magic damage in percent (RuneLite reports a float; rounded). */
		public final int mdmg;

		public Bonuses(int astab, int aslash, int acrush, int amagic, int arange,
			int dstab, int dslash, int dcrush, int dmagic, int drange,
			int str, int rstr, int mdmg, int prayer)
		{
			this.astab = astab;
			this.aslash = aslash;
			this.acrush = acrush;
			this.amagic = amagic;
			this.arange = arange;
			this.dstab = dstab;
			this.dslash = dslash;
			this.dcrush = dcrush;
			this.dmagic = dmagic;
			this.drange = drange;
			this.str = str;
			this.rstr = rstr;
			this.mdmg = mdmg;
			this.prayer = prayer;
		}

		public int meleeOffence()
		{
			return Math.max(astab, Math.max(aslash, acrush)) + str;
		}

		public int rangedOffence()
		{
			return arange + rstr;
		}

		public int magicOffence()
		{
			return amagic + mdmg * 2;
		}

		public int defenceTotal()
		{
			return dstab + dslash + dcrush + dmagic + drange;
		}
	}
}
