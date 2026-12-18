package com.eclipsia.client;

import com.eclipsia.Eclipsia;
import com.eclipsia.entity.BlackSun;
import com.eclipsia.entity.LunarJelly;
import com.eclipsia.entity.ShadowStalker;
import com.eclipsia.entity.ShellBeetle;
import com.eclipsia.registry.ModEntities;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

/** Código exclusivo do cliente: modelos 3D próprios e renderizadores dos 4 mobs. */
@Mod(value = Eclipsia.MODID, dist = Dist.CLIENT)
public class EclipsiaClient {
    private static final DependentDeferredRegister.EntityRenderers RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Eclipsia.MODID);

    static final ModelLayerLocation JELLY = layer("lunar_jelly");
    static final ModelLayerLocation STALKER = layer("shadow_stalker");
    static final ModelLayerLocation BEETLE = layer("shell_beetle");
    static final ModelLayerLocation SUN = layer("black_sun");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Eclipsia.MODID, name), "main");
    }

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(Eclipsia.MODID, "textures/entity/" + name + ".png");
    }

    public EclipsiaClient(IEventBus modBus) {
        RENDERERS.register(modBus);
        RENDERERS.registerRenderer(ModEntities.LUNAR_JELLY, JellyRenderer::new);
        RENDERERS.registerRenderer(ModEntities.SHADOW_STALKER, StalkerRenderer::new);
        RENDERERS.registerRenderer(ModEntities.SHELL_BEETLE, BeetleRenderer::new);
        RENDERERS.registerRenderer(ModEntities.BLACK_SUN, SunRenderer::new);
        modBus.addListener(EclipsiaClient::layers);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(JELLY, JellyModel::createLayer);
        event.registerLayerDefinition(STALKER, StalkerModel::createLayer);
        event.registerLayerDefinition(BEETLE, BeetleModel::createLayer);
        event.registerLayerDefinition(SUN, SunModel::createLayer);
    }

    // =========================== MEDUSA LUNAR ===========================
    static class JellyModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart bell;
        private final ModelPart[] tentacles = new ModelPart[4];

        JellyModel(ModelPart root) {
            super(root);
            this.bell = root.getChild("bell");
            for (int i = 0; i < 4; i++) tentacles[i] = bell.getChild("t" + i);
        }

        static LayerDefinition createLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition bell = root.addOrReplaceChild("bell", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-6, -8, -6, 12, 8, 12)
                    .texOffs(0, 20).addBox(-4, -11, -4, 8, 3, 8), PartPose.offset(0, 18, 0));
            float[][] pos = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
            for (int i = 0; i < 4; i++) {
                bell.addOrReplaceChild("t" + i, CubeListBuilder.create().texOffs(48, 0).addBox(-1, 0, -1, 2, 10, 2),
                        PartPose.offset(pos[i][0], 0, pos[i][1]));
            }
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            float t = state.ageInTicks;
            bell.y = 18 + Mth.sin(t * 0.1f) * 1.5f;
            bell.xRot = Mth.sin(t * 0.07f) * 0.08f;
            for (int i = 0; i < 4; i++) {
                tentacles[i].xRot = Mth.sin(t * 0.15f + i) * 0.35f;
                tentacles[i].zRot = Mth.cos(t * 0.13f + i * 1.7f) * 0.3f;
            }
        }
    }

    static class JellyRenderer extends LivingEntityRenderer<LunarJelly, LivingEntityRenderState, JellyModel> {
        JellyRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new JellyModel(ctx.bakeLayer(JELLY)), 0.4f);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return tex("lunar_jelly");
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }
    }

    // =========================== ESPREITADOR UMBRAL ===========================
    static class StalkerModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart head, rightArm, leftArm, rightLeg, leftLeg;

        StalkerModel(ModelPart root) {
            super(root);
            head = root.getChild("head");
            rightArm = root.getChild("right_arm");
            leftArm = root.getChild("left_arm");
            rightLeg = root.getChild("right_leg");
            leftLeg = root.getChild("left_leg");
        }

        static LayerDefinition createLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                    .texOffs(32, 0).addBox(-5, -13, -1, 1, 6, 1)
                    .texOffs(32, 8).addBox(4, -13, -1, 1, 6, 1), PartPose.offset(0, 0, 0));
            root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-3, 0, -2, 6, 12, 4), PartPose.ZERO);
            root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2, 0, -1, 2, 18, 2), PartPose.offset(-3, 1, 0));
            root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 16).addBox(0, 0, -1, 2, 18, 2), PartPose.offset(3, 1, 0));
            root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5f, 0, -1, 3, 12, 2), PartPose.offset(-1.5f, 12, 0));
            root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5f, 0, -1, 3, 12, 2), PartPose.offset(1.5f, 12, 0));
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            head.yRot = state.yRot * ((float) Math.PI / 180f);
            head.xRot = state.xRot * ((float) Math.PI / 180f);
            float pos = state.walkAnimationPos;
            float spd = state.walkAnimationSpeed;
            rightArm.xRot = Mth.cos(pos * 0.6662f + (float) Math.PI) * 1.2f * spd;
            leftArm.xRot = Mth.cos(pos * 0.6662f) * 1.2f * spd;
            rightLeg.xRot = Mth.cos(pos * 0.6662f) * 1.4f * spd;
            leftLeg.xRot = Mth.cos(pos * 0.6662f + (float) Math.PI) * 1.4f * spd;
            rightArm.zRot = 0.05f + Mth.sin(state.ageInTicks * 0.09f) * 0.04f;
            leftArm.zRot = -0.05f - Mth.sin(state.ageInTicks * 0.09f) * 0.04f;
        }
    }

    static class StalkerRenderer extends LivingEntityRenderer<ShadowStalker, LivingEntityRenderState, StalkerModel> {
        StalkerRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new StalkerModel(ctx.bakeLayer(STALKER)), 0.4f);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return tex("shadow_stalker");
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }
    }

    // =========================== ESCARAVELHO ECLIPSADO ===========================
    static class BeetleModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart head;
        private final ModelPart[] legs = new ModelPart[6];

        BeetleModel(ModelPart root) {
            super(root);
            head = root.getChild("head");
            for (int i = 0; i < 6; i++) legs[i] = root.getChild("leg" + i);
        }

        static LayerDefinition createLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-7, -8, -8, 14, 6, 16)
                    .texOffs(0, 22).addBox(-6, -2, -7, 12, 4, 14), PartPose.offset(0, 18, 0));
            root.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(0, 40).addBox(-3, -3, -5, 6, 5, 5)
                    .texOffs(24, 40).addBox(-4, 0, -8, 2, 1, 3)
                    .texOffs(24, 44).addBox(2, 0, -8, 2, 1, 3), PartPose.offset(0, 18, -8));
            for (int i = 0; i < 6; i++) {
                float x = (i % 2 == 0) ? -7 : 7;
                float z = -5 + (i / 2) * 5;
                root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(44, 40).addBox(-1, 0, -1, 2, 5, 2),
                        PartPose.offset(x, 19, z));
            }
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            head.yRot = state.yRot * ((float) Math.PI / 180f) * 0.5f;
            float pos = state.walkAnimationPos;
            float spd = state.walkAnimationSpeed;
            for (int i = 0; i < 6; i++) {
                float phase = (i % 2 == 0 ? 0 : (float) Math.PI) + (i / 2) * 1.0f;
                legs[i].xRot = Mth.cos(pos * 0.8f + phase) * 0.8f * spd;
                legs[i].zRot = ((i % 2 == 0) ? 0.3f : -0.3f);
            }
        }
    }

    static class BeetleRenderer extends LivingEntityRenderer<ShellBeetle, LivingEntityRenderState, BeetleModel> {
        BeetleRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new BeetleModel(ctx.bakeLayer(BEETLE)), 0.8f);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return tex("shell_beetle");
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }
    }

    // =========================== SOL NEGRO (CHEFE) ===========================
    static class SunModel extends EntityModel<LivingEntityRenderState> {
        private final ModelPart corona, orbs;

        SunModel(ModelPart root) {
            super(root);
            corona = root.getChild("corona");
            orbs = root.getChild("orbs");
        }

        static LayerDefinition createLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-16, -16, -16, 32, 32, 32), PartPose.ZERO);
            PartDefinition corona = root.addOrReplaceChild("corona", CubeListBuilder.create(), PartPose.ZERO);
            for (int k = 0; k < 8; k++) {
                corona.addOrReplaceChild("s" + k, CubeListBuilder.create().texOffs(0, 64).addBox(-2, -30, -2, 4, 12, 4),
                        PartPose.rotation(0, 0, k * (float) Math.PI / 4f));
            }
            PartDefinition orbs = root.addOrReplaceChild("orbs", CubeListBuilder.create(), PartPose.ZERO);
            float[][] p = {{26, 0, 0}, {-26, 0, 0}, {0, 0, 26}, {0, 0, -26}};
            for (int i = 0; i < 4; i++) {
                orbs.addOrReplaceChild("o" + i, CubeListBuilder.create().texOffs(0, 96).addBox(-3, -3, -3, 6, 6, 6),
                        PartPose.offset(p[i][0], p[i][1], p[i][2]));
            }
            return LayerDefinition.create(mesh, 128, 128);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            corona.zRot = state.ageInTicks * 0.02f;
            orbs.yRot = state.ageInTicks * 0.06f;
        }
    }

    static class SunRenderer extends LivingEntityRenderer<BlackSun, LivingEntityRenderState, SunModel> {
        SunRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new SunModel(ctx.bakeLayer(SUN)), 1.5f);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return tex("black_sun");
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }
    }
}
