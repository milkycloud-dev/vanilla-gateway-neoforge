/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import dev.milkycloud.lobbybridge.LobbyPass;

@Mixin(value = PacketDecoder.class, remap = false)
public abstract class PacketDecoderMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(
        method = "decode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Ljava/util/List;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/codec/StreamCodec;decode(Ljava/lang/Object;)Ljava/lang/Object;"),
        remap = false
    )
    private Object lobbypass$decode(StreamCodec codec, Object input, ChannelHandlerContext ctx, ByteBuf buf, List<Object> out) {
        if (!LobbyPass.vanillaActive() || !(input instanceof ByteBuf in)) {
            return codec.decode(input);
        }
        int start = in.readerIndex();
        try {
            return codec.decode(in);
        } catch (RuntimeException first) {
            if (!LobbyPass.truncated(first) || !LobbyPass.ownsVanilla(ctx.pipeline().get(Connection.class))) {
                throw first;
            }
            for (int pad = 1; pad <= LobbyPass.MAX_PAD; pad++) {
                ByteBuf padded = Unpooled.wrappedBuffer(in.retainedSlice(start, in.writerIndex() - start), Unpooled.wrappedBuffer(new byte[pad]));
                try {
                    Object packet = codec.decode(padded);
                    in.readerIndex(in.writerIndex());
                    LobbyPass.padded(packet, pad);
                    return packet;
                } catch (RuntimeException again) {
                    if (!LobbyPass.truncated(again)) {
                        throw again;
                    }
                } finally {
                    padded.release();
                }
            }
            throw first;
        }
    }
}
