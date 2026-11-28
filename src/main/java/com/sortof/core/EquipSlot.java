package com.sortof.core;

/**
 * Equipment slots, declared in the order they appear on the equipment screen
 * (top to bottom, left to right). This order is used when stacking a gear set vertically.
 */
public enum EquipSlot
{
	HEAD,
	CAPE,
	NECK,
	AMMO,
	WEAPON,
	BODY,
	SHIELD,
	LEGS,
	HANDS,
	FEET,
	RING;

	/**
	 * Maps RuneLite's EquipmentInventorySlot index to our enum.
	 * RuneLite indices: 0 head, 1 cape, 2 amulet, 3 weapon, 4 body, 5 shield, 7 legs, 9 gloves, 10 boots, 12 ring, 13 ammo.
	 */
	public static EquipSlot fromRuneLiteIndex(int idx)
	{
		switch (idx)
		{
			case 0: return HEAD;
			case 1: return CAPE;
			case 2: return NECK;
			case 3: return WEAPON;
			case 4: return BODY;
			case 5: return SHIELD;
			case 7: return LEGS;
			case 9: return HANDS;
			case 10: return FEET;
			case 12: return RING;
			case 13: return AMMO;
			default: return null;
		}
	}
}
