package cn.neoforged.neoforge.client.extensions;

import cn.neoforged.neoforge.client.model.quad.BakedColors;
import cn.neoforged.neoforge.client.model.quad.BakedNormals;

public interface ModelBakerInternerExtension {
    default BakedNormals normals(BakedNormals normals) {
        return normals;
    }

    default BakedColors colors(BakedColors colors) {
        return colors;
    }
}
