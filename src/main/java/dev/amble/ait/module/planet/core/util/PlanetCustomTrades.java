package dev.amble.ait.module.planet.core.util;

import dev.amble.ait.module.planet.core.PlanetBlocks;
import dev.amble.ait.module.planet.core.PlanetItems;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

public class PlanetCustomTrades {
    public static void registerCustomTrades() {
        // Wandering Trader
        TradeOfferHelper.registerWanderingTraderOffers(1,
                factories -> {
                    factories.add((entity, random) -> new TradeOffer(
                            new TradedItem(Items.EMERALD, 6),
                            new ItemStack(PlanetBlocks.ANORTHOSITE, 3),
                            1, 24, 0.075f));

                    factories.add((entity, random) -> new TradeOffer(
                            new TradedItem(Items.EMERALD, 9),
                            new ItemStack(PlanetBlocks.MARTIAN_STONE, 3),
                            1, 24, 0.075f));
                });

        TradeOfferHelper.registerWanderingTraderOffers(2,
                factories -> {
                    factories.add((entity, random) -> new TradeOffer(
                            new TradedItem(Items.EMERALD, 2),
                            new ItemStack(PlanetItems.ANORTHOSITE_PICKAXE),
                            3, 12, 0.075f));

                    factories.add((entity, random) -> new TradeOffer(
                            new TradedItem(Items.EMERALD, 3),
                            new ItemStack(PlanetItems.ANORTHOSITE_SWORD),
                            5, 12, 0.075f));

                    factories.add((entity, random) -> new TradeOffer(
                            new TradedItem(Items.EMERALD, 3),
                            new ItemStack(PlanetItems.MARTIAN_STONE_PICKAXE),
                            7, 12, 0.075f));

                    factories.add((entity, random) -> new TradeOffer(
                            new TradedItem(Items.EMERALD, 1),
                            new ItemStack(PlanetItems.ANORTHOSITE_HOE),
                            4, 12, 0.075f));
                });
    }
}