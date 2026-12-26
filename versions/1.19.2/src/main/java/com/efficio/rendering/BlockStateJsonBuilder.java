package com.efficio.rendering;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds vanilla blockstate JSON without depending on a particular Minecraft loader.
 * The resulting JSON can be written to assets/<namespace>/blockstates/<block>.json.
 */
public final class BlockStateJsonBuilder {
    private final Map<String, List<Model>> variants = new LinkedHashMap<>();
    private final List<MultipartCase> multipart = new ArrayList<>();

    private BlockStateJsonBuilder() {
    }

    public static BlockStateJsonBuilder create() {
        return new BlockStateJsonBuilder();
    }

    /** Adds one or more weighted models for a variant such as {@code facing=north}. */
    public BlockStateJsonBuilder variant(String state, Model... models) {
        Objects.requireNonNull(state, "state");
        if (variants.containsKey(state)) {
            throw new IllegalArgumentException("Duplicate blockstate variant: " + state);
        }
        variants.put(state, checkedModels(models));
        return this;
    }

    /** Adds the four standard horizontal-facing variants using north as the base model. */
    public BlockStateJsonBuilder horizontalFacing(String property, Model northModel) {
        requireText(property, "property");
        Objects.requireNonNull(northModel, "northModel");
        variant(property + "=north", northModel.withY(0));
        variant(property + "=east", northModel.withY(90));
        variant(property + "=south", northModel.withY(180));
        variant(property + "=west", northModel.withY(270));
        return this;
    }

    /** Adds x/y/z axis variants using the y-axis-oriented model as the base. */
    public BlockStateJsonBuilder axis(String property, Model yAxisModel) {
        requireText(property, "property");
        Objects.requireNonNull(yAxisModel, "yAxisModel");
        variant(property + "=y", yAxisModel);
        variant(property + "=x", yAxisModel.withX(90).withY(90));
        variant(property + "=z", yAxisModel.withX(90));
        return this;
    }

    /** Adds an unconditional multipart model application. */
    public BlockStateJsonBuilder multipart(Model... models) {
        return multipart(null, models);
    }

    /** Adds a multipart model application when all supplied property values match. */
    public BlockStateJsonBuilder multipart(Map<String, String> when, Model... models) {
        Map<String, String> conditions = new LinkedHashMap<>();
        if (when != null) {
            for (Map.Entry<String, String> condition : when.entrySet()) {
                conditions.put(requireText(condition.getKey(), "condition property"),
                        requireText(condition.getValue(), "condition value"));
            }
        }
        multipart.add(new MultipartCase(conditions, checkedModels(models)));
        return this;
    }

    /** Returns a complete blockstate JSON document. */
    public String build() {
        if (!variants.isEmpty() && !multipart.isEmpty()) {
            throw new IllegalStateException("Blockstate JSON cannot contain both variants and multipart");
        }
        if (variants.isEmpty() && multipart.isEmpty()) {
            throw new IllegalStateException("At least one variant or multipart case is required");
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        if (!variants.isEmpty()) {
            json.append("  \"variants\": {");
            int index = 0;
            for (Map.Entry<String, List<Model>> variant : variants.entrySet()) {
                json.append(index++ == 0 ? "\n" : ",\n");
                json.append("    ").append(quote(variant.getKey())).append(": ");
                appendModels(json, variant.getValue());
            }
            json.append("\n  }\n");
        } else {
            json.append("  \"multipart\": [\n");
            for (int index = 0; index < multipart.size(); index++) {
                MultipartCase part = multipart.get(index);
                if (index > 0) {
                    json.append(",\n");
                }
                json.append("    {");
                if (!part.when.isEmpty()) {
                    json.append("\n      \"when\": {");
                    int conditionIndex = 0;
                    for (Map.Entry<String, String> condition : part.when.entrySet()) {
                        json.append(conditionIndex++ == 0 ? "\n" : ",\n");
                        json.append("        ").append(quote(condition.getKey())).append(": ")
                                .append(quote(condition.getValue()));
                    }
                    json.append("\n      },\n      \"apply\": ");
                } else {
                    json.append("\n      \"apply\": ");
                }
                appendModels(json, part.models);
                json.append("\n    }");
            }
            json.append("\n  ]\n");
        }
        return json.append('}').toString();
    }

    private static List<Model> checkedModels(Model[] models) {
        Objects.requireNonNull(models, "models");
        if (models.length == 0) {
            throw new IllegalArgumentException("At least one model is required");
        }
        List<Model> result = new ArrayList<>(models.length);
        for (Model model : models) {
            result.add(Objects.requireNonNull(model, "model"));
        }
        return result;
    }

    private static void appendModels(StringBuilder json, List<Model> models) {
        if (models.size() == 1) {
            appendModel(json, models.get(0));
            return;
        }
        json.append('[');
        for (int index = 0; index < models.size(); index++) {
            if (index > 0) {
                json.append(", ");
            }
            appendModel(json, models.get(index));
        }
        json.append(']');
    }

    private static void appendModel(StringBuilder json, Model model) {
        json.append("{\"model\": ").append(quote(model.model));
        if (model.x != 0) {
            json.append(", \"x\": ").append(model.x);
        }
        if (model.y != 0) {
            json.append(", \"y\": ").append(model.y);
        }
        if (model.uvlock) {
            json.append(", \"uvlock\": true");
        }
        if (model.weight != 1) {
            json.append(", \"weight\": ").append(model.weight);
        }
        json.append('}');
    }

    private static String quote(String value) {
        StringBuilder escaped = new StringBuilder(value.length() + 2).append('"');
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.append('"').toString();
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    /** Immutable model application used by variants and multipart cases. */
    public static final class Model {
        private final String model;
        private final int x;
        private final int y;
        private final boolean uvlock;
        private final int weight;

        private Model(String model, int x, int y, boolean uvlock, int weight) {
            this.model = requireText(model, "model");
            this.x = checkedRotation(x);
            this.y = checkedRotation(y);
            this.uvlock = uvlock;
            if (weight < 1) {
                throw new IllegalArgumentException("weight must be positive");
            }
            this.weight = weight;
        }

        public static Model of(String model) {
            return new Model(model, 0, 0, false, 1);
        }

        public Model withX(int rotation) {
            return new Model(model, rotation, y, uvlock, weight);
        }

        public Model withY(int rotation) {
            return new Model(model, x, rotation, uvlock, weight);
        }

        public Model withUvLock(boolean enabled) {
            return new Model(model, x, y, enabled, weight);
        }

        public Model withWeight(int modelWeight) {
            return new Model(model, x, y, uvlock, modelWeight);
        }

        private static int checkedRotation(int rotation) {
            if (rotation != 0 && rotation != 90 && rotation != 180 && rotation != 270) {
                throw new IllegalArgumentException("Rotation must be 0, 90, 180, or 270 degrees");
            }
            return rotation;
        }
    }

    private static final class MultipartCase {
        private final Map<String, String> when;
        private final List<Model> models;

        private MultipartCase(Map<String, String> when, List<Model> models) {
            this.when = when;
            this.models = models;
        }
    }
}
