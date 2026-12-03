package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedGlassPipeBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedPipeBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedShaftBlock;
import com.github.talrey.createdeco.connected.CatwalkCTBehaviour;
import com.github.talrey.createdeco.connected.SpriteShifts;
import com.github.talrey.createdeco.items.CatwalkBlockItem;
import com.github.talrey.createdeco.items.CatwalkStairBlockItem;
import com.github.talrey.createdeco.items.RailingBlockItem;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.fluids.PipeAttachmentModel;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Locale;
import java.util.function.Supplier;

public class Catwalks {

  public static BlockBuilder<CatwalkBlock,?> build (
    CreateRegistrate reg, String metal
  ) {
    return reg.block(metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk", p-> new CatwalkBlock(p, metal))
      .properties(props->
        props.strength(5, 6).requiresCorrectToolForDrops().noOcclusion()
          .sound(SoundType.NETHERITE_BLOCK)
      )

      .loot((table, block) -> {
        LootTable.Builder builder = LootTable.lootTable();
        LootPool.Builder catwalksPool     = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        LootPool.Builder supportPool     = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        LootItem.Builder<?> catwalks = LootItem.lootTableItem(block);
        catwalks.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)));

        catwalksPool.add(catwalks);
        table.add(block, builder.withPool(catwalksPool).withPool(supportPool));
      })
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .tag(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
      .item(CatwalkBlockItem::new)
      .properties(p -> (metal.equals("Netherite")) ? p.fireResistant() : p)
      .model((ctx,prov)-> BlockStateGenerator.catwalkItem(metal, ctx, prov))
      .build()
      .blockstate((ctx,prov)-> BlockStateGenerator.catwalk(reg, metal, ctx, prov))
      .onRegister(CreateRegistrate.connectedTextures(
        ()-> new CatwalkCTBehaviour(SpriteShifts.CATWALK_TOPS.get(metal))
      ));
  }

  public static BlockBuilder<CatwalkEncasedShaftBlock,?> buildEncasing (
    CreateRegistrate reg, String metal
  ) {
    String base = metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk";
    return reg.block(base + "_encased_shaft", p -> new CatwalkEncasedShaftBlock(p, metal))
      .properties(props->
        props.strength(5, 6).requiresCorrectToolForDrops().noOcclusion()
          .sound(SoundType.NETHERITE_BLOCK)
      )
      .loot((table,block)->
        table.add(block, table.createSingleItemTable(BlockRegistry.CATWALKS.get(metal))
          .withPool(table.applyExplosionCondition(AllBlocks.SHAFT.get(), LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1))
            .add(LootItem.lootTableItem(AllBlocks.SHAFT.get()))))))
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .blockstate((ctx,prov)-> BlockStateGenerator.catwalk(reg, metal, ctx, prov))
      .onRegister(CreateRegistrate.connectedTextures(
        ()-> new CatwalkCTBehaviour(SpriteShifts.CATWALK_TOPS.get(metal))
      ));
  }

  public static BlockBuilder<CatwalkEncasedPipeBlock,?> buildPipeEncasing (
    CreateRegistrate reg, String metal
  ) {
    String base = metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk";
    return reg.block(base + "_encased_pipe", p-> new CatwalkEncasedPipeBlock(p, metal))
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
      .blockstate(BlockStateGenerator::existingBlockStateFile)
      .onRegister(CreateRegistrate.connectedTextures(
        ()-> new CatwalkCTBehaviour(SpriteShifts.CATWALK_TOPS.get(metal))
      ))
      .lang(metal + " Catwalk Encased Pipe");
  }

  public static BlockBuilder<CatwalkEncasedGlassPipeBlock,?> buildGlassPipeEncasing (
    CreateRegistrate reg, String metal
  ) {
    String base = metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk";
    return reg.block(base + "_encased_glass_pipe", p -> new CatwalkEncasedGlassPipeBlock(p, metal))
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
      .onRegister(CreateRegistrate.blockModel(() -> PipeAttachmentModel::withAO))
      .blockstate((ctx,prov)->
        BlockStateGenerator.glassPipedCatwalk(reg, metal, ctx, prov)
      )
      .onRegister(CreateRegistrate.connectedTextures(
        ()-> new CatwalkCTBehaviour(SpriteShifts.CATWALK_TOPS.get(metal))
      ))
      .lang(metal + " Catwalk Encased Glass Pipe");
  }

  public static BlockBuilder<CatwalkStairBlock,?> buildStair (
    CreateRegistrate reg, String metal
  ) {
    String regName = metal.toLowerCase(Locale.ROOT).replace(" ", "_");
    String texture = reg.getModid() + ":block/palettes/catwalks/" + regName + "_catwalk";
    return reg.block(metal.toLowerCase(Locale.ROOT)
      .replace(" ", "_") + "_catwalk_stairs",
      p -> new CatwalkStairBlock(p, metal)
    )
      .properties(props-> props
        .strength(5, 6)
        .requiresCorrectToolForDrops().noOcclusion()
        .sound(SoundType.NETHERITE_BLOCK)
      )
      .loot((table, block) -> {
        LootTable.Builder builder = LootTable.lootTable();
        LootPool.Builder stairsPool     = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        LootPool.Builder railingsPool     = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        LootItem.Builder<?> stairs = LootItem.lootTableItem(block);
        stairs.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)));

        LootItem.Builder<?> rails = LootItem.lootTableItem(
          BlockRegistry.CATWALK_RAILINGS.get(metal)
        );

        rails.apply(SetItemCountFunction.setCount(ConstantValue.exactly(0)));

        rails.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1), true)
            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                    .hasProperty(CatwalkStairBlock.RAILING_LEFT, true)
                )));
        rails.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1), true)
            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                    .hasProperty(CatwalkStairBlock.RAILING_RIGHT, true)
                )));

        railingsPool.add(rails);
        stairsPool.add(stairs);
        table.add(block, builder.withPool(stairsPool).withPool(railingsPool));
      })
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .tag(CreateDecoTags.CATWALK_STAIRS)
      .tag(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
      .blockstate((ctx,prov)-> BlockStateGenerator.catwalkStair(texture, ctx, prov))
      .item(CatwalkStairBlockItem::new).build();
  }

  public static BlockBuilder<CatwalkRailingBlock,?> buildRailing (
    CreateRegistrate reg, String metal
  ) {
    String regName = metal.toLowerCase(Locale.ROOT).replace(" ", "_");
    String texture = reg.getModid() + ":block/palettes/catwalks/" + regName + "_catwalk";
    return reg.block(metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk_railing", CatwalkRailingBlock::new)
      .properties(props->
        props.strength(5, 6)
          .requiresCorrectToolForDrops().noOcclusion().sound(SoundType.NETHERITE_BLOCK)
      )
      .tag(BlockTags.MINEABLE_WITH_PICKAXE)
      .tag(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
      .blockstate((ctx,prov)-> BlockStateGenerator.catwalkRailing(reg, metal, ctx, prov))
      .recipe((ctx,prov)-> {})
      .loot((table, block) -> {
        LootTable.Builder builder = LootTable.lootTable();
        LootPool.Builder pool     = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        LootItem.Builder<?> entry = LootItem.lootTableItem(block);

        entry.apply(SetItemCountFunction.setCount(ConstantValue.exactly(0)));
        for (Direction dir : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
          entry.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1), true)
              .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                  .hasProperty(CatwalkRailingBlock.fromDirection(dir), true)
                )));
        }
        pool.add(entry);
        table.add(block, builder.withPool(pool));
      })
      .item(RailingBlockItem::new)
      .build();
  }


  public static <T extends Block> void recipeStonecutting (
      Supplier<Item> ingot, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov, int count
  ) {
    SingleItemRecipeBuilder.stonecutting(Ingredient.of(ingot.get()), RecipeCategory.DECORATIONS, ctx.get(), count)
        .unlockedBy("has_item", InventoryChangeTrigger.TriggerInstance.hasItems(
            ItemPredicate.Builder.item().of(ingot.get()).build()
        ))
        .save(prov, ctx.getName() + "_from_stonecutting");

  }

  public static <T extends Block> void recipeStairs (
      String metal, ItemLike barItem,
      DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov

  ) {
    ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ctx.get(), 2)
        .pattern(" c")
        .pattern("cb")
        .define('c', BlockRegistry.CATWALKS.get(metal).get())
        .define('b', barItem)
        .unlockedBy("has_item", InventoryChangeTrigger.TriggerInstance.hasItems(
            BlockRegistry.CATWALKS.get(metal).get()
        ))
        .save(prov);
  }

  public static <T extends Block> void recipeCatwalk (
    String metal, ItemLike barItem,
    DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
  ) {
    recipeCatwalk(metal, barItem, ctx, prov, "");
  }

  public static <T extends Block> void recipeCatwalk (
      String metal, ItemLike barItem,
      DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov,
      String suffix
  ) {
    ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ctx.get(), 4)
        .pattern(" p ")
        .pattern("pBp")
        .pattern(" p ")
        .define('p', CreateDecoTags.plate(metal))
        .define('B', barItem)
        .unlockedBy("has_item", InventoryChangeTrigger.TriggerInstance.hasItems(
            ItemPredicate.Builder.item().of(CreateDecoTags.plate(metal)).build()
        ))
        .save(prov, ctx.getName() + "_crafting" + (suffix.isEmpty() ? "" : "_" + suffix));
  }

  public static <T extends Block> void recipeRailing (
      String metal, ItemLike barItem,
      DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
  ) {
    ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ctx.get(), 8)
        .pattern("ppp")
        .pattern("B B")
        .pattern("B B")
        .define('p', CreateDecoTags.plate(metal))
        .define('B', barItem)
        .unlockedBy("has_item", InventoryChangeTrigger.TriggerInstance.hasItems(
            ItemPredicate.Builder.item().of(CreateDecoTags.plate(metal)).build()
        ))
        .save(prov, ctx.getName() + "_crafting");
  }
}
