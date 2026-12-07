package dev.amble.ait.client;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.devteam.DevTeam;
import dev.amble.verification.BetaVerification;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class AITVerification extends BetaVerification {

    public static final Text TEXT_PLAY = Text.translatable("text.ait.beta.play");
    public static final Text TEXT_TOOLTIP = Text.translatable("text.ait.beta.play.tooltip");
    public static final Text TEXT_BROWSER = Text.translatable("text.ait.beta.play.browser");

    public static final AITVerification INSTANCE = new AITVerification();

    private String branch;

    private AITVerification() {
        super(AITMod.class, AITMod.MOD_ID);
    }

    public String getBranch() {
        return branch;
    }

    @Override
    protected BuildType getBuildTypeForBranch(String branch) {
        int idx = branch.lastIndexOf('-');
        this.branch = idx != -1 ? branch.substring(0, idx) : branch;
        return super.getBuildTypeForBranch(branch);
    }

    @Override
    public boolean isLocked() {
        return !DevTeam.isDev(MinecraftClient.getInstance().getSession().getProfile().getId()) && super.isLocked();
    }
}
