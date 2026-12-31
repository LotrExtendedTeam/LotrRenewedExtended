package com.github.maximuslotro.lotrextended.mixins.lotr.common.world.biome;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.maximuslotro.lotrrextended.common.world.biome.ExtendedDefaultBiomeFeatures;

import lotr.common.init.LOTRBlocks;
import lotr.common.world.biome.LOTRBiomeFeatures;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.gen.blockstateprovider.BlockStateProvider;

/**
 * Mixin targeting {@link LOTRBiomeFeatures} to modify biome feature behavior
 * without replacing the original class.
 * 
 * <p>This mixin removes certain crafting pyramids from biome generation,
 * and injects custom biome features such as ores and extended biome setups
 * after vanilla registrations.</p>
 * 
 * @author maximuslotro
 * @Mixin (LOTRBiomeFeatures.class)
 */
@Mixin(LOTRBiomeFeatures.class)
public class MixinLOTRBiomeFeatures {

	/**
     * Cancels the addition of crafting monuments for specific crafting tables
     * (Hobbit, Ranger, Bree, Blue Mountains) during biome generation.
     * 
     * <p>This prevents crafting pyramids from spawning in finished biomes.</p>
     * 
     * @author maximuslotro
     * @param builder Biome generation settings builder.
     * @param relativeChance Chance parameter for monument placement.
     * @param table The crafting table block state.
     * @param baseProvider Block state provider for base blocks.
     * @param postProvider Block state provider for post blocks.
     * @param torchProvider Block state provider for torches.
     * @param info Callback info used to cancel the method execution.
     * @Inject (method = "addCraftingMonument(Lnet/minecraft/world/biome/BiomeGenerationSettings$Builder;ILnet/minecraft/block/BlockState;Lnet/minecraft/world/gen/blockstateprovider/BlockStateProvider;Lnet/minecraft/world/gen/blockstateprovider/BlockStateProvider;Lnet/minecraft/world/gen/blockstateprovider/BlockStateProvider;)V", at = @At("HEAD"), cancellable = true, remap = false)
     */
	@Inject(method = "addCraftingMonument(Lnet/minecraft/world/biome/BiomeGenerationSettings$Builder;ILnet/minecraft/block/BlockState;Lnet/minecraft/world/gen/blockstateprovider/BlockStateProvider;Lnet/minecraft/world/gen/blockstateprovider/BlockStateProvider;Lnet/minecraft/world/gen/blockstateprovider/BlockStateProvider;)V", at = @At("HEAD"), cancellable = true, remap = false)
	private static void addCraftingMonumentInject(BiomeGenerationSettings.Builder builder, int relativeChance, BlockState table, BlockStateProvider baseProvider, BlockStateProvider postProvider, BlockStateProvider torchProvider, CallbackInfo info) {
		if(table.getBlock()==LOTRBlocks.HOBBIT_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.RANGER_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.BREE_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.BLUE_MOUNTAINS_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.RIVENDELL_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.LINDON_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.URUK_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.DWARVEN_CRAFTING_TABLE.get()) {
			info.cancel();
		}
		if(table.getBlock()==LOTRBlocks.DUNLENDING_CRAFTING_TABLE.get()) {
			info.cancel();
		}
	}
	/**
     * Injected at the end of the {@code addOres} method to append custom ore
     * generation features to biomes.
     *
     * @param builder The biome generation settings builder.
     * @param info Callback info.
     * @Inject (method = "addOres(Lnet/minecraft/world/biome/BiomeGenerationSettings$Builder;)V", at = @At("TAIL"), remap = false)
     */
	@Inject(method = "addOres(Lnet/minecraft/world/biome/BiomeGenerationSettings$Builder;)V", at = @At("TAIL"), remap = false)
	private static void addOres(BiomeGenerationSettings.Builder builder, CallbackInfo info) {
		ExtendedDefaultBiomeFeatures.addDefaultOres(builder);
	}

	/**
	 * Fixes {@code addExtraIron} generating coal ore instead of iron ore,
	 * which affects the Blue Mountains and Iron Hills.
	 *
	 * @return The iron ore block state.
	 */
	@Redirect(method = "addExtraIron(Lnet/minecraft/world/biome/BiomeGenerationSettings$Builder;III)V", at = @At(value = "FIELD", target = "Llotr/common/world/biome/LOTRBiomeFeatures;COAL_ORE:Lnet/minecraft/block/BlockState;"), remap = false)
	private static BlockState useIronForExtraIron() {
		return Blocks.IRON_ORE.defaultBlockState();
	}
}
