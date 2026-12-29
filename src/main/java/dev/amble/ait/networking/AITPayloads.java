package dev.amble.ait.networking;

import dev.amble.ait.networking.payloads.*;
import dev.amble.ait.networking.payloads.ChangeSonicPayload;
import dev.amble.ait.networking.payloads.compat.*;
import dev.amble.ait.networking.payloads.gun.ShootGunPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class AITPayloads {

    public static void register() {
        registerC2S();
        registerS2C();
    }

    private static void registerC2S() {
        PayloadTypeRegistry.playC2S().register(ChangeExteriorPayload.ID, ChangeExteriorPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ChangeDesktopPayload.ID, ChangeDesktopPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LandingCodePayload.ID, LandingCodePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DisassembleMachinePayload.ID, DisassembleMachinePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DisassemblePartPayload.ID, DisassemblePartPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleProjectorPayload.ID, ToggleProjectorPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ProjectorSelectionPayload.ID, ProjectorSelectionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ProjectorAnglesPayload.ID, ProjectorAnglesPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CacheConsolePayload.ID, CacheConsolePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SnapPayload.ID, SnapPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(FlyingSpeedPayload.ID, FlyingSpeedPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleAntigravsPayload.ID, ToggleAntigravsPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PhasePayload.ID, PhasePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CommsRequestPayload.ID, CommsRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CommsClosePayload.ID, CommsClosePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CommsActionPayload.ID, CommsActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CommsDialPayload.ID, CommsDialPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AttachPartPayload.ID, AttachPartPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(UnattachPartPayload.ID, UnattachPartPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RequestSearchPayload.ID, RequestSearchPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ChangeSonicPayload.ID, ChangeSonicPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SetHumPayload.ID, SetHumPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RequestLandingPadPayload.ID, RequestLandingPadPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VortexPayload.ID, VortexPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LandingPayload.ID, LandingPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(FlightSoundPayload.ID, FlightSoundPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ShouldReceiveCallsPayload.ID, ShouldReceiveCallsPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SetAnimationPayload.ID, SetAnimationPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(HostileAlarmsPayload.ID, HostileAlarmsPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(P19LoyaltyPayload.ID, P19LoyaltyPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SetLandingCodePayload.ID, SetLandingCodePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(BroadcastPayload.ID, BroadcastPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CallTracingPayload.ID, CallTracingPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CloseVisualizerPayload.ID, CloseVisualizerPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SyncGravityPayload.ID, SyncGravityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ShootGunPayload.ID, ShootGunPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(BOTIChunkRequestC2SPacket.ID, BOTIChunkRequestC2SPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(DialPhonePayload.ID, DialPhonePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RemoveRecentPayload.ID, RemoveRecentPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LeaveBehindPayload.ID, LeaveBehindPayload.CODEC);
    }

    private static void registerS2C() {
        PayloadTypeRegistry.playS2C().register(OpenTardisScreenPayload.ID, OpenTardisScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenConsoleScreenPayload.ID, OpenConsoleScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenProjectorScreenPayload.ID, OpenProjectorScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(DoorTransitionPayload.ID, DoorTransitionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SendTardisPayload.ID, SendTardisPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SendComponentPayload.ID, SendComponentPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BlockbenchSyncPayload.ID, BlockbenchSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AnimationProgressPayload.ID, AnimationProgressPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CommsStatePayload.ID, CommsStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TardisImpactPayload.ID, TardisImpactPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ProfileClientPayload.ID, ProfileClientPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenAstralMapPayload.ID, OpenAstralMapPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SendBulkTardisPayload.ID, SendBulkTardisPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RemoveTardisPayload.ID, RemoveTardisPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenScreenPayload.ID, OpenScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SendHumPayload.ID, SendHumPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncLandingPadPayload.ID, SyncLandingPadPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGenTypePayload.ID, SyncGenTypePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGenVariantPayload.ID, SyncGenVariantPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CancelDematSoundPayload.ID, CancelDematSoundPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenVisualizerPayload.ID, OpenVisualizerPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AnimationUpdatePayload.ID, AnimationUpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BOTIDataS2CPacket.ID, BOTIDataS2CPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(BOTISyncS2CPacket.ID, BOTISyncS2CPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(CopyNumberPayload.ID, CopyNumberPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenDialPayload.ID, OpenDialPayload.CODEC);
    }
}