/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public final class ModCompat {
    private static boolean adAstraResolved;
    private static Method adAstraGet;
    private static Method adAstraSet;
    private static Constructor<?> adAstraPlanet;

    private ModCompat() {
    }

    public static void clientTick() {
        adAstraEarth();
    }

    private static void adAstraEarth() {
        if (!adAstraResolved) {
            adAstraResolved = true;
            try {
                Class<?> data = Class.forName("earth.terrarium.adastra.client.utils.ClientData");
                Class<?> planet = Class.forName("earth.terrarium.adastra.api.systems.PlanetData");
                adAstraGet = data.getMethod("getLocalData");
                adAstraSet = data.getMethod("updateLocalData", planet);
                adAstraPlanet = planet.getConstructor(boolean.class, short.class, float.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                adAstraGet = null;
            }
        }
        if (adAstraGet == null) {
            return;
        }
        try {
            if (adAstraGet.invoke(null) == null) {
                adAstraSet.invoke(null, adAstraPlanet.newInstance(true, (short) 20, 1.0f));
                LobbyPass.LOG.info("LobbyPass: Ad Astra had no planet data from the vanilla server, set Earth (oxygen, 20 C, gravity 1.0)");
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            LobbyPass.LOG.warn("LobbyPass: cannot set Ad Astra planet data", e);
            adAstraGet = null;
        }
    }
}
