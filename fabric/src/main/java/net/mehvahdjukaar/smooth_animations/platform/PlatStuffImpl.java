package net.mehvahdjukaar.smooth_animations.platform;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.mehvahdjukaar.smooth_animations.ModConfigs;
import net.mehvahdjukaar.smooth_animations.SmoothAnimations;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.GsonHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Consumer;

public class PlatStuffImpl {

    public static <T extends CustomPacketPayload> void registerClientBoundPayload(CustomPacketPayload.Type<T> type,
                                                                                  StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                                  Consumer<T> handler) {
        PayloadTypeRegistry.playS2C().register(type, codec);
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            PlatStuffClient.registerReceiver(type, handler);
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(SmoothAnimations.MOD_ID + ".json");
    }

    public static void registerConfigs() {
        //bare bone config
        Path path = getConfigPath();
        try {
            JsonObject jo = Files.exists(path) ? GsonHelper.parse(Files.readString(path)) : new JsonObject();

            ModConfigs.fallingBlockLanding = GsonHelper.getAsBoolean(jo, "falling_block_landing", true);
            ModConfigs.entityRotationFix = GsonHelper.getAsBoolean(jo, "smooth_body_turning", true);
            ModConfigs.idleYawFollowsBody = GsonHelper.getAsBoolean(jo, "idle_yaw_follows_body", true);
            ModConfigs.boatRiderHeadFix = GsonHelper.getAsBoolean(jo, "boat_rider_head_fix", true);
            ModConfigs.smoothWalkTurning = GsonHelper.getAsBoolean(jo, "smooth_walk_turning", true);
            try {
                ModConfigs.ghastSwell = ModConfigs.GhastSwell.valueOf(GsonHelper.getAsString(jo, "ghast_swell", "vanilla").toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                ModConfigs.ghastSwell = ModConfigs.GhastSwell.VANILLA;
            }
            ModConfigs.ghastMouthFireball = GsonHelper.getAsBoolean(jo, "ghast_mouth_fireball", true);
            ModConfigs.witherYawFix = GsonHelper.getAsBoolean(jo, "wither_yaw_fix", true);
            ModConfigs.witherModelFix = GsonHelper.getAsBoolean(jo, "wither_model_fix", true);
            ModConfigs.pitchLerpFix = GsonHelper.getAsBoolean(jo, "mob_pitch_lerp", true);
            ModConfigs.slimeSquishLerp = GsonHelper.getAsBoolean(jo, "slime_squish_lerp", true);
            ModConfigs.snapEntityPosition = GsonHelper.getAsBoolean(jo, "snap_entity_position", true);
            ModConfigs.showServerHitboxes = GsonHelper.getAsBoolean(jo, "debug_server_hitboxes", false);
            ModConfigs.zeroTickEntitySync = GsonHelper.getAsBoolean(jo, "zero_tick_entity_sync", true);
            ModConfigs.earlyKnockbackSync = GsonHelper.getAsBoolean(jo, "early_knockback_sync", true);
            ModConfigs.serverLagFallback = GsonHelper.getAsBoolean(jo, "server_lag_fallback", true);
            ModConfigs.frameTimeCatchUp = GsonHelper.getAsBoolean(jo, "catch_up_frame_time_after_tick", true);
        } catch (Exception ex) {
            SmoothAnimations.LOGGER.error("Failed to load config {}", path, ex);
        }
        saveConfigs();
    }

    public static void saveConfigs() {
        Path path = getConfigPath();
        try {
            JsonObject jo = new JsonObject();
            jo.addProperty("smooth_body_turning", ModConfigs.entityRotationFix);
            jo.addProperty("idle_yaw_follows_body", ModConfigs.idleYawFollowsBody);
            jo.addProperty("boat_rider_head_fix", ModConfigs.boatRiderHeadFix);
            jo.addProperty("smooth_walk_turning", ModConfigs.smoothWalkTurning);
            jo.addProperty("mob_pitch_lerp", ModConfigs.pitchLerpFix);
            jo.addProperty("slime_squish_lerp", ModConfigs.slimeSquishLerp);
            jo.addProperty("snap_entity_position", ModConfigs.snapEntityPosition);
            jo.addProperty("falling_block_landing", ModConfigs.fallingBlockLanding);
            jo.addProperty("wither_yaw_fix", ModConfigs.witherYawFix);
            jo.addProperty("wither_model_fix", ModConfigs.witherModelFix);
            jo.addProperty("ghast_mouth_fireball", ModConfigs.ghastMouthFireball);
            jo.addProperty("ghast_swell", ModConfigs.ghastSwell.name().toLowerCase(Locale.ROOT));
            jo.addProperty("zero_tick_entity_sync", ModConfigs.zeroTickEntitySync);
            jo.addProperty("early_knockback_sync", ModConfigs.earlyKnockbackSync);
            jo.addProperty("server_lag_fallback", ModConfigs.serverLagFallback);
            jo.addProperty("catch_up_frame_time_after_tick", ModConfigs.frameTimeCatchUp);
            jo.addProperty("debug_server_hitboxes", ModConfigs.showServerHitboxes);
            Files.writeString(path, GSON.toJson(jo));

        } catch (Exception ex) {
            SmoothAnimations.LOGGER.error("Failed to save config {}", path, ex);
        }
    }
}
