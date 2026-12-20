package com.example.chubfishingexp.client.sound;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;
import java.util.Optional;

@Mod.EventBusSubscriber(modid = ChubFishingAllSoundsBundle.MODID)
public final class ChubFishingAllSoundsBundle {
    public static final String MODID = "chubfishing_exp";

    private ChubFishingAllSoundsBundle() {
    }

    public enum ActionSound {
        CAST_ROD("action_cast_rod", SoundCategory.PLAYERS, "Заброс снасти"),
        CLIP_SET("action_clip_set", SoundCategory.PLAYERS, "Установка клипсы на катушке"),
        GROUNDBAIT_MIX("action_groundbait_mix", SoundCategory.PLAYERS, "Смешивание прикормки"),
        GROUNDBAIT_THROW("action_groundbait_throw", SoundCategory.PLAYERS, "Закорм точки"),
        SONAR_SCAN("action_sonar_scan", SoundCategory.PLAYERS, "Поиск рыбы эхолотом"),
        FISH_SEARCH_PING("action_fish_search_ping", SoundCategory.PLAYERS, "Поиск рыбы в пятне"),
        BITE_QUIVERTIP("action_bite_quivertip", SoundCategory.PLAYERS, "Поклёвка по квивертипу"),
        BITE_FLOAT("action_bite_float", SoundCategory.PLAYERS, "Поклёвка по поплавку"),
        STRIKE_HOOK("action_strike_hook", SoundCategory.PLAYERS, "Подсечка рыбы"),
        REEL_TURN("action_reel_turn", SoundCategory.PLAYERS, "Оборот катушки"),
        DRAG_SCREAM("action_drag_scream", SoundCategory.PLAYERS, "Треск фрикциона"),
        LINE_SNAP("action_line_snap", SoundCategory.PLAYERS, "Обрыв лески"),
        FISH_ESCAPE("action_fish_escape", SoundCategory.PLAYERS, "Сход рыбы"),
        LANDING_NET("action_landing_net", SoundCategory.PLAYERS, "Приём в подсачек"),
        KEEPNET_PUT("action_keepnet_put", SoundCategory.PLAYERS, "Посадка в садок"),
        CHAIR_DEPLOY("action_chair_deploy", SoundCategory.BLOCKS, "Установка стула"),
        PLATFORM_DEPLOY("action_platform_deploy", SoundCategory.BLOCKS, "Установка фидерной платформы"),
        SIDECAR_STORE("action_sidecar_store", SoundCategory.PLAYERS, "Укладка удочки в коляску"),
        MOTO_REFUEL("action_moto_refuel", SoundCategory.PLAYERS, "Заправка ИЖ Планета-2"),
        MOTO_START("action_moto_start", SoundCategory.NEUTRAL, "Запуск двигателя ИЖ Планета-2"),
        MOTO_IDLE("action_moto_idle", SoundCategory.NEUTRAL, "Холостой ход ИЖ Планета-2"),
        MOTO_REV("action_moto_rev", SoundCategory.NEUTRAL, "Перегазовка ИЖ Планета-2"),
        MOTO_EXHAUST_POP("action_moto_exhaust_pop", SoundCategory.NEUTRAL, "Хлопок глушителя ИЖ Планета-2"),
        GUI_CLICK("action_gui_click", SoundCategory.MASTER, "Клик в меню снастей"),
        ENCYCLOPEDIA_OPEN("action_encyclopedia_open", SoundCategory.PLAYERS, "Открытие энциклопедии"),
        RAIS_BATYA_CAUGHT_JOY("rais_batya_caught_joy", SoundCategory.VOICE,
                "Раис батя: есть, поймал, красота!");

        public final String id;
        public final SoundCategory category;
        public final String subtitleRu;
        public final SoundEvent event;

        ActionSound(String id, SoundCategory category, String subtitleRu) {
            this.id = id;
            this.category = category;
            this.subtitleRu = subtitleRu;
            ResourceLocation location = new ResourceLocation(MODID, id);
            this.event = new SoundEvent(location).setRegistryName(location);
        }
    }

    public enum FishSound {
        CHUB("fish_chub", "Голавль"),
        WHITE_BREAM("fish_white_bream", "Густера"),
        ROACH("fish_roach", "Плотва"),
        BLEAK("fish_bleak", "Уклейка"),
        GUDGEON("fish_gudgeon", "Пескарь"),
        PIKE("fish_pike", "Щука"),
        ASP("fish_asp", "Жерех"),
        PERCH("fish_perch", "Окунь"),
        GRAYLING("fish_grayling", "Хариус"),
        BURBOT("fish_burbot", "Налим"),
        ZANDER("fish_zander", "Судак"),
        BREAM("fish_bream", "Лещ"),
        CARP("fish_carp", "Карп"),
        CRUCIAN_CARP("fish_crucian_carp", "Карась"),
        TENCH("fish_tench", "Линь"),
        IDE("fish_ide", "Язь"),
        RUDD("fish_rudd", "Краснопёрка"),
        MINNOW("fish_minnow", "Гольян"),
        DACE("fish_dace", "Елец"),
        RUFF("fish_ruff", "Ёрш"),
        BARBEL("fish_barbel", "Усач"),
        STERLET("fish_sterlet", "Стерлядь"),
        STURGEON("fish_sturgeon", "Осётр"),
        TAIMEN("fish_taimen", "Таймень"),
        CATFISH("fish_catfish", "Сом"),
        TROUT("fish_trout", "Форель"),
        EEL("fish_eel", "Угорь"),
        SCULPIN("fish_sculpin", "Бычок-подкаменщик"),
        SALMON("fish_salmon", "Лосось"),
        COD("fish_cod", "Треска"),
        HERRING("fish_herring", "Сельдь"),
        CHUB_MACKEREL("fish_chub_mackerel", "Скумбрия"),
        FLOUNDER("fish_flounder", "Камбала"),
        POLLOCK("fish_pollock", "Минтай"),
        HALIBUT("fish_halibut", "Палтус"),
        TUNA("fish_tuna", "Тунец"),
        MAHI_MAHI("fish_mahi_mahi", "Махи-махи"),
        SWORDFISH("fish_swordfish", "Меч-рыба"),
        MARLIN("fish_marlin", "Марлин"),
        BARRACUDA("fish_barracuda", "Барракуда"),
        TILAPIA("fish_tilapia", "Тиляпия"),
        CATLA("fish_catla", "Катла"),
        WHALE("fish_whale", "Кит");

        public final String id;
        public final String nameRu;
        public final SoundEvent event;

        FishSound(String id, String nameRu) {
            this.id = id;
            this.nameRu = nameRu;
            ResourceLocation location = new ResourceLocation(MODID, id);
            this.event = new SoundEvent(location).setRegistryName(location);
        }

        public static Optional<FishSound> byIdOrName(String token) {
            if (token == null) return Optional.empty();
            String normalized = token.trim().toLowerCase(Locale.ROOT);
            for (FishSound fish : values()) {
                if (fish.id.equals(normalized)
                        || fish.name().toLowerCase(Locale.ROOT).equals(normalized)
                        || fish.nameRu.toLowerCase(Locale.ROOT).equals(normalized)) {
                    return Optional.of(fish);
                }
            }
            return Optional.empty();
        }
    }

    @SubscribeEvent
    public static void onRegisterSounds(RegistryEvent.Register<SoundEvent> event) {
        for (ActionSound sound : ActionSound.values()) {
            event.getRegistry().register(sound.event);
        }
        for (FishSound sound : FishSound.values()) {
            event.getRegistry().register(sound.event);
        }
    }

    public static void playAction(EntityPlayer player, ActionSound action, float volume, float pitch) {
        if (player == null || player.world == null || action == null) return;
        playAt(player.world, player.posX, player.posY, player.posZ,
                action.event, action.category, volume, pitch);
    }

    public static void playFish(EntityPlayer player, FishSound fish, float volume, float pitch) {
        if (player == null || player.world == null || fish == null) return;
        playAt(player.world, player.posX, player.posY, player.posZ,
                fish.event, SoundCategory.NEUTRAL, volume, pitch);
    }

    public static void playFishSearchAndCatch(EntityPlayer player, String fishToken, boolean caught) {
        if (player == null || player.world == null) return;
        playAction(player, ActionSound.FISH_SEARCH_PING, 0.85F, 1.0F);
        if (!caught) return;

        FishSound fish = FishSound.byIdOrName(fishToken).orElse(FishSound.CHUB);
        playFish(player, fish, 1.0F, 0.95F + player.getRNG().nextFloat() * 0.1F);
        playAction(player, ActionSound.RAIS_BATYA_CAUGHT_JOY, 1.25F, 1.0F);
    }

    public static void playAt(World world, double x, double y, double z, SoundEvent sound,
                              SoundCategory category, float volume, float pitch) {
        if (world == null || sound == null || category == null) return;
        world.playSound(null, x, y, z, sound, category, volume, pitch);
    }
}
