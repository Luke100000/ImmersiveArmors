package immersive_armors.mixin;

import immersive_armors.Main;
import immersive_armors.item.ExtendedArmorItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value = ArmorFeatureRenderer.class, priority = 700)
public abstract class MixinArmorFeatureRenderer<T extends LivingEntity, M extends BipedEntityModel<T>, A extends BipedEntityModel<T>> extends FeatureRenderer<T, M> {
    public MixinArmorFeatureRenderer(FeatureRendererContext<T, M> context) {
        super(context);
    }

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    void immersiveArmors$injectRenderArmor(MatrixStack matrices, VertexConsumerProvider vertexConsumers, T entity, EquipmentSlot armorSlot, int light, A model, CallbackInfo ci) {
        // Prevent the armor from being rendered
        if (Main.FORGE) {
            ItemStack itemStack = entity.getEquippedStack(armorSlot);
            if (itemStack.getItem() instanceof ExtendedArmorItem) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"))
    public void immersiveArmors$render(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, T entity, float f, float g, float tickDelta, float j, float k, float l, CallbackInfo ci) {
        // Forge removed renderArmorParts calls
        if (Main.FORGE) {
            immersive_armors$renderPieces(matrixStack, vertexConsumerProvider, i, entity, tickDelta, EquipmentSlot.HEAD);
            immersive_armors$renderPieces(matrixStack, vertexConsumerProvider, i, entity, tickDelta, EquipmentSlot.CHEST);
            immersive_armors$renderPieces(matrixStack, vertexConsumerProvider, i, entity, tickDelta, EquipmentSlot.LEGS);
            immersive_armors$renderPieces(matrixStack, vertexConsumerProvider, i, entity, tickDelta, EquipmentSlot.FEET);
        }
    }

    @Unique
    private void immersive_armors$renderPieces(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, T entity, float tickDelta, EquipmentSlot armorSlot) {
        if (entity != null && !immersive_armors$isHiddenFirstPersonHelmet(entity, armorSlot)) {
            ItemStack equippedStack = entity.getEquippedStack(armorSlot);
            if (equippedStack.getItem() instanceof ExtendedArmorItem item) {
                item.getMaterial().getPieces(item.getSlotType()).forEach(piece -> piece.render(matrices, vertexConsumers, light, entity, equippedStack, tickDelta, item.getSlotType(), this.getContextModel()));
            }
        }
    }

    /**
     * Mods rendering the player body in first person (e.g. First-person Model) hide the helmet by cancelling the vanilla armor call, which is bypassed here.
     */
    @Unique
    private boolean immersive_armors$isHiddenFirstPersonHelmet(T entity, EquipmentSlot armorSlot) {
        MinecraftClient client = MinecraftClient.getInstance();
        return armorSlot == EquipmentSlot.HEAD
               && client.currentScreen == null
               && entity == client.getCameraEntity()
               && client.options.getPerspective().isFirstPerson();
    }
}
