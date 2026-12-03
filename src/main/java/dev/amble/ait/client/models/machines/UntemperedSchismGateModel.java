package dev.amble.ait.client.models.machines;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.Entity;

public class UntemperedSchismGateModel extends SinglePartEntityModel {
    private final ModelPart stargate;
    private final ModelPart OuterRing;
    private final ModelPart chevrons;
    private final ModelPart chev;
    private final ModelPart chev2;
    private final ModelPart chev3;
    private final ModelPart chev4;
    private final ModelPart chev5;
    private final ModelPart chev6;
    private final ModelPart chev7;
    private final ModelPart chev7mid;
    private final ModelPart chev7bottom;
    private final ModelPart chev8;
    private final ModelPart chev9;
    private final ModelPart lights;
    private final ModelPart chev_light;
    private final ModelPart chev_light2;
    private final ModelPart chev_light3;
    private final ModelPart chev_light4;
    private final ModelPart chev_light5;
    private final ModelPart chev_light6;
    private final ModelPart chev_light7;
    private final ModelPart chev_light7bottom;
    private final ModelPart chev_light8;
    private final ModelPart chev_light9;
    private final ModelPart main;
    private final ModelPart destiny;
    private final ModelPart SymbolRing;
    private final ModelPart Extras;
    private final ModelPart Extras2;
    private final ModelPart Base;
    private final ModelPart Base2;
    private final ModelPart BaseLights;
    private final ModelPart BaseLight1;
    private final ModelPart BaseLight2;
    private final ModelPart BaseLight3;
    private final ModelPart BaseLights2;
    private final ModelPart BaseLight4;
    private final ModelPart BaseLight5;
    private final ModelPart BaseLight6;
    private final ModelPart SymbolRingDestiny;
    private final ModelPart DestExtras;
    private final ModelPart DestBase;
    private final ModelPart InnerRing;
    private final ModelPart InnerRingLayer;

    public UntemperedSchismGateModel(ModelPart root) {
        this.stargate = root.getChild("stargate");
        this.OuterRing = this.stargate.getChild("OuterRing");
        this.chevrons = this.OuterRing.getChild("chevrons");
        this.chev = this.chevrons.getChild("chev");
        this.chev2 = this.chevrons.getChild("chev2");
        this.chev3 = this.chevrons.getChild("chev3");
        this.chev4 = this.chevrons.getChild("chev4");
        this.chev5 = this.chevrons.getChild("chev5");
        this.chev6 = this.chevrons.getChild("chev6");
        this.chev7 = this.chevrons.getChild("chev7");
        this.chev7mid = this.chevrons.getChild("chev7mid");
        this.chev7bottom = this.chevrons.getChild("chev7bottom");
        this.chev8 = this.chevrons.getChild("chev8");
        this.chev9 = this.chevrons.getChild("chev9");
        this.lights = this.OuterRing.getChild("lights");
        this.chev_light = this.lights.getChild("chev_light");
        this.chev_light2 = this.lights.getChild("chev_light2");
        this.chev_light3 = this.lights.getChild("chev_light3");
        this.chev_light4 = this.lights.getChild("chev_light4");
        this.chev_light5 = this.lights.getChild("chev_light5");
        this.chev_light6 = this.lights.getChild("chev_light6");
        this.chev_light7 = this.lights.getChild("chev_light7");
        this.chev_light7bottom = this.lights.getChild("chev_light7bottom");
        this.chev_light8 = this.lights.getChild("chev_light8");
        this.chev_light9 = this.lights.getChild("chev_light9");
        this.main = this.OuterRing.getChild("main");
        this.destiny = this.OuterRing.getChild("destiny");
        this.SymbolRing = this.stargate.getChild("SymbolRing");
        this.Extras = this.SymbolRing.getChild("Extras");
        this.Extras2 = this.SymbolRing.getChild("Extras2");
        this.Base = this.SymbolRing.getChild("Base");
        this.Base2 = this.SymbolRing.getChild("Base2");
        this.BaseLights = this.SymbolRing.getChild("BaseLights");
        this.BaseLight1 = this.BaseLights.getChild("BaseLight1");
        this.BaseLight2 = this.BaseLights.getChild("BaseLight2");
        this.BaseLight3 = this.BaseLights.getChild("BaseLight3");
        this.BaseLights2 = this.SymbolRing.getChild("BaseLights2");
        this.BaseLight4 = this.BaseLights2.getChild("BaseLight4");
        this.BaseLight5 = this.BaseLights2.getChild("BaseLight5");
        this.BaseLight6 = this.BaseLights2.getChild("BaseLight6");
        this.SymbolRingDestiny = this.stargate.getChild("SymbolRingDestiny");
        this.DestExtras = this.SymbolRingDestiny.getChild("DestExtras");
        this.DestBase = this.SymbolRingDestiny.getChild("DestBase");
        this.InnerRing = this.stargate.getChild("InnerRing");
        this.InnerRingLayer = this.InnerRing.getChild("InnerRingLayer");
    }
    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData stargate = modelPartData.addChild("stargate", ModelPartBuilder.create(), ModelTransform.of(0.0F, -32.0F, -0.5F, 0.0F, 0.0F, -3.1416F));

        ModelPartData OuterRing = stargate.addChild("OuterRing", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chevrons = OuterRing.addChild("chevrons", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev = chevrons.addChild("chev", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData chev2 = chevrons.addChild("chev2", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData chev3 = chevrons.addChild("chev3", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData chev4 = chevrons.addChild("chev4", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData chev5 = chevrons.addChild("chev5", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData chev6 = chevrons.addChild("chev6", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData chev7 = chevrons.addChild("chev7", ModelPartBuilder.create().uv(71, 52).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.25F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev7mid = chevrons.addChild("chev7mid", ModelPartBuilder.create().uv(130, 52).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev7bottom = chevrons.addChild("chev7bottom", ModelPartBuilder.create().uv(1, 69).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.25F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev8 = chevrons.addChild("chev8", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev8_r1 = chev8.addChild("chev8_r1", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData chev9 = chevrons.addChild("chev9", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev9_r1 = chev9.addChild("chev9_r1", ModelPartBuilder.create().uv(1, 33).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData lights = OuterRing.addChild("lights", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev_light = lights.addChild("chev_light", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData chev_light2 = lights.addChild("chev_light2", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData chev_light3 = lights.addChild("chev_light3", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData chev_light4 = lights.addChild("chev_light4", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData chev_light5 = lights.addChild("chev_light5", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData chev_light6 = lights.addChild("chev_light6", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData chev_light7 = lights.addChild("chev_light7", ModelPartBuilder.create().uv(1, 139).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev_light7bottom = lights.addChild("chev_light7bottom", ModelPartBuilder.create().uv(71, 90).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev_light8 = lights.addChild("chev_light8", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev_light8_r1 = chev_light8.addChild("chev_light8_r1", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData chev_light9 = lights.addChild("chev_light9", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData chev_light9_r1 = chev_light9.addChild("chev_light9_r1", ModelPartBuilder.create().uv(71, 110).cuboid(-10.0F, 46.0F, -3.5F, 20.0F, 10.0F, 8.0F, new Dilation(0.255F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData main = OuterRing.addChild("main", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData main_r1 = main.addChild("main_r1", ModelPartBuilder.create().uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F))
                .uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

        ModelPartData main_r2 = main.addChild("main_r2", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData main_r3 = main.addChild("main_r3", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.4435F));

        ModelPartData main_r4 = main.addChild("main_r4", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData main_r5 = main.addChild("main_r5", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));

        ModelPartData main_r6 = main.addChild("main_r6", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData main_r7 = main.addChild("main_r7", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        ModelPartData main_r8 = main.addChild("main_r8", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData main_r9 = main.addChild("main_r9", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData main_r10 = main.addChild("main_r10", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        ModelPartData main_r11 = main.addChild("main_r11", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData main_r12 = main.addChild("main_r12", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));

        ModelPartData main_r13 = main.addChild("main_r13", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData main_r14 = main.addChild("main_r14", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));

        ModelPartData main_r15 = main.addChild("main_r15", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData main_r16 = main.addChild("main_r16", ModelPartBuilder.create().uv(1, 17).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.25F))
                .uv(1, 1).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.4435F));

        ModelPartData main_r17 = main.addChild("main_r17", ModelPartBuilder.create().uv(1, 53).cuboid(-10.0F, 50.0F, -3.5F, 20.0F, 6.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData destiny = OuterRing.addChild("destiny", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData destiny_r1 = destiny.addChild("destiny_r1", ModelPartBuilder.create().uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F))
                .uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

        ModelPartData destiny_r2 = destiny.addChild("destiny_r2", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData destiny_r3 = destiny.addChild("destiny_r3", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.4435F));

        ModelPartData destiny_r4 = destiny.addChild("destiny_r4", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData destiny_r5 = destiny.addChild("destiny_r5", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));

        ModelPartData destiny_r6 = destiny.addChild("destiny_r6", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData destiny_r7 = destiny.addChild("destiny_r7", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        ModelPartData destiny_r8 = destiny.addChild("destiny_r8", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData destiny_r9 = destiny.addChild("destiny_r9", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData destiny_r10 = destiny.addChild("destiny_r10", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        ModelPartData destiny_r11 = destiny.addChild("destiny_r11", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData destiny_r12 = destiny.addChild("destiny_r12", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));

        ModelPartData destiny_r13 = destiny.addChild("destiny_r13", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData destiny_r14 = destiny.addChild("destiny_r14", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));

        ModelPartData destiny_r15 = destiny.addChild("destiny_r15", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData destiny_r16 = destiny.addChild("destiny_r16", ModelPartBuilder.create().uv(125, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.251F))
                .uv(186, 111).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.4435F));

        ModelPartData destiny_r17 = destiny.addChild("destiny_r17", ModelPartBuilder.create().uv(184, 143).cuboid(-10.0F, 52.0F, -3.5F, 20.0F, 4.0F, 8.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData SymbolRing = stargate.addChild("SymbolRing", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData Extras = SymbolRing.addChild("Extras", ModelPartBuilder.create(), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

        ModelPartData Extras_r1 = Extras.addChild("Extras_r1", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.618F));

        ModelPartData Extras_r2 = Extras.addChild("Extras_r2", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.9671F));

        ModelPartData Extras_r3 = Extras.addChild("Extras_r3", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9199F));

        ModelPartData Extras_r4 = Extras.addChild("Extras_r4", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.2689F));

        ModelPartData Extras_r5 = Extras.addChild("Extras_r5", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2217F));

        ModelPartData Extras_r6 = Extras.addChild("Extras_r6", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

        ModelPartData Extras_r7 = Extras.addChild("Extras_r7", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));

        ModelPartData Extras_r8 = Extras.addChild("Extras_r8", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

        ModelPartData Extras_r9 = Extras.addChild("Extras_r9", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        ModelPartData Extras_r10 = Extras.addChild("Extras_r10", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        ModelPartData Extras_r11 = Extras.addChild("Extras_r11", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

        ModelPartData Extras_r12 = Extras.addChild("Extras_r12", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));

        ModelPartData Extras_r13 = Extras.addChild("Extras_r13", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        ModelPartData Extras_r14 = Extras.addChild("Extras_r14", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2217F));

        ModelPartData Extras_r15 = Extras.addChild("Extras_r15", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.2689F));

        ModelPartData Extras_r16 = Extras.addChild("Extras_r16", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9199F));

        ModelPartData Extras_r17 = Extras.addChild("Extras_r17", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.618F));

        ModelPartData Extras_r18 = Extras.addChild("Extras_r18", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.9671F));

        ModelPartData Extras2 = SymbolRing.addChild("Extras2", ModelPartBuilder.create(), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2618F));

        ModelPartData Extras2_r1 = Extras2.addChild("Extras2_r1", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.618F));

        ModelPartData Extras2_r2 = Extras2.addChild("Extras2_r2", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.9671F));

        ModelPartData Extras2_r3 = Extras2.addChild("Extras2_r3", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9199F));

        ModelPartData Extras2_r4 = Extras2.addChild("Extras2_r4", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.2689F));

        ModelPartData Extras2_r5 = Extras2.addChild("Extras2_r5", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2217F));

        ModelPartData Extras2_r6 = Extras2.addChild("Extras2_r6", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

        ModelPartData Extras2_r7 = Extras2.addChild("Extras2_r7", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));

        ModelPartData Extras2_r8 = Extras2.addChild("Extras2_r8", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

        ModelPartData Extras2_r9 = Extras2.addChild("Extras2_r9", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        ModelPartData Extras2_r10 = Extras2.addChild("Extras2_r10", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        ModelPartData Extras2_r11 = Extras2.addChild("Extras2_r11", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

        ModelPartData Extras2_r12 = Extras2.addChild("Extras2_r12", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));

        ModelPartData Extras2_r13 = Extras2.addChild("Extras2_r13", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        ModelPartData Extras2_r14 = Extras2.addChild("Extras2_r14", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2217F));

        ModelPartData Extras2_r15 = Extras2.addChild("Extras2_r15", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.2689F));

        ModelPartData Extras2_r16 = Extras2.addChild("Extras2_r16", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9199F));

        ModelPartData Extras2_r17 = Extras2.addChild("Extras2_r17", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.618F));

        ModelPartData Extras2_r18 = Extras2.addChild("Extras2_r18", ModelPartBuilder.create().uv(180, 43).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.9671F));

        ModelPartData Base = SymbolRing.addChild("Base", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData Base_r1 = Base.addChild("Base_r1", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.4435F));

        ModelPartData Base_r2 = Base.addChild("Base_r2", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData Base_r3 = Base.addChild("Base_r3", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));

        ModelPartData Base_r4 = Base.addChild("Base_r4", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData Base_r5 = Base.addChild("Base_r5", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));

        ModelPartData Base_r6 = Base.addChild("Base_r6", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData Base_r7 = Base.addChild("Base_r7", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        ModelPartData Base_r8 = Base.addChild("Base_r8", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData Base_r9 = Base.addChild("Base_r9", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData Base_r10 = Base.addChild("Base_r10", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        ModelPartData Base_r11 = Base.addChild("Base_r11", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData Base_r12 = Base.addChild("Base_r12", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));

        ModelPartData Base_r13 = Base.addChild("Base_r13", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData Base_r14 = Base.addChild("Base_r14", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.4435F));

        ModelPartData Base_r15 = Base.addChild("Base_r15", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData Base_r16 = Base.addChild("Base_r16", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData Base_r17 = Base.addChild("Base_r17", ModelPartBuilder.create().uv(113, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

        ModelPartData Base2 = SymbolRing.addChild("Base2", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        ModelPartData Base2_r1 = Base2.addChild("Base2_r1", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.4435F));

        ModelPartData Base2_r2 = Base2.addChild("Base2_r2", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData Base2_r3 = Base2.addChild("Base2_r3", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));

        ModelPartData Base2_r4 = Base2.addChild("Base2_r4", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData Base2_r5 = Base2.addChild("Base2_r5", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));

        ModelPartData Base2_r6 = Base2.addChild("Base2_r6", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData Base2_r7 = Base2.addChild("Base2_r7", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        ModelPartData Base2_r8 = Base2.addChild("Base2_r8", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData Base2_r9 = Base2.addChild("Base2_r9", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData Base2_r10 = Base2.addChild("Base2_r10", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        ModelPartData Base2_r11 = Base2.addChild("Base2_r11", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData Base2_r12 = Base2.addChild("Base2_r12", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));

        ModelPartData Base2_r13 = Base2.addChild("Base2_r13", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData Base2_r14 = Base2.addChild("Base2_r14", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.4435F));

        ModelPartData Base2_r15 = Base2.addChild("Base2_r15", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData Base2_r16 = Base2.addChild("Base2_r16", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData Base2_r17 = Base2.addChild("Base2_r17", ModelPartBuilder.create().uv(133, 72).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

        ModelPartData BaseLights = SymbolRing.addChild("BaseLights", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight1 = BaseLights.addChild("BaseLight1", ModelPartBuilder.create().uv(113, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.05F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight2 = BaseLights.addChild("BaseLight2", ModelPartBuilder.create().uv(166, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.051F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight2_r1 = BaseLight2.addChild("BaseLight2_r1", ModelPartBuilder.create().uv(166, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.05F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData BaseLight3 = BaseLights.addChild("BaseLight3", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight3_r1 = BaseLight3.addChild("BaseLight3_r1", ModelPartBuilder.create().uv(113, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.05F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData BaseLights2 = SymbolRing.addChild("BaseLights2", ModelPartBuilder.create(), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        ModelPartData BaseLight4 = BaseLights2.addChild("BaseLight4", ModelPartBuilder.create().uv(113, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.05F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight5 = BaseLights2.addChild("BaseLight5", ModelPartBuilder.create().uv(166, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.051F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight5_r1 = BaseLight5.addChild("BaseLight5_r1", ModelPartBuilder.create().uv(166, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.05F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData BaseLight6 = BaseLights2.addChild("BaseLight6", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData BaseLight6_r1 = BaseLight6.addChild("BaseLight6_r1", ModelPartBuilder.create().uv(113, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 10.0F, 6.0F, new Dilation(0.05F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData SymbolRingDestiny = stargate.addChild("SymbolRingDestiny", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData DestExtras = SymbolRingDestiny.addChild("DestExtras", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0698F));

        ModelPartData DestExtras_r1 = DestExtras.addChild("DestExtras_r1", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData DestExtras_r2 = DestExtras.addChild("DestExtras_r2", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));

        ModelPartData DestExtras_r3 = DestExtras.addChild("DestExtras_r3", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5359F));

        ModelPartData DestExtras_r4 = DestExtras.addChild("DestExtras_r4", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6755F));

        ModelPartData DestExtras_r5 = DestExtras.addChild("DestExtras_r5", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8151F));

        ModelPartData DestExtras_r6 = DestExtras.addChild("DestExtras_r6", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.0718F));

        ModelPartData DestExtras_r7 = DestExtras.addChild("DestExtras_r7", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.5133F));

        ModelPartData DestExtras_r8 = DestExtras.addChild("DestExtras_r8", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.6529F));

        ModelPartData DestExtras_r9 = DestExtras.addChild("DestExtras_r9", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData DestExtras_r10 = DestExtras.addChild("DestExtras_r10", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.9322F));

        ModelPartData DestExtras_r11 = DestExtras.addChild("DestExtras_r11", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData DestExtras_r12 = DestExtras.addChild("DestExtras_r12", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.234F));

        ModelPartData DestExtras_r13 = DestExtras.addChild("DestExtras_r13", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3736F));

        ModelPartData DestExtras_r14 = DestExtras.addChild("DestExtras_r14", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1396F));

        ModelPartData DestExtras_r15 = DestExtras.addChild("DestExtras_r15", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2793F));

        ModelPartData DestExtras_r16 = DestExtras.addChild("DestExtras_r16", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1396F));

        ModelPartData DestExtras_r17 = DestExtras.addChild("DestExtras_r17", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4189F));

        ModelPartData DestExtras_r18 = DestExtras.addChild("DestExtras_r18", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));

        ModelPartData DestExtras_r19 = DestExtras.addChild("DestExtras_r19", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData DestExtras_r20 = DestExtras.addChild("DestExtras_r20", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8378F));

        ModelPartData DestExtras_r21 = DestExtras.addChild("DestExtras_r21", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData DestExtras_r22 = DestExtras.addChild("DestExtras_r22", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));

        ModelPartData DestExtras_r23 = DestExtras.addChild("DestExtras_r23", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F));

        ModelPartData DestExtras_r24 = DestExtras.addChild("DestExtras_r24", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2793F));

        ModelPartData DestExtras_r25 = DestExtras.addChild("DestExtras_r25", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.117F));

        ModelPartData DestExtras_r26 = DestExtras.addChild("DestExtras_r26", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9774F));

        ModelPartData DestExtras_r27 = DestExtras.addChild("DestExtras_r27", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8378F));

        ModelPartData DestExtras_r28 = DestExtras.addChild("DestExtras_r28", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2566F));

        ModelPartData DestExtras_r29 = DestExtras.addChild("DestExtras_r29", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5359F));

        ModelPartData DestExtras_r30 = DestExtras.addChild("DestExtras_r30", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6755F));

        ModelPartData DestExtras_r31 = DestExtras.addChild("DestExtras_r31", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8151F));

        ModelPartData DestExtras_r32 = DestExtras.addChild("DestExtras_r32", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));

        ModelPartData DestExtras_r33 = DestExtras.addChild("DestExtras_r33", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.117F));

        ModelPartData DestExtras_r34 = DestExtras.addChild("DestExtras_r34", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2566F));

        ModelPartData DestExtras_r35 = DestExtras.addChild("DestExtras_r35", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData DestExtras_r36 = DestExtras.addChild("DestExtras_r36", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9774F));

        ModelPartData DestExtras_r37 = DestExtras.addChild("DestExtras_r37", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.234F));

        ModelPartData DestExtras_r38 = DestExtras.addChild("DestExtras_r38", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.3736F));

        ModelPartData DestExtras_r39 = DestExtras.addChild("DestExtras_r39", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.5133F));

        ModelPartData DestExtras_r40 = DestExtras.addChild("DestExtras_r40", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData DestExtras_r41 = DestExtras.addChild("DestExtras_r41", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.6529F));

        ModelPartData DestExtras_r42 = DestExtras.addChild("DestExtras_r42", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData DestExtras_r43 = DestExtras.addChild("DestExtras_r43", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.9322F));

        ModelPartData DestExtras_r44 = DestExtras.addChild("DestExtras_r44", ModelPartBuilder.create().uv(60, 1).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.0718F));

        ModelPartData DestBase = SymbolRingDestiny.addChild("DestBase", ModelPartBuilder.create().uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F))
                .uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData DestBase_r1 = DestBase.addChild("DestBase_r1", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData DestBase_r2 = DestBase.addChild("DestBase_r2", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData DestBase_r3 = DestBase.addChild("DestBase_r3", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData DestBase_r4 = DestBase.addChild("DestBase_r4", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData DestBase_r5 = DestBase.addChild("DestBase_r5", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData DestBase_r6 = DestBase.addChild("DestBase_r6", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData DestBase_r7 = DestBase.addChild("DestBase_r7", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData DestBase_r8 = DestBase.addChild("DestBase_r8", ModelPartBuilder.create().uv(133, 108).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.25F))
                .uv(133, 90).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData DestBase_r9 = DestBase.addChild("DestBase_r9", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));

        ModelPartData DestBase_r10 = DestBase.addChild("DestBase_r10", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5359F));

        ModelPartData DestBase_r11 = DestBase.addChild("DestBase_r11", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6755F));

        ModelPartData DestBase_r12 = DestBase.addChild("DestBase_r12", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8151F));

        ModelPartData DestBase_r13 = DestBase.addChild("DestBase_r13", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.0718F));

        ModelPartData DestBase_r14 = DestBase.addChild("DestBase_r14", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.5133F));

        ModelPartData DestBase_r15 = DestBase.addChild("DestBase_r15", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.6529F));

        ModelPartData DestBase_r16 = DestBase.addChild("DestBase_r16", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.9322F));

        ModelPartData DestBase_r17 = DestBase.addChild("DestBase_r17", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.234F));

        ModelPartData DestBase_r18 = DestBase.addChild("DestBase_r18", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3736F));

        ModelPartData DestBase_r19 = DestBase.addChild("DestBase_r19", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1396F));

        ModelPartData DestBase_r20 = DestBase.addChild("DestBase_r20", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2793F));

        ModelPartData DestBase_r21 = DestBase.addChild("DestBase_r21", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1396F));

        ModelPartData DestBase_r22 = DestBase.addChild("DestBase_r22", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4189F));

        ModelPartData DestBase_r23 = DestBase.addChild("DestBase_r23", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));

        ModelPartData DestBase_r24 = DestBase.addChild("DestBase_r24", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8378F));

        ModelPartData DestBase_r25 = DestBase.addChild("DestBase_r25", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));

        ModelPartData DestBase_r26 = DestBase.addChild("DestBase_r26", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F));

        ModelPartData DestBase_r27 = DestBase.addChild("DestBase_r27", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2793F));

        ModelPartData DestBase_r28 = DestBase.addChild("DestBase_r28", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.117F));

        ModelPartData DestBase_r29 = DestBase.addChild("DestBase_r29", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9774F));

        ModelPartData DestBase_r30 = DestBase.addChild("DestBase_r30", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8378F));

        ModelPartData DestBase_r31 = DestBase.addChild("DestBase_r31", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2566F));

        ModelPartData DestBase_r32 = DestBase.addChild("DestBase_r32", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5359F));

        ModelPartData DestBase_r33 = DestBase.addChild("DestBase_r33", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6755F));

        ModelPartData DestBase_r34 = DestBase.addChild("DestBase_r34", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8151F));

        ModelPartData DestBase_r35 = DestBase.addChild("DestBase_r35", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));

        ModelPartData DestBase_r36 = DestBase.addChild("DestBase_r36", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.117F));

        ModelPartData DestBase_r37 = DestBase.addChild("DestBase_r37", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2566F));

        ModelPartData DestBase_r38 = DestBase.addChild("DestBase_r38", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9774F));

        ModelPartData DestBase_r39 = DestBase.addChild("DestBase_r39", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.234F));

        ModelPartData DestBase_r40 = DestBase.addChild("DestBase_r40", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.3736F));

        ModelPartData DestBase_r41 = DestBase.addChild("DestBase_r41", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.5133F));

        ModelPartData DestBase_r42 = DestBase.addChild("DestBase_r42", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.6529F));

        ModelPartData DestBase_r43 = DestBase.addChild("DestBase_r43", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.9322F));

        ModelPartData DestBase_r44 = DestBase.addChild("DestBase_r44", ModelPartBuilder.create().uv(60, 19).cuboid(-9.5F, 42.0F, -2.5F, 19.0F, 11.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.0718F));

        ModelPartData InnerRing = stargate.addChild("InnerRing", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData InnerRing_r1 = InnerRing.addChild("InnerRing_r1", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData InnerRing_r2 = InnerRing.addChild("InnerRing_r2", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.4435F));

        ModelPartData InnerRing_r3 = InnerRing.addChild("InnerRing_r3", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData InnerRing_r4 = InnerRing.addChild("InnerRing_r4", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));

        ModelPartData InnerRing_r5 = InnerRing.addChild("InnerRing_r5", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData InnerRing_r6 = InnerRing.addChild("InnerRing_r6", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));

        ModelPartData InnerRing_r7 = InnerRing.addChild("InnerRing_r7", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData InnerRing_r8 = InnerRing.addChild("InnerRing_r8", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        ModelPartData InnerRing_r9 = InnerRing.addChild("InnerRing_r9", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData InnerRing_r10 = InnerRing.addChild("InnerRing_r10", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData InnerRing_r11 = InnerRing.addChild("InnerRing_r11", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        ModelPartData InnerRing_r12 = InnerRing.addChild("InnerRing_r12", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData InnerRing_r13 = InnerRing.addChild("InnerRing_r13", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));

        ModelPartData InnerRing_r14 = InnerRing.addChild("InnerRing_r14", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData InnerRing_r15 = InnerRing.addChild("InnerRing_r15", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.4435F));

        ModelPartData InnerRing_r16 = InnerRing.addChild("InnerRing_r16", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.002F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData InnerRing_r17 = InnerRing.addChild("InnerRing_r17", ModelPartBuilder.create().uv(60, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.001F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

        ModelPartData InnerRingLayer = InnerRing.addChild("InnerRingLayer", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData InnerRingLayer_r1 = InnerRingLayer.addChild("InnerRingLayer_r1", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7925F));

        ModelPartData InnerRingLayer_r2 = InnerRingLayer.addChild("InnerRingLayer_r2", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.4435F));

        ModelPartData InnerRingLayer_r3 = InnerRingLayer.addChild("InnerRingLayer_r3", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));

        ModelPartData InnerRingLayer_r4 = InnerRingLayer.addChild("InnerRingLayer_r4", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));

        ModelPartData InnerRingLayer_r5 = InnerRingLayer.addChild("InnerRingLayer_r5", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3963F));

        ModelPartData InnerRingLayer_r6 = InnerRingLayer.addChild("InnerRingLayer_r6", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));

        ModelPartData InnerRingLayer_r7 = InnerRingLayer.addChild("InnerRingLayer_r7", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        ModelPartData InnerRingLayer_r8 = InnerRingLayer.addChild("InnerRingLayer_r8", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        ModelPartData InnerRingLayer_r9 = InnerRingLayer.addChild("InnerRingLayer_r9", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        ModelPartData InnerRingLayer_r10 = InnerRingLayer.addChild("InnerRingLayer_r10", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        ModelPartData InnerRingLayer_r11 = InnerRingLayer.addChild("InnerRingLayer_r11", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        ModelPartData InnerRingLayer_r12 = InnerRingLayer.addChild("InnerRingLayer_r12", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3963F));

        ModelPartData InnerRingLayer_r13 = InnerRingLayer.addChild("InnerRingLayer_r13", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));

        ModelPartData InnerRingLayer_r14 = InnerRingLayer.addChild("InnerRingLayer_r14", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.0944F));

        ModelPartData InnerRingLayer_r15 = InnerRingLayer.addChild("InnerRingLayer_r15", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.4435F));

        ModelPartData InnerRingLayer_r16 = InnerRingLayer.addChild("InnerRingLayer_r16", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.251F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -2.7925F));

        ModelPartData InnerRingLayer_r17 = InnerRingLayer.addChild("InnerRingLayer_r17", ModelPartBuilder.create().uv(109, 37).cuboid(-8.0F, 40.0F, -3.0F, 16.0F, 4.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));
        return TexturedModelData.of(modelData, 256, 256);
    }

    @Override
    public void setAngles(Entity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    }

    @Override
    public ModelPart getPart() {
        return stargate;
    }
}