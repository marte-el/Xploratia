package HUD.main_menu;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class Component {

    public Rectangle rect;
    public Rectangle imageRect;
    public Point relativeRectPos;
    public BufferedImage image;

    public Component(Rectangle rect) {
        this.rect = rect;
    }

    public abstract void setImage();
    public void setBounds(int x, int y, int w, int h) {
        if (imageRect == null) imageRect = new Rectangle();
        imageRect.setBounds(x, y, w, h);
        rect = imageRect;
        relativeRectPos = new Point(0,0);
    }
    public void setBounds(int x1, int y1, int w1, int h1, int x2, int y2, int w2, int h2) {
        if (imageRect == null) imageRect = new Rectangle();
        imageRect.setBounds(x1, y1, w1, h1);
        if (rect == null) rect = new Rectangle();
        rect.setBounds(x2, y2, w2, h2);
        relativeRectPos = new Point(x2-x1,y2-y1);
    }
    public BufferedImage getImage() {
        return image;
    }


}
