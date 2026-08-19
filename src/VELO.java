public class VELO {

    public static void main(String[] args) {
        double speed = 25;
        int t = 0;
        double dist = 0;
        while (speed > 2) {
            if (speed < 4) {
                speed *= 0.60;
            } else if (speed < 6) {
                speed *= 0.7;
            } else if (speed < 8) {
                speed *= 0.8;
            } else if (speed < 10) {
                speed *= 0.8;
            } else {
                speed *= 0.99;
            }
            t++;
            dist += speed;
            System.out.println(speed + " | dist " + dist + " | t " + t);
        }
    }

}
