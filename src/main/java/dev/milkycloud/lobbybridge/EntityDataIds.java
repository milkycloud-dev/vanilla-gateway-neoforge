/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;

public final class EntityDataIds {
    private static final Map<Class<?>, int[]> PER_CLASS = new ConcurrentHashMap<>();
    private static volatile Map<Class<?>, Map<Integer, Integer>> declared;

    private EntityDataIds() {
    }

    public static List<SynchedEntityData.DataValue<?>> remap(Object entity, List<SynchedEntityData.DataValue<?>> values) {
        int[] map = mapFor(entity.getClass());
        if (map == null) {
            return values;
        }
        List<SynchedEntityData.DataValue<?>> out = new ArrayList<>(values.size());
        boolean changed = false;
        for (SynchedEntityData.DataValue<?> v : values) {
            int id = v.id();
            int client = id >= 0 && id < map.length ? map[id] : -1;
            if (client < 0) {
                LobbyPass.entityDataSkipped(entity, id);
                changed = true;
                continue;
            }
            if (client != id) {
                out.add(copy(v, client));
                changed = true;
            } else {
                out.add(v);
            }
        }
        return changed ? out : values;
    }

    private static <T> SynchedEntityData.DataValue<T> copy(SynchedEntityData.DataValue<T> v, int id) {
        return new SynchedEntityData.DataValue<>(id, v.serializer(), v.value());
    }

    private static int[] mapFor(Class<?> cls) {
        int[] cached = PER_CLASS.get(cls);
        if (cached != null) {
            return cached.length == 0 ? null : cached;
        }
        Map<Class<?>, Map<Integer, Integer>> d = declared();
        Map<Integer, Integer> all = new HashMap<>();
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            Map<Integer, Integer> m = d.get(c);
            if (m != null) {
                all.putAll(m);
            }
        }
        int max = all.keySet().stream().mapToInt(Integer::intValue).max().orElse(-1);
        int[] arr = new int[max + 1];
        java.util.Arrays.fill(arr, -1);
        boolean differs = false;
        for (Map.Entry<Integer, Integer> e : all.entrySet()) {
            arr[e.getKey()] = e.getValue();
            if (!e.getKey().equals(e.getValue())) {
                differs = true;
            }
        }
        if (differs) {
            LobbyPass.LOG.info("LobbyPass: entity data ids of {} differ from vanilla 1.21.1, remapping", cls.getName());
        }
        int[] result = max < 0 ? new int[0] : arr;
        PER_CLASS.put(cls, result);
        return result.length == 0 ? null : result;
    }

    private static Map<Class<?>, Map<Integer, Integer>> declared() {
        Map<Class<?>, Map<Integer, Integer>> d = declared;
        if (d != null) {
            return d;
        }
        synchronized (EntityDataIds.class) {
            if (declared != null) {
                return declared;
            }
            Map<Class<?>, Map<Integer, Integer>> out = new HashMap<>();
            int missing = 0;
            try (InputStream in = EntityDataIds.class.getResourceAsStream("/lobbypass/entitydata-1.21.1.tsv")) {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String line; (line = r.readLine()) != null; ) {
                    if (line.isEmpty()) {
                        continue;
                    }
                    String[] p = line.split("\t");
                    try {
                        Class<?> c = Class.forName(p[0], true, EntityDataIds.class.getClassLoader());
                        Field f = c.getDeclaredField(p[1]);
                        f.setAccessible(true);
                        EntityDataAccessor<?> a = (EntityDataAccessor<?>) f.get(null);
                        out.computeIfAbsent(c, k -> new HashMap<>()).put(Integer.parseInt(p[2]), a.id());
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                        missing++;
                    }
                }
            } catch (Exception e) {
                LobbyPass.LOG.error("LobbyPass: cannot load vanilla entity data table", e);
            }
            LobbyPass.LOG.info("LobbyPass: vanilla entity data table loaded for {} classes, {} fields not found in client", out.size(), missing);
            declared = out;
            return out;
        }
    }
}
