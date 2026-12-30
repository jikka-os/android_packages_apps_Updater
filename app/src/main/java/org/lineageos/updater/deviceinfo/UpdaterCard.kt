/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: JikkaOS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo

import android.graphics.RuntimeShader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsDimension
import com.android.settingslib.spa.framework.theme.SettingsShape.CornerExtraLarge1
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.android.settingslib.spa.framework.theme.SettingsTheme
import org.lineageos.updater.R

/* JikkaOS Crimson-on-Obsidian AMOLED AGSL Shader */
private const val JIKKA_CRIMSON_SHADER_SRC = """
    uniform float2 iResolution;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(iResolution, float2(1.0, 1.0));

        // Deep obsidian base with subtle top-right crimson bloom
        half3 obsidian = half3(0.045, 0.025, 0.032);
        half3 crimsonDark = half3(0.42, 0.035, 0.09);
        half3 crimsonBright = half3(0.90, 0.10, 0.21);

        // Flowing diagonal crimson ribbon wave
        float wave1 = sin(uv.x * 5.2 + uv.y * 3.1) * 0.5 + 0.5;
        float wave2 = sin(uv.x * 8.5 - uv.y * 4.4 + 1.4) * 0.5 + 0.5;
        float ribbon = smoothstep(0.55, 0.98, wave1 * 0.65 + wave2 * 0.35);

        // Radial crimson glow anchored at upper-right
        float d = length((uv - float2(0.86, 0.18)) * float2(1.0, 0.72));
        float glow = exp(-d * 2.4);

        // Diagonal sheen band
        float sheen = smoothstep(0.35, 0.65, uv.x * 0.7 + (1.0 - uv.y) * 0.45);

        half3 col = obsidian;
        col = mix(col, crimsonDark, glow * 0.85 + sheen * 0.22);
        col = mix(col, crimsonBright, ribbon * (0.28 + glow * 0.35));

        return half4(col, 1.0);
    }
"""

private val JikkaCrimsonAccent = Color(0xFFE5192D)
private val JikkaCrimsonBorder = Color(0x55FF4D63)
private val JikkaBadgeBg = Color(0x38E5192D)
private val JikkaKernelBg = Color(0x26FFFFFF)
private val JikkaOnCardPrimary = Color(0xFFFDF7F8)
private val JikkaOnCardMuted = Color(0xB8F5D5DA)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpdaterCard(
    buildVersion: String,
    androidVersion: String,
    kernelVersion: String = "6.17",
    buildDate: String,
    securityPatch: String,
    modifier: Modifier = Modifier,
    shape: Shape = CornerExtraLarge1,
    compact: Boolean = false,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = JikkaCrimsonBorder, shape = shape),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = JikkaOnCardPrimary,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .jikkaCrimsonBackground(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = SettingsDimension.paddingLarge,
                            end = SettingsDimension.paddingLarge,
                            top = SettingsDimension.paddingLarge,
                            bottom = if (compact) 8.dp else 14.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "JIKKAOS",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            letterSpacing = 1.6.sp,
                            color = JikkaOnCardPrimary,
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    color = JikkaBadgeBg,
                                    shape = RoundedCornerShape(999.dp),
                                )
                                .border(
                                    width = 1.dp,
                                    color = JikkaCrimsonAccent,
                                    shape = RoundedCornerShape(999.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "v$buildVersion",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp,
                                ),
                                color = JikkaOnCardPrimary,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MetaPill(text = "Android $androidVersion")
                        MetaPill(text = "Linux $kernelVersion")
                    }
                }

                if (!compact) {
                    Spacer(modifier = Modifier.height(SettingsSpace.medium3))
                }

                val infoModifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x33000000))
                    .padding(
                        horizontal = SettingsDimension.paddingLarge,
                        vertical = 14.dp,
                    )
                val infoSpacing = Arrangement.spacedBy(SettingsDimension.paddingLarge)
                val info: @Composable () -> Unit = {
                    InfoColumn(
                        label = stringResource(R.string.header_build_version, buildVersion),
                        value = stringResource(R.string.header_android_version, androidVersion),
                    )
                    InfoColumn(
                        label = stringResource(R.string.build_date),
                        value = buildDate,
                    )
                    InfoColumn(
                        label = stringResource(R.string.security_update),
                        value = securityPatch,
                    )
                }
                if (compact) {
                    FlowRow(
                        modifier = infoModifier,
                        horizontalArrangement = infoSpacing,
                        verticalArrangement = infoSpacing,
                    ) { info() }
                } else {
                    Row(modifier = infoModifier, horizontalArrangement = infoSpacing) { info() }
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = JikkaKernelBg,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
            ),
            color = JikkaOnCardPrimary,
        )
    }
}

private fun Modifier.jikkaCrimsonBackground(): Modifier = drawWithCache {
    val shader = RuntimeShader(JIKKA_CRIMSON_SHADER_SRC).apply {
        setFloatUniform("iResolution", size.width, size.height)
    }
    val brush = ShaderBrush(shader)
    val layer = obtainGraphicsLayer().apply {
        compositingStrategy = CompositingStrategy.Offscreen
        record { drawRect(brush) }
    }
    onDrawBehind {
        drawLayer(layer)
    }
}

@Composable
private fun InfoColumn(
    label: String,
    value: String,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(SettingsSpace.extraSmall2),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
            ),
            color = JikkaOnCardMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
            ),
            color = JikkaOnCardPrimary,
        )
    }
}

@UiModePreviews
@Composable
private fun UpdaterCardPreview() {
    SettingsTheme {
        UpdaterCard(
            buildVersion = "2.0-alpha",
            androidVersion = "17",
            kernelVersion = "6.17",
            buildDate = "Dec 30",
            securityPatch = "Dec 2026",
            modifier = Modifier.padding(SettingsDimension.itemPadding),
        )
    }
}
