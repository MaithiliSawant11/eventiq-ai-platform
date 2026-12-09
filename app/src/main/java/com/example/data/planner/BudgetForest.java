package com.example.data.planner;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.GZIPInputStream;

public final class BudgetForest {
    private final List<String> categories;
    private final double mean;
    private final double scale;
    private final Tree[] trees;

    public BudgetForest(InputStream source) throws IOException {
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(new GZIPInputStream(source)))) {
            int count = input.readInt();
            List<String> names = new ArrayList<>(count);
            for (int i = 0; i < count; i++) names.add(input.readUTF());
            categories = Collections.unmodifiableList(names);
            mean = input.readDouble();
            scale = input.readDouble();
            trees = new Tree[input.readInt()];
            for (int i = 0; i < trees.length; i++) trees[i] = new Tree(input);
        }
    }

    public List<String> getCategories() {
        return categories;
    }

    public double estimate(String category, int guests) {
        int categoryIndex = categories.indexOf(category);
        if (categoryIndex < 0 || guests <= 0) {
            throw new IllegalArgumentException("Choose an event type and positive guest count.");
        }
        // scikit-learn casts the transformed inputs to float before tree traversal.
        float scaledGuests = (float) ((guests - mean) / scale);
        double total = 0;
        for (Tree tree : trees) {
            int node = 0;
            while (tree.feature[node] >= 0) {
                int feature = tree.feature[node];
                float value = feature == categories.size() ? scaledGuests : (feature == categoryIndex ? 1f : 0f);
                node = value <= tree.value[node] ? tree.left[node] : tree.right[node];
            }
            total += tree.value[node];
        }
        return total / trees.length;
    }

    private static final class Tree {
        final int[] feature;
        final double[] value;
        final int[] left;
        final int[] right;

        Tree(DataInputStream input) throws IOException {
            int count = input.readInt();
            feature = new int[count];
            value = new double[count];
            left = new int[count];
            right = new int[count];
            for (int i = 0; i < count; i++) {
                feature[i] = input.readInt();
                value[i] = input.readDouble();
                if (feature[i] >= 0) {
                    left[i] = input.readInt();
                    right[i] = input.readInt();
                }
            }
        }
    }
}
