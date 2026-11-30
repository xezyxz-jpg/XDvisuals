package xdvisuals.modules.visuals;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

/** Small glTF 2.0 static-mesh reader for the bundled XDvisuals wings. */
final class GltfCosmeticModel {
    private static final Map<String, Model> CACHE = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();
    private GltfCosmeticModel() {}

    static void render(String cosmetic, MatrixStack matrices) {
        Model model = CACHE.get(cosmetic);
        if (model == null && !FAILED.contains(cosmetic)) {
            try {
                model = load(cosmetic);
                CACHE.put(cosmetic, model);
            } catch (Exception exception) {
                FAILED.add(cosmetic);
                System.err.println("[XDvisuals] Cosmetic load failed (" + cosmetic + "): " + exception.getMessage());
            }
        }
        if (model == null || model.vertices.length == 0) return;
        RenderSystem.setShaderTexture(0, model.texture);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_TEXTURE);
        for (int i = 0; i < model.vertices.length; i += 5) {
            builder.vertex(matrix, model.vertices[i], model.vertices[i + 1], model.vertices[i + 2])
                .texture(model.vertices[i + 3], model.vertices[i + 4]);
        }
        BuiltBuffer built = builder.end();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
    }

    private static Model load(String cosmetic) throws Exception {
        String root = "models/cosmetics/" + cosmetic + "/";
        JsonObject gltf;
        try (InputStream input = open("assets/xdvisuals/" + root + "scene.gltf")) {
            gltf = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        byte[] binary;
        try (InputStream input = open("assets/xdvisuals/" + root + "scene.bin")) {
            binary = input.readAllBytes();
        }
        JsonArray views = gltf.getAsJsonArray("bufferViews");
        JsonArray accessors = gltf.getAsJsonArray("accessors");
        JsonArray meshes = gltf.getAsJsonArray("meshes");
        JsonArray nodes = gltf.getAsJsonArray("nodes");
        JsonArray roots = gltf.getAsJsonArray("scenes").get(0).getAsJsonObject().getAsJsonArray("nodes");
        ByteBuffer data = ByteBuffer.wrap(binary).order(ByteOrder.LITTLE_ENDIAN);
        List<Float> output = new ArrayList<>(120000);
        for (int i = 0; i < roots.size(); i++) {
            visitNode(roots.get(i).getAsInt(), identity(), nodes, meshes, views, accessors, data, output);
        }
        float[] vertices = new float[output.size()];
        for (int i = 0; i < output.size(); i++) vertices[i] = output.get(i);
        String image = gltf.getAsJsonArray("images").get(0).getAsJsonObject().get("uri").getAsString();
        Identifier texture = Identifier.of("xdvisuals", root + image);
        return new Model(vertices, texture);
    }

    private static InputStream open(String path) throws Exception {
        String resourcePath = path.substring("assets/xdvisuals/".length());
        Resource resource = MinecraftClient.getInstance().getResourceManager()
            .getResource(Identifier.of("xdvisuals", resourcePath)).orElseThrow();
        return resource.getInputStream();
    }

    private static void visitNode(int index, float[] parent, JsonArray nodes, JsonArray meshes,
                                  JsonArray views, JsonArray accessors, ByteBuffer data, List<Float> output) {
        JsonObject node = nodes.get(index).getAsJsonObject();
        float[] world = multiply(parent, readMatrix(node));
        if (node.has("mesh")) {
            JsonArray primitives = meshes.get(node.get("mesh").getAsInt()).getAsJsonObject().getAsJsonArray("primitives");
            for (int i = 0; i < primitives.size(); i++) {
                JsonObject primitive = primitives.get(i).getAsJsonObject();
                if (primitive.has("mode") && primitive.get("mode").getAsInt() != 4) continue;
                JsonObject attributes = primitive.getAsJsonObject("attributes");
                if (!attributes.has("POSITION")) continue;
                int positionId = attributes.get("POSITION").getAsInt();
                int uvId = attributes.has("TEXCOORD_0") ? attributes.get("TEXCOORD_0").getAsInt() : -1;
                int[] indices = primitive.has("indices")
                    ? readIndices(accessors.get(primitive.get("indices").getAsInt()).getAsJsonObject(), views, data)
                    : sequential(accessors.get(positionId).getAsJsonObject().get("count").getAsInt());
                for (int vertexId : indices) {
                    float[] p = readVector(accessors.get(positionId).getAsJsonObject(), views, data, vertexId, 3);
                    float[] uv = uvId >= 0
                        ? readVector(accessors.get(uvId).getAsJsonObject(), views, data, vertexId, 2)
                        : new float[]{0, 0};
                    output.add(world[0]*p[0] + world[4]*p[1] + world[8]*p[2] + world[12]);
                    output.add(world[1]*p[0] + world[5]*p[1] + world[9]*p[2] + world[13]);
                    output.add(world[2]*p[0] + world[6]*p[1] + world[10]*p[2] + world[14]);
                    output.add(uv[0]);
                    output.add(1.0f - uv[1]);
                }
            }
        }
        if (node.has("children")) {
            JsonArray children = node.getAsJsonArray("children");
            for (int i = 0; i < children.size(); i++)
                visitNode(children.get(i).getAsInt(), world, nodes, meshes, views, accessors, data, output);
        }
    }

    private static float[] readVector(JsonObject accessor, JsonArray views, ByteBuffer data, int index, int components) {
        JsonObject view = views.get(accessor.get("bufferView").getAsInt()).getAsJsonObject();
        int base = (view.has("byteOffset") ? view.get("byteOffset").getAsInt() : 0)
            + (accessor.has("byteOffset") ? accessor.get("byteOffset").getAsInt() : 0);
        int stride = view.has("byteStride") ? view.get("byteStride").getAsInt() : components * 4;
        float[] result = new float[components];
        for (int i = 0; i < components; i++) result[i] = data.getFloat(base + index * stride + i * 4);
        return result;
    }

    private static int[] readIndices(JsonObject accessor, JsonArray views, ByteBuffer data) {
        JsonObject view = views.get(accessor.get("bufferView").getAsInt()).getAsJsonObject();
        int base = (view.has("byteOffset") ? view.get("byteOffset").getAsInt() : 0)
            + (accessor.has("byteOffset") ? accessor.get("byteOffset").getAsInt() : 0);
        int type = accessor.get("componentType").getAsInt();
        int bytes = type == 5121 ? 1 : type == 5123 ? 2 : 4;
        int stride = view.has("byteStride") ? view.get("byteStride").getAsInt() : bytes;
        int[] result = new int[accessor.get("count").getAsInt()];
        for (int i = 0; i < result.length; i++) {
            int offset = base + i * stride;
            result[i] = type == 5121 ? data.get(offset) & 255
                : type == 5123 ? data.getShort(offset) & 65535 : data.getInt(offset);
        }
        return result;
    }

    private static int[] sequential(int count) {
        int[] result = new int[count];
        for (int i = 0; i < count; i++) result[i] = i;
        return result;
    }

    private static float[] readMatrix(JsonObject node) {
        float[] result = identity();
        if (node.has("matrix")) {
            JsonArray values = node.getAsJsonArray("matrix");
            for (int i = 0; i < 16; i++) result[i] = values.get(i).getAsFloat();
        }
        return result;
    }

    private static float[] identity() {
        return new float[]{1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1};
    }

    private static float[] multiply(float[] a, float[] b) {
        float[] out = new float[16];
        for (int c = 0; c < 4; c++)
            for (int r = 0; r < 4; r++)
                for (int k = 0; k < 4; k++) out[c*4+r] += a[k*4+r] * b[c*4+k];
        return out;
    }

    private record Model(float[] vertices, Identifier texture) {}
}
