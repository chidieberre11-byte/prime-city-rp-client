#pragma once

#include <cstdint>
#include "vendor/imgui/imgui.h"

class Label;

namespace PrimeHudLayout {
    // Chat layout for Prime City RP HUD (top-left)
    constexpr float CHAT_POS_X = 0.015f;
    constexpr float CHAT_POS_Y = 0.025f;
    constexpr float CHAT_WIDTH = 0.450f;
    constexpr float CHAT_FONT = 20.0f;

    // Radar layout for Prime City RP HUD (top-right)
    constexpr float RADAR_OFFSET_RIGHT = 85.0f;
    constexpr float RADAR_Y = 75.0f;
    constexpr float RADAR_RADIUS = 40.0f;
}

class PrimeHud {
public:
    static void RenderButtons();
    static void RenderFps(Label* label);
    static void UpdateRadarWidget();
    static bool IsRadarTouch(float posX, float posY);

    static bool m_bKeysStatus;
    static ImVec4 m_keysWindowRect;
};

// Hidden alias so old files still compile. Players never see this.
namespace GloryHudLayout = PrimeHudLayout;
using GloryHud = PrimeHud;
