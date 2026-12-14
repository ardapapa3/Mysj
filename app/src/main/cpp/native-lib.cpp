#include <jni.h>
#include <algorithm>
#include <array>
#include <cmath>
#include <vector>

namespace {
struct Rect { float x; float y; float width; float height; };

// Deterministic synthetic coordinates for checking overlay placement only.
std::vector<Rect> makeTestRects(jint screenWidth, jint screenHeight) {
    if (screenWidth <= 0 || screenHeight <= 0) return {};
    const float width = static_cast<float>(screenWidth);
    const float height = static_cast<float>(screenHeight);
    const std::array<std::array<float, 4>, 2> testPoints{{
        {{-0.35f, 0.20f, 0.0f, 1.0f}},
        {{ 0.30f, 0.42f, 0.0f, 1.0f}}
    }};

    // Synthetic orthographic matrix: column-major clip transform.
    const std::array<float, 16> matrix{{
        2.0f / width, 0.0f, 0.0f, 0.0f,
        0.0f, -2.0f / height, 0.0f, 0.0f,
        0.0f, 0.0f, 1.0f, 0.0f,
        -1.0f, 1.0f, 0.0f, 1.0f
    }};

    std::vector<Rect> result;
    result.reserve(testPoints.size());
    for (const auto& point : testPoints) {
        const float clipX = matrix[0] * point[0] + matrix[12] * point[3];
        const float clipY = matrix[5] * point[1] + matrix[13] * point[3];
        const float screenX = (clipX + 1.0f) * 0.5f * width;
        const float screenY = (1.0f - clipY) * 0.5f * height;
        if (!std::isfinite(screenX) || !std::isfinite(screenY)) continue;
        result.push_back({screenX - 28.0f, screenY - 55.0f, 56.0f, 110.0f});
    }
    return result;
}
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_example_brawlesp_OverlayService_00024TestTargetView_nativeTestRects(
    JNIEnv* env, jobject /* instance */, jint screenWidth, jint screenHeight) {
    const auto rectangles = makeTestRects(screenWidth, screenHeight);
    std::vector<jfloat> flattened;
    flattened.reserve(rectangles.size() * 4);
    for (const auto& rectangle : rectangles) {
        flattened.push_back(rectangle.x);
        flattened.push_back(rectangle.y);
        flattened.push_back(rectangle.width);
        flattened.push_back(rectangle.height);
    }
    const auto length = static_cast<jsize>(flattened.size());
    jfloatArray output = env->NewFloatArray(length);
    if (output != nullptr && length > 0) {
        env->SetFloatArrayRegion(output, 0, length, flattened.data());
    }
    return output;
}
