package com.wildlegacy.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.base.GeoRenderState;
import com.wildlegacy.entity.ElephantEntity;
import com.wildlegacy.entity.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public final class ElephantRenderer
        extends GeoEntityRenderer<ElephantEntity, ElephantRenderer.ElephantRenderState> {

    private static final float BABY_SCALE = 0.5F;
    private static final Identifier BLANKET_TEXTURE = Identifier.fromNamespaceAndPath(
            "wildlegacy",
            "textures/entity/elephant_blanket.png"
    );

    public ElephantRenderer(EntityRendererProvider.Context context) {
        super(context, ModEntities.ELEPHANT.get());
    }

    @Override
    public @NonNull ElephantRenderState createRenderState(
            @NonNull ElephantEntity elephant,
            Void relatedObject
    ) {
        return new ElephantRenderState();
    }

    @Override
    public void captureDefaultRenderState(
            ElephantEntity elephant,
            Void relatedObject,
            ElephantRenderState renderState,
            float partialTick
    ) {
        super.captureDefaultRenderState(elephant, relatedObject, renderState, partialTick);
        renderState.hasElephantBlanket = elephant.hasElephantBlanket();
    }

    @Override
    public RenderType getRenderType(
            ElephantRenderState renderState,
            Identifier texture
    ) {
        return super.getRenderType(
                renderState,
                renderState.hasElephantBlanket ? BLANKET_TEXTURE : texture
        );
    }

    @Override
    public void scaleModelForRender(
            RenderPassInfo<ElephantRenderState> renderPass,
            float widthScale,
            float heightScale
    ) {
        float ageScale = renderPass.renderState().isBaby ? BABY_SCALE : 1.0F;
        super.scaleModelForRender(
                renderPass,
                widthScale * ageScale,
                heightScale * ageScale
        );
    }

    public static final class ElephantRenderState
            extends LivingEntityRenderState implements GeoRenderState {
        private boolean hasElephantBlanket;
    }
}
