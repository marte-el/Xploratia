package world.wldgen;

import util.Vector2;

import java.lang.Math;
    /*
    * Regions de 8 x 8 tiles
    * Regions de 4 vèrtex (corners)
    */

    /*
    * Errors:
    * 1. No usa Math.floor();
    * 2. Tipus de variables mal declares
    * */

public class PerlinNoise {

    public int regionSize;
    long seed;

    public PerlinNoise(int regionSize, long seed) {
        this.regionSize = regionSize;
        this.seed = seed;
    }


    private Vector2 randomGradient(int ix, int iy) {
        int w = 32; // int size
        int s = w / 2;

        int a = ix;
        int b = iy;

        a *= (int)(3284157443L ^ seed);
        b ^= (a << s) | (a >>> (w - s));
        b *= (int)(1911520717L ^ seed);
        a ^= (b << s) | (b >>> (w - s));
        a *= (int)(2048419325L ^ seed);

        float random = (float)(a * (Math.PI/ Integer.MAX_VALUE));

        float x = (float) Math.cos(random);
        float y = (float) Math.sin(random);

        return new Vector2(x, y, random);

    }

    private static float fade(float t) {
        // 6x^5 - 15x^4 + 10x*3
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private static float linearInterpolation(float a, float b, float t) {
        // Linear interpolation func.
        return (1-t)*a + t*b;
    }

    public float noise(int tileX, int tileY) {
        int bottomLeftX = Math.floorDiv(tileX, regionSize);
        int bottomLeftY = Math.floorDiv(tileY, regionSize);

        Vector2 bottomLeft = randomGradient(bottomLeftX, bottomLeftY);
        Vector2 bottomRight = randomGradient(bottomLeftX + 1, bottomLeftY);
        Vector2 topLeft = randomGradient(bottomLeftX, bottomLeftY + 1);
        Vector2 topRight = randomGradient(bottomLeftX + 1, bottomLeftY + 1);

        float tileXfl = Math.floorMod(tileX, regionSize) / (float) regionSize;
        float tileYfl = Math.floorMod(tileY, regionSize) / (float) regionSize;

        float dotXBL = tileXfl * bottomLeft.x;
        float dotYBL = tileYfl * bottomLeft.y;
        float dotBL = dotXBL + dotYBL;

        float dotXBR = (tileXfl-1) * bottomRight.x;
        float dotYBR = tileYfl * bottomRight.y;
        float dotBR = dotXBR + dotYBR;

        float dotXTL = tileXfl * topLeft.x;
        float dotYTL = (tileYfl-1) * topLeft.y;
        float dotTL = dotXTL + dotYTL;

        float dotXTR = (tileXfl-1) * topRight.x;
        float dotYTR = (tileYfl-1) * topRight.y;
        float dotTR = dotXTR + dotYTR;

        float u = fade(tileXfl);
        float v = fade(tileYfl);

        float ix0 = linearInterpolation(dotBL, dotBR, u);
        float ix1 = linearInterpolation(dotTL, dotTR, u);

        return linearInterpolation(ix0, ix1, v);

    }


}
