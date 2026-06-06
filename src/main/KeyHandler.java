package main;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class KeyHandler implements KeyListener, MouseListener {
    public boolean upPressed, downPressed, leftPressed, rightPressed;
    public boolean verticalOppositePressed, horizontalOppositePressed;
    public boolean shiftPressed;
    public boolean diagonalPressed;
    public boolean leftClickPressed, rightClickPressed;
    public Point lastClickPosition;
    public boolean jPressed;
    public boolean[] numbers = new boolean[9];
    public boolean ePressed, mPressed, cPressed, iPressed;


    @Override
    public void keyTyped(KeyEvent e) {

    }

    public boolean isNumPressed() {
        for (boolean b : numbers) {
            if (b) return true;
        }
        return false;
    }

    public int getNumPressed() {
        for (int i = 0; i < numbers.length; i++) {
            if (numbers[i]) return i;
        }
        return -1;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W){
            upPressed = true;
        }
        if (code == KeyEvent.VK_A){
            leftPressed = true;
        }
        if (code == KeyEvent.VK_S){
            downPressed = true;
        }
        if (code == KeyEvent.VK_D){
            rightPressed = true;
        }
        if (code == KeyEvent.VK_J){
            jPressed = true;
        }
        if (code == KeyEvent.VK_1){
            numbers[0] = true;
        }
        if (code == KeyEvent.VK_2){
            numbers[1] = true;
        }
        if (code == KeyEvent.VK_3){
            numbers[2] = true;
        }
        if (code == KeyEvent.VK_4){
            numbers[3] = true;
        }
        if (code == KeyEvent.VK_5) {
            numbers[4] = true;
        }
        if (code == KeyEvent.VK_6){
            numbers[5] = true;
        }
        if (code == KeyEvent.VK_7){
            numbers[6] = true;
        }
        if (code == KeyEvent.VK_8){
            numbers[7] = true;
        }
        if (code == KeyEvent.VK_9){
            numbers[8] = true;
        }

        if (code == KeyEvent.VK_SHIFT) shiftPressed = true;

        if (code == KeyEvent.VK_E) ePressed = true;
        if (code == KeyEvent.VK_C){
            cPressed = true;
        }
        if (code == KeyEvent.VK_I){
            iPressed = true;
        }
        if (code == KeyEvent.VK_M){
            mPressed = true;
        }

    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W){
            upPressed = false;
        }
        if (code == KeyEvent.VK_A){
            leftPressed = false;
        }
        if (code == KeyEvent.VK_S){
            downPressed = false;
        }
        if (code == KeyEvent.VK_D){
            rightPressed = false;
        }
        if (code == KeyEvent.VK_J){
            jPressed = false;
        }
        if (code == KeyEvent.VK_1){
            numbers[0] = false;
        }
        if (code == KeyEvent.VK_2){
            numbers[1] = false;
        }
        if (code == KeyEvent.VK_3){
            numbers[2] = false;
        }
        if (code == KeyEvent.VK_4){
            numbers[3] = false;
        }
        if (code == KeyEvent.VK_5) {
            numbers[4] = false;
        }
        if (code == KeyEvent.VK_6){
            numbers[5] = false;
        }
        if (code == KeyEvent.VK_7){
            numbers[6] = false;
        }
        if (code == KeyEvent.VK_8){
            numbers[7] = false;
        }
        if (code == KeyEvent.VK_9){
            numbers[8] = false;
        }
        if (code == KeyEvent.VK_SHIFT) shiftPressed = false;
        if (code == KeyEvent.VK_E) ePressed = false;
        if (code == KeyEvent.VK_C){
            cPressed = false;
        }
        if (code == KeyEvent.VK_I){
            iPressed = false;
        }
        if (code == KeyEvent.VK_M){
            mPressed = false;
        }


    }


    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            leftClickPressed = true;
        }
        if (e.getButton() == MouseEvent.BUTTON3) {
            rightClickPressed = true;
        }

        lastClickPosition = e.getPoint();

    }



    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            leftClickPressed = false;
        }
        if (e.getButton() == MouseEvent.BUTTON3) {
            rightClickPressed = false;
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

}
