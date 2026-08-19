package tiles.tile_entities;

import HUD.Inventory;
import HUD.ItemStack;
import entity.player.Player;
import main.Registry;
import world.World;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class GraveTileEntity extends TileEntity {

    Inventory inventory;

    public GraveTileEntity(int posX, int posY, int layer, Player player) {
        super(posX, posY, layer, player.getWorld());
        this.inventory = player.inventory.copy();
    }

    @Override
    public void save(DataOutputStream dos) throws IOException {
        dos.writeInt(posX);
        dos.writeInt(posY);
        dos.writeInt(layer);
        dos.writeInt(inventory.stacks.length);
        for (ItemStack stack : inventory.stacks) {
            dos.writeInt(Registry.getItemId(stack.getItemName()));
            dos.writeInt(stack.getAmount());
        }
    }

    @Override
    public void load(DataInputStream dis) throws IOException {
        posX = dis.readInt();
        posY = dis.readInt();
        layer = dis.readInt();
        int size = dis.readInt();
        inventory = new Inventory(new Player(world));
        for (int i = 0; i < size; i++) {
            inventory.stacks[i].setItemName(Registry.getItemName(dis.readInt()));
            inventory.stacks[i].setAmount(dis.readInt());
        }
    }

    @Override
    public String getType() {
        return "grave";
    }

    @Override
    public TileEntity copy() {
        GraveTileEntity copy = new GraveTileEntity(posX, posY, layer, new Player(world));
        copy.inventory = this.inventory.copy();
        return copy;
    }

    @Override
    public void use(World world) {
        for (int i = 0; i < inventory.stacks.length; i++) {
            inventory.addItemStackTo(inventory.stacks[i], world.getPlayer().inventory);
        }
        world.getPlayer().inventory.rebindSlots();
        List<ItemStack> filtered = Arrays.stream(inventory.stacks).toList().stream().filter(s -> !s.isEmpty()).toList();
        if (filtered.isEmpty()) {
            world.removeTile(posX, posY, layer);
            world.getChunkIn(posX, posY).tileEntityManager.removeTileEntity(this);
        }
    }

    @Override
    public void update() {

    }
}
