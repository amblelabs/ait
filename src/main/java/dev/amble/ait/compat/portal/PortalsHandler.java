package dev.amble.ait.compat.portal;

import java.util.List;

import dev.amble.ait.AITMod;
import dev.amble.ait.api.tardis.KeyedTardisComponent;
import dev.amble.ait.api.tardis.TardisEvents;
import dev.amble.ait.compat.svc.VoiceLink;
import dev.amble.ait.core.AITDimensions;
import dev.amble.ait.core.tardis.ServerTardis;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;
import dev.amble.ait.core.util.EntityRef;
import dev.amble.ait.core.util.WorldUtil;
import dev.amble.ait.data.schema.door.DoorSchema;
import dev.amble.ait.data.schema.exterior.ExteriorVariantSchema;
import dev.amble.ait.registry.impl.TardisComponentRegistry;
import dev.amble.lib.data.CachedDirectedGlobalPos;
import dev.amble.lib.data.DirectedBlockPos;
import dev.amble.lib.data.DirectedGlobalPos;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.jetbrains.annotations.Nullable;
import qouteall.imm_ptl.core.api.PortalAPI;
import qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.portal.PortalManipulation;
import qouteall.imm_ptl.core.render.PortalEntityRenderer;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;
import qouteall.q_misc_util.MiscNetworking;
import qouteall.q_misc_util.my_util.DQuaternion;
import qouteall.q_misc_util.my_util.Plane;

import net.minecraft.network.listener.ClientCommonPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.math.Vec3d;

public class PortalsHandler extends KeyedTardisComponent {

    public static final IdLike ID = new AbstractId<>("PORTALS", PortalsHandler::new, PortalsHandler.class);

    @Nullable private EntityRef<TardisPortal> interiorRef;

    @Nullable private EntityRef<TardisPortal> exteriorRef;

    public PortalsHandler() {
        super(ID);
    }

    public static void init() {
        Registry.register(Registries.ENTITY_TYPE, AITMod.id("ip_portal"), TardisPortal.ENTITY_TYPE);

        if (!AITMod.CONFIG.allowPortalsBoti) return;

        TardisComponentRegistry.getInstance().register(ID);

        PortalsAPI.VOICE_LINKS = () -> {
            List<TardisPortal> open;

            synchronized (TardisPortal.OPEN) {
                open = List.copyOf(TardisPortal.OPEN);
            }

            return open.stream()
                    .filter(portal -> !portal.isRemoved())
                    .map(portal -> VoiceLink.portal(portal.getWorld().getRegistryKey(), portal.getOriginPos(),
                            portal.getDestDim(), portal::transformPoint))
                    .toList();
        };

        // TODO: re-use the same two portal entities
        //  for exterior changing this could be achieved by moving the portals & changing their size
        //  for opening and closing doors, portals' rendering can be turned off

        TardisEvents.DOOR_OPEN.register((tdis) -> {
            PortalsHandler handler = tdis.handler(ID);
            handler.generatePortals();
        });

        TardisEvents.REAL_DOOR_CLOSE.register((tdis) -> {
            PortalsHandler handler = tdis.handler(ID);
            handler.closePortals();
        });

        TardisEvents.LANDED.register((tdis) -> {
            PortalsHandler handler = tdis.handler(ID);

            if (tdis.door().isOpen()) handler.generatePortals();
            else handler.closePortals();
        });

        TardisEvents.START_FALLING.register((tdis) -> {
            PortalsHandler handler = tdis.handler(ID);
            handler.removePortals();
        });

        TardisEvents.TOGGLE_SIEGE.register((tdis, active) -> {
            PortalsHandler handler = tdis.handler(ID);

            if (!tdis.door().isOpen()) handler.closePortals();
        });

        TardisEvents.ENTER_FLIGHT.register((tdis) -> {
            PortalsHandler handler = tdis.handler(ID);
            handler.removePortals();
        });

        TardisEvents.DOOR_MOVE.register((tdis, newPos, oldPos) -> {
            PortalsHandler handler = tdis.handler(ID);
            handler.removePortals();

            if (tdis.door().isOpen()) handler.generatePortals();
            else handler.closePortals();
        });

        TardisEvents.EXTERIOR_CHANGE.register((tdis) -> {
            PortalsHandler handler = tdis.handler(ID);
            handler.removePortals();

            if (tdis.door().isOpen()) handler.generatePortals();
            else handler.closePortals();
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Packet<ClientCommonPacketListener> dimSyncPacket = MiscNetworking.DimIdSyncPacket.createPacket(server);
            handler.sendPacket(dimSyncPacket);
        });

        PortalVisualizerUtil.init();
    }

    @Environment(EnvType.CLIENT)
    public static void clientInit() {
        // TODO: make it so doors don't render twice.
        //  > maybe we should just cancel door rendering when there's BOTI present?
        //  > ...idk, need to discuss this - Theo

        PortalVisualizerUtil.clientInit();
        PortalsAPI.RENDERING_PORTAL = PortalRendering::isRendering;
        PortalsAPI.CLIP_PLANE = PortalsHandler::activeClipPlane;

        if (TardisPortal.ENTITY_TYPE != null)
            EntityRendererRegistry.register(TardisPortal.ENTITY_TYPE, PortalEntityRenderer::new);
    }

    @Environment(EnvType.CLIENT)
    private static double[] activeClipPlane() {
        if (!PortalRendering.isRendering())
            return null;

        Plane plane = PortalRendering.getActiveClippingPlane();

        if (plane == null)
            return null;

        Vec3d pos = plane.pos();
        Vec3d normal = plane.normal();

        return new double[]{pos.x, pos.y, pos.z, normal.x, normal.y, normal.z};
    }

    public TardisPortal getInterior() {
        if (this.interiorRef != null) {
            if (!this.interiorRef.hasWorld() && tardis instanceof ServerTardis serverTardis) {
                ServerWorld interiorWorld = serverTardis.world();
                this.interiorRef.setWorld(interiorWorld);
            }

            return this.interiorRef.get();
        }

        return null;
    }

    public TardisPortal getExterior() {
        if (this.exteriorRef != null) {
            if (!this.exteriorRef.hasWorld() && tardis instanceof ServerTardis) {
                ServerWorld exteriorWorld = tardis.travel().position().getWorld();
                this.exteriorRef.setWorld(exteriorWorld);
            }

            return this.exteriorRef.get();
        }

        return null;
    }

    public @Nullable EntityRef<TardisPortal> getExteriorRef() {
        return exteriorRef;
    }

    public @Nullable EntityRef<TardisPortal> getInteriorRef() {
        return interiorRef;
    }

    private void generatePortals() {
        CachedDirectedGlobalPos exteriorPos = this.tardis().travel().position();

        DirectedBlockPos tempPos = this.tardis().getDesktop().getDoorPos();
        CachedDirectedGlobalPos interiorPos = CachedDirectedGlobalPos.create(tardis().asServer().world(), tempPos.getPos(), tempPos.getRotation());

        removePortals();

        if (!tardis.getExterior().getVariant().hasPortals()) return;

        this.exteriorRef = new EntityRef<>(exteriorPos.getWorld(), createExteriorPortal());
        this.interiorRef = new EntityRef<>(interiorPos.getWorld(), createInteriorPortal(true));
    }

    private void closePortals() {
        removePortals();

        if (!tardis.travel().isLanded() || tardis.siege().isActive() || !tardis.getExterior().getVariant().hasPortals()) return;

        this.interiorRef = new EntityRef<>(tardis.asServer().world(), createInteriorPortal(false));
    }

    private TardisPortal createExteriorPortal() {
        DirectedBlockPos doorPos = tardis.getDesktop().getDoorPos();
        CachedDirectedGlobalPos exteriorPos = tardis.travel().getState() == TravelHandlerBase.State.LANDED
                ? tardis.travel().position() : tardis.travel().getProgress();

        ExteriorVariantSchema variant = tardis.getExterior().getVariant();
        double portalHeight = variant.portalHeight();

        Vec3d doorAdjust = adjustInteriorPos(variant.door(), doorPos, portalHeight).add(tardis.getDesktop().getDoorShift());
        Vec3d exteriorAdjust = adjustExteriorPos(variant, exteriorPos, portalHeight);

        TardisPortal portal = new TardisPortal(tardis, tardis.travel().getState() == TravelHandlerBase.State.FLIGHT ? WorldUtil.getTimeVortex() : exteriorPos.getWorld());

        portal.setOrientationAndSize(
                new Vec3d(1, 0, 0), // axisW
                new Vec3d(0, 1, 0), // axisH
                variant.portalWidth(), // width
                portalHeight // height
        );

        DQuaternion quat = DQuaternion.rotationByDegrees(new Vec3d(0, -1, 0), 180 + RotationPropertyHelper.toDegrees(exteriorPos.getRotation()));
        DQuaternion doorQuat = DQuaternion.rotationByDegrees(new Vec3d(0, -1, 0), RotationPropertyHelper.toDegrees(doorPos.getRotation()));

        PortalAPI.setPortalOrientationQuaternion(portal, quat);
        portal.setOtherSideOrientation(doorQuat);

        portal.setOriginPos(exteriorAdjust);

        portal.setDestinationDimension(tardis.asServer().world().getRegistryKey());
        portal.setDestination(doorAdjust);

        //portal.renderingMergable = true;
        portal.setInteractable(false);
        portal.getWorld().spawnEntity(portal);
        updateLoading(portal);

        return portal;
    }

    private TardisPortal createInteriorPortal(boolean open) {
        DirectedBlockPos doorPos = tardis.getDesktop().getDoorPos();
        CachedDirectedGlobalPos exteriorPos = tardis.travel().getState() == TravelHandlerBase.State.LANDED
                ? tardis.travel().position() : tardis.travel().getProgress();

        ExteriorVariantSchema variant = tardis.getExterior().getVariant();
        double portalHeight = variant.portalHeight();

        Vec3d doorAdjust = adjustInteriorPos(variant.door(), doorPos, portalHeight).add(tardis.getDesktop().getDoorShift());
        Vec3d exteriorAdjust = adjustExteriorPos(variant, exteriorPos, portalHeight);

        TardisPortal portal = new TardisPortal(tardis, tardis.asServer().world());

        portal.setOrientationAndSize(
                new Vec3d(1, 0, 0), // axisW
                new Vec3d(0, 1, 0), // axisH
                variant.portalWidth(), // width
                portalHeight // height
        );

        DQuaternion quat = DQuaternion.rotationByDegrees(new Vec3d(0, -1, 0), RotationPropertyHelper.toDegrees(doorPos.getRotation()));
        DQuaternion extQuat = DQuaternion.rotationByDegrees(new Vec3d(0, -1, 0), 180 + RotationPropertyHelper.toDegrees(exteriorPos.getRotation()));

        PortalAPI.setPortalOrientationQuaternion(portal, quat);
        portal.setOtherSideOrientation(extQuat);

        portal.setOriginPos(doorAdjust);

        portal.setDestinationDimension(tardis.travel().getState() == TravelHandlerBase.State.FLIGHT ? AITDimensions.TIME_VORTEX_WORLD : exteriorPos.getWorld().getRegistryKey());
        portal.setDestination(exteriorAdjust);

        //portal.renderingMergable = true;w
        // closed door = invisible + no tp, ip won't let you interact through it anyway
        portal.setInteractable(AITMod.CONFIG.allowPortalsInteraction);
        portal.setCrossPortalCollisionEnabled(false);
        portal.setIsVisible(open);
        portal.setTeleportable(open);
        portal.getWorld().spawnEntity(portal);
        updateLoading(portal);

        return portal;
    }

    private static Vec3d adjustExteriorPos(ExteriorVariantSchema exterior, DirectedGlobalPos directed, double portalHeight) {
        return adjustPortalPos(exterior.getPortalPosition(directed.getPos().toCenterPos(), directed.getRotationDegrees()), portalHeight);
    }

    private static Vec3d adjustInteriorPos(DoorSchema door, DirectedBlockPos directed, double portalHeight) {
        return adjustPortalPos(door.getPortalPosition(directed.getPos().toCenterPos(),
                RotationPropertyHelper.toDegrees(directed.getRotation())
        ), portalHeight);
    }

    private static Vec3d adjustPortalPos(Vec3d vec, double portalHeight) {
        return vec.add(0, -0.5f + portalHeight / 2f, 0);
    }

    private void removePortals() {
        removePortal(this.getInterior());
        this.interiorRef = null;

        removePortal(this.getExterior());
        this.exteriorRef = null;
    }

    private static void updateLoading(Portal portal) {
        for (ServerPlayerEntity player : PlayerLookup.tracking(portal))
            ImmPtlChunkTracking.getPlayerInfo(player).shouldUpdateImmediately = true;
    }

    private static void removePortal(Portal portal) {
        if (portal == null)
            return;

        PortalManipulation.removeConnectedPortals(portal, (p) -> {});
        portal.discard();
    }
}
