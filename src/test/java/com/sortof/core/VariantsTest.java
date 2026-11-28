package com.sortof.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VariantsTest
{
	@Test
	public void baseNames()
	{
		assertEquals("Amulet of glory", Variants.baseName("Amulet of glory(4)"));
		assertEquals("Amulet of glory", Variants.baseName("Amulet of glory(t6)".replace("t6", "6")));
		assertEquals("Ahrim's hood", Variants.baseName("Ahrim's hood 75"));
		assertEquals("Berserker ring", Variants.baseName("Berserker ring (i)"));
		assertEquals("Abyssal tentacle", Variants.baseName("Abyssal tentacle (or)"));
		assertEquals("Super combat potion", Variants.baseName("Super combat potion(4)"));
		assertEquals("Trident of the swamp", Variants.baseName("Trident of the swamp (e)"));
		assertEquals("Toxic blowpipe", Variants.baseName("Toxic blowpipe (empty)"));
		assertEquals("Dragon dagger", Variants.baseName("Dragon dagger(p++)"));
		assertEquals("Shark", Variants.baseName("Shark"));
	}

	@Test
	public void ranksBestFirst()
	{
		assertTrue(Variants.variantRank("Prayer potion(4)") > Variants.variantRank("Prayer potion(1)"));
		assertTrue(Variants.variantRank("Ahrim's hood") > Variants.variantRank("Ahrim's hood 0"));
		assertTrue(Variants.variantRank("Berserker ring (i)") > Variants.variantRank("Berserker ring"));
		assertTrue(Variants.variantRank("Toxic blowpipe") > Variants.variantRank("Toxic blowpipe (empty)"));
	}

	@Test
	public void globs()
	{
		assertTrue(new Glob("Amulet of glory").matches("Amulet of glory(4)"));
		assertTrue(new Glob("amulet of glory*").matches("Amulet of glory(t4)"));
		assertTrue(new Glob("* rune").matches("Blood rune"));
		assertFalse(new Glob("* rune").matches("Rune platebody"));
		assertTrue(new Glob("*").matches("anything"));
	}
}
