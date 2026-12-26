/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.payload.MinecraftRegisterPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = LobbyPass.MOD_ID)
@InflexusProprietary
public final class LobbyPass {
    // Inflexus provenance for this entry point only. Keep upstream attribution intact.
    private static final String INFLEXUS_ORIGIN = "inflexus_c895704e842360a0f2e3ee13";
    public static final String MOD_ID = "vanilla_gateway_neoforge";
    public static final Logger LOG = LoggerFactory.getLogger("LobbyPass");
    private static final int MAX_CHANNELS = 64;
    private static final List<String> PRIORITY = List.of("minecraft", "c", "voicechat");
    private static final Map<Connection, Boolean> PASSED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<String> KEEP_SERVERBOUND = Set.of("minecraft", "voicechat");
    private static final Set<ResourceLocation> DROPPED = Collections.synchronizedSet(new java.util.HashSet<>());
    public static final int MAX_PAD = 2;
    private static final Set<String> FAILED = Collections.synchronizedSet(new java.util.HashSet<>());
    private static final Set<String> PADDED =Collections.synchronizedSet(new java.util.HashSet<>());
    private static volatile List<String> allowed;
    // Registry hooks have no listener parameter. Only the current session owns them.
    private static volatile Connection vanillaOwner;

    public LobbyPass() {
        allowed = load();
        LOG.info("LobbyPass loaded, vanilla servers allowed for modded client: {}", allowed);
    }

    private static List<String> load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("vanilla-gateway-neoforge.txt");
        List<String> out = new ArrayList<>();
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) {
                Files.write(file, List.of("# One trusted vanilla server per line, as host:port.",
                    "# Example: lobby.example.com:25565"), StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE_NEW);
            }
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String entry = line.trim().toLowerCase(Locale.ROOT);
                if (!entry.isEmpty() && !entry.startsWith("#")) {
                    out.add(entry);
                }
            }
        } catch (IOException e) {
            LOG.warn("Cannot load Vanilla Gateway for NeoForge allowlist", e);
            return List.of();
        }
        return out;
    }

    public static boolean allowed(Connection connection) {
        List<String> list = allowed;
        if (list == null || connection == null) {
            return false;
        }
        SocketAddress addr = connection.getRemoteAddress();
        if (!(addr instanceof InetSocketAddress inet)) {
            return false;
        }
        int port = inet.getPort();
        List<String> keys = new ArrayList<>();
        String host = inet.getHostString().toLowerCase(Locale.ROOT);
        if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        keys.add(host + ":" + port);
        if (inet.getAddress() != null) {
            keys.add(inet.getAddress().getHostAddress().toLowerCase(Locale.ROOT) + ":" + port);
        }
        for (String key : keys) {
            if (list.contains(key)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized void markPassed(Connection connection) {
        if (PASSED.put(connection, true) == null) {
            connection.channel().closeFuture().addListener(ignored -> closed(connection));
        }
        if (!connection.isConnected()) {
            closed(connection);
            return;
        }
        VanillaIds.ensureLoaded();
        vanillaOwner = connection;
    }

    public static synchronized void markOther(Connection connection) {
        PASSED.replace(connection, false);
        if (vanillaOwner == connection) {
            vanillaOwner = null;
        }
    }

    private static synchronized void closed(Connection connection) {
        PASSED.remove(connection);
        if (vanillaOwner == connection) {
            vanillaOwner = null;
        }
    }

    public static boolean vanillaActive() {
        return vanillaOwner != null;
    }

    public static boolean ownsVanilla(Connection connection) {
        return connection != null && vanillaOwner == connection;
    }

    public static boolean dropServerbound(Connection connection, ResourceLocation id) {
        if (!passed(connection) || KEEP_SERVERBOUND.contains(id.getNamespace())) {
            return false;
        }
        if (DROPPED.add(id)) {
            LOG.info("LobbyPass: not sending {} to vanilla server", id);
        }
        return true;
    }

    public static boolean passed(Connection connection) {
        return connection != null && Boolean.TRUE.equals(PASSED.get(connection));
    }

    public static boolean truncated(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof IndexOutOfBoundsException) {
                return true;
            }
        }
        return false;
    }

    public static void padded(Object packet, int pad) {
        String name = packet.getClass().getName();
        if (PADDED.add(name)) {
            LOG.info("LobbyPass: {} from vanilla server decoded with {} zero byte(s) appended for client mod fields", name, pad);
        }
    }

    public static void entityDataSkipped(Object entity, int field) {
        String key = entity.getClass().getName() + "#" + field;
        if (FAILED.add(key)) {
            LOG.info("LobbyPass: skipped entity data field {} on {} (type differs from this client)", field, entity.getClass().getName());
        }
    }

    public static void handlerFailed(Object packet, Exception error) {
        String key = packet.getClass().getName() + "|" + error;
        if (FAILED.add(key)) {
            LOG.warn("LobbyPass: client mod failed on {} from vanilla server, staying connected", packet.getClass().getName(), error);
        }
    }

    public static void registryFieldDropped(String field, Object element) {
        String text = String.valueOf(element);
        LOG.warn("LobbyPass: registry element from vanilla server did not parse, loaded it without field '{}': {}", field,
            text.length() > 160 ? text.substring(0, 160) + "..." : text);
    }

    public static CustomPacketPayload trim(Connection connection, CustomPacketPayload payload) {
        if (!passed(connection) || !(payload instanceof MinecraftRegisterPayload register)) {
            return payload;
        }
        Set<ResourceLocation> channels = register.newChannels();
        if (channels.size() <= MAX_CHANNELS) {
            return payload;
        }
        List<ResourceLocation> sorted = new ArrayList<>(channels);
        sorted.sort(Comparator.comparingInt(LobbyPass::rank));
        Set<ResourceLocation> kept = new LinkedHashSet<>(sorted.subList(0, MAX_CHANNELS));
        LOG.info("LobbyPass: minecraft:register trimmed from {} to {} channels for vanilla server", channels.size(), kept.size());
        return new MinecraftRegisterPayload(kept);
    }

    private static int rank(ResourceLocation id) {
        int i = PRIORITY.indexOf(id.getNamespace());
        return i < 0 ? PRIORITY.size() : i;
    }
}
