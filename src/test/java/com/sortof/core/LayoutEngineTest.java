package com.sortof.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class LayoutEngineTest
{
	private static ItemInfo.Bonuses melee(int str, int def)
	{
		return new ItemInfo.Bonuses(0, str, 0, -10, -5, def, def, def, -2, def, str, 0, 0, 0);
	}

	private static ItemInfo.Bonuses ranged(int r)
	{
		return new ItemInfo.Bonuses(0, 0, 0, -5, r, 5, 5, 5, 5, 5, 0, 0, 0, 0);
	}

	private final Categorizer cat = new Categorizer();

	@Test
	public void categories()
	{
		assertEquals(Category.TELEPORT, cat.categorize(ItemInfo.gear(1, "Amulet of glory(4)", EquipSlot.NECK, melee(6, 3))));
		assertEquals(Category.POTION, cat.categorize(ItemInfo.simple(2, "Super combat potion(4)")));
		assertEquals(Category.RUNE, cat.categorize(ItemInfo.simple(3, "Blood rune")));
		assertEquals(Category.TOOL, cat.categorize(ItemInfo.gear(4, "Dragon pickaxe", EquipSlot.WEAPON, melee(30, 0))));
		assertEquals(Category.GEAR_MELEE, cat.categorize(ItemInfo.gear(5, "Bandos chestplate", EquipSlot.BODY, melee(4, 98))));
		assertEquals(Category.GEAR_RANGED, cat.categorize(ItemInfo.gear(6, "Masori body (f)", EquipSlot.BODY, ranged(43))));
		assertEquals(Category.FLEX_CAPE, cat.categorize(ItemInfo.gear(7, "Attack cape(t)", EquipSlot.CAPE, ItemInfo.Bonuses.NONE)));
		assertEquals(Category.PET, cat.categorize(ItemInfo.simple(8, "Pet zilyana")));
		assertEquals(Category.COINS, cat.categorize(ItemInfo.simple(9, "Coins")));
		assertEquals(Category.FOOD, cat.categorize(ItemInfo.simple(10, "Shark")));
		assertEquals(Category.RESOURCE, cat.categorize(ItemInfo.simple(11, "Grimy ranarr weed")));
		assertEquals(Category.SKILLING_OUTFIT, cat.categorize(ItemInfo.gear(12, "Graceful hood", EquipSlot.HEAD, ItemInfo.Bonuses.NONE)));
		assertEquals(Category.GEAR_MELEE, cat.categorize(ItemInfo.gear(13, "Ahrim's hood 75", EquipSlot.HEAD, melee(0, 15))));
	}

	@Test
	public void setsStayTogetherBestFirst()
	{
		List<ItemInfo> bank = new ArrayList<>(Arrays.asList(
			ItemInfo.gear(1, "Dharok's helm", EquipSlot.HEAD, melee(0, 45)),
			ItemInfo.gear(2, "Torva platebody", EquipSlot.BODY, melee(6, 120)),
			ItemInfo.gear(3, "Dharok's platebody", EquipSlot.BODY, melee(0, 120)),
			ItemInfo.gear(4, "Torva full helm", EquipSlot.HEAD, melee(8, 60)),
			ItemInfo.gear(5, "Dharok's platelegs", EquipSlot.LEGS, melee(0, 90)),
			ItemInfo.gear(6, "Torva platelegs", EquipSlot.LEGS, melee(4, 90)),
			ItemInfo.gear(7, "Dragon boots", EquipSlot.FEET, melee(4, 16)),
			ItemInfo.simple(8, "Coins")));
		LayoutConfig cfg = new LayoutConfig();
		cfg.main = new LayoutConfig.TabSpec();
		LayoutConfig.Rule coins = new LayoutConfig.Rule();
		coins.category = Arrays.asList("COINS");
		cfg.main.rules.add(coins);
		LayoutConfig.TabSpec gear = new LayoutConfig.TabSpec();
		LayoutConfig.Rule r = new LayoutConfig.Rule();
		r.category = Arrays.asList("GEAR_MELEE");
		r.sort = Arrays.asList("set", "tier", "slot");
		gear.rules.add(r);
		cfg.tabs.add(gear);

		TargetLayout t = new LayoutEngine().build(cfg, bank);
		assertEquals(Arrays.asList(4, 2, 6, 1, 3, 5, 7), t.tabs.get(1).ids());
		assertEquals(Arrays.asList(8), t.main().ids());
	}

	@Test
	public void placeholdersDroppedByDefault()
	{
		List<ItemInfo> bank = Arrays.asList(
			new ItemInfo(1, "Shark", 1, false, true, 0, null, null),
			new ItemInfo(2, "Manta ray", 0, true, true, 0, null, null));
		LayoutConfig cfg = new LayoutConfig();
		TargetLayout t = new LayoutEngine().build(cfg, bank);
		assertEquals(Arrays.asList(1), t.main().ids());
	}

	@Test
	public void columnFlowReadsTopToBottom()
	{
		List<ItemInfo> items = new ArrayList<>();
		for (int i = 0; i < 10; i++)
		{
			items.add(ItemInfo.simple(i, "i" + i));
		}
		List<ItemInfo> out = LayoutEngine.columnFlow(items);
		// 10 items, 2 rows: columns 0,1 have 2 items, the rest 1.
		assertEquals(0, out.get(0).id);
		assertEquals(1, out.get(8).id);
		assertEquals(2, out.get(1).id);
		assertEquals(3, out.get(9).id);
		assertEquals(4, out.get(2).id);
	}

	@Test
	public void presetsLoadAndPlaceEverything()
	{
		Gson gson = new Gson();
		List<ItemInfo> bank = Arrays.asList(
			ItemInfo.simple(1, "Coins"), ItemInfo.simple(2, "Shark"), ItemInfo.simple(3, "Prayer potion(4)"),
			ItemInfo.simple(4, "Pet zilyana"), ItemInfo.simple(5, "Random thing"),
			ItemInfo.gear(6, "Torva platebody", EquipSlot.BODY, melee(6, 120)));
		for (String id : Presets.IDS)
		{
			LayoutConfig cfg = Presets.load(gson, id);
			TargetLayout t = new LayoutEngine().build(cfg, bank);
			int total = 0;
			for (TargetLayout.Tab tab : t.tabs)
			{
				total += tab.items.size();
			}
			assertEquals(id, bank.size(), total);
			assertTrue(id, t.tabCount() <= 9);
		}
	}
}
