package world.wldgen;

import java.util.Random;
@Deprecated
public class OpenSimplexNoise {
    private static final double STRETCH_CONSTANT = -1.0 / 6;  // (1/√3-1)/2
    private static final double SQUISH_CONSTANT = 1.0 / 3;    // (√3-1)/2

    private final short[] perm;

    public OpenSimplexNoise(long seed) {
        perm = new short[256];
        short[] source = new short[256];
        for (short i = 0; i < 256; i++) source[i] = i;

        Random random = new Random(seed);
        for (int i = 255; i >= 0; i--) {
            int r = random.nextInt(i + 1);
            perm[i] = source[r];
            source[r] = source[i];
        }
    }

    public double eval(double x, double y) {
        double stretchOffset = (x + y) * STRETCH_CONSTANT;
        double xs = x + stretchOffset;
        double ys = y + stretchOffset;

        int xsb = fastFloor(xs);
        int ysb = fastFloor(ys);

        double squishOffset = (xsb + ysb) * SQUISH_CONSTANT;
        double dx0 = x - (xsb + squishOffset);
        double dy0 = y - (ysb + squishOffset);

        double value = 0;

        double dx1 = dx0 - 1 - SQUISH_CONSTANT;
        double dy1 = dy0 - 0 - SQUISH_CONSTANT;
        double attn1 = 2 - dx1 * dx1 - dy1 * dy1;
        if (attn1 > 0) {
            attn1 *= attn1;
            value += attn1 * attn1 * extrapolate(xsb + 1, ysb, dx1, dy1);
        }

        double dx2 = dx0 - 0 - SQUISH_CONSTANT;
        double dy2 = dy0 - 1 - SQUISH_CONSTANT;
        double attn2 = 2 - dx2 * dx2 - dy2 * dy2;
        if (attn2 > 0) {
            attn2 *= attn2;
            value += attn2 * attn2 * extrapolate(xsb, ysb + 1, dx2, dy2);
        }

        double attn0 = 2 - dx0 * dx0 - dy0 * dy0;
        if (attn0 > 0) {
            attn0 *= attn0;
            value += attn0 * attn0 * extrapolate(xsb, ysb, dx0, dy0);
        }

        return value / 47;
    }

    private double extrapolate(int xsb, int ysb, double dx, double dy) {
        int index = perm[(perm[xsb & 0xFF] + ysb) & 0xFF] & 0x0E;
        double xGrad = gradients2D[index];
        double yGrad = gradients2D[index + 1];
        return xGrad * dx + yGrad * dy;
    }

    private static int fastFloor(double x) {
        int xi = (int)x;
        return x < xi ? xi - 1 : xi;
    }

    private static final double[] gradients2D = {
            5,  2,  2,  5,
            -5,  2, -2,  5,
            5, -2,  2, -5,
            -5, -2, -2, -5,
    };
}

