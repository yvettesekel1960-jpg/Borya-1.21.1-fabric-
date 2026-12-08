package com.example.client;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;

public class PlayerAnimationHelper {
    public static final Identifier ANIMATION_LAYER_ID = Identifier.of("mymod", "animation_layer");

    public static void register() {
        PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register((player, animationStack) -> {
            ModifierLayer<IAnimation> layer = new ModifierLayer<>();
            animationStack.addAnimLayer(1000, layer);
            PlayerAnimationAccess.getPlayerAssociatedData(player).set(ANIMATION_LAYER_ID, layer);
        });
    }

    @SuppressWarnings("unchecked")
    public static void playAnimation(AbstractClientPlayerEntity player, String animationName) {
        if (player == null) return;
        var associatedData = PlayerAnimationAccess.getPlayerAssociatedData(player);
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) associatedData.get(ANIMATION_LAYER_ID);
        if (layer != null) {
            Identifier animId = Identifier.of("mymod", animationName);
            var keyframeAnimation = PlayerAnimationRegistry.getAnimation(animId);
            if (keyframeAnimation != null) {
                layer.setAnimation(new KeyframeAnimationPlayer(keyframeAnimation));
            }
        }
    }
}
