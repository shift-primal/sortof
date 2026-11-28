package com.sortof.core;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Curated name lists for things the client's item data can't tell us (pets, teleports, tools...).
 * All entries are lowercase variant base names (see {@link Variants#key}), or globs where noted.
 */
final class ItemLists
{
	private ItemLists()
	{
	}

	static Set<String> set(String... names)
	{
		Set<String> s = new HashSet<>();
		for (String n : names)
		{
			s.add(n.toLowerCase(Locale.ROOT));
		}
		return s;
	}

	static List<Glob> globs(String... patterns)
	{
		Glob[] g = new Glob[patterns.length];
		for (int i = 0; i < patterns.length; i++)
		{
			g[i] = new Glob(patterns[i]);
		}
		return Arrays.asList(g);
	}

	static boolean any(List<Glob> globs, String name)
	{
		for (Glob g : globs)
		{
			if (g.matches(name))
			{
				return true;
			}
		}
		return false;
	}

	static final Set<String> COINS = set("Coins", "Platinum token");

	static final List<Glob> TELEPORT = globs(
		"Amulet of glory", "Amulet of eternal glory", "Games necklace", "Ring of dueling", "Skills necklace",
		"Combat bracelet", "Ring of wealth", "Digsite pendant", "Necklace of passage", "Burning amulet",
		"Slayer ring", "Slayer ring (eternal)", "Ring of returning", "Pendant of ates", "Camulet",
		"Ring of the elements", "Ring of shadows", "Xeric's talisman", "Drakan's medallion", "Ectophial",
		"Royal seed pod", "Enchanted lyre", "Pharaoh's sceptre", "Kharedst's memoirs", "Book of the dead",
		"Ardougne cloak*", "Desert amulet*", "Karamja gloves*", "Western banner*", "Explorer's ring*",
		"Fremennik sea boots*", "Kandarin headgear*", "Morytania legs*", "Varrock armour*", "Falador shield*",
		"Wilderness sword*", "Rada's blessing*", "Teleport crystal*", "Eternal teleport crystal",
		"Crystal teleport seed", "Ghommal's hilt*", "Construct. cape*", "Chronicle", "Skull sceptre*",
		"Quetzal whistle*", "Mythical cape", "Max cape", "Giantsoul amulet", "Ring of the gods*",
		"* teleport", "Teleport to house", "Teleport card", "*teleport scroll", "Master scroll book",
		"Seed pod", "Elf crystal", "* tablet");

	static final List<Glob> PET = globs(
		"Pet *", "Baby mole", "Kalphite princess", "Prince black dragon", "Chaos elemental jr.", "Kraken",
		"Smoke devil", "Hellpuppy", "Abyssal orphan", "Callisto cub", "Vet'ion jr.", "Venenatis spiderling",
		"Scorpia's offspring", "Skotos", "Olmlet", "Lil' zik", "Tzrek-jad", "Jal-nib-rek", "Vorki", "Noon",
		"Midnight", "Ikkle hydra", "Sraracha", "Little nightmare", "Little parasite", "Youngllef",
		"Corrupted youngllef", "Smolcano", "Tumeken's guardian", "Nexling", "Abyssal protector", "Muphin",
		"Wisp", "Butch", "Baron", "Lil'viathan", "Scurry", "Smol heredit", "Quetzin", "Nid", "Huberte",
		"Moxi", "Bran", "Yami", "Dom", "Soup", "Gull", "Beef", "Heron", "Rock golem", "Beaver",
		"Baby chinchompa", "Giant squirrel", "Tangleroot", "Rocky", "Rift guardian", "Herbi", "Chompy chick",
		"Bloodhound", "Phoenix", "Tiny tempor", "Lil' creator", "Lil' destructor", "Smolcano", "Jal-nib-rek",
		"Toy kitten", "Kitten", "Cat", "Overgrown hellcat", "Hell cat", "Wily cat", "Lazy cat",
		"Bone squirrel", "Herbi", "Zilyana jr.", "General graardor jr.", "Kree'arra jr.", "K'ril tsutsaroth jr.",
		"Dagannoth prime jr.", "Dagannoth rex jr.", "Dagannoth supreme jr.", "Snakeling", "Penance pet",
		"Vet'ion jr.", "Lil' zik", "Sraracha", "Verzik", "Nexling");

	private static final String[] SKILLS = {
		"Attack", "Strength", "Defence", "Ranging", "Prayer", "Magic", "Runecraft", "Runecrafting", "Hitpoints",
		"Agility", "Herblore", "Thieving", "Crafting", "Fletching", "Slayer", "Construct.", "Mining", "Smithing",
		"Fishing", "Cooking", "Firemaking", "Woodcutting", "Woodcut.", "Farming", "Hunter", "Sailing"
	};

	static final List<Glob> FLEX_CAPE = flexCapes();

	private static List<Glob> flexCapes()
	{
		java.util.ArrayList<String> p = new java.util.ArrayList<>();
		for (String skill : SKILLS)
		{
			p.add(skill + " cape");
			p.add(skill + " cape(t)");
			p.add(skill + " hood");
		}
		p.addAll(Arrays.asList("Max cape", "Max hood", "*max cape", "*max hood", "Quest point cape*",
			"Quest point hood", "Music cape*", "Music hood", "Achievement diary cape*", "Achievement diary hood",
			"Champion's cape", "Cape of legends", "Mythical cape", "Combat achievement cape*", "* cape (t)"));
		return globs(p.toArray(new String[0]));
	}

	static final List<Glob> TOOL = globs(
		"* pickaxe", "Pickaxe", "* axe", "* felling axe", "Harpoon", "* harpoon", "Hammer", "Chisel", "Knife",
		"Tinderbox", "Needle", "Spade", "Rake", "Seed dibber", "Secateurs", "Magic secateurs", "Gardening trowel",
		"Watering can", "Gricoller's can", "Fishing rod", "Fly fishing rod", "Oily fishing rod", "Barbarian rod",
		"Pearl * rod", "Small fishing net", "Big fishing net", "Lobster pot", "Karambwan vessel", "Saw",
		"Crystal saw", "Amy's saw", "Bucket", "Pestle and mortar", "Glassblowing pipe", "Gem bag", "Open gem bag",
		"Coal bag", "Open coal bag", "Seed box", "Open seed box", "Herb sack", "Open herb sack", "Log basket",
		"Open log basket", "Fish barrel", "Open fish barrel", "Fish sack barrel", "Tackle box", "Small pouch",
		"Medium pouch", "Large pouch", "Giant pouch", "Colossal pouch", "Rune pouch", "Divine rune pouch",
		"Bolt pouch", "Looting bag", "Bird snare", "Box trap", "Noose wand", "Butterfly net", "Magic butterfly net",
		"Teasing stick", "Rabbit snare", "Imcando hammer", "Ball of wool", "Bowstring", "Mould*", "* mould",
		"Infernal axe*", "Infernal pickaxe*", "Crystal axe*", "Crystal pickaxe*", "Crystal harpoon*",
		"Dragon harpoon", "Infernal harpoon", "Bottomless compost bucket", "Plant cure", "Ultracompost",
		"Supercompost", "Compost", "Basket", "Empty sack", "Plank sack", "Forestry kit", "Huntsman's kit",
		"Hunter's spear", "Steam battlestaff", "Mud battlestaff");

	static final List<Glob> SKILLING_OUTFIT = globs(
		"Prospector *", "Golden prospector *", "Angler *", "Spirit angler *", "Lumberjack *",
		"Forestry *", "Pyromancer *", "Farmer's *", "Rogue *", "Carpenter's *", "Smiths *", "Raiments of the eye *",
		"Hat of the eye*", "Robe top of the eye*", "Robe bottoms of the eye*", "Boots of the eye", "Graceful *",
		"Zealot's *", "Shayzien *", "Guild hunter *", "Hunter *", "Varrock smithing *", "Cooking gauntlets",
		"Goldsmith gauntlets", "Ice gloves", "Bonecrusher*", "Ash sanctifier", "Dark altar*", "Expert mining gloves",
		"Superior mining gloves", "Mining gloves", "Fishing cape*", "Celestial ring*", "Celestial signet",
		"Ring of endurance*", "Stamina ring", "Amulet of chemistry", "Amulet of bounty", "Ring of forging",
		"Bracelet of clay");

	static final List<Glob> RESOURCE = globs(
		"* ore", "Coal", "Runite ore", "* bar", "*logs", "Logs", "* plank", "Plank", "Grimy *", "Guam leaf",
		"Marrentill", "Tarromin", "Harralander", "Ranarr weed", "Toadflax", "Irit leaf", "Avantoe", "Kwuarm",
		"Huasca", "Snapdragon", "Cadantine", "Lantadyme", "Dwarf weed", "Torstol", "* seed", "* sapling",
		"* seedling", "Uncut *", "Sapphire", "Emerald", "Ruby", "Diamond", "Dragonstone", "Onyx", "Zenyte",
		"Opal", "Jade", "Red topaz", "*hide", "* leather", "Leather", "*bones", "Bones", "* ashes",
		"Raw *", "*essence", "Eye of newt", "Snape grass", "Limpwurt root", "Red spiders' eggs", "White berries",
		"Wine of zamorak", "Potato cactus", "Mort myre fungus", "Crushed nest", "Bird nest", "Unicorn horn*",
		"Dragon scale dust", "Amylase crystal", "Zulrah's scales", "Lava scale*", "Goat horn dust", "Jangerberries",
		"Chocolate dust", "Magic roots", "Nail beast nails", "Cactus spine", "Crushed superior dragon bones",
		"Vial", "Vial of water", "* (unf)", "Cotton yarn", "Flax", "Bow string", "Feather", "Arrow shaft",
		"Headless arrow", "* arrowtips", "* bolt tips", "* dart tip", "* javelin heads", "* limbs", "* stock",
		"Unstrung *", "* longbow (u)", "* shortbow (u)", "Molten glass", "Bucket of sand", "Soda ash", "Seaweed",
		"Giant seaweed", "Clay", "Soft clay", "Sandstone*", "Granite*", "Volcanic ash", "Saltpetre",
		"Dynamite*", "Swamp tar", "Cannonball", "Steel bar", "Gold leaf", "Marble block", "Limestone brick",
		"Mahogany plank", "Teak plank", "Oak plank", "Steel nails", "* nails", "Bolt of cloth", "Herb box");

	static final List<Glob> FOOD = globs(
		"Shark", "Manta ray", "Anglerfish", "Cooked karambwan", "Dark crab", "Monkfish", "Lobster", "Swordfish",
		"Tuna potato", "Sea turtle", "Pineapple pizza", "Anchovy pizza", "Meat pizza", "Plain pizza", "Cake",
		"Chocolate cake", "Bass", "Potato with cheese", "Egg potato", "Mushroom potato", "Chilli potato",
		"Trout", "Salmon", "Tuna", "Pike", "Cooked chompy", "Curry", "Stew", "Cooked moonlight antelope",
		"Cooked sunlight antelope", "Cooked dashing kebbit", "Cooked wild kebbit", "Cooked graahk", "Cooked kyatt",
		"Cooked larupia", "Cooked barb-tailed kebbit", "Cooked pyre fox", "Cooked sunlight antelope",
		"* pie", "Half a * pie", "Jug of wine", "Purple sweets", "Wild pie", "Summer pie", "Admiral pie",
		"Mushroom pie", "Botanical pie", "Dragonfruit pie", "Cooked eel", "Mackerel", "Herring", "Cod",
		"Shrimps", "Sardine", "Cooked bream", "Cooked moss lizard", "Cooked chicken", "Cooked meat",
		"Bread", "Kebab", "Ugthanki kebab", "Strawberry", "Banana", "Orange", "Watermelon slice", "Pineapple",
		"Pineapple chunks", "Cooked rabbit", "Cooked crab meat", "Crystal paddlefish", "Corrupted paddlefish",
		"Paddlefish", "Blighted manta ray", "Blighted anglerfish", "Blighted karambwan", "Cooked mystery meat",
		"Giant frog legs", "Moonlight mead", "Cooked swordtip squid", "Cooked jumbo squid", "Cooked bluefin",
		"Cooked marlin", "Cooked halibut", "Cooked haddock", "Cooked red crab", "Cooked blue crab",
		"Cooked rainbow crab");

	static final List<Glob> COSMETIC = globs(
		"* ornament kit", "* kit", "* (cosmetic)", "Partyhat*", "* partyhat*", "*h'ween mask", "Santa hat",
		"Black santa hat", "Inverted santa hat", "Christmas cracker", "Rubber chicken", "Easter*", "Bunny *",
		"Chicken *", "Toy *", "* toy", "Yo-yo", "Marionette*", "*marionette", "Reindeer hat", "Wintumber tree",
		"Snow globe", "Giant present", "Bobble *", "Jester *", "Tri-jester *", "Woolly *", "Mime *",
		"Frog mask", "Zombie *", "Camo *", "Lederhosen *", "Gravedigger *", "Banshee *", "Afro", "Sled",
		"Pirate *", "Highwayman mask", "Blue beret", "Black beret", "White beret", "Red beret", "Mask of *",
		"Cat ears", "Halo *", "* halo", "Ancient * (cosmetic)", "Dragon cane", "* cane", "Bunny ears", "Flared trousers",
		"Pantaloons", "Wig", "Sombrero", "Gnome scarf", "Gnome goggles", "Pith helmet", "Fancy tiara", "Tiara",
		"Mole slippers", "Bear feet", "Demon feet", "Frog slippers", "Penguin suit", "Gnome child *",
		"Clown *", "Hornwood helm", "Hood of darkness", "Robe of darkness", "Gloves of darkness", "Boots of darkness",
		"Ankou *", "Mummy's *", "Shade robe*", "Black cane", "Bandos thurible", "Armadyl crozier", "Saradomin's *mitre",
		"Lumberjack hat");

	static final List<Glob> CLUE = globs(
		"Clue scroll*", "Casket*", "Reward casket*", "Clue box", "Scroll box*", "Challenge scroll*", "Puzzle box*",
		"Light box", "Clue bottle*", "Clue nest*", "Clue geode*", "Strange device", "Ring of visibility",
		"Clue compass", "Sextant", "Watch", "Chart");

	static final List<Glob> CURRENCY = globs(
		"Tokkul", "Trading sticks", "Mark of grace", "Numulite", "Abyssal pearls", "Golden nugget",
		"Unidentified minerals", "Stardust", "Molch pearl", "Hallowed mark", "Mermaid's tear", "Warrior guild token",
		"Castle wars ticket", "Pieces of eight", "Ecto-token", "Brimhaven voucher", "Agility arena ticket",
		"Survival token", "Termites", "Spirit flakes", "Crystal shard", "Ancient shard", "Dark totem*",
		"Paramaya ticket", "Barronite shards", "Hunters' loot sack*", "Frozen tear", "Rune shards", "Blood money",
		"Platinum token", "Foundry reputation", "Lizardman fang", "Wintertodt supply crate", "Supply crate",
		"Tempoross reward pool", "Spirit seed", "Bounty hunter*", "Ancient emblem", "Ancient totem",
		"Ancient statuette", "Ancient medallion", "Ancient effigy", "Ancient relic", "Mysterious emblem*",
		"Mahogany homes*", "Carpenter points", "Sulliuscep cap", "Antique lamp", "Lamp", "Book of knowledge",
		"Stealing creation*", "Lms*", "Swordfish token", "Coin pouch*", "Pyramid plunder*", "Volcanic mine*",
		"Rune mysteries*", "Hallowed token*", "Soul fragment*", "Bone shard*", "Calcified moth", "Holy water");

	static final List<Glob> RUNE = globs("* rune");
}
