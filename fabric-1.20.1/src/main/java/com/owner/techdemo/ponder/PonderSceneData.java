package com.owner.techdemo.ponder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Alpha2 build171a — structured Ponder scenes (Create-style), data-driven.
 *
 * Scene definitions live in data/starcoretech/ponder/scenes.json (478 scenes)
 * to avoid the JVM 64KB <clinit> limit a giant generated class would hit.
 * Each scene has ordered steps; each step places item "blocks" on an
 * isometric stage with a caption — a real visual demo for every tutorial.
 */
public final class PonderSceneData {
    public record Placement(String id, int x, int y, int z, boolean highlight) {}
    public record Step(String caption, List<Placement> pieces) {}
    public record Scene(String title, List<Step> steps) {}

    private static final Map<String, Scene> SCENES = new HashMap<>();
    private static boolean loaded = false;

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        String path = "data/starcoretech/ponder/scenes.json";
        try (InputStream in = PonderSceneData.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) { System.err.println("[Ponder] scenes.json not found"); return; }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, com.google.gson.JsonElement> e : root.entrySet()) {
                JsonObject sceneObj = e.getValue().getAsJsonObject();
                String title = sceneObj.get("title").getAsString();
                List<Step> steps = new ArrayList<>();
                JsonArray stepsArr = sceneObj.getAsJsonArray("steps");
                for (int i = 0; i < stepsArr.size(); i++) {
                    JsonObject so = stepsArr.get(i).getAsJsonObject();
                    String caption = so.get("caption").getAsString();
                    List<Placement> pieces = new ArrayList<>();
                    for (com.google.gson.JsonElement pe : so.getAsJsonArray("pieces")) {
                        JsonObject po = pe.getAsJsonObject();
                        pieces.add(new Placement(
                                po.get("id").getAsString(),
                                po.get("x").getAsInt(), po.get("y").getAsInt(), po.get("z").getAsInt(),
                                po.get("h").getAsBoolean()));
                    }
                    steps.add(new Step(caption, pieces));
                }
                SCENES.put(e.getKey(), new Scene(title, steps));
            }
            System.out.println("[Ponder] loaded " + SCENES.size() + " scenes");
        } catch (Exception ex) {
            System.err.println("[Ponder] failed to load scenes: " + ex);
        }
    }

    public static Scene get(String name) {
        load();
        return SCENES.getOrDefault(sanitize(name), fallback(name));
    }

    public static boolean has(String name) {
        load();
        return SCENES.containsKey(sanitize(name));
    }

    private static String sanitize(String s) {
        return s.replace("/", "_").replace("&", "and").replace(" ", "_").replace("-", "_");
    }

    public static Scene fallback(String name) {
        return new Scene(name, List.of(new Step("§7暂无演示场景",
                List.of(new Placement("tech_core", 0, 0, 0, true)))));
    }

    private PonderSceneData() {}
}
