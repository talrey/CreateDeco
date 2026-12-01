package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.SupportBlock;
import com.github.talrey.createdeco.blocks.encased.SupportEncasedPipeBlock;
import com.github.talrey.createdeco.blocks.encased.SupportEncasedShaftBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.fluids.PipeAttachmentModel;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Locale;
import java.util.function.Supplier;

public class Supports {
  public static BlockBuilder<SupportBlock,?> build (
    CreateRegistrate reg, String metal
  ) {
    String regName = metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_support";

    return reg.block(regName, p-> new SupportBlock(p,metal))
      .properties(props -> props.strength(5, 6)
        .requiresCorrectToolForDrops()
        .sound(SoundType.NETHERITE_BLOCK)
        .noOcclusion()
        .isViewBlocking((a, b, c) -> false)
        .isSuffocating((a, b, c) -> false)
      )
      .item()
      .build()
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .blockstate((ctx, prov) -> BlockStateGenerator.support(reg, metal, ctx, prov))
      .lang(metal + " Support");
  }

  public static BlockBuilder<SupportEncasedShaftBlock,?> buildEncasing (
    CreateRegistrate reg, String metal
  ) {
    String base = metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_support";
    return reg.block(base + "_encased_shaft", p -> new SupportEncasedShaftBlock(p,metal))
      .properties(props -> props
        .strength(5,6)
        .requiresCorrectToolForDrops()
        .sound(SoundType.NETHERITE_BLOCK)
        .noOcclusion()
        .isViewBlocking((a,b,c)-> false)
        .isSuffocating((a,b,c)-> false)
      )
      .loot((table,block)->
        table.add(block, table.createSingleItemTable(BlockRegistry.SUPPORTS.get(metal))
          .withPool(table.applyExplosionCondition(AllBlocks.SHAFT.get(), LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1))
            .add(LootItem.lootTableItem(AllBlocks.SHAFT.get()))))))
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .transform(EncasingRegistry.addVariantTo(AllBlocks.SHAFT))
      .blockstate((ctx,prov)->
        BlockStateGenerator.support(reg,metal,ctx,prov))
      .lang(metal + " Support Encased Shaft");
  }

  public static BlockBuilder<SupportEncasedPipeBlock,?> buildPipeEncasing (
    CreateRegistrate reg, String metal
  ) {
    String base = metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_support";
    return reg.block(base + "_encased_pipe", p -> new SupportEncasedPipeBlock(p,metal))
      .properties(props -> props
        .strength(5,6)
        .requiresCorrectToolForDrops()
        .sound(SoundType.NETHERITE_BLOCK)
        .noOcclusion()
        .isViewBlocking((a,b,c)-> false)
        .isSuffocating((a,b,c)-> false)
      )
      .addLayer(()-> RenderType::cutoutMipped)
      .loot((table,block)->
        table.add(block, table.createSingleItemTable(BlockRegistry.SUPPORTS.get(metal))
          .withPool(table.applyExplosionCondition(AllBlocks.FLUID_PIPE.get(), LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1))
            .add(LootItem.lootTableItem(AllBlocks.FLUID_PIPE.get()))))))
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .transform(EncasingRegistry.addVariantTo(AllBlocks.FLUID_PIPE))
      .onRegister(CreateRegistrate.blockModel(() -> PipeAttachmentModel::withAO))
      .blockstate((ctx,prov)->
        BlockStateGenerator.pipedSupport(reg, metal, ctx, prov))
      .lang(metal + " Support Encased Pipe");
  }

  public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateRecipeProvider> recipe (
    Supplier<Item> ingot
  ) {
    return (ctx,prov)->
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ctx.get(), 4)
        .pattern(" b ")
        .pattern("b b")
        .pattern(" b ")
        .define('b', ingot.get())
        .unlockedBy("has_item", InventoryChangeTrigger.TriggerInstance.hasItems(
          ingot.get()
        ))
        .save(prov);
  }
}
