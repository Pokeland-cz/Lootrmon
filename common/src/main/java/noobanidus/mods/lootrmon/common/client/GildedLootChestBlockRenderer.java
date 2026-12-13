package noobanidus.mods.lootrmon.common.client;

import com.cobblemon.mod.common.client.render.models.blockbench.PosableModel;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.RenderContext;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import noobanidus.mods.lootr.common.client.ClientHooks;
import noobanidus.mods.lootrmon.common.LootrmonIds;
import noobanidus.mods.lootrmon.common.block.entity.GildedLootChestBlockEntity;
import org.joml.Quaternionf;

import java.util.Set;

public class GildedLootChestBlockRenderer implements BlockEntityRenderer<GildedLootChestBlockEntity> {
  // render() runs for every visible chest on every frame, so nothing here is allocated per call.
  private static final ResourceLocation POSER_ID = LootrmonIds.crl("gilded_chest");
  private static final ResourceLocation TEXTURE = LootrmonIds.crl("textures/block/functional/gilded_chest.png");
  private static final ResourceLocation TEXTURE_OPENED = LootrmonIds.rl("textures/block/functional/gilded_loot_chest_open.png");
  private static final Set<String> ASPECTS = Set.of();

  // PoseStack.mulPose only reads the quaternion, so these can be shared. YAW_BY_FACING combines the facing rotation
  // with the extra 180 degree turn, indexed by Direction.get2DDataValue().
  private static final Quaternionf FLIP_Z = Axis.ZP.rotationDegrees(180.0f);
  private static final Quaternionf[] YAW_BY_FACING = new Quaternionf[4];
  static {
    for (Direction direction : Direction.Plane.HORIZONTAL) {
      YAW_BY_FACING[direction.get2DDataValue()] = Axis.YP.rotationDegrees(direction.toYRot() + 180.0f);
    }
  }

  private final RenderContext renderContext = new RenderContext();
  {
    renderContext.put(RenderContext.Companion.getRENDER_STATE(), RenderContext.RenderState.BLOCK);
    renderContext.put(RenderContext.Companion.getDO_QUIRKS(), true);
  }

  public GildedLootChestBlockRenderer(BlockEntityRendererProvider.Context context) {

  }

  @Override
  public void render(GildedLootChestBlockEntity blockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
    Player player = ClientHooks.getPlayer();
    Level level = blockEntity.getLevel();
    if (player == null || level == null) {
      return;
    }

    PosableState state = blockEntity.getPosableState();
    state.setCurrentAspects(ASPECTS);
    state.updatePartialTicks(blockEntity.advanceAnimationClock(level.getGameTime() + (double) f));

    ResourceLocation texture = blockEntity.hasClientOpened(player) ? TEXTURE_OPENED : TEXTURE;

    PosableModel model = VaryingModelRepository.INSTANCE.getPoser(POSER_ID, state);
    model.context = renderContext;
    var consumer = multiBufferSource.getBuffer(RenderType.entityCutout(texture));
    model.setBufferProvider(multiBufferSource);
    state.setCurrentModel(model);
    renderContext.put(RenderContext.Companion.getASPECTS(), ASPECTS);
    renderContext.put(RenderContext.Companion.getTEXTURE(), texture);
    renderContext.put(RenderContext.Companion.getSPECIES(), POSER_ID);
    renderContext.put(RenderContext.Companion.getPOSABLE_STATE(), state);

    poseStack.pushPose();
    poseStack.mulPose(FLIP_Z);
    poseStack.translate(-0.5, 0, 0.5);
    poseStack.mulPose(YAW_BY_FACING[blockEntity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue()]);

    model.applyAnimations(
        null,
        state,
        0f, 0f, 0f, 0f, state.getAnimationSeconds() * 20
    );
    // PosableModel.render draws the base model and then every layer in the layer context, so one call is enough.
    // Cobblemon's own renderer calls it twice, which draws the base model twice.
    model.setLayerContext(multiBufferSource, state, VaryingModelRepository.INSTANCE.getLayers(POSER_ID, state));
    model.render(renderContext, poseStack, consumer, i, j, -0x1);
    model.resetLayerContext();
    model.setDefault();
    poseStack.popPose();
  }
}
