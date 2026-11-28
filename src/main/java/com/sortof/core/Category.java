package com.sortof.core;

/** One primary category per item. Rules in a layout match on these. */
public enum Category
{
	COINS,
	TELEPORT,
	PET,
	FLEX_CAPE,
	GEAR_MELEE,
	GEAR_RANGED,
	GEAR_MAGIC,
	AMMO,
	GEAR_UTILITY,
	RUNE,
	POTION,
	FOOD,
	TOOL,
	SKILLING_OUTFIT,
	RESOURCE,
	COSMETIC,
	CLUE,
	CURRENCY,
	QUEST,
	LOOT,
	JUNK;

	public boolean isCombatGear()
	{
		return this == GEAR_MELEE || this == GEAR_RANGED || this == GEAR_MAGIC || this == AMMO;
	}
}
