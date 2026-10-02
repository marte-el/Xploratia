package main;

import Options.KeyBinds;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class KeyHandler implements KeyListener, MouseListener {
    public boolean walkForward, walkBackward, walkLeft, walkRight;
    public boolean verticalOppositePressed, horizontalOppositePressed;
    public boolean shiftPressed;
    public boolean diagonalPressed;
    public boolean leftClickPressed, rightClickPressed;
    public Point lastClickPosition;
    public boolean saveWorld;
    public boolean[] hotbarNumbers = new boolean[9];
    public boolean inventoryToggle, mPressed, cPressed, iPressed;
    public boolean escapePressed;
    public boolean dropPressed;


    @Override
    public void keyTyped(KeyEvent e) {

    }

    public boolean isNumPressed() {
        for (boolean b : hotbarNumbers) {
            if (b) return true;
        }
        return false;
    }

    public int getNumPressed() {
        for (int i = 0; i < hotbarNumbers.length; i++) {
            if (hotbarNumbers[i]) return i;
        }
        return -1;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyBinds.WALK_FORWARD.getCode()){
            walkForward = true;
        }
        if (code == KeyBinds.WALK_LEFT.getCode()){
            walkLeft = true;
        }
        if (code == KeyBinds.WALK_BACKWARD.getCode()){
            walkBackward = true;
        }
        if (code == KeyBinds.WALK_RIGHT.getCode()){
            walkRight = true;
        }
        if (code == KeyBinds.SAVE_WORLD.getCode()){
            saveWorld = true;
        }
        if (code == KeyBinds.FIRST_HOTBAR_SLOT.getCode()){
            hotbarNumbers[0] = true;
        }
        if (code == KeyBinds.SECOND_HOTBAR_SLOT.getCode()){
            hotbarNumbers[1] = true;
        }
        if (code == KeyBinds.THIRD_HOTBAR_SLOT.getCode()){
            hotbarNumbers[2] = true;
        }
        if (code == KeyBinds.FOURTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[3] = true;
        }
        if (code == KeyBinds.FIFTH_HOTBAR_SLOT.getCode()) {
            hotbarNumbers[4] = true;
        }
        if (code == KeyBinds.SIXTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[5] = true;
        }
        if (code == KeyBinds.SEVENTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[6] = true;
        }
        if (code == KeyBinds.EIGHTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[7] = true;
        }
        if (code == KeyBinds.NINTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[8] = true;
        }

        if (code == KeyEvent.VK_SHIFT) shiftPressed = true;

        if (code == KeyBinds.OPEN_INVENTORY.getCode()) inventoryToggle = true;
        if (code == KeyEvent.VK_C){
            cPressed = true;
        }
        if (code == KeyEvent.VK_I){
            iPressed = true;
        }
        if (code == KeyEvent.VK_M){
            mPressed = true;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            escapePressed = true;
        }
        if (code == KeyBinds.DROP.getCode()) {
            dropPressed = true;
        }

    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyBinds.WALK_FORWARD.getCode()){
            walkForward = false;
        }
        if (code == KeyBinds.WALK_LEFT.getCode()){
            walkLeft = false;
        }
        if (code == KeyBinds.WALK_BACKWARD.getCode()){
            walkBackward = false;
        }
        if (code == KeyBinds.WALK_RIGHT.getCode()){
            walkRight = false;
        }
        if (code == KeyBinds.SAVE_WORLD.getCode()){
            saveWorld = false;
        }
        if (code == KeyBinds.FIRST_HOTBAR_SLOT.getCode()){
            hotbarNumbers[0] = false;
        }
        if (code == KeyBinds.SECOND_HOTBAR_SLOT.getCode()){
            hotbarNumbers[1] = false;
        }
        if (code == KeyBinds.THIRD_HOTBAR_SLOT.getCode()){
            hotbarNumbers[2] = false;
        }
        if (code == KeyBinds.FOURTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[3] = false;
        }
        if (code == KeyBinds.FIFTH_HOTBAR_SLOT.getCode()) {
            hotbarNumbers[4] = false;
        }
        if (code == KeyBinds.SIXTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[5] = false;
        }
        if (code == KeyBinds.SEVENTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[6] = false;
        }
        if (code == KeyBinds.EIGHTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[7] = false;
        }
        if (code == KeyBinds.NINTH_HOTBAR_SLOT.getCode()){
            hotbarNumbers[8] = false;
        }

        if (code == KeyEvent.VK_SHIFT) shiftPressed = false;

        if (code == KeyBinds.OPEN_INVENTORY.getCode()) inventoryToggle = false;
        if (code == KeyEvent.VK_C){
            cPressed = false;
        }
        if (code == KeyEvent.VK_I){
            iPressed = false;
        }
        if (code == KeyEvent.VK_M){
            mPressed = false;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            escapePressed = false;
        }
        if (code == KeyBinds.DROP.getCode()) {
            dropPressed = false;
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
