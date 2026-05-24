package me.javierflores.profileTesting;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.papermc.paper.network.ChannelInitializeListenerHolder;
import net.kyori.adventure.key.Key;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import org.bukkit.plugin.java.JavaPlugin;

public final class ProfileTesting extends JavaPlugin {

    @Override
    public void onEnable() {
        ChannelInitializeListenerHolder.addListener(Key.key("profile_testing", "test_listener"), channel ->
                channel.pipeline().addBefore("packet_handler", "profile_change", new ChannelOutboundHandlerAdapter() {
                    @Override
                    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
                        msg = switch (msg) {
                            case ClientboundLoginFinishedPacket(GameProfile profile) ->
                                    new ClientboundLoginFinishedPacket(disguise(profile));

                            case ClientboundPlayerInfoUpdatePacket packet -> {
                                var entries = packet.entries().stream()
                                        .map(entry -> {
                                            var profile = entry.profile();
                                            if (profile == null) return entry;
                                            return new ClientboundPlayerInfoUpdatePacket.Entry(
                                                    entry.profileId(), disguise(profile), entry.listed(), entry.latency(),
                                                    entry.gameMode(), entry.displayName(), entry.showHat(),
                                                    entry.listOrder(), entry.chatSession()
                                            );
                                        })
                                        .toList();
                                yield new ClientboundPlayerInfoUpdatePacket(packet.actions(), entries);
                            }

                            default -> msg;
                        };
                        ctx.write(msg, promise);
                    }

                    private GameProfile disguise(GameProfile profile) {
                        var changed = new GameProfile(profile.getId(), profile.getName().substring(0, 4));
                        changed.getProperties().putAll(profile.getProperties());
                        return changed;
                    }
                })
        );
    }
}
