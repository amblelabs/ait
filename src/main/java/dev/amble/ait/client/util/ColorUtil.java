package dev.amble.ait.client.util;

import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;

public class ColorUtil {
    public static final int DEFAULT = packColor(1,1,1,1);
    public static final int BLACK = packColor(0,0,0);

    public static int packColor(float r, float g, float b) {
        return packColor(r, g, b, 1);
    }

    public static int packColor(float red, float green, float blue, float alpha) {
        return ColorHelper.Argb.getArgb(
                (int) (MathHelper.clamp(alpha, 0f, 1f) * 255),
                (int) (MathHelper.clamp(red, 0f, 1f) * 255),
                (int) (MathHelper.clamp(green, 0f, 1f) * 255),
                (int) (MathHelper.clamp(blue, 0f, 1f) * 255));
    }
}
