package util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class CubeIsoRenderer {


    public static void main(String[] args) throws IOException {
        BufferedImage raw = loadResourceImage("/tiles/bricks.png");

        BufferedImage result = new BufferedImage(256, 256, Transparency.TRANSLUCENT);
        result.createGraphics().drawImage(raw, 0, 0, 256, 256, null);


        ImageIO.write(renderSimCube(256, "/tiles/bricks.png"), "png", new File("tdr_bricks_2.png"));
    }

    public static BufferedImage renderTopBottomCube(int size, String imagePathTop, String imagePathSide) {
        return renderCube(size, imagePathTop, imagePathSide, imagePathSide);
    }

    public static BufferedImage renderSimCube(int size, String imagePath) {
        return renderCube(size, imagePath, imagePath, imagePath);
    }

    public static BufferedImage renderCube(int size, String imagePathTop, String imagePathLeft, String imagePathRight) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        BufferedImage topImg = loadResourceImage(imagePathTop);
        BufferedImage leftImg = loadResourceImage(imagePathLeft);
        BufferedImage rightImg = loadResourceImage(imagePathRight);

        int cx = size / 2;
        int cy = size / 2;

        int faceW = 128; // width "isometric" base
        int faceH = 128; // height "isometric" base

        // p0 = top left corner, p1 = top right corner, p2 = bottom right corner, p3 = bottom left corner
        int[] topX = {cx, cx + faceW, cx, cx - faceW};
        int[] topY = {cy - faceH, cy - faceH/2, cy, cy - faceH/2};

        int[] leftX = {cx - faceW, cx, cx, cx - faceW};
        int[] leftY = {cy - faceH/2,   cy, cy + faceH, cy + faceH/2};

        int[] rightX = {cx, cx + faceW, cx + faceW, cx};
        int[] rightY = {cy, cy - faceH/2, cy + faceH/2, cy + faceH};

        int[][] topD = dilate(topX, topY, cx, cy, 0.8);
        int[][] leftD = dilate(leftX, leftY, cx, cy, 0.8);
        int[][] rightD = dilate(rightX, rightY, cx, cy, 0.8);

        drawImageAsParallelogram(g, topImg, topD[0], topD[1]);
        drawImageAsParallelogram(g, leftImg, leftD[0], leftD[1]);
        drawImageAsParallelogram(g, rightImg, rightD[0], rightD[1]);

        g.dispose();
        return img;
    }

    // Loads and validates resource, throws exception if not found
    private static BufferedImage loadResourceImage(String resourcePath) {
        InputStream is = CubeIsoRenderer.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalArgumentException("Resource not found in classpath: " + resourcePath);
        }
        try {
            return ImageIO.read(is);
        } catch (Exception e) {
            System.out.println("Can't find image: " + resourcePath);
        }
        return null;
    }
    private static int[][] dilate(int[] px, int[] py, int cx, int cy, double amount) {
        int[] nx = new int[4];
        int[] ny = new int[4];
        for (int i = 0; i < 4; i++) {
            double dx = px[i] - cx;
            double dy = py[i] - cy;
            double len = Math.sqrt(dx*dx + dy*dy);
            if (len == 0) { nx[i] = px[i]; ny[i] = py[i]; continue; }
            nx[i] = (int) Math.round(px[i] + dx / len * amount);
            ny[i] = (int) Math.round(py[i] + dy / len * amount);
        }
        return new int[][]{nx, ny};
    }

    @SuppressWarnings("UnnecessaryLocalVariable")
    private static void drawImageAsParallelogram(Graphics2D g, BufferedImage img, int[] px, int[] py) {
        if (px.length != 4 || py.length != 4) throw new IllegalArgumentException("Require 4 points");

        double x0 = px[0], y0 = py[0]; // p0
        double x1 = px[1], y1 = py[1]; // p1
        double x3 = px[3], y3 = py[3]; // p3

        double W = img.getWidth();
        double H = img.getHeight();

        // To find a,b,c,d,e,f:
        // x' = a*x + b*y + c
        // y' = d*x + e*y + f
        // conditions:
        // (0,0) -> (x0,y0)             => c = x0, f = y0
        // (W,0) -> (x1,y1)             => a*W + c = x1  => a = (x1 - c)/W
        // (0,H) -> (x3,y3)             => b*H + c = x3  => b = (x3 - c)/H
        // For y: d*W + f = y1  => d = (y1 - f)/W
        //         e*H + f = y3  => e = (y3 - f)/H

        double c = x0;
        double f = y0;
        double a = (x1 - c) / W;
        double d = (y1 - f) / W;
        double b = (x3 - c) / H;
        double e = (y3 - f) / H;

        AffineTransform at = new AffineTransform(a, d, b, e, c, f);

        // Cut for not drawing out
        Polygon poly = new Polygon(px, py, 4);
        Shape oldClip = g.getClip();
        g.setClip(poly);

        g.drawImage(img, at, null);

        g.setClip(oldClip);
    }
}
