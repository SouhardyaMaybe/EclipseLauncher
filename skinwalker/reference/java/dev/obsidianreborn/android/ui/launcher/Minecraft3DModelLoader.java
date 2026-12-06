package dev.obsidianreborn.android.ui.launcher;

import android.content.Context;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.TuplesKt;
import kotlin.collections.EmptyList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class Minecraft3DModelLoader {
    private static ModelPart3D cachedModelAlex;
    private static ModelPart3D cachedModelSteve;
    public static final Minecraft3DModelLoader INSTANCE = new Minecraft3DModelLoader();
    public static final int $stable = 8;

    private Minecraft3DModelLoader() {
    }

    private final ModelPart3D buildFallbackPlayerModel(boolean z) {
        EmptyList emptyList = EmptyList.INSTANCE;
        return new ModelPart3D("root", 0.0f, 0.0f, 0.0f, emptyList, emptyList, false, 64, null);
    }

    public static /* synthetic */ ModelPart3D getPlayerModel$default(Minecraft3DModelLoader minecraft3DModelLoader, Context context, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        return minecraft3DModelLoader.getPlayerModel(context, z);
    }

    private final ModelPart3D loadModelFromJson(Context context, boolean z) {
        try {
            InputStream inputStreamOpen = context.getAssets().open("models/player_models.json");
            inputStreamOpen.getClass();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStreamOpen);
            String text = TuplesKt.readText(inputStreamReader);
            inputStreamReader.close();
            inputStreamOpen.close();
            JSONObject jSONObject = new JSONObject(text).getJSONObject(z ? "player_slim" : "player");
            jSONObject.getClass();
            return parsePart("root", jSONObject, false);
        } catch (Exception unused) {
            return buildFallbackPlayerModel(z);
        }
    }

    private final ModelPart3D parsePart(String str, JSONObject jSONObject, boolean z) throws JSONException {
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("pose");
        float fOptDouble = jSONArrayOptJSONArray != null ? (float) jSONArrayOptJSONArray.optDouble(0, 0.0d) : 0.0f;
        float fOptDouble2 = jSONArrayOptJSONArray != null ? (float) jSONArrayOptJSONArray.optDouble(1, 0.0d) : 0.0f;
        float fOptDouble3 = jSONArrayOptJSONArray != null ? (float) jSONArrayOptJSONArray.optDouble(2, 0.0d) : 0.0f;
        JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("polygons");
        ArrayList arrayList = new ArrayList();
        if (jSONArrayOptJSONArray2 != null) {
            int length = jSONArrayOptJSONArray2.length();
            for (int i = 0; i < length; i++) {
                JSONArray jSONArrayOptJSONArray3 = jSONArrayOptJSONArray2.optJSONArray(i);
                if (jSONArrayOptJSONArray3 != null && jSONArrayOptJSONArray3.length() >= 4) {
                    JSONArray jSONArray = jSONArrayOptJSONArray3.getJSONArray(0);
                    jSONArray.getClass();
                    Vertex3D vertex = parseVertex(jSONArray);
                    JSONArray jSONArray2 = jSONArrayOptJSONArray3.getJSONArray(1);
                    jSONArray2.getClass();
                    Vertex3D vertex2 = parseVertex(jSONArray2);
                    JSONArray jSONArray3 = jSONArrayOptJSONArray3.getJSONArray(2);
                    jSONArray3.getClass();
                    Vertex3D vertex3 = parseVertex(jSONArray3);
                    JSONArray jSONArray4 = jSONArrayOptJSONArray3.getJSONArray(3);
                    jSONArray4.getClass();
                    arrayList.add(new Quad3D(vertex, vertex2, vertex3, parseVertex(jSONArray4), z));
                }
            }
        }
        ArrayList arrayList2 = new ArrayList();
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("children");
        if (jSONObjectOptJSONObject != null) {
            Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                JSONObject jSONObject2 = jSONObjectOptJSONObject.getJSONObject(next);
                boolean zContains = TuplesKt.listOf(new String[]{"hat", "jacket", "right_sleeve", "left_sleeve", "right_pants", "left_pants"}).contains(next);
                next.getClass();
                jSONObject2.getClass();
                arrayList2.add(parsePart(next, jSONObject2, zContains));
            }
        }
        return new ModelPart3D(str, fOptDouble, fOptDouble2, fOptDouble3, arrayList, arrayList2, z);
    }

    private final Vertex3D parseVertex(JSONArray jSONArray) {
        return new Vertex3D((float) jSONArray.optDouble(0, 0.0d), (float) jSONArray.optDouble(1, 0.0d), (float) jSONArray.optDouble(2, 0.0d), (float) jSONArray.optDouble(3, 0.0d), (float) jSONArray.optDouble(4, 0.0d));
    }

    public final ModelPart3D getPlayerModel(Context context, boolean z) {
        ModelPart3D modelPart3D;
        ModelPart3D modelPart3D2;
        context.getClass();
        if (z && (modelPart3D2 = cachedModelAlex) != null) {
            modelPart3D2.getClass();
            return modelPart3D2;
        }
        if (!z && (modelPart3D = cachedModelSteve) != null) {
            modelPart3D.getClass();
            return modelPart3D;
        }
        ModelPart3D modelPart3DLoadModelFromJson = loadModelFromJson(context, z);
        if (z) {
            cachedModelAlex = modelPart3DLoadModelFromJson;
            return modelPart3DLoadModelFromJson;
        }
        cachedModelSteve = modelPart3DLoadModelFromJson;
        return modelPart3DLoadModelFromJson;
    }
}
