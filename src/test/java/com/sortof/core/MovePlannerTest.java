package com.sortof.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.Test;

public class MovePlannerTest
{
	private static TargetLayout target(List<List<Integer>> tabs)
	{
		TargetLayout t = new TargetLayout();
		for (int i = 0; i < tabs.size(); i++)
		{
			List<ItemInfo> items = new ArrayList<>();
			for (int id : tabs.get(i))
			{
				items.add(ItemInfo.simple(id, "item" + id));
			}
			t.tabs.add(new TargetLayout.Tab("t" + i, null, items, new ArrayList<>()));
		}
		return t;
	}

	private static int run(BankSim sim, TargetLayout t, boolean keepPlaceholders)
	{
		MovePlanner p = new MovePlanner(keepPlaceholders);
		int steps = 0;
		while (true)
		{
			Step s = p.next(sim.state(), t);
			if (s.type == Step.Type.DONE)
			{
				return steps;
			}
			sim.apply(s);
			steps++;
			if (steps > 10_000)
			{
				throw new AssertionError("planner did not converge");
			}
		}
	}

	@Test
	public void insertModeUsesMinimumMoves()
	{
		BankSim sim = new BankSim(true);
		sim.tabs.add(new ArrayList<>(Arrays.asList(5, 1, 2, 3, 4)));
		TargetLayout t = target(Arrays.asList(new ArrayList<>(), Arrays.asList(1, 2, 3, 4, 5)));
		assertEquals(1, run(sim, t, false));
		assertEquals(Arrays.asList(1, 2, 3, 4, 5), sim.tabs.get(1));
	}

	@Test
	public void randomBanksConverge()
	{
		Random rnd = new Random(42);
		for (int trial = 0; trial < 300; trial++)
		{
			boolean insert = rnd.nextBoolean();
			int n = 1 + rnd.nextInt(120);
			List<Integer> ids = new ArrayList<>();
			for (int i = 0; i < n; i++)
			{
				ids.add(1000 + i);
			}

			// random current bank
			BankSim sim = new BankSim(insert);
			Collections.shuffle(ids, rnd);
			int curTabs = rnd.nextInt(10);
			for (int t = 0; t < curTabs; t++)
			{
				sim.tabs.add(new ArrayList<>());
			}
			for (int id : ids)
			{
				sim.tabs.get(rnd.nextInt(sim.tabs.size())).add(id);
			}
			// placeholders sprinkled in
			int ph = rnd.nextInt(4);
			for (int i = 0; i < ph; i++)
			{
				int id = 5000 + i;
				sim.placeholders.add(id);
				sim.tabs.get(rnd.nextInt(sim.tabs.size())).add(id);
			}
			for (int t = sim.tabs.size() - 1; t >= 1; t--)
			{
				if (sim.tabs.get(t).isEmpty())
				{
					sim.tabs.remove(t);
				}
			}

			// random target, some tabs empty
			Collections.shuffle(ids, rnd);
			int tgtTabs = rnd.nextInt(10);
			List<List<Integer>> tgt = new ArrayList<>();
			for (int t = 0; t <= tgtTabs; t++)
			{
				tgt.add(new ArrayList<>());
			}
			for (int id : ids)
			{
				tgt.get(rnd.nextInt(tgt.size())).add(id);
			}
			TargetLayout t = target(tgt);

			MovePlanner planner = new MovePlanner(false);
			int estimate = planner.estimateRemaining(sim.state(), t);
			int steps = run(sim, t, false);

			List<List<Integer>> expected = new ArrayList<>();
			expected.add(tgt.get(0));
			for (int i = 1; i < tgt.size(); i++)
			{
				if (!tgt.get(i).isEmpty())
				{
					expected.add(tgt.get(i));
				}
			}
			assertEquals("trial " + trial, expected, sim.tabs);
			assertTrue("trial " + trial + " steps " + steps + " vs n " + n, steps <= 3 * n + 5);
			assertTrue(estimate >= 0);
		}
	}

	@Test
	public void absorbsNewItemsMidSort()
	{
		BankSim sim = new BankSim(true);
		sim.tabs.get(0).addAll(Arrays.asList(3, 2, 1));
		TargetLayout t = target(Arrays.asList(Arrays.asList(1, 2, 3)));
		MovePlanner p = new MovePlanner(false);
		sim.apply(p.next(sim.state(), t));
		sim.tabs.get(0).add(0, 99); // deposited something unexpected
		run(sim, t, false);
		assertEquals(Arrays.asList(1, 2, 3, 99), sim.tabs.get(0));
	}
}
