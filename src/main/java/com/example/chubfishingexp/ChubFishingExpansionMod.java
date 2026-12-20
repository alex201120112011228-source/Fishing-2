package com.example.chubfishingexp;

import com.example.chubfishingexp.client.ChubFishing3DModelsBundle;
import com.example.chubfishingexp.block.BlockFeederPlatform;
import com.example.chubfishingexp.block.BlockFishingChair;
import com.example.chubfishingexp.block.BlockRodRest;
import com.example.chubfishingexp.entity.EntityFishingSeat;
import com.example.chubfishingexp.entity.EntityIzhPlaneta2;
import com.example.chubfishingexp.entity.EntityRodRest;
import com.example.chubfishingexp.system.ChubFishingCompleteSystem;
import com.example.chubfishingexp.system.ChubFishingExpansionSystem;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

@Mod(
        modid = ChubFishingExpansionMod.MOD_ID,
        name = "Chub Fishing Expansion",
        version = ChubFishingExpansionMod.VERSION
)
public class ChubFishingExpansionMod {
    public static final String MOD_ID = "chubfishing_exp";
    public static final String VERSION = "1.0.5";
    @SidedProxy(
            clientSide = "com.example.chubfishingexp.ClientProxy",
            serverSide = "com.example.chubfishingexp.CommonProxy"
    )
    public static CommonProxy PROXY;
    private static final List<Item> ITEMS = new ArrayList<>();
    private static final List<Block> BLOCKS = new ArrayList<>();

    private static final String[] FISH = {
            "bream", "white_bream", "pike", "grayling", "taimen", "catfish",
            "crucian_carp", "perch", "whale", "swordfish", "gudgeon", "carp",
            "roach", "zander", "tench", "ide", "chub_mackerel", "tuna", "salmon",
            "trout", "sturgeon", "sterlet", "burbot", "ruff", "bleak", "asp",
            "barbel", "dace", "minnow", "sculpin", "eel", "herring", "cod",
            "pollock", "flounder", "mahi_mahi", "marlin", "barracuda", "halibut",
            "tilapia", "catla", "rudd", "chub"
    };
    private static final String[] BAITS = {
            "worm", "maggot", "corn", "boilie", "spinner_lure", "wobbler", "dough", "leech"
    };
    private static final String[] LINES = {
            "line_mono_014", "line_mono_022", "line_braid_018", "line_fluoro_020"
    };
    private static final String[] GROUNDBAITS = {
            "groundbait_bream", "groundbait_predator", "groundbait_universal"
    };
    private static final String[] REELS = {"shimano_sahara", "daiwa_fuego"};

    public static Item FLOAT_ROD;
    public static Item MIKADO_ROD;
    public static Item FEATHER_FLOAT;
    public static Item SONAR;
    public static Item HELPER_SUMMONER;
    public static Block KEEPNET;
    public static Block FISHING_CHAIR;
    public static Block FEEDER_PLATFORM;
    public static Block ROD_REST;

    public static final CreativeTabs TAB = new CreativeTabs(MOD_ID + "_tab") {
        @Override
        @Nonnull
        public ItemStack getTabIconItem() {
            return new ItemStack(FLOAT_ROD == null ? Items.FISHING_ROD : FLOAT_ROD);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EntityRegistry.registerModEntity(
                new ResourceLocation(MOD_ID, "chub"), EntityChub.class, "chub",
                1, this, 64, 3, true);
        EntityRegistry.registerModEntity(
                new ResourceLocation(MOD_ID, "izh_planeta_2"), EntityIzhPlaneta2.class,
                "izh_planeta_2", 2, this, 80, 3, true);
        EntityRegistry.registerModEntity(
                new ResourceLocation(MOD_ID, "fishing_seat"), EntityFishingSeat.class,
                "fishing_seat", 3, this, 64, 3, false);
        EntityRegistry.registerModEntity(
                new ResourceLocation(MOD_ID, "rod_rest"), EntityRodRest.class,
                "rod_rest", 4, this, 64, 3, false);
        EntityRegistry.registerEgg(new ResourceLocation(MOD_ID, "izh_planeta_2"),
                0x741C1C, 0xA8A79F);
        EntityRegistry.registerEgg(new ResourceLocation(MOD_ID, "chub"), 0x9A8557, 0xC56C38);
        PROXY.registerRenderers();

        FLOAT_ROD = addItem(new ItemFishingRod(), "float_rod");
        FLOAT_ROD.setMaxDamage(320);
        MIKADO_ROD = addItem(new ItemFishingRod(), "mikado_princess_rod");
        MIKADO_ROD.setMaxDamage(480);
        FEATHER_FLOAT = addItem(new Item(), "feather_float");
        SONAR = addItem(new SonarItem(), "sonar_scanner");
        HELPER_SUMMONER = addItem(new HelperItem(), "helper_summoner");

        for (String fish : FISH) {
            addItem(new ItemFood(foodValue(fish), 0.4F, false), "fish_" + fish);
        }
        for (String bait : BAITS) {
            addItem(new Item(), "bait_" + bait);
        }
        for (String line : LINES) {
            addItem(new Item(), line);
        }
        for (String groundbait : GROUNDBAITS) {
            addItem(new GroundbaitItem(), "gb_" + groundbait);
        }
        for (String reel : REELS) {
            addItem(new Item(), "reel_" + reel);
        }

        KEEPNET = addBlock("keepnet", Material.CLOTH);
        FISHING_CHAIR = addCustomBlock(new BlockFishingChair(), "fishing_chair");
        FEEDER_PLATFORM = addCustomBlock(new BlockFeederPlatform(), "platform");
        ROD_REST = addCustomBlock(new BlockRodRest(), "rod_rest");
        ChubFishingCompleteSystem.initialize();
        ChubFishingExpansionSystem.initialize();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        for (Item item : ITEMS) {
            if (item.getRegistryName().getResourcePath().startsWith("fish_")) {
                GameRegistry.addSmelting(item, new ItemStack(Items.COOKED_FISH), 0.35F);
            }
        }
        GameRegistry.addShapedRecipe(new ResourceLocation(MOD_ID, "float_rod"), null,
                new ItemStack(FLOAT_ROD), "  S", " SW", "S F",
                'S', Items.STICK, 'W', Items.STRING, 'F', FEATHER_FLOAT);
        GameRegistry.addShapedRecipe(new ResourceLocation(MOD_ID, "mikado_rod"), null,
                new ItemStack(MIKADO_ROD), "  I", " RS", "S G",
                'I', Items.IRON_INGOT, 'R', FLOAT_ROD, 'S', Items.STICK, 'G', Items.GOLD_NUGGET);
        GameRegistry.addShapedRecipe(new ResourceLocation(MOD_ID, "feather_float"), null,
                new ItemStack(FEATHER_FLOAT), " F ", " R ", " W ",
                'F', Items.FEATHER, 'R', Items.DYE, 'W', Items.STRING);
        ChubFishingCompleteSystem.registerRecipes();
    }

    private static Item addItem(Item item, String name) {
        item.setRegistryName(MOD_ID, name);
        item.setUnlocalizedName(MOD_ID + "." + name);
        item.setCreativeTab(TAB);
        ITEMS.add(item);
        return item;
    }

    public static Item findItem(String name) {
        for (Item item : ITEMS) {
            if (item.getRegistryName() != null
                    && name.equals(item.getRegistryName().getResourcePath())) {
                return item;
            }
        }
        return null;
    }

    private static Block addBlock(String name, Material material) {
        Block block = new Block(material);
        configureBlock(block,name);
        return block;
    }

    private static Block addCustomBlock(Block block, String name) {
        configureBlock(block, name);
        return block;
    }

    private static void configureBlock(Block block, String name) {
        block.setRegistryName(MOD_ID, name);
        block.setUnlocalizedName(MOD_ID + "." + name);
        block.setHardness(0.8F);
        block.setCreativeTab(TAB);
        BLOCKS.add(block);
    }

    private static int foodValue(String id) {
        if ("whale".equals(id) || "marlin".equals(id) || "taimen".equals(id)
                || "catfish".equals(id) || "halibut".equals(id)) {
            return 8;
        }
        if ("pike".equals(id) || "tuna".equals(id) || "salmon".equals(id)
                || "sturgeon".equals(id) || "swordfish".equals(id)) {
            return 6;
        }
        return 3;
    }

    @Mod.EventBusSubscriber(modid = MOD_ID)
    public static class Registration {
        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            event.getRegistry().registerAll(ITEMS.toArray(new Item[0]));
            for (Block block : BLOCKS) {
                event.getRegistry().register(new ItemBlock(block).setRegistryName(block.getRegistryName()));
            }
        }

        @SubscribeEvent
        public static void registerBlocks(RegistryEvent.Register<Block> event) {
            event.getRegistry().registerAll(BLOCKS.toArray(new Block[0]));
        }

        @SubscribeEvent
        @SideOnly(Side.CLIENT)
        public static void registerModels(ModelRegistryEvent event) {
            for (Item item : ITEMS) {
                ChubFishing3DModelsBundle.register(
                        item, item.getRegistryName().getResourcePath());
            }
            for (Block block : BLOCKS) {
                Item item = Item.getItemFromBlock(block);
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new net.minecraft.client.renderer.block.model.ModelResourceLocation(
                                block.getRegistryName(), "inventory"));
            }
        }

    }

    private static class GroundbaitItem extends Item {
        @Override
        public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(
                World world, EntityPlayer player, net.minecraft.util.EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote) {
                ChubFishingCompleteSystem.dropGroundbaitAtSpot(world, player);
                if (!player.capabilities.isCreativeMode) {
                    stack.shrink(1);
                }
                player.sendMessage(new TextComponentString("Прикормка заброшена в точку ловли."));
            }
            return new net.minecraft.util.ActionResult<>(
                    net.minecraft.util.EnumActionResult.SUCCESS, stack);
        }
    }

    private static class SonarItem extends Item {
        @Override
        public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(
                World world, EntityPlayer player, net.minecraft.util.EnumHand hand) {
            if (!world.isRemote) {
                player.sendMessage(new TextComponentString("Эхолот: проверьте ближайшую точку ловли."));
            }
            return new net.minecraft.util.ActionResult<>(
                    net.minecraft.util.EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }
    }

    private static class HelperItem extends Item {
        @Override
        public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(
                World world, EntityPlayer player, net.minecraft.util.EnumHand hand) {
            if (!world.isRemote) {
                player.sendMessage(new TextComponentString("Помощник Раис присоединился к рыбалке!"));
            }
            return new net.minecraft.util.ActionResult<>(
                    net.minecraft.util.EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }
    }
}
