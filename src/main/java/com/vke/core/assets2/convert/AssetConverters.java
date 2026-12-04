package com.vke.core.assets2.convert;

import com.vke.core.assets2.convert.builtin.X2X;

import java.util.*;

public class AssetConverters {
    private final Map<String, List<AssetConverter>> converters;

    public AssetConverters() {
        this.converters = new HashMap<>();
    }

    public void register(AssetConverter converter) {
        converters.computeIfAbsent(converter.from(), k -> new ArrayList<>()).add(converter);
    }

    public List<AssetConverter> findConvertChainBFS(String from, String to) {
        if (from.equals(to)) return List.of(new X2X());

        Queue<String> next = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        Map<String, AssetConverter> previous = new HashMap<>();

        next.offer(from);
        seen.add(from);

        while (!next.isEmpty()) {
            String current = next.poll();
            for (AssetConverter converter : converters.getOrDefault(current, List.of())) {
                String target = converter.to();

                if (!seen.add(target)) {
                    continue;
                }

                previous.put(target, converter);

                if (target.equals(to)) {
                    List<AssetConverter> chain = new ArrayList<>();
                    String protocol = to;
                    while (!protocol.equals(from)) {
                        AssetConverter step = previous.get(protocol);
                        chain.add(step);
                        protocol = step.from();
                    }
                    Collections.reverse(chain);
                    return chain;
                }
                next.offer(target);
            }
        }

        return null;
    }
}
