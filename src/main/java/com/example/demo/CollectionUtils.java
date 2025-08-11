package com.example.demo;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CollectionUtils {
    // `list`を`size`の数ごとに分割する
    public static <T> List<List<T>> chunk(List<T> list, int size) {
        return Stream.iterate(0, n -> n + size)
                .limit((list.size() + size - 1) / size)
                .map(n -> list.subList(n, Math.min(n + size, list.size())))
                .collect(Collectors.toList());
    }
}
