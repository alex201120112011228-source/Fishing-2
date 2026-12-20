package com.example.chubfishingexp.system;

import com.example.chubfishingexp.ChubFishingExpansionMod;
import com.example.chubfishingexp.client.ChubFishing3DModelsBundle;
import com.example.chubfishingexp.client.models.ChubFishingHdModelsSuite;
import com.example.chubfishingexp.client.sound.ChubFishingAllSoundsBundle;
import com.example.chubfishingexp.entity.EntityIzhPlaneta2;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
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
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ChubFishingExpansionMod.MOD_ID)
public final class ChubFishingExpansionSystem {
    public static final String MODID = ChubFishingExpansionMod.MOD_ID;
    private static final String NBT_FIGHT = "ChubFightState";
    private static final String NBT_MOTO = "ChubIzhPlaneta2Sidecar";
    private static final Map<Long, GroundbaitZone> ZONES = new java.util.HashMap<>();
    private static final List<Item> NEW_ITEMS = new ArrayList<>();
    private static final SimpleNetworkWrapper NETWORK =
            NetworkRegistry.INSTANCE.newSimpleChannel("cfexp_vehicle");
    private static boolean initialized;

    private ChubFishingExpansionSystem() {
    }

    public enum RodCatalog {
        MIKADO_PRINCESS("Mikado Princess", "Матч/поплавок", 6.5F, 1.00F, false),
        FEEDER_RIVER_100("Feeder River 100g", "Фидер (квивертип)", 14.0F, 1.25F, true),
        MAXIMUS_WORKHORSE_10_30("Maximus Workhorse 10-30g", "Спиннинг", 11.5F, 1.20F, false),
        SHIMANO_CATANA_CX("Shimano Catana CX", "Спиннинг/берег", 10.0F, 1.15F, false),
        DAIWA_NINJA_X_FEEDER("Daiwa Ninja X Feeder", "Фидер (квивертип)", 13.5F, 1.22F, true),
        SALMO_DIAMOND_BOLOGNESE("Salmo Diamond Bolognese", "Болонка", 8.0F, 1.08F, false);
        public final String title;
        public final String style;
        public final float maxLoadKg;
        public final float sensitivity;
        public final boolean hasQuivertip;
        RodCatalog(String title, String style, float maxLoadKg, float sensitivity, boolean hasQuivertip) {
            this.title = title;
            this.style = style;
            this.maxLoadKg = maxLoadKg;
            this.sensitivity = sensitivity;
            this.hasQuivertip = hasQuivertip;
        }
    }

    public enum FloatCatalog {
        WAGGLER_4G("Ваглер 4 г", 4.0F, 0.85F),
        BOLO_8G("Болонский 8 г", 8.0F, 1.00F),
        RIVER_14G("Речной каплевидный 14 г", 14.0F, 1.15F),
        FOAM_DIY_12G("Самодельный пенный 12 г", 12.0F, 1.10F),
        NIGHT_LED_6G("Ночной с подсветкой 6 г", 6.0F, 1.05F);
        public final String title;
        public final float grams;
        public final float waveStability;
        FloatCatalog(String title, float grams, float waveStability) {
            this.title = title;
            this.grams = grams;
            this.waveStability = waveStability;
        }
    }

    public enum ExpansionItemKind {
        ROD_MIKADO_PRINCESS,
        ROD_FEEDER_RIVER_100,
        ROD_MAXIMUS_WORKHORSE_10_30,
        ROD_SHIMANO_CATANA_CX,
        ROD_DAIWA_NINJA_X_FEEDER,
        ROD_SALMO_DIAMOND_BOLOGNESE,
        FLOAT_WAGGLER_4G,
        FLOAT_BOLO_8G,
        FLOAT_RIVER_14G,
        FLOAT_FOAM_DIY_12G,
        FLOAT_NIGHT_LED_6G,
        SONAR_CLIP_MODULE,
        IZH_PLANETA_2_SIDECAR;

        public String regName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final class GroundbaitZone {
        public final BlockPos pos;
        public float density;
        public long expiresTick;
        public GroundbaitZone(BlockPos pos, float density, long expiresTick) {
            this.pos = pos.toImmutable();
            this.density = density;
            this.expiresTick = expiresTick;
        }
    }

    public static final class FightState {
        public boolean active;
        public String speciesName = "Голавль";
        public float weightKg = 1.45F;
        public int lengthCm = 42;
        public float distanceMeters = 26.0F;
        public float lineTension = 0.20F;
        public float fishPull = 0.30F;
        public boolean biteAlert;
        public boolean quiverDip;
        public boolean floatSubmerged;

        public NBTTagCompound toNbt() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setBoolean("active", active);
            tag.setString("species", speciesName);
            tag.setFloat("kg", weightKg);
            tag.setInteger("cm", lengthCm);
            tag.setFloat("dist", distanceMeters);
            tag.setFloat("tension", lineTension);
            tag.setFloat("pull", fishPull);
            tag.setBoolean("bite", biteAlert);
            tag.setBoolean("quiver", quiverDip);
            tag.setBoolean("floatSub", floatSubmerged);
            return tag;
        }

        public static FightState fromNbt(@Nullable NBTTagCompound tag) {
            FightState state = new FightState();
            if (tag == null) return state;
            state.active = tag.getBoolean("active");
            if (!tag.getString("species").isEmpty()) state.speciesName = tag.getString("species");
            state.weightKg = tag.getFloat("kg");
            state.lengthCm = tag.getInteger("cm");
            state.distanceMeters = tag.getFloat("dist");
            state.lineTension = tag.getFloat("tension");
            state.fishPull = tag.getFloat("pull");
            state.biteAlert = tag.getBoolean("bite");
            state.quiverDip = tag.getBoolean("quiver");
            state.floatSubmerged = tag.getBoolean("floatSub");
            return state;
        }
    }

    public static final class MotoState {
        public float fuelLiters = 14.0F;
        public final float maxFuelLiters = 18.0F;
        public float wheelAngle;
        public boolean engineRunning = true;
        public final List<ItemStack> sidecarRods = new ArrayList<>();

        public NBTTagCompound toNbt() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setFloat("fuel", fuelLiters);
            tag.setFloat("wheel", wheelAngle);
            tag.setBoolean("running", engineRunning);
            NBTTagList rods = new NBTTagList();
            for (ItemStack stack : sidecarRods) {
                if (!stack.isEmpty()) rods.appendTag(stack.writeToNBT(new NBTTagCompound()));
            }
            tag.setTag("rods", rods);
            return tag;
        }

        public static MotoState fromNbt(@Nullable NBTTagCompound tag) {
            MotoState state = new MotoState();
            if (tag == null) return state;
            state.fuelLiters = MathHelper.clamp(tag.getFloat("fuel"), 0.0F, state.maxFuelLiters);
            state.wheelAngle = tag.getFloat("wheel");
            state.engineRunning = tag.getBoolean("running");
            NBTTagList rods = tag.getTagList("rods", 10);
            for (int i = 0; i < rods.tagCount() && i < 6; i++) {
                state.sidecarRods.add(new ItemStack(rods.getCompoundTagAt(i)));
            }
            return state;
        }
    }

    public static final Map<ExpansionItemKind, Item> ITEMS = new EnumMap<>(ExpansionItemKind.class);

    public static FightState getFight(EntityPlayer player) {
        return FightState.fromNbt(player.getEntityData().getCompoundTag(NBT_FIGHT));
    }

    public static void saveFight(EntityPlayer player, FightState state) {
        player.getEntityData().setTag(NBT_FIGHT, state.toNbt());
    }

    public static MotoState getMoto(EntityPlayer player) {
        return MotoState.fromNbt(player.getEntityData().getCompoundTag(NBT_MOTO));
    }

    public static void saveMoto(EntityPlayer player, MotoState state) {
        player.getEntityData().setTag(NBT_MOTO, state.toNbt());
    }

    public static void startBite(EntityPlayer player, String species, float weightKg,
                                 int lengthCm, float distMeters, boolean feeder) {
        FightState state = getFight(player);
        state.active = false;
        state.biteAlert = true;
        state.speciesName = species;
        state.weightKg = weightKg;
        state.lengthCm = lengthCm;
        state.distanceMeters = Math.max(4.0F, distMeters);
        state.quiverDip = feeder;
        state.floatSubmerged = !feeder;
        state.fishPull = MathHelper.clamp(weightKg / 6.0F, 0.15F, 0.95F);
        saveFight(player, state);
        ChubFishingAllSoundsBundle.playAction(player,
                feeder ? ChubFishingAllSoundsBundle.ActionSound.BITE_QUIVERTIP
                        : ChubFishingAllSoundsBundle.ActionSound.BITE_FLOAT,
                1.0F, 1.0F);
    }

    public static String strikeAndHook(EntityPlayer player) {
        FightState state = getFight(player);
        if (!state.biteAlert) return "Поклёвки ещё нет — жди загиб квивертипа или уход поплавка.";
        state.biteAlert = false;
        state.quiverDip = false;
        state.floatSubmerged = false;
        state.active = true;
        state.lineTension = 0.35F;
        saveFight(player, state);
        return String.format(Locale.ROOT, "Подсечка! На крючке %s (%.2f кг, %d см) — крути катушку!",
                state.speciesName, state.weightKg, state.lengthCm);
    }

    public static String reelInStep(EntityPlayer player, RodCatalog rod, float dragRelease,
                                    boolean autoLandingNet) {
        FightState state = getFight(player);
        if (!state.active) return "";
        float surge = 0.04F + player.getRNG().nextFloat() * state.fishPull * 0.14F;
        float relief = dragRelease * 0.12F;
        state.lineTension = MathHelper.clamp(state.lineTension + surge - relief, 0.05F, 1.05F);
        if (state.lineTension >= 1.0F) {
            state.active = false;
            saveFight(player, state);
            return "Обрыв! " + state.speciesName + " (" + state.weightKg + " кг, "
                    + state.lengthCm + " см) ушёл.";
        }
        float reelMeters = (1.8F + rod.sensitivity * 0.9F) * (1.0F - state.lineTension * 0.45F);
        state.distanceMeters = Math.max(0.0F, state.distanceMeters - reelMeters);
        if (state.distanceMeters <= 1.2F) {
            state.active = false;
            saveFight(player, state);
            String note = autoLandingNet ? " (принят авто-подсачеком)" : " (принят в подсачек)";
            return String.format(Locale.ROOT, "Трофей на берегу: %s — %.2f кг, %d см%s",
                    state.speciesName, state.weightKg, state.lengthCm, note);
        }
        saveFight(player, state);
        return String.format(Locale.ROOT, "Подмотка: %.1f м | Нагрузка %.0f%%",
                state.distanceMeters, state.lineTension * 100.0F);
    }

    public static void addGroundbaitZone(World world, BlockPos pos, float power, long durationTicks) {
        if (world.isRemote) return;
        long key = pos.toLong();
        GroundbaitZone zone = ZONES.get(key);
        if (zone == null) {
            ZONES.put(key, new GroundbaitZone(pos,
                    MathHelper.clamp(0.35F * power, 0.2F, 1.0F),
                    world.getTotalWorldTime() + durationTicks));
        } else {
            zone.density = MathHelper.clamp(zone.density + 0.25F * power, 0.2F, 1.0F);
            zone.expiresTick = Math.max(zone.expiresTick, world.getTotalWorldTime() + durationTicks);
        }
    }

    public static String readSonarOverlay(World world, BlockPos pos) {
        GroundbaitZone zone = ZONES.get(pos.toLong());
        float density = zone != null && zone.expiresTick > world.getTotalWorldTime()
                ? zone.density : 0.18F;
        int depth = 2 + Math.abs(pos.getX() * 31 + pos.getZ() * 17) % 7;
        int marks = Math.max(1, Math.round(density * 8));
        return String.format(Locale.ROOT, "Эхолот: глубина %d м | Рыбы в пятне: %d дуг (%.0f%%)",
                depth, marks, density * 100.0F);
    }

    public static boolean storeRodInSidecar(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return false;
        MotoState moto = getMoto(player);
        if (moto.sidecarRods.size() >= 6) return false;
        moto.sidecarRods.add(stack.copy());
        stack.shrink(1);
        saveMoto(player, moto);
        return true;
    }

    public static void refuelMoto(EntityPlayer player, float liters) {
        MotoState moto = getMoto(player);
        moto.fuelLiters = MathHelper.clamp(moto.fuelLiters + liters, 0.0F, moto.maxFuelLiters);
        moto.engineRunning = moto.fuelLiters > 0.0F;
        saveMoto(player, moto);
    }

    public static void initialize() {
        if (initialized) return;
        initialized = true;
        NETWORK.registerMessage(ActionHandler.class, ActionMessage.class, 0, Side.SERVER);
        NETWORK.registerMessage(StateHandler.class, StateMessage.class, 1, Side.CLIENT);
        for (ExpansionItemKind kind : ExpansionItemKind.values()) {
            Item item;
            if (kind == ExpansionItemKind.ROD_MIKADO_PRINCESS) {
                item = ChubFishingExpansionMod.MIKADO_ROD;
            } else if (kind.name().startsWith("ROD_")) {
                item = new ItemFishingRod().setMaxDamage(480);
            } else if (kind == ExpansionItemKind.SONAR_CLIP_MODULE
                    || kind == ExpansionItemKind.IZH_PLANETA_2_SIDECAR) {
                item = kind == ExpansionItemKind.IZH_PLANETA_2_SIDECAR
                        ? new MotorcycleItem() : new MenuItem();
            } else {
                item = new Item();
            }
            if (kind != ExpansionItemKind.ROD_MIKADO_PRINCESS) {
                item.setUnlocalizedName(MODID + "." + kind.regName());
                item.setCreativeTab(ChubFishingExpansionMod.TAB);
                item.setRegistryName(MODID, kind.regName());
                item.setMaxStackSize(kind == ExpansionItemKind.IZH_PLANETA_2_SIDECAR ? 1 : 16);
                NEW_ITEMS.add(item);
            }
            ITEMS.put(kind, item);
        }
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        if (!NEW_ITEMS.isEmpty()) event.getRegistry().registerAll(NEW_ITEMS.toArray(new Item[0]));
        Item moto = ITEMS.get(ExpansionItemKind.IZH_PLANETA_2_SIDECAR);
        if (moto != null) {
            GameRegistry.addShapedRecipe(new ResourceLocation(MODID, "izh_planeta_2_sidecar"),
                    null, new ItemStack(moto),
                    "ILI", "WCW", "IRI",
                    'I', Items.IRON_INGOT, 'L', Items.LEATHER, 'W', Items.BUCKET,
                    'C', Item.getItemFromBlock(Blocks.CHEST), 'R', Items.REDSTONE);
        }
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onRegisterModels(ModelRegistryEvent event) {
        ExpansionRenderer renderer = new ExpansionRenderer();
        for (Item item : ITEMS.values()) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
            if (item == ITEMS.get(ExpansionItemKind.IZH_PLANETA_2_SIDECAR)) {
                item.setTileEntityItemStackRenderer(renderer);
            } else {
                ChubFishing3DModelsBundle.register(
                        item, item.getRegistryName().getResourcePath());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        World world = player.world;
        MotoState moto = getMoto(player);
        boolean moving = player.moveForward != 0.0F || player.moveStrafing != 0.0F;
        if (moto.engineRunning && moto.fuelLiters > 0.0F && moving && !world.isRemote) {
            moto.fuelLiters = Math.max(0.0F, moto.fuelLiters - 0.004F);
            if (moto.fuelLiters == 0.0F) moto.engineRunning = false;
            moto.wheelAngle += 0.65F;
            saveMoto(player, moto);
        }
        if (world.isRemote && moto.engineRunning && moto.fuelLiters > 0.0F
                && (moving || world.getTotalWorldTime() % 12 == 0)) {
            double sx = player.posX - player.getLookVec().x * 1.1;
            double sy = player.posY + 0.45;
            double sz = player.posZ - player.getLookVec().z * 1.1;
            world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, sx, sy, sz, 0.0, 0.03, 0.0);
        }
        if (!world.isRemote && world.getTotalWorldTime() % 60 == 0) {
            long now = world.getTotalWorldTime();
            ZONES.entrySet().removeIf(entry -> entry.getValue().expiresTick <= now);
            for (GroundbaitZone zone : ZONES.values()) {
                zone.density = MathHelper.clamp(zone.density + 0.04F, 0.0F, 1.0F);
                if (world.rand.nextFloat() < 0.35F) {
                    world.spawnParticle(EnumParticleTypes.SUSPENDED,
                            zone.pos.getX() + 0.5D,
                            zone.pos.getY() + 0.2D,
                            zone.pos.getZ() + 0.5D,
                            (world.rand.nextDouble() - 0.5D) * 0.15D,
                            0.02D,
                            (world.rand.nextDouble() - 0.5D) * 0.15D);
                }
            }
        }

        if (!world.isRemote && world.getTotalWorldTime() % 10 == 0 && player instanceof EntityPlayerMP) {
            NETWORK.sendTo(new StateMessage(getFight(player).toNbt(), moto.toNbt()),
                    (EntityPlayerMP) player);
        }
    }

    @SideOnly(Side.CLIENT)
    public static void sendAction(int action) {
        NETWORK.sendToServer(new ActionMessage(action));
    }

    @SideOnly(Side.CLIENT)
    public static void openComfortGui() {
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player != null) openMenu(player);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player == null) return;
        FightState fight = getFight(player);
        MotoState moto = getMoto(player);
        if (fight.biteAlert) {
            event.getLeft().add(fight.quiverDip
                    ? "§e[КВИВЕРТИП ЗАГНУТ!] §fОткрой панель и подсечку!"
                    : "§e[ПОПЛАВОК УШЁЛ!] §fОткрой панель и подсечку!");
        } else if (fight.active) {
            event.getLeft().add(String.format(Locale.ROOT,
                    "§aВываживание: %s (%.2f кг, %d см) | %.1f м | Нагрузка: %.0f%%",
                    fight.speciesName, fight.weightKg, fight.lengthCm,
                    fight.distanceMeters, fight.lineTension * 100.0F));
        }
        event.getLeft().add(String.format(Locale.ROOT,
                "§7ИЖ Планета-2: бензин %.1f/%.1f л | Удочек в коляске: %d/6",
                moto.fuelLiters, moto.maxFuelLiters, moto.sidecarRods.size()));
    }

    private static void runAction(EntityPlayer player, int action) {
        switch (action) {
            case 1: {
                boolean hadBite = getFight(player).biteAlert;
                player.sendMessage(new TextComponentString(strikeAndHook(player)));
                if (hadBite) {
                    ChubFishingAllSoundsBundle.playAction(player,
                            ChubFishingAllSoundsBundle.ActionSound.STRIKE_HOOK, 0.9F, 1.0F);
                }
                break;
            }
            case 2: {
                boolean wasReeling = getFight(player).active;
                Item rodItem = player.getHeldItemMainhand().getItem();
                RodCatalog rod = rodItem.getRegistryName() != null
                        && rodItem.getRegistryName().getResourcePath().contains("feeder")
                        ? RodCatalog.FEEDER_RIVER_100 : RodCatalog.MIKADO_PRINCESS;
                String result = reelInStep(player, rod, 0.45F, true);
                if (wasReeling && !result.isEmpty()) {
                    ChubFishingAllSoundsBundle.ActionSound sound =
                            result.startsWith("Обрыв!")
                                    ? ChubFishingAllSoundsBundle.ActionSound.LINE_SNAP
                                    : result.startsWith("Трофей")
                                    ? ChubFishingAllSoundsBundle.ActionSound.LANDING_NET
                                    : ChubFishingAllSoundsBundle.ActionSound.REEL_TURN;
                    ChubFishingAllSoundsBundle.playAction(player, sound, 0.9F, 1.0F);
                }
                if (!result.isEmpty()) player.sendMessage(new TextComponentString(result));
                break;
            }
            case 3:
                ChubFishingAllSoundsBundle.playAction(player,
                        ChubFishingAllSoundsBundle.ActionSound.SONAR_SCAN, 0.9F, 1.0F);
                ChubFishingAllSoundsBundle.playFishSearchAndCatch(player, null, false);
                player.sendMessage(new TextComponentString(readSonarOverlay(
                        player.world, player.getPosition())));
                break;
            case 4:
                refuelMoto(player, 5.0F);
                ChubFishingAllSoundsBundle.playAction(player,
                        ChubFishingAllSoundsBundle.ActionSound.MOTO_REFUEL, 0.9F, 1.0F);
                player.sendMessage(new TextComponentString("Бак ИЖ Планета-2 пополнен на 5 л."));
                break;
            case 5: {
                boolean stored = storeRodInSidecar(player, player.getHeldItemMainhand());
                if (stored) {
                    ChubFishingAllSoundsBundle.playAction(player,
                            ChubFishingAllSoundsBundle.ActionSound.SIDECAR_STORE, 0.9F, 1.0F);
                }
                player.sendMessage(new TextComponentString(stored
                        ? "Удочка уложена в коляску." : "Коляска полна или в руке пусто."));
                break;
            }
            case 6:
                addGroundbaitZone(player.world, player.getPosition(), 1.35F, 3600L);
                ChubFishingAllSoundsBundle.playAction(player,
                        ChubFishingAllSoundsBundle.ActionSound.GROUNDBAIT_THROW, 0.9F, 1.0F);
                player.sendMessage(new TextComponentString("Точка закормлена, рыба подходит быстрее."));
                break;
            default:
                break;
        }
    }

    private static class MenuItem extends Item {
        @Override
        public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(
                World world, EntityPlayer player, net.minecraft.util.EnumHand hand) {
            if (world.isRemote) openMenu(player);
            return new net.minecraft.util.ActionResult<>(
                    net.minecraft.util.EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }
    }

    private static class MotorcycleItem extends Item {
        @Override
        public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(
                World world, EntityPlayer player, net.minecraft.util.EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote) {
                EntityIzhPlaneta2 motorcycle = new EntityIzhPlaneta2(world);
                motorcycle.setPosition(
                        player.posX + player.getLookVec().x * 2.0D,
                        player.posY,
                        player.posZ + player.getLookVec().z * 2.0D);
                motorcycle.rotationYaw = player.rotationYaw;
                world.spawnEntity(motorcycle);
                if (!player.capabilities.isCreativeMode) {
                    stack.shrink(1);
                }
                ChubFishingAllSoundsBundle.playAction(player,
                        ChubFishingAllSoundsBundle.ActionSound.MOTO_START, 1.0F, 1.0F);
            }
            return new net.minecraft.util.ActionResult<>(
                    net.minecraft.util.EnumActionResult.SUCCESS, stack);
        }
    }

    @SideOnly(Side.CLIENT)
    private static void openMenu(EntityPlayer player) {
        Minecraft.getMinecraft().displayGuiScreen(new ComfortMenuGui(player));
    }

    @SideOnly(Side.CLIENT)
    public static final class ComfortMenuGui extends GuiScreen {
        private final EntityPlayer player;
        public ComfortMenuGui(EntityPlayer player) { this.player = player; }
        @Override
        public void initGui() {
            buttonList.clear();
            int x = width / 2 - 125;
            int y = height / 2 - 72;
            buttonList.add(new GuiButton(1, x, y, 250, 20, "Подсечь при поклёвке"));
            buttonList.add(new GuiButton(2, x, y + 24, 250, 20, "Крутить катушку"));
            buttonList.add(new GuiButton(3, x, y + 48, 250, 20, "Эхолот в точке заброса"));
            buttonList.add(new GuiButton(4, x, y + 72, 250, 20, "Залить 5 л бензина"));
            buttonList.add(new GuiButton(5, x, y + 96, 250, 20, "Убрать удочку в коляску"));
            buttonList.add(new GuiButton(6, x, y + 120, 250, 20, "Закормить точку"));
        }
        @Override
        protected void actionPerformed(GuiButton button) throws IOException {
            NETWORK.sendToServer(new ActionMessage(button.id));
        }
        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            drawDefaultBackground();
            int centerX = width / 2;
            int top = height / 2 - 96;
            drawRect(centerX - 180, top - 18, centerX + 180, top - 2, 0xFF17202A);
            drawCenteredString(fontRenderer, "РАБОЧАЯ КАБИНА РЫБАКА",
                    centerX, top - 14, 0xFFF2C94C);

            drawRect(centerX - 180, top + 2, centerX - 18, top + 142, 0xB8212A31);
            drawRect(centerX - 176, top + 6, centerX - 22, top + 138, 0xFF26333D);
            drawCenteredString(fontRenderer, "ИЖ ПЛАНЕТА-2", centerX - 99, top + 12, 0xFFFFFFFF);

            MotoState moto = getMoto(player);
            String fuel = String.format(Locale.ROOT, "Бензин: %.1f / %.1f л",
                    moto.fuelLiters, moto.maxFuelLiters);
            String rods = "Удочки в коляске: " + moto.sidecarRods.size() + " / 6";
            drawString(fontRenderer, fuel, centerX - 168, top + 34, 0xFFBFE3FF);
            drawString(fontRenderer, rods, centerX - 168, top + 48, 0xFFBFE3FF);
            drawRect(centerX - 168, top + 64, centerX - 28, top + 68, 0xFF11171B);
            int fuelWidth = Math.round((moto.fuelLiters / moto.maxFuelLiters) * 140.0F);
            drawRect(centerX - 168, top + 64, centerX - 168 + fuelWidth, top + 68, 0xFF44C77A);

            ItemStack motorcycle = new ItemStack(
                    ITEMS.get(ExpansionItemKind.IZH_PLANETA_2_SIDECAR));
            itemRender.renderItemAndEffectIntoGUI(motorcycle, centerX - 126, top + 82);

            drawRect(centerX - 12, top + 2, centerX + 180, top + 142, 0xB8212A31);
            drawRect(centerX - 8, top + 6, centerX + 176, top + 138, 0xFF26333D);
            drawCenteredString(fontRenderer, "СНАСТИ И ПОКЛЁВКА",
                    centerX + 84, top + 12, 0xFFFFFFFF);
            FightState fight = getFight(player);
            String state = fight.active
                    ? "Вываживание: " + fight.speciesName
                    : fight.biteAlert ? "ПОКЛЁВКА!" : "Ожидание поклёвки";
            drawString(fontRenderer, state, centerX + 2, top + 34, 0xFFF2C94C);
            if (fight.active) {
                drawString(fontRenderer,
                        String.format(Locale.ROOT, "%.2f кг | %d см",
                                fight.weightKg, fight.lengthCm),
                        centerX + 2, top + 48, 0xFFBFE3FF);
                drawRect(centerX + 2, top + 64, centerX + 168, top + 68, 0xFF11171B);
                int tension = Math.round(MathHelper.clamp(fight.lineTension, 0.0F, 1.0F) * 166.0F);
                drawRect(centerX + 2, top + 64, centerX + 2 + tension, top + 68,
                        tension > 150 ? 0xFFE05252 : 0xFF44C77A);
            }
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }

    public static final class ActionMessage implements IMessage {
        private int action;
        public ActionMessage() { }
        public ActionMessage(int action) { this.action = action; }
        @Override
        public void fromBytes(ByteBuf buf) { action = buf.readInt(); }
        @Override
        public void toBytes(ByteBuf buf) { buf.writeInt(action); }
    }

    public static final class ActionHandler implements IMessageHandler<ActionMessage, IMessage> {
        @Nullable
        @Override
        public IMessage onMessage(ActionMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> runAction(player, message.action));
            return null;
        }
    }

    public static final class StateMessage implements IMessage {
        private NBTTagCompound fight;
        private NBTTagCompound moto;
        public StateMessage() { }
        public StateMessage(NBTTagCompound fight, NBTTagCompound moto) {
            this.fight = fight;
            this.moto = moto;
        }
        @Override
        public void fromBytes(ByteBuf buf) {
            fight = ByteBufUtils.readTag(buf);
            moto = ByteBufUtils.readTag(buf);
        }
        @Override
        public void toBytes(ByteBuf buf) {
            ByteBufUtils.writeTag(buf, fight);
            ByteBufUtils.writeTag(buf, moto);
        }
    }

    public static final class StateHandler implements IMessageHandler<StateMessage, IMessage> {
        @Nullable
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(StateMessage message, MessageContext context) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player != null) {
                    player.getEntityData().setTag(NBT_FIGHT, message.fight);
                    player.getEntityData().setTag(NBT_MOTO, message.moto);
                }
            });
            return null;
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class ExpansionRenderer extends TileEntityItemStackRenderer {
        private final ChubFishingHdModelsSuite.ModelIzhPlaneta2SidecarHd motoModel =
                new ChubFishingHdModelsSuite.ModelIzhPlaneta2SidecarHd();
        private final ChubFishingHdModelsSuite.ModelFeederRodRigHd feederModel =
                new ChubFishingHdModelsSuite.ModelFeederRodRigHd();
        private final FloatAndQuiverModel tackleModel = new FloatAndQuiverModel();
        private static final ResourceLocation TEX_MOTO =
                new ResourceLocation(MODID, "textures/items/izh_planeta_2_sidecar_64.png");
        private static final ResourceLocation TEX_TACKLE =
                new ResourceLocation(MODID, "textures/items/tackle_32.png");

        @Override
        public void renderByItem(ItemStack stack, float partialTicks) {
            Minecraft mc = Minecraft.getMinecraft();
            EntityPlayer player = mc.player;
            float time = (player == null ? 0.0F : player.ticksExisted) + partialTicks;
            String path = stack.getItem().getRegistryName() == null ? ""
                    : stack.getItem().getRegistryName().getResourcePath();
            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            try {
                GlStateManager.translate(0.5F, 0.5F, 0.5F);
                GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                if (path.contains("izh_planeta_2_sidecar")) {
                    mc.getTextureManager().bindTexture(TEX_MOTO);
                    MotoState moto = player == null ? new MotoState() : getMoto(player);
                    float speed = player != null
                            && (player.moveForward != 0.0F || player.moveStrafing != 0.0F) ? 0.65F : 0.0F;
                    float vibration = moto.engineRunning ? MathHelper.sin(time * 1.6F) * 0.015F : 0.0F;
                    GlStateManager.translate(0.0F, -0.25F + vibration, 0.0F);
                    GlStateManager.scale(0.85F, 0.85F, 0.85F);
                    motoModel.renderAnimated(player, moto.wheelAngle + time * speed, 0.0F,
                            vibration, !moto.sidecarRods.isEmpty(), 0.0625F);
                } else {
                    mc.getTextureManager().bindTexture(TEX_TACKLE);
                    FightState fight = player == null ? new FightState() : getFight(player);
                    float tipBend = fight.quiverDip
                            ? 0.55F + MathHelper.sin(time * 1.2F) * 0.14F
                            : MathHelper.sin(time * 0.08F) * 0.04F;
                    float floatBob = fight.floatSubmerged
                            ? -0.35F + MathHelper.sin(time * 0.9F) * 0.08F
                            : MathHelper.sin(time * 0.12F) * 0.05F;
                    float loadBend = fight.active ? fight.lineTension * 0.65F : 0.0F;
                    if (path.contains("feeder")) {
                        feederModel.renderRig(time, tipBend, loadBend, time * 0.45F,
                                false, 0.0625F);
                    } else {
                        tackleModel.render(0.0625F, tipBend + loadBend, floatBob);
                    }
                }
            } finally {
                GlStateManager.disableRescaleNormal();
                GlStateManager.popMatrix();
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class IzhPlaneta2SidecarModel extends ModelBase {
        private final ModelRenderer frame;
        private final ModelRenderer tank;
        private final ModelRenderer seat;
        private final ModelRenderer exhaust;
        private final ModelRenderer sidecarTub;
        private final ModelRenderer frontWheel;
        private final ModelRenderer rearWheel;
        private final ModelRenderer sidecarWheel;
        public IzhPlaneta2SidecarModel() {
            textureWidth = 64;
            textureHeight = 64;
            frame = new ModelRenderer(this, 0, 0);
            frame.addBox(-2.0F, -6.0F, -10.0F, 4, 4, 20);
            tank = new ModelRenderer(this, 0, 24);
            tank.addBox(-3.5F, -10.5F, -5.0F, 7, 5, 10);
            seat = new ModelRenderer(this, 34, 24);
            seat.addBox(-3.0F, -10.0F, 4.0F, 6, 3, 7);
            exhaust = new ModelRenderer(this, 0, 42);
            exhaust.addBox(-4.2F, -4.0F, 2.0F, 2, 2, 14);
            sidecarTub = new ModelRenderer(this, 28, 0);
            sidecarTub.addBox(6.0F, -8.0F, -6.0F, 9, 6, 14);
            frontWheel = wheel(0.0F, -10.0F);
            rearWheel = wheel(0.0F, 9.0F);
            sidecarWheel = wheel(10.5F, 1.0F);
        }
        private ModelRenderer wheel(float x, float z) {
            ModelRenderer wheel = new ModelRenderer(this, 44, 44);
            wheel.addBox(-1.0F, -4.0F, -4.0F, 2, 8, 8);
            wheel.setRotationPoint(x, 2.0F, z);
            return wheel;
        }
        public void render(float scale, float wheelRotation, boolean hasRods) {
            frontWheel.rotateAngleX = wheelRotation;
            rearWheel.rotateAngleX = wheelRotation;
            sidecarWheel.rotateAngleX = wheelRotation;
            frame.render(scale);
            tank.render(scale);
            seat.render(scale);
            exhaust.render(scale);
            sidecarTub.render(scale);
            frontWheel.render(scale);
            rearWheel.render(scale);
            sidecarWheel.render(scale);
            if (hasRods) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(0.65F, -0.65F, 0.0F);
                GlStateManager.rotate(12.0F, 1.0F, 0.0F, 0.0F);
                exhaust.render(scale * 0.55F);
                GlStateManager.popMatrix();
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class FloatAndQuiverModel extends ModelBase {
        private final ModelRenderer body;
        private final ModelRenderer tip;
        public FloatAndQuiverModel() {
            textureWidth = 32;
            textureHeight = 32;
            body = new ModelRenderer(this, 0, 0);
            body.addBox(-1.5F, -4.0F, -1.5F, 3, 8, 3);
            tip = new ModelRenderer(this, 12, 0);
            tip.addBox(-0.5F, -10.0F, -0.5F, 1, 10, 1);
            tip.setRotationPoint(0.0F, -4.0F, 0.0F);
            body.addChild(tip);
        }
        public void render(float scale, float tipBend, float floatBob) {
            tip.rotateAngleX = tipBend;
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, floatBob, 0.0F);
            body.render(scale);
            GlStateManager.popMatrix();
        }
    }
}
