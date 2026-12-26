/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public final class VanillaIds {
    private static volatile boolean loaded;
    private static BlockState[] states;
    private static IdentityHashMap<BlockState, Integer> stateIds;
    private static final IdentityHashMap<Registry<?>, Table> TABLES = new IdentityHashMap<>();

    private VanillaIds() {
    }

    public static final class Table {
        final Object[] values;
        final Holder.Reference<?>[] holders;
        final IdentityHashMap<Object, Integer> ids;

        Table(Object[] values, Holder.Reference<?>[] holders, IdentityHashMap<Object, Integer> ids) {
            this.values = values;
            this.holders = holders;
            this.ids = ids;
        }
    }

    public static boolean blocksActive() {
        return LobbyPass.vanillaActive() && loaded && states != null;
    }

    public static Table table(Registry<?> registry) {
        if (!LobbyPass.vanillaActive() || !loaded) {
            return null;
        }
        return TABLES.get(registry);
    }

    public static BlockState state(int id) {
        return id >= 0 && id < states.length ? states[id] : null;
    }

    public static int stateId(BlockState state) {
        Integer id = stateIds.get(state);
        if (id != null) {
            return id;
        }
        Integer base = stateIds.get(state.getBlock().defaultBlockState());
        return base != null ? base : 0;
    }

    public static int stateCount() {
        return states.length;
    }

    public static Object value(Table t, int id) {
        return id >= 0 && id < t.values.length ? t.values[id] : null;
    }

    public static Optional<Holder.Reference<?>> holder(Table t, int id) {
        return id >= 0 && id < t.holders.length ? Optional.ofNullable(t.holders[id]) : Optional.empty();
    }

    public static int id(Table t, Object value) {
        Integer id = t.ids.get(value);
        return id != null ? id : -1;
    }

    static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        try {
            loadStates();
            loadRegistries();
            loaded = true;
        } catch (Exception e) {
            LobbyPass.LOG.error("LobbyPass: cannot load vanilla id tables, ids stay as the client has them", e);
        }
    }

    private static List<String> lines(String path) throws IOException {
        List<String> out = new ArrayList<>();
        try (InputStream in = VanillaIds.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("missing resource " + path);
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line; (line = r.readLine()) != null; ) {
                if (!line.isEmpty()) {
                    out.add(line);
                }
            }
        }
        return out;
    }

    private static void loadStates() throws IOException {
        List<String> list = lines("/lobbypass/blockstates-1.21.1.txt");
        BlockState[] arr = new BlockState[list.size()];
        IdentityHashMap<BlockState, Integer> rev = new IdentityHashMap<>();
        int differ = 0;
        int unknown = 0;
        for (int i = 0; i < arr.length; i++) {
            BlockState s = parse(list.get(i));
            if (s == null) {
                unknown++;
                s = Blocks.AIR.defaultBlockState();
            }
            arr[i] = s;
            rev.putIfAbsent(s, i);
            if (Block.BLOCK_STATE_REGISTRY.getId(s) != i) {
                differ++;
            }
        }
        LobbyPass.LOG.info("LobbyPass: block states: vanilla 1.21.1 has {}, client has {}, {} vanilla ids differ in this client, {} not found",
            arr.length, Block.BLOCK_STATE_REGISTRY.size(), differ, unknown);
        if (differ > 0 || Block.BLOCK_STATE_REGISTRY.size() != arr.length) {
            states = arr;
            stateIds = rev;
        }
    }

    private static BlockState parse(String key) {
        int b = key.indexOf('[');
        String name = b < 0 ? key : key.substring(0, b);
        ResourceLocation id = ResourceLocation.tryParse(name);
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
            return null;
        }
        Block block = BuiltInRegistries.BLOCK.get(id);
        BlockState state = block.defaultBlockState();
        if (b < 0) {
            return state;
        }
        for (String pair : key.substring(b + 1, key.length() - 1).split(",")) {
            int eq = pair.indexOf('=');
            Property<?> p = block.getStateDefinition().getProperty(pair.substring(0, eq));
            if (p == null) {
                continue;
            }
            state = with(state, p, pair.substring(eq + 1));
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> p, String value) {
        return p.getValue(value).map(v -> state.setValue(p, v)).orElse(state);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void loadRegistries() throws IOException {
        Map<String, Map<Integer, String>> byReg = new HashMap<>();
        for (String line : lines("/lobbypass/registries-1.21.1.txt")) {
            String[] p = line.split("\t");
            byReg.computeIfAbsent(p[0], k -> new HashMap<>()).put(Integer.parseInt(p[2]), p[1]);
        }
        List<String> report = new ArrayList<>();
        for (Map.Entry<String, Map<Integer, String>> e : byReg.entrySet()) {
            ResourceLocation regId = ResourceLocation.parse(e.getKey());
            Registry reg = BuiltInRegistries.REGISTRY.get(regId);
            if (reg == null) {
                continue;
            }
            Map<Integer, String> vanilla = e.getValue();
            int size = vanilla.keySet().stream().mapToInt(Integer::intValue).max().orElse(-1) + 1;
            Object[] values = new Object[size];
            Holder.Reference<?>[] holders = new Holder.Reference<?>[size];
            IdentityHashMap<Object, Integer> ids = new IdentityHashMap<>();
            int differ = 0;
            for (Map.Entry<Integer, String> v : vanilla.entrySet()) {
                ResourceLocation id = ResourceLocation.parse(v.getValue());
                if (!reg.containsKey(id)) {
                    differ++;
                    continue;
                }
                Object value = reg.get(id);
                int clientId = reg.getId(value);
                values[v.getKey()] = value;
                holders[v.getKey()] = (Holder.Reference<?>) reg.getHolder(clientId).orElse(null);
                ids.put(value, v.getKey());
                if (clientId != v.getKey()) {
                    differ++;
                }
            }
            if (differ > 0) {
                TABLES.put(reg, new Table(values, holders, ids));
                report.add(regId + " " + differ + "/" + vanilla.size());
            }
        }
        LobbyPass.LOG.info("LobbyPass: registries with ids that differ from vanilla 1.21.1: {}", report.isEmpty() ? "none" : report);
    }
}
