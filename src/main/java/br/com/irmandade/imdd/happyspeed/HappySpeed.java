package br.com.irmandade.imdd.happyspeed;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/**
 * Happy Speed.
 *
 * O encantamento e as trocas com aldeão (librarian) são data-driven (JSON).
 * Aqui adicionamos uma pool extra de livros ao escambo do piglin e aos baús do bastião,
 * sem substituir as tabelas vanilla.
 */
public final class HappySpeed {
	public static final String MOD_ID = "happyspeed";

	private static final ResourceKey<Enchantment> HAPPY_SPEED =
		ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(MOD_ID, "happy_speed"));

	private HappySpeed() {}

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (key.equals(BuiltInLootTables.PIGLIN_BARTERING)) {
				// Piglin: 1% de chance de entregar o livro além do item normal
				tableBuilder.withPool(bookPool(registries, 0.01f, 70, 25, 5));
			} else if (key.equals(BuiltInLootTables.BASTION_TREASURE)) {
				tableBuilder.withPool(bookPool(registries, 0.10f, 70, 25, 5));
			} else if (key.equals(BuiltInLootTables.BASTION_OTHER)
				|| key.equals(BuiltInLootTables.BASTION_BRIDGE)
				|| key.equals(BuiltInLootTables.BASTION_HOGLIN_STABLE)) {
				tableBuilder.withPool(bookPool(registries, 0.03f, 70, 25, 5));
			}
		});
	}

	/** Pool com chance `chance` de dar 1 livro Happy Speed; pesos w1/w2/w3 = níveis I/II/III. */
	private static LootPool.Builder bookPool(HolderLookup.Provider registries, float chance, int w1, int w2, int w3) {
		Holder<Enchantment> enchantment = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(HAPPY_SPEED);
		int[] weights = {w1, w2, w3};

		LootPool.Builder pool = LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(chance));
		for (int level = 1; level <= 3; level++) {
			ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
			stored.set(enchantment, level);
			pool.add(LootItem.lootTableItem(Items.ENCHANTED_BOOK)
				.setWeight(weights[level - 1])
				.apply(SetComponentsFunction.setComponent(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable()))
				.apply(SetComponentsFunction.setComponent(DataComponents.RARITY, Rarity.RARE)));
		}
		return pool;
	}
}
