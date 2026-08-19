package tiles.tile_entities;

import HUD.ContainerInventory;
import HUD.ItemStack;
import main.Registry;
import tiles.Tiles;
import world.World;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class ChestTileEntity extends TileEntity {

    ContainerInventory inventory;

    public ChestTileEntity(int posX, int posY, int layer, World world) {
        super(posX, posY, layer, world);
        this.inventory = new ContainerInventory(9);

    }

    public ContainerInventory getInventory() {
        return inventory;
    }
    public void addInventoryStack(ItemStack is) {
        inventory.addItemStack(is);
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
        inventory = new ContainerInventory(size);
        for (int i = 0; i < size; i++) {
            inventory.stacks[i].setItemName(Registry.getItemName(dis.readInt()));
            inventory.stacks[i].setAmount(dis.readInt());
        }
    }

    @Override
    public TileEntity copy() {
        ChestTileEntity copy = new ChestTileEntity(posX, posY, layer, world);
        copy.getInventory().copyOf(this.getInventory());
        return copy;
    }

    @Override
    public String getType() {
        return "chest";
    }

    @Override
    public void use(World world) {
        System.out.println("chest te used");
        inventory.open(world.getPlayer().inventory, !Tiles.CHEST.isLeft(world, posX, posY, layer), Tiles.CHEST.getSecondContainer(world, posX, posY, layer));
    }

    public ContainerInventory getContainer() {
        return inventory;
    }

    @Override
    public void update() {

    }
}
