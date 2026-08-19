package HUD.main_menu;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Button extends Component {

    public String name;
    public Color backgroundColor;

    public Button(Components type, Rectangle rectangle) {
        super(rectangle);
        this.name = type.name;
        this.backgroundColor = type.backgroundColor;

    }
    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(rect.width+9, rect.height+9, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(6, 6, rect.width, rect.height, 16, 16);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(3,3, rect.width, rect.height, 16, 16);
        g2.setColor(Color.BLACK);
        g2.drawRoundRect(3, 3, rect.width, rect.height, 16, 16);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        int stringX = rect.width/2 - fm.stringWidth(name)/2;

        g2.drawString(name, stringX, rect.height-17);
        g2.dispose();
        this.image = raw;
    }

    public void click(Point mouseClick) {

    }

}
