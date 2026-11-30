package net.pufferlab.primal;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.command.CommandHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.pufferlab.primal.client.renderer.blocks.*;
import net.pufferlab.primal.inventory.*;
import net.pufferlab.primal.network.NetworkPacket;
import net.pufferlab.primal.recipes.KnappingType;
import net.pufferlab.primal.utils.IdentifierMap;
import net.pufferlab.primal.utils.SoundTypePrimal;
import net.pufferlab.primal.world.ChunkLoadingCallback;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;

public class CommonProxy implements IGuiHandler {

    public MinecraftServer server;
    public final NetworkPacket packet = new NetworkPacket();

    protected BlockSlabRenderer slabRenderer;
    protected BlockSlabVerticalRenderer slabVerticalRenderer;
    protected BlockStairsRenderer stairsRenderer;
    protected BlockWallRenderer wallRenderer;
    protected BlockPressurePlateRenderer pressurePlateRenderer;
    protected BlockButtonRenderer buttonRenderer;
    protected BlockRopeLadderRenderer ropeLadderRenderer;
    protected BlockLogThinRenderer thinLogRenderer;
    protected BlockGrassRenderer grassRenderer;
    protected BlockPathRenderer pathRenderer;
    protected BlockOreRenderer oreRenderer;
    protected BlockPitKilnRenderer pitKilnRenderer;
    protected BlockLogPileRenderer logPileRenderer;
    protected BlockCharcoalPileRenderer charcoalPileRenderer;
    protected BlockAshPileRenderer ashPileRenderer;
    protected BlockCampfireRenderer campfireRenderer;
    protected BlockLargeVesselRenderer largeVesselRenderer;
    protected BlockBarrelRenderer barrelRenderer;
    protected BlockFaucetRenderer faucetRenderer;
    protected BlockPipeRenderer pipeRenderer;
    protected BlockGroundcoverRenderer groundcoverRenderer;
    protected BlockTanningRenderer tanningRenderer;
    protected BlockOvenRenderer ovenRenderer;
    protected BlockChimneyRenderer chimneyRenderer;
    protected BlockCrucibleRenderer crucibleRenderer;
    protected BlockForgeRenderer forgeRenderer;
    protected BlockCastRenderer castRenderer;
    protected BlockQuernRenderer quernRenderer;
    protected BlockAxleRenderer axleRenderer;
    protected BlockGeneratorRenderer generatorRenderer;
    protected BlockAnvilRenderer anvilRenderer;
    protected BlockBloomeryRenderer bloomeryRenderer;
    protected BlockCropsRenderer cropsRenderer;

    public InterfaceLargeVessel largeVesselGui;
    public InterfaceCrucible crucibleGui;
    public InterfaceGenerator generatorGui;
    public InterfaceAnvilWork anvilWorkGui;
    public InterfaceAnvilPlan anvilPlanGui;
    public InterfaceQuest questGui;

    public void preInit(FMLPreInitializationEvent event) {}

    private final IdentifierMap.Int<InterfacePrimal> guiMap = new IdentifierMap.Int<>();

    public void setupGUIs() {
        NetworkRegistry.INSTANCE.registerGuiHandler(Primal.instance, Primal.proxy);

        largeVesselGui = new InterfaceLargeVessel();
        crucibleGui = new InterfaceCrucible();
        generatorGui = new InterfaceGenerator();
        anvilWorkGui = new InterfaceAnvilWork();
        anvilPlanGui = new InterfaceAnvilPlan();
        questGui = new InterfaceQuest();

        register(largeVesselGui);
        register(crucibleGui);
        register(generatorGui);
        register(anvilWorkGui);
        register(anvilPlanGui);
        register(questGui);
    }

    public <T extends InterfacePrimal> void register(T object) {
        guiMap.putObject(object, getNextGuiID());
    }

    private int nextGuiID;

    public int getNextGuiID() {
        return nextGuiID++;
    }

    public void setupRenders() {}

    public void setupResources() {}

    public void setupChunkLoading() {
        ChunkLoadingCallback.registerCallback();
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {
        server = event.getServer();
    }

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        InterfacePrimal gui = getGui(ID);
        return gui.getNewContainer(player, world, x, y, z);
    }

    public InterfacePrimal getGui(int id) {
        return guiMap.getObject(id);
    }

    public <T extends InterfacePrimal> int getGuiId(T container) {
        return guiMap.getID(container);
    }

    public <T extends BlockPrimalRenderer> int getRenderId(T container) {
        return 0;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public CommandHandler getCommandHandler() {
        if (getServer() == null) return null;
        return (CommandHandler) getServer().getCommandManager();
    }

    public World getOverworld() {
        return server.worldServers[0];
    }

    public boolean isOverworld(World world) {
        return world.provider.dimensionId == 0;
    }

    public World getClientWorld() {
        return null;
    }

    public void renderFX(EntityFX entityFX) {}

    public World getWorld(MessageContext ctx) {
        if (ctx.side == Side.SERVER) {
            return ctx.getServerHandler().playerEntity.getEntityWorld();
        }
        if (ctx.side == Side.CLIENT) {
            return getClientWorld();
        }
        return null;
    }

    public World getWorldFromID(int id) {
        return server.worldServerForDimension(id);
    }

    public EntityPlayer getPlayer(MessageContext ctx) {
        if (ctx.side == Side.SERVER) {
            return ctx.getServerHandler().playerEntity;
        }
        if (ctx.side == Side.CLIENT) {
            return getClientPlayer();
        }
        return null;
    }

    public EntityPlayer getClientPlayer() {
        return null;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public List<EntityPlayer> getPlayerList() {
        return (List) MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList;
    }

    public int getClientRenderDistance() {
        return Integer.MAX_VALUE;
    }

    public int getClientMaxRenderDistanceSquared() {
        return Short.MAX_VALUE * 2;
    }

    public void playClientSound(TileEntity te) {}

    public void playClientSound(EntityPlayer player, SoundTypePrimal sound) {}

    public boolean isDebugModeEnabled() {
        return false;
    }

    public boolean isGamePaused() {
        return false;
    }

    public void renderSFX(World world, int x, int y, int z, Block block, int meta) {
        world.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(block) + (meta << 12));
    }

    public void renderFX(TileEntity te, double x, double y, double z, ItemStack stack) {}

    public void renderFX(World world, int x, int y, int z, Block block, int meta, int side) {}

    public void renderFX(World world, int x, int y, int z, Block block, int meta, int side,
        List<AxisAlignedBB> boundingBox) {}

    public void playSound(World world, int x, int y, int z, Block block) {
        world.playSoundEffect(
            x + 0.5f,
            y + 0.5f,
            z + 0.5f,
            block.stepSound.func_150496_b(),
            (block.stepSound.getVolume() + 1.0F) / 2.0F,
            block.stepSound.getPitch() * 0.8F);
    }

    public void playSound(World world, int x, int y, int z, SoundTypePrimal stepSound) {
        world.playSoundEffect(
            x + 0.5f,
            y + 0.5f,
            z + 0.5f,
            stepSound.getPath(),
            (stepSound.getVolume() + 1.0F) / 2.0F,
            stepSound.getPitch() * 0.8F);
    }

    public void playSound(EntityPlayer player, SoundTypePrimal sound) {
        player.worldObj.playSoundAtEntity(player, sound.getPath(), sound.getVolume(), sound.getPitch());
    }

    public <T extends IMessage> void sendPacketToClient(T object) {
        Primal.network.sendToAll(object);
    }

    public <T extends IMessage> void sendPacketToClientPlayer(EntityPlayerMP player, T object) {
        Primal.network.sendTo(object, player);
    }

    public <T extends IMessage> void sendPacketToClientInDimension(World world, T object) {
        Primal.network.sendToDimension(object, world.provider.dimensionId);
    }

    public <T extends IMessage> void sendPacketToClientNear(T object, World world, int x, int y, int z) {
        Primal.network
            .sendToAllAround(object, new NetworkRegistry.TargetPoint(world.provider.dimensionId, x, y, z, 64.0D));
    }

    public <T extends IMessage> void sendPacketToServer(T object) {};

    public void openLargeVesselGui(EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(largeVesselGui, player, worldIn, x, y, z);
    }

    public void openCrucibleGui(EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(crucibleGui, player, worldIn, x, y, z);
    }

    public void openGeneratorGui(EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(generatorGui, player, worldIn, x, y, z);
    }

    public void openAnvilWorkGui(EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(anvilWorkGui, player, worldIn, x, y, z);
    }

    public void openAnvilPlanGui(EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(anvilPlanGui, player, worldIn, x, y, z);
    }

    public void openQuestGui(EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(questGui, player, worldIn, x, y, z);
    }

    public void openKnappingGui(KnappingType type, EntityPlayer player, World worldIn, int x, int y, int z) {
        openPrimalGui(type.interfaceKnapping, player, worldIn, x, y, z);
    }

    public void openPrimalGui(InterfacePrimal container, EntityPlayer player, World worldIn, int x, int y, int z) {
        player.openGui(Primal.instance, getGuiId(container), worldIn, x, y, z);
    }

    public BlockSlabRenderer getSlabRenderer() {
        return slabRenderer;
    }

    public BlockSlabVerticalRenderer getSlabVerticalRenderer() {
        return slabVerticalRenderer;
    }

    public BlockStairsRenderer getStairsRenderer() {
        return stairsRenderer;
    }

    public BlockWallRenderer getWallRenderer() {
        return wallRenderer;
    }

    public BlockPressurePlateRenderer getPressurePlateRenderer() {
        return pressurePlateRenderer;
    }

    public BlockButtonRenderer getButtonRenderer() {
        return buttonRenderer;
    }

    public BlockLogThinRenderer getThinLogRenderer() {
        return thinLogRenderer;
    }

    public BlockRopeLadderRenderer getRopeLadderRenderer() {
        return ropeLadderRenderer;
    }

    public BlockGrassRenderer getGrassRenderer() {
        return grassRenderer;
    }

    public BlockPathRenderer getPathRenderer() {
        return pathRenderer;
    }

    public BlockOreRenderer getOreRenderer() {
        return oreRenderer;
    }

    public BlockPitKilnRenderer getPitKilnRenderer() {
        return pitKilnRenderer;
    }

    public BlockLogPileRenderer getLogPileRenderer() {
        return logPileRenderer;
    }

    public BlockCharcoalPileRenderer getCharcoalPileRenderer() {
        return charcoalPileRenderer;
    }

    public BlockAshPileRenderer getAshPileRenderer() {
        return ashPileRenderer;
    }

    public BlockCampfireRenderer getCampfireRenderer() {
        return campfireRenderer;
    }

    public BlockLargeVesselRenderer getLargeVesselRenderer() {
        return largeVesselRenderer;
    }

    public BlockBarrelRenderer getBarrelRenderer() {
        return barrelRenderer;
    }

    public BlockFaucetRenderer getFaucetRenderer() {
        return faucetRenderer;
    }

    public BlockPipeRenderer getPipeRenderer() {
        return pipeRenderer;
    }

    public BlockGroundcoverRenderer getGroundcoverRenderer() {
        return groundcoverRenderer;
    }

    public BlockTanningRenderer getTanningRenderer() {
        return tanningRenderer;
    }

    public BlockOvenRenderer getOvenRenderer() {
        return ovenRenderer;
    }

    public BlockChimneyRenderer getChimneyRenderer() {
        return chimneyRenderer;
    }

    public BlockCrucibleRenderer getCrucibleRenderer() {
        return crucibleRenderer;
    }

    public BlockForgeRenderer getForgeRenderer() {
        return forgeRenderer;
    }

    public BlockCastRenderer getCastRenderer() {
        return castRenderer;
    }

    public BlockQuernRenderer getQuernRenderer() {
        return quernRenderer;
    }

    public BlockAxleRenderer getAxleRenderer() {
        return axleRenderer;
    }

    public BlockGeneratorRenderer getGeneratorRenderer() {
        return generatorRenderer;
    }

    public BlockAnvilRenderer getAnvilRenderer() {
        return anvilRenderer;
    }

    public BlockBloomeryRenderer getBloomeryRenderer() {
        return bloomeryRenderer;
    }

    public BlockCropsRenderer getCropsRenderer() {
        return cropsRenderer;
    }
}
