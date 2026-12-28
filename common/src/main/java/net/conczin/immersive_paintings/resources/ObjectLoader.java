package net.conczin.immersive_paintings.resources;

import net.conczin.immersive_paintings.ImmersivePaintings;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import owens.oobjloader.Builder;
import owens.oobjloader.Face;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObjectLoader extends SimplePreparableReloadListener<Map<Identifier, Resource>> {
    public static final Identifier ID = ImmersivePaintings.locate("objects");

    private static Map<Identifier, List<Face>> objects = Map.of();
    private static Map<Identifier, FrameGeometry> frames = Map.of();

    public static List<Face> getFaces(Identifier id) {
        return objects.getOrDefault(id, List.of());
    }

    public static FrameGeometry getFrame(Identifier id) {
        return frames.getOrDefault(id, FrameGeometry.EMPTY);
    }

    @Override
    protected Map<Identifier, Resource> prepare(ResourceManager manager, ProfilerFiller profiler) {
        return manager.listResources("objects", n -> n.getPath().endsWith(".obj"));
    }

    @Override
    protected void apply(Map<Identifier, Resource> o, ResourceManager manager, ProfilerFiller profiler) {
        Map<Identifier, List<Face>> loadedObjects = new HashMap<>();
        o.forEach((id, res) -> {
            try (InputStream stream = res.open()) {
                ArrayList<Face> faces = new Builder(new BufferedReader(new InputStreamReader(stream))).faces;
                loadedObjects.put(id, faces);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        Map<Identifier, FrameGeometry> loadedFrames = new HashMap<>();
        for (Identifier id : loadedObjects.keySet()) {
            String path = id.getPath();
            int separator = path.lastIndexOf('/');
            if (separator <= 0) continue;

            switch (path.substring(separator + 1)) {
                case "bottom.obj", "top.obj", "right.obj", "left.obj" -> {
                    Identifier frame = Identifier.fromNamespaceAndPath(id.getNamespace(), path.substring(0, separator));
                    loadedFrames.computeIfAbsent(frame, key -> new FrameGeometry(
                            getFramePart(loadedObjects, key, "bottom"),
                            getFramePart(loadedObjects, key, "top"),
                            getFramePart(loadedObjects, key, "right"),
                            getFramePart(loadedObjects, key, "left")));
                }
            }
        }
        objects = loadedObjects;
        frames = loadedFrames;
    }

    private static List<Face> getFramePart(Map<Identifier, List<Face>> objects, Identifier frame, String part) {
        Identifier id = Identifier.fromNamespaceAndPath(frame.getNamespace(), frame.getPath() + "/" + part + ".obj");
        return objects.getOrDefault(id, List.of());
    }

    public record FrameGeometry(List<Face> bottom, List<Face> top, List<Face> right, List<Face> left) {
        private static final FrameGeometry EMPTY = new FrameGeometry(List.of(), List.of(), List.of(), List.of());
    }
}
