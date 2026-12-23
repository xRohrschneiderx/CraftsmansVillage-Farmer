package craftsmansvillage.farmer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.IGuiHandler;
import craftsmansvillage.farmer.client.GuiFarmersBox;
import craftsmansvillage.farmer.container.ContainerFarmersBox;
import craftsmansvillage.farmer.tile.TileFarmersBox;

public class GuiHandler implements IGuiHandler {

    public static final int FARMERS_BOX = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return id == FARMERS_BOX && te instanceof TileFarmersBox ? new ContainerFarmersBox(player, (TileFarmersBox) te)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return id == FARMERS_BOX && te instanceof TileFarmersBox
            ? new GuiFarmersBox(new ContainerFarmersBox(player, (TileFarmersBox) te))
            : null;
    }
}
