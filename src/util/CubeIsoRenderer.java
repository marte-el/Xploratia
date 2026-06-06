package util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class CubeIsoRenderer {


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

        drawImageAsParallelogram(g, topImg, topX, topY);
        drawImageAsParallelogram(g, leftImg, leftX, leftY);
        drawImageAsParallelogram(g, rightImg, rightX, rightY);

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
