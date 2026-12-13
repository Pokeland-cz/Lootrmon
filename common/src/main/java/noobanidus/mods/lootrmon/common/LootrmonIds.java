package noobanidus.mods.lootrmon.common;

import com.cobblemon.mod.common.CobblemonSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class LootrmonIds {
  public static final String MODID = "lootrmon";

  public static ResourceLocation rl (String path) {
    return ResourceLocation.fromNamespaceAndPath(MODID, path);
  }

  public static ResourceLocation crl (String path) {
    return ResourceLocation.fromNamespaceAndPath("cobblemon", path);
  }

  public static final ResourceLocation GILDED_CHEST = rl("gilded_chest");

  // Same as Cobblemon's gilded chest, with Lootr's chest hardness. This is a separate instance on purpose:
  // LootrConstants.CHEST_PROPERTIES is shared with Lootr's own chest and must not be modified.
  public static final BlockBehaviour.Properties GILDED_CHEST_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST)
      .strength(2.5f)
      .noOcclusion()
      .sound(CobblemonSounds.GILDED_CHEST_SOUNDS);
}
