package com.example.chubfishingexp.system;

import com.example.chubfishingexp.ChubFishingExpansionMod;
import com.example.chubfishingexp.client.ChubFishing3DModelsBundle;
import com.example.chubfishingexp.client.sound.ChubFishingAllSoundsBundle;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = ChubFishingExpansionMod.MOD_ID)
public final class ChubFishingCompleteSystem {
    private static final String NBT_RIG = "ChubRigConfig";
    private static final String NBT_ENCYCLOPEDIA_GIVEN = "ChubEncyclopediaGiven";
    private static final Map<TackleItemKind, Item> ITEMS = new HashMap<>();
    private static final List<Item> NEW_ITEMS = new ArrayList<>();
    private static final Map<Long, FeedSpot> FEED_SPOTS = new HashMap<>();
    private static final SimpleNetworkWrapper NETWORK =
            NetworkRegistry.INSTANCE.newSimpleChannel("chubfishingsystem");
    private static boolean initialized;

    private ChubFishingCompleteSystem() {
    }

    public enum LineType {
        MONO_020("Монофил 0.20 мм", 4.2F, 0.85F),
        MONO_030("Монофил 0.30 мм", 8.8F, 0.70F),
        FLUORO_024("Флюорокарбон 0.24 мм", 6.1F, 0.96F),
        BRAID_014("Плетёнка PE 10 кг", 10.0F, 0.62F);
        public final String title;
        public final float breakingKg;
        public final float stealth;
        LineType(String title, float breakingKg, float stealth) {
            this.title = title;
            this.breakingKg = breakingKg;
            this.stealth = stealth;
        }
    }

    public enum HookSize {
        HOOK_4("Крючок №4", 1.25F), HOOK_8("Крючок №8", 1.05F),
        HOOK_12("Крючок №12", 0.95F), HOOK_16("Крючок №16", 0.80F);
        public final String title;
        public final float sizeFactor;
        HookSize(String title, float sizeFactor) {
            this.title = title;
            this.sizeFactor = sizeFactor;
        }
    }

    public enum LeaderLength {
        L_15(15), L_30(30), L_50(50), L_80(80), L_120(120);
        public final int cm;
        LeaderLength(int cm) { this.cm = cm; }
    }

    public enum BaitType {
        WORM("Червь"), MAGGOT("Опарыш"), CORN("Кукуруза"), DOUGH("Тесто"),
        LIVER("Куриная печень"), CRANK("Воблер крэнк"), SPOON("Колебалка"),
        MINNOW("Минноу 130SP");
        public final String title;
        BaitType(String title) { this.title = title; }
    }

    public enum GroundbaitBase {
        BRAN("Отруби", 1.0F), BISCUIT("Панировка", 1.15F),
        HEMP("Конопля", 1.30F), FISHMEAL("Рыбная мука", 1.35F);
        public final String title;
        public final float attraction;
        GroundbaitBase(String title, float attraction) {
            this.title = title;
            this.attraction = attraction;
        }
    }

    public enum GroundbaitAroma {
        NONE("Без аромата"), GARLIC("Чеснок"), HONEY("Мёд"), ANISE("Анис");
        public final String title;
        GroundbaitAroma(String title) { this.title = title; }
    }

    public enum TackleItemKind {
        ROD_MIKADO_PRINCESS("Mikado Princess", "mikado_princess_rod", true, 6.0F, 1.0F),
        ROD_FEEDER_PRO("Feeder River 100g", "rod_feeder_pro", true, 12.0F, 1.2F),
        REEL_SHIMANO_SAHARA("Shimano Sahara", "reel_shimano_sahara", false, 8.5F, 1.15F),
        REEL_DAIWA_FUEGO("Daiwa Fuego", "reel_daiwa_fuego", false, 11.5F, 1.30F),
        CHAIR("Рыболовный стул", "fishing_chair", false, 0.0F, 1.10F),
        PLATFORM("Фидерная платформа", "platform", false, 0.0F, 1.35F),
        KEEPNET("Садок", "keepnet", false, 0.0F, 1.0F),
        LANDING_NET("Подсачек", "landing_net", false, 0.0F, 1.25F),
        ENCYCLOPEDIA("Энциклопедия рыболова", "encyclopedia", false, 0.0F, 1.0F);
        public final String title;
        public final String registryName;
        public final boolean isRod;
        public final float dragKg;
        public final float bonus;
        TackleItemKind(String title, String registryName, boolean isRod,
                       float dragKg, float bonus) {
            this.title = title;
            this.registryName = registryName;
            this.isRod = isRod;
            this.dragKg = dragKg;
            this.bonus = bonus;
        }
    }

    public enum FishSpecies {
        CHUB("chub", "Голавль", 0.4F, 3.2F, true, false,
                EnumSet.of(BaitType.LIVER, BaitType.CRANK, BaitType.DOUGH)),
        WHITE_BREAM("white_bream", "Густера", 0.2F, 1.1F, true, false,
                EnumSet.of(BaitType.WORM, BaitType.MAGGOT)),
        ROACH("roach", "Плотва", 0.15F, 0.9F, false, false,
                EnumSet.of(BaitType.MAGGOT, BaitType.DOUGH, BaitType.CORN)),
        BLEAK("bleak", "Уклейка", 0.05F, 0.18F, true, true,
                EnumSet.of(BaitType.MAGGOT, BaitType.DOUGH)),
        GUDGEON("gudgeon", "Пескарь", 0.04F, 0.15F, true, false,
                EnumSet.of(BaitType.WORM, BaitType.MAGGOT)),
        PIKE("pike", "Щука", 0.8F, 9.5F, false, false,
                EnumSet.of(BaitType.MINNOW, BaitType.SPOON)),
        ASP("asp", "Жерех", 0.7F, 5.4F, true, true,
                EnumSet.of(BaitType.SPOON, BaitType.CRANK)),
        PERCH("perch", "Окунь", 0.15F, 1.8F, false, false,
                EnumSet.of(BaitType.WORM, BaitType.CRANK, BaitType.SPOON)),
        GRAYLING("grayling", "Хариус", 0.25F, 1.4F, true, true,
                EnumSet.of(BaitType.MAGGOT, BaitType.SPOON)),
        BURBOT("burbot", "Налим", 0.6F, 4.8F, true, false,
                EnumSet.of(BaitType.LIVER, BaitType.WORM));
        public final String id;
        public final String title;
        public final float minKg;
        public final float maxKg;
        public final boolean likesCurrent;
        public final boolean likesDay;
        public final Set<BaitType> baits;
        FishSpecies(String id, String title, float minKg, float maxKg,
                    boolean likesCurrent, boolean likesDay, Set<BaitType> baits) {
            this.id = id;
            this.title = title;
            this.minKg = minKg;
            this.maxKg = maxKg;
            this.likesCurrent = likesCurrent;
            this.likesDay = likesDay;
            this.baits = baits;
        }
    }

    public static final class RigConfig {
        public LineType line = LineType.MONO_030;
        public HookSize hook = HookSize.HOOK_8;
        public LeaderLength leader = LeaderLength.L_50;
        public BaitType bait = BaitType.WORM;
        public GroundbaitBase baseA = GroundbaitBase.BRAN;
        public GroundbaitBase baseB = GroundbaitBase.HEMP;
        public GroundbaitAroma aroma = GroundbaitAroma.GARLIC;
        public int clipMeters = 25;
        public int targetFeedMeters = 25;
        public boolean hasChair;
        public boolean hasPlatform;
        public boolean hasKeepnet = true;
        public boolean hasLandingNet = true;
        public final List<String> keepnetFish = new ArrayList<>();

        public NBTTagCompound toNbt() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("line", line.name());
            tag.setString("hook", hook.name());
            tag.setInteger("leader", leader.cm);
            tag.setString("bait", bait.name());
            tag.setString("baseA", baseA.name());
            tag.setString("baseB", baseB.name());
            tag.setString("aroma", aroma.name());
            tag.setInteger("clip", clipMeters);
            tag.setInteger("feedDist", targetFeedMeters);
            tag.setBoolean("chair", hasChair);
            tag.setBoolean("platform", hasPlatform);
            tag.setBoolean("keepnet", hasKeepnet);
            tag.setBoolean("landingNet", hasLandingNet);
            NBTTagList fish = new NBTTagList();
            for (String entry : keepnetFish) fish.appendTag(new NBTTagString(entry));
            tag.setTag("fish", fish);
            return tag;
        }

        public static RigConfig fromNbt(@Nullable NBTTagCompound tag) {
            RigConfig config = new RigConfig();
            if (tag == null) return config;
            config.line = enumValue(LineType.values(), tag.getString("line"), config.line);
            config.hook = enumValue(HookSize.values(), tag.getString("hook"), config.hook);
            config.bait = enumValue(BaitType.values(), tag.getString("bait"), config.bait);
            config.baseA = enumValue(GroundbaitBase.values(), tag.getString("baseA"), config.baseA);
            config.baseB = enumValue(GroundbaitBase.values(), tag.getString("baseB"), config.baseB);
            config.aroma = enumValue(GroundbaitAroma.values(), tag.getString("aroma"), config.aroma);
            int leaderCm = tag.getInteger("leader");
            for (LeaderLength length : LeaderLength.values()) {
                if (length.cm == leaderCm) config.leader = length;
            }
            config.clipMeters = MathHelper.clamp(tag.getInteger("clip"), 5, 60);
            config.targetFeedMeters = MathHelper.clamp(tag.getInteger("feedDist"), 5, 60);
            config.hasChair = tag.getBoolean("chair");
            config.hasPlatform = tag.getBoolean("platform");
            config.hasKeepnet = tag.hasKey("keepnet") ? tag.getBoolean("keepnet") : true;
            config.hasLandingNet = tag.hasKey("landingNet") ? tag.getBoolean("landingNet") : true;
            NBTTagList fish = tag.getTagList("fish", 8);
            for (int i = 0; i < fish.tagCount(); i++) config.keepnetFish.add(fish.getStringTagAt(i));
            return config;
        }

        private static <T extends Enum<T>> T enumValue(T[] values, String name, T fallback) {
            try {
                return Enum.valueOf(fallback.getDeclaringClass(), name);
            } catch (IllegalArgumentException ex) {
                return fallback;
            }
        }
    }

    private static final class FeedSpot {
        private final float power;
        private final long expiresAt;
        private FeedSpot(float power, long expiresAt) {
            this.power = power;
            this.expiresAt = expiresAt;
        }
    }

    public static void initialize() {
        if (initialized) return;
        initialized = true;
        NETWORK.registerMessage(UpdateRigHandler.class, UpdateRigMessage.class, 0, Side.SERVER);
        bind(TackleItemKind.ROD_MIKADO_PRINCESS, ChubFishingExpansionMod.MIKADO_ROD);
        bind(TackleItemKind.REEL_SHIMANO_SAHARA, registered("reel_shimano_sahara"));
        bind(TackleItemKind.REEL_DAIWA_FUEGO, registered("reel_daiwa_fuego"));
        bind(TackleItemKind.CHAIR, Item.getItemFromBlock(ChubFishingExpansionMod.FISHING_CHAIR));
        bind(TackleItemKind.KEEPNET, Item.getItemFromBlock(ChubFishingExpansionMod.KEEPNET));
        bind(TackleItemKind.PLATFORM, Item.getItemFromBlock(ChubFishingExpansionMod.FEEDER_PLATFORM));
        addItem(TackleItemKind.ROD_FEEDER_PRO, new ItemFishingRod().setMaxDamage(600));
        addItem(TackleItemKind.LANDING_NET, new Item().setMaxStackSize(1).setMaxDamage(180));
        addItem(TackleItemKind.ENCYCLOPEDIA, new EncyclopediaItem());
    }

    private static Item registered(String name) {
        return ChubFishingExpansionMod.findItem(name);
    }

    private static void bind(TackleItemKind kind, @Nullable Item item) {
        if (item != null && item != Items.AIR) ITEMS.put(kind, item);
    }

    private static void addItem(TackleItemKind kind, Item item) {
        item.setRegistryName(ChubFishingExpansionMod.MOD_ID, kind.registryName);
        item.setUnlocalizedName(ChubFishingExpansionMod.MOD_ID + "." + kind.registryName);
        item.setCreativeTab(ChubFishingExpansionMod.TAB);
        ITEMS.put(kind, item);
        NEW_ITEMS.add(item);
    }

    public static Item getItem(TackleItemKind kind) {
        return ITEMS.get(kind);
    }

    public static RigConfig getRig(EntityPlayer player) {
        return RigConfig.fromNbt(player.getEntityData().getCompoundTag(NBT_RIG));
    }

    public static void saveRig(EntityPlayer player, RigConfig config) {
        player.getEntityData().setTag(NBT_RIG, config.toNbt());
    }

    public static void dropGroundbaitAtSpot(World world, EntityPlayer player) {
        if (world.isRemote) return;
        RigConfig config = getRig(player);
        net.minecraft.util.math.BlockPos pos = player.getPosition().offset(
                player.getHorizontalFacing(), config.targetFeedMeters / 2);
        float power = (config.baseA.attraction + config.baseB.attraction) * 0.5F
                * (config.aroma == GroundbaitAroma.NONE ? 1.0F : 1.25F);
        FEED_SPOTS.put(pos.toLong(), new FeedSpot(power, world.getTotalWorldTime() + 2400L));
        for (int i = 0; i < 18; i++) {
            world.spawnParticle(net.minecraft.util.EnumParticleTypes.SUSPENDED,
                    pos.getX() + 0.5D + (world.rand.nextDouble() - 0.5D) * 2.0D,
                    pos.getY() + 0.15D,
                    pos.getZ() + 0.5D + (world.rand.nextDouble() - 0.5D) * 2.0D,
                    0.0D, 0.015D, 0.0D);
        }
        ChubFishingAllSoundsBundle.playAction(player,
                ChubFishingAllSoundsBundle.ActionSound.GROUNDBAIT_THROW, 0.9F, 1.0F);
        player.sendMessage(new TextComponentString("Прикормка: " + config.baseA.title + " + "
                + config.baseB.title + " (" + config.aroma.title + ")"));
    }

    public static void registerRecipes() {
        if (ITEMS.get(TackleItemKind.ROD_FEEDER_PRO) != null) {
            GameRegistry.addShapedRecipe(new ResourceLocation(ChubFishingExpansionMod.MOD_ID, "feeder_pro"),
                    null, new ItemStack(ITEMS.get(TackleItemKind.ROD_FEEDER_PRO)),
                    "  R", " S ", "I I", 'R', Items.FISHING_ROD, 'S', Items.STICK, 'I', Items.IRON_INGOT);
        }
        if (ITEMS.get(TackleItemKind.PLATFORM) != null) {
            GameRegistry.addShapedRecipe(new ResourceLocation(ChubFishingExpansionMod.MOD_ID, "platform"),
                    null, new ItemStack(ITEMS.get(TackleItemKind.PLATFORM)),
                    "III", "S S", "S S", 'I', Items.IRON_INGOT, 'S', Items.STICK);
        }
        if (ITEMS.get(TackleItemKind.LANDING_NET) != null) {
            GameRegistry.addShapedRecipe(new ResourceLocation(ChubFishingExpansionMod.MOD_ID, "landing_net"),
                    null, new ItemStack(ITEMS.get(TackleItemKind.LANDING_NET)),
                    " SS", "S S", "  S", 'S', Items.STICK);
        }
        if (ChubFishingExpansionMod.ROD_REST != null) {
            GameRegistry.addShapedRecipe(
                    new ResourceLocation(ChubFishingExpansionMod.MOD_ID, "rod_rest"),
                    null, new ItemStack(ChubFishingExpansionMod.ROD_REST),
                    " I ", " I ", "ISI",
                    'I', Items.IRON_INGOT, 'S', Items.STICK);
        }
        if (ITEMS.get(TackleItemKind.ENCYCLOPEDIA) != null) {
            GameRegistry.addShapelessRecipe(new ResourceLocation(ChubFishingExpansionMod.MOD_ID, "encyclopedia"),
                    null, new ItemStack(ITEMS.get(TackleItemKind.ENCYCLOPEDIA)),
                    Ingredient.fromItem(Items.BOOK), Ingredient.fromItem(Items.FISHING_ROD));
        }
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        if (!NEW_ITEMS.isEmpty()) event.getRegistry().registerAll(NEW_ITEMS.toArray(new Item[0]));
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onRegisterModels(ModelRegistryEvent event) {
        for (Item item : NEW_ITEMS) {
            ChubFishing3DModelsBundle.register(
                    item, item.getRegistryName().getResourcePath());
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event.player;
        if (player.world.isRemote) return;
        NBTTagCompound data = player.getEntityData();
        if (!data.getBoolean(NBT_ENCYCLOPEDIA_GIVEN)) {
            Item encyclopedia = ITEMS.get(TackleItemKind.ENCYCLOPEDIA);
            if (encyclopedia != null) {
                player.inventory.addItemStackToInventory(new ItemStack(encyclopedia));
                data.setBoolean(NBT_ENCYCLOPEDIA_GIVEN, true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerFished(ItemFishedEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.world.isRemote) return;
        Item rod = player.getHeldItemMainhand().getItem();
        if (!(rod instanceof ItemFishingRod)) rod = player.getHeldItemOffhand().getItem();
        if (!(rod instanceof ItemFishingRod)) return;

        RigConfig rig = getRig(player);
        Biome biome = player.world.getBiome(player.getPosition());
        String biomeName = biome.getBiomeName().toLowerCase(Locale.ROOT);
        boolean river = biomeName.contains("river") || biomeName.contains("beach");
        boolean day = player.world.isDaytime();
        long now = player.world.getTotalWorldTime();
        FEED_SPOTS.entrySet().removeIf(entry -> entry.getValue().expiresAt <= now);
        float feedBonus = 1.0F;
        for (Map.Entry<Long, FeedSpot> entry : FEED_SPOTS.entrySet()) {
            if (net.minecraft.util.math.BlockPos.fromLong(entry.getKey())
                    .distanceSq(player.getPosition()) <= 36.0D) {
                feedBonus = Math.max(feedBonus, entry.getValue().power);
            }
        }
        float clipBonus = Math.abs(rig.clipMeters - rig.targetFeedMeters) <= 2 ? 1.25F : 0.85F;
        float setupBonus = (rig.hasChair ? 1.08F : 1.0F) * (rig.hasPlatform ? 1.18F : 1.0F);
        float reelBonus = getInventoryBonus(player, "reel_", 1.0F);
        List<FishSpecies> pool = new ArrayList<>();
        for (FishSpecies fish : FishSpecies.values()) {
            if (!fish.baits.contains(rig.bait)) continue;
            float score = 1.0F;
            if (fish.likesCurrent == river) score += 0.5F;
            if (fish.likesDay == day) score += 0.35F;
            score *= rig.line.stealth * rig.hook.sizeFactor * feedBonus
                    * clipBonus * setupBonus * reelBonus;
            if (player.world.rand.nextFloat() < MathHelper.clamp(score * 0.25F, 0.05F, 0.9F)) {
                pool.add(fish);
            }
        }
        if (pool.isEmpty()) return;

        FishSpecies caught = pool.get(player.world.rand.nextInt(pool.size()));
        float weight = caught.minKg + player.world.rand.nextFloat() * (caught.maxKg - caught.minKg);
        if (weight > rig.line.breakingKg && !rig.hasLandingNet) {
            event.getDrops().clear();
            player.sendStatusMessage(new TextComponentString("Обрыв лески — трофей ушёл."), true);
            return;
        }
        Item fishItem = Item.REGISTRY.getObject(
                new ResourceLocation(ChubFishingExpansionMod.MOD_ID, "fish_" + caught.id));
        if (fishItem == null || fishItem == Items.AIR) return;
        event.getDrops().clear();
        String result = caught.title + " (" + String.format(Locale.ROOT, "%.2f кг", weight)
                + ", поводок " + rig.leader.cm + " см)";
        if (rig.hasKeepnet) {
            rig.keepnetFish.add(result);
            saveRig(player, rig);
        } else {
            event.getDrops().add(new ItemStack(fishItem));
        }
        player.sendStatusMessage(new TextComponentString("Поймано: " + result), true);
        boolean feeder = rod.getRegistryName() != null
                && rod.getRegistryName().getResourcePath().contains("feeder");
        int lengthCm = Math.max(12, Math.round(weight * 24.0F)
                + player.world.rand.nextInt(8));
        ChubFishingExpansionSystem.startBite(player, caught.title, weight, lengthCm, 26.0F, feeder);
        ChubFishingAllSoundsBundle.playFishSearchAndCatch(player, caught.id, true);
    }

    private static class EncyclopediaItem extends Item {
        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            if (world.isRemote) openRigGui(player);
            return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }

    }

    private static float getInventoryBonus(EntityPlayer player, String prefix, float fallback) {
        float bonus = fallback;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (!stack.isEmpty() && stack.getItem().getRegistryName() != null
                    && stack.getItem().getRegistryName().getResourcePath().startsWith(prefix)) {
                TackleItemKind kind = stack.getItem() == ITEMS.get(TackleItemKind.REEL_DAIWA_FUEGO)
                        ? TackleItemKind.REEL_DAIWA_FUEGO : TackleItemKind.REEL_SHIMANO_SAHARA;
                bonus = Math.max(bonus, kind.bonus);
            }
        }
        return bonus;
    }

    @SideOnly(Side.CLIENT)
    private static void openRigGui(EntityPlayer player) {
        Minecraft.getMinecraft().displayGuiScreen(new RigConfigGui(player));
    }

    @SideOnly(Side.CLIENT)
    public static void openRigGui() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) openRigGui(mc.player);
    }

    @SideOnly(Side.CLIENT)
    private static final class RigConfigGui extends GuiScreen {
        private final EntityPlayer player;
        private final RigConfig config;

        private RigConfigGui(EntityPlayer player) {
            this.player = player;
            this.config = getRig(player);
        }

        @Override
        public void initGui() {
            buttonList.clear();
            int x = width / 2 - 110;
            int y = height / 2 - 102;
            buttonList.add(new GuiButton(1, x, y, 220, 20, "Леска: " + config.line.title));
            buttonList.add(new GuiButton(2, x, y + 23, 220, 20, "Крючок: " + config.hook.title));
            buttonList.add(new GuiButton(3, x, y + 46, 220, 20,
                    "Поводок: " + config.leader.cm + " см"));
            buttonList.add(new GuiButton(4, x, y + 69, 220, 20, "Наживка: " + config.bait.title));
            buttonList.add(new GuiButton(5, x, y + 92, 220, 20,
                    "Клипса: " + config.clipMeters + " м"));
            buttonList.add(new GuiButton(6, x, y + 115, 220, 20,
                    "Садок: " + (config.hasKeepnet ? "ВКЛ" : "ВЫКЛ")));
            buttonList.add(new GuiButton(7, x, y + 138, 220, 20,
                    "Прикормка: " + config.baseA.title + " + " + config.baseB.title));
            buttonList.add(new GuiButton(8, x, y + 161, 220, 20,
                    "Стул: " + (config.hasChair ? "ВКЛ" : "ВЫКЛ")
                            + " | Платформа: " + (config.hasPlatform ? "ВКЛ" : "ВЫКЛ")));
            buttonList.add(new GuiButton(9, x, y + 184, 220, 20, "Сохранить"));
        }

        @Override
        protected void actionPerformed(GuiButton button) throws IOException {
            switch (button.id) {
                case 1: config.line = next(LineType.values(), config.line); break;
                case 2: config.hook = next(HookSize.values(), config.hook); break;
                case 3: config.leader = next(LeaderLength.values(), config.leader); break;
                case 4: config.bait = next(BaitType.values(), config.bait); break;
                case 5:
                    config.clipMeters = config.clipMeters >= 60 ? 5 : config.clipMeters + 5;
                    config.targetFeedMeters = config.clipMeters;
                    break;
                case 6: config.hasKeepnet = !config.hasKeepnet; break;
                case 7:
                    config.baseA = next(GroundbaitBase.values(), config.baseA);
                    config.baseB = next(GroundbaitBase.values(), config.baseB);
                    config.aroma = next(GroundbaitAroma.values(), config.aroma);
                    break;
                case 8:
                    config.hasChair = !config.hasChair;
                    config.hasPlatform = !config.hasPlatform;
                    break;
                case 9:
                    saveRig(player, config);
                    NETWORK.sendToServer(new UpdateRigMessage(config));
                    player.sendMessage(new TextComponentString("Настройки снастей сохранены."));
                    mc.displayGuiScreen(null);
                    return;
                default: return;
            }
            initGui();
        }

        private static <T extends Enum<T>> T next(T[] values, T current) {
            return values[(current.ordinal() + 1) % values.length];
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            drawDefaultBackground();
            drawCenteredString(fontRenderer, "Настройка снастей", width / 2, height / 2 - 117, 0xFFFFFF);
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }

    public static final class UpdateRigMessage implements IMessage {
        private RigConfig config;
        public UpdateRigMessage() { }
        private UpdateRigMessage(RigConfig config) { this.config = config; }
        @Override
        public void fromBytes(ByteBuf buf) {
            config = RigConfig.fromNbt(ByteBufUtils.readTag(buf));
        }
        @Override
        public void toBytes(ByteBuf buf) {
            ByteBufUtils.writeTag(buf, config.toNbt());
        }
    }

    public static final class UpdateRigHandler implements IMessageHandler<UpdateRigMessage, IMessage> {
        @Nullable
        @Override
        public IMessage onMessage(UpdateRigMessage message, MessageContext context) {
            EntityPlayer player = context.getServerHandler().player;
            context.getServerHandler().player.getServerWorld().addScheduledTask(
                    () -> saveRig(player, message.config));
            return null;
        }
    }
}
