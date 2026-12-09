package com.example.render3d

import com.example.model.BodyType
import com.example.model.GarmentItem
import com.example.model.GarmentPattern
import com.example.model.GarmentSilhouette
import com.example.model.GarmentSlot
import kotlin.math.cos
import kotlin.math.sin

object MannequinMeshFactory {

    private const val SKIN_COLOR = 0xFFEFE6DAL
    private const val SKIN_JOINT_COLOR = 0xFFDFD2C3L
    private const val HAIR_COLOR_MALE = 0xFFCDBBA7L
    private const val HAIR_COLOR_FEMALE = 0xFFD4C2AEL
    private const val STAGE_TOP_COLOR = 0xFFE6DBC9L
    private const val STAGE_RIM_COLOR = 0xFFCFA86BL

    private data class Proportions(
        val isMale: Boolean,
        val heightScale: Float,
        val hipRx: Float, val hipRz: Float,
        val waistRx: Float, val waistRz: Float,
        val underbustRx: Float, val underbustRz: Float,
        val chestRx: Float, val chestRz: Float,
        val chestFrontScale: Float, val chestContour: Float,
        val shoulderRx: Float, val shoulderRz: Float, val shoulderSquare: Float,
        val neckBaseRx: Float, val neckBaseRz: Float,
        val neckRx: Float, val neckRz: Float,
        val gluteBackScale: Float,
        val headWidthScale: Float, val jawWidth: Float, val jawSquare: Float,
        val hipLegRootX: Float, val kneeX: Float, val ankleX: Float,
        val thighRx: Float, val thighRz: Float,
        val kneeRx: Float, val calfRx: Float, val calfBackScale: Float, val ankleRx: Float,
        val armUpperRx: Float, val forearmRx: Float, val wristRx: Float,
        val armClearance: Float, val handScale: Float,
        val footWidthScale: Float, val footLengthScale: Float, val toeOutDeg: Float
    ) {
        fun y(baseY: Float): Float = baseY * heightScale
    }

    private fun proportionsFor(bodyType: BodyType): Proportions = when (bodyType) {
        BodyType.MALE -> Proportions(
            isMale = true,
            heightScale = 1.032f,
            hipRx = 0.160f, hipRz = 0.102f,
            waistRx = 0.154f, waistRz = 0.100f,
            underbustRx = 0.178f, underbustRz = 0.114f,
            chestRx = 0.200f, chestRz = 0.124f,
            chestFrontScale = 1.18f, chestContour = 0.011f,
            shoulderRx = 0.228f, shoulderRz = 0.108f, shoulderSquare = 0.36f,
            neckBaseRx = 0.088f, neckBaseRz = 0.072f,
            neckRx = 0.060f, neckRz = 0.056f,
            gluteBackScale = 1.12f,
            headWidthScale = 1.05f, jawWidth = 0.88f, jawSquare = 0.40f,
            hipLegRootX = 0.094f, kneeX = 0.095f, ankleX = 0.099f,
            thighRx = 0.075f, thighRz = 0.077f,
            kneeRx = 0.051f, calfRx = 0.054f, calfBackScale = 1.30f, ankleRx = 0.034f,
            armUpperRx = 0.055f, forearmRx = 0.041f, wristRx = 0.028f,
            armClearance = 0.012f, handScale = 1.06f,
            footWidthScale = 1.04f, footLengthScale = 1.04f, toeOutDeg = 5.5f
        )
        BodyType.FEMALE -> Proportions(
            isMale = false,
            heightScale = 0.975f,
            hipRx = 0.188f, hipRz = 0.118f,
            waistRx = 0.105f, waistRz = 0.076f,
            underbustRx = 0.130f, underbustRz = 0.092f,
            chestRx = 0.156f, chestRz = 0.102f,
            chestFrontScale = 1.38f, chestContour = 0.022f,
            shoulderRx = 0.160f, shoulderRz = 0.088f, shoulderSquare = 0.04f,
            neckBaseRx = 0.064f, neckBaseRz = 0.055f,
            neckRx = 0.042f, neckRz = 0.042f,
            gluteBackScale = 1.38f,
            headWidthScale = 0.93f, jawWidth = 0.72f, jawSquare = 0.06f,
            hipLegRootX = 0.094f, kneeX = 0.070f, ankleX = 0.066f,
            thighRx = 0.072f, thighRz = 0.074f,
            kneeRx = 0.043f, calfRx = 0.045f, calfBackScale = 1.22f, ankleRx = 0.027f,
            armUpperRx = 0.039f, forearmRx = 0.028f, wristRx = 0.020f,
            armClearance = 0.002f, handScale = 0.86f,
            footWidthScale = 0.90f, footLengthScale = 0.94f, toeOutDeg = 2.0f
        )
    }

    private fun legCenterX(p: Proportions, side: Float, baseY: Float): Float {
        val x = when {
            baseY >= 0.47f -> lerp(p.kneeX, p.hipLegRootX, (baseY - 0.47f) / 0.39f)
            else -> lerp(p.ankleX, p.kneeX, (baseY - 0.04f) / 0.43f)
        }
        return side * x
    }

    private fun legCenterZ(baseY: Float): Float = when {
        baseY >= 0.47f -> lerp(0.011f, 0.002f, (baseY - 0.47f) / 0.39f)
        baseY >= 0.27f -> lerp(-0.010f, 0.011f, (baseY - 0.27f) / 0.20f)
        else -> lerp(-0.005f, -0.010f, (baseY - 0.04f) / 0.23f)
    }

    fun buildMannequinScene(
        bodyType: BodyType,
        outfit: Map<GarmentSlot, GarmentItem>
    ): MeshData {
        val builder = MeshBuilder()
        val p = proportionsFor(bodyType)

        buildPedestal(builder)
        buildMannequinBody(builder, p, outfit)

        val hasOuterwear = outfit.containsKey(GarmentSlot.OUTERWEAR)
        outfit[GarmentSlot.BOTTOM]?.let { buildBottomGarment(builder, p, it) }
        outfit[GarmentSlot.TOP]?.let { buildTopGarment(builder, p, it, hasOuterwear) }
        outfit[GarmentSlot.OUTERWEAR]?.let { buildOuterwearGarment(builder, p, it) }
        outfit[GarmentSlot.FOOTWEAR]?.let { buildFootwear(builder, p, it) }
        outfit[GarmentSlot.ACCESSORY]?.let { buildAccessory(builder, p, it) }

        return builder.build()
    }

    private fun buildPedestal(builder: MeshBuilder) {
        builder.addLoftedProfile(
            rings = listOf(
                RingProfile(y = -0.056f, rx = 0.42f, rz = 0.42f),
                RingProfile(y = -0.016f, rx = 0.42f, rz = 0.42f),
                RingProfile(y = -0.003f, rx = 0.402f, rz = 0.402f)
            ),
            segments = 42,
            colorHex = STAGE_RIM_COLOR,
            slotTag = 0f
        )
        builder.addLoftedProfile(
            rings = listOf(
                RingProfile(y = -0.010f, rx = 0.388f, rz = 0.388f),
                RingProfile(y = 0.000f, rx = 0.386f, rz = 0.386f)
            ),
            segments = 42,
            colorHex = STAGE_TOP_COLOR,
            slotTag = 0f
        )
    }

    private fun buildMannequinBody(
        builder: MeshBuilder,
        p: Proportions,
        outfit: Map<GarmentSlot, GarmentItem>
    ) {
        val top = outfit[GarmentSlot.TOP]
        val outer = outfit[GarmentSlot.OUTERWEAR]
        val bottom = outfit[GarmentSlot.BOTTOM]
        val acc = outfit[GarmentSlot.ACCESSORY]
        val hasFootwear = outfit.containsKey(GarmentSlot.FOOTWEAR)
        val hasCap = acc?.silhouette == GarmentSilhouette.BASEBALL_CAP

        buildSculptedHeadAndNeck(builder, p, hasCap, showNeckCollar = (top == null))
        buildTorsoSkinIfNeeded(builder, p, top, outer)
        buildArmsAndHands(builder, p, top, outer)
        buildLegsAndBareFeet(builder, p, bottom, hasFootwear)
    }

    private fun buildSculptedHeadAndNeck(
        builder: MeshBuilder,
        p: Proportions,
        hasCap: Boolean,
        showNeckCollar: Boolean
    ) {
        val w = p.headWidthScale

        // Anatomical neck + subtle trapezius slope into collarbones
        builder.addLoftedProfile(
            rings = listOf(
                RingProfile(y = p.y(1.390f), rx = p.neckBaseRx, rz = p.neckBaseRz, offsetZ = -0.004f),
                RingProfile(y = p.y(1.430f), rx = p.neckRx * 1.12f, rz = p.neckRz * 1.08f, offsetZ = 0.002f),
                RingProfile(y = p.y(1.485f), rx = p.neckRx, rz = p.neckRz, offsetZ = 0.006f),
                RingProfile(y = p.y(1.542f), rx = p.neckRx * 0.96f, rz = p.neckRz * 0.98f, offsetZ = 0.010f)
            ),
            segments = 24,
            colorHex = SKIN_COLOR,
            slotTag = 0f
        )

        if (showNeckCollar) {
            builder.addLoftedProfile(
                rings = listOf(
                    RingProfile(y = p.y(1.425f), rx = p.neckBaseRx * 0.80f, rz = p.neckBaseRz * 0.84f, offsetZ = 0.002f),
                    RingProfile(y = p.y(1.437f), rx = p.neckRx * 1.08f, rz = p.neckRz * 1.05f, offsetZ = 0.003f)
                ),
                segments = 24,
                colorHex = STAGE_RIM_COLOR,
                slotTag = 0f
            )
        }

        // Sculpted Atelier Head: tapered chin -> jawline -> cheekbone -> nose bridge -> brow -> cranium
        val headRings = listOf(
            RingProfile(y = p.y(1.522f), rx = 0.025f * p.jawWidth, rz = 0.026f, offsetZ = 0.036f, frontScale = 1.18f, squareness = p.jawSquare * 0.6f),
            RingProfile(y = p.y(1.544f), rx = 0.052f * p.jawWidth, rz = 0.058f, offsetZ = 0.024f, frontScale = 1.16f, squareness = p.jawSquare),
            RingProfile(y = p.y(1.576f), rx = 0.070f * w, rz = 0.078f, offsetZ = 0.014f, frontScale = 1.12f, noseCrest = 0.006f, squareness = p.jawSquare * 0.5f),
            RingProfile(y = p.y(1.610f), rx = 0.079f * w, rz = 0.088f, offsetZ = 0.008f, frontScale = 1.06f, noseCrest = 0.015f),
            RingProfile(y = p.y(1.642f), rx = 0.081f * w, rz = 0.092f, offsetZ = 0.006f, frontScale = 1.05f, noseCrest = 0.010f),
            RingProfile(y = p.y(1.674f), rx = 0.079f * w, rz = 0.091f, offsetZ = 0.004f, frontScale = 1.03f, noseCrest = 0.004f),
            RingProfile(y = p.y(1.706f), rx = 0.068f * w, rz = 0.080f, offsetZ = 0.002f),
            RingProfile(y = p.y(1.730f), rx = 0.044f * w, rz = 0.052f, offsetZ = 0.000f),
            RingProfile(y = p.y(1.742f), rx = 0.012f * w, rz = 0.014f, offsetZ = 0.000f)
        )
        builder.addLoftedProfile(
            rings = headRings,
            segments = 28,
            colorHex = SKIN_COLOR,
            slotTag = 0f
        )

        // Subtle Sculpted Atelier Hair Silhouette (distinct Male short crop vs Female sleek chignon)
        if (!hasCap) {
            if (p.isMale) {
                // Architectural short cropped hair cap leaving face/forehead clean
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(1.608f), rx = 0.081f * w, rz = 0.092f, offsetZ = -0.006f, backScale = 1.06f, frontScale = 0.80f),
                        RingProfile(y = p.y(1.648f), rx = 0.084f * w, rz = 0.096f, offsetZ = -0.004f, backScale = 1.06f, frontScale = 0.88f),
                        RingProfile(y = p.y(1.686f), rx = 0.083f * w, rz = 0.095f, offsetZ = 0.002f, frontScale = 1.02f),
                        RingProfile(y = p.y(1.720f), rx = 0.071f * w, rz = 0.084f, offsetZ = 0.004f, frontScale = 1.06f),
                        RingProfile(y = p.y(1.746f), rx = 0.046f * w, rz = 0.056f, offsetZ = 0.004f),
                        RingProfile(y = p.y(1.756f), rx = 0.014f, rz = 0.016f, offsetZ = 0.002f)
                    ),
                    segments = 26,
                    colorHex = HAIR_COLOR_MALE,
                    slotTag = 0f,
                    startAngleDeg = 115f,
                    sweepAngleDeg = 310f
                )
                // Full top crown crest for male swept hair
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(1.688f), rx = 0.080f * w, rz = 0.093f, offsetZ = 0.002f),
                        RingProfile(y = p.y(1.724f), rx = 0.070f * w, rz = 0.084f, offsetZ = 0.005f),
                        RingProfile(y = p.y(1.748f), rx = 0.046f * w, rz = 0.056f, offsetZ = 0.004f),
                        RingProfile(y = p.y(1.757f), rx = 0.014f, rz = 0.016f, offsetZ = 0.002f)
                    ),
                    segments = 24,
                    colorHex = HAIR_COLOR_MALE,
                    slotTag = 0f
                )
            } else {
                // Sleek parted feminine crown hugging head + low chignon bun at nape
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(1.572f), rx = 0.078f * w, rz = 0.088f, offsetZ = -0.012f, backScale = 1.08f, frontScale = 0.65f),
                        RingProfile(y = p.y(1.628f), rx = 0.083f * w, rz = 0.094f, offsetZ = -0.004f, backScale = 1.05f, frontScale = 0.82f),
                        RingProfile(y = p.y(1.682f), rx = 0.083f * w, rz = 0.094f, offsetZ = 0.000f, frontScale = 0.96f),
                        RingProfile(y = p.y(1.718f), rx = 0.070f * w, rz = 0.083f, offsetZ = 0.000f),
                        RingProfile(y = p.y(1.744f), rx = 0.043f * w, rz = 0.052f, offsetZ = 0.000f),
                        RingProfile(y = p.y(1.752f), rx = 0.012f, rz = 0.014f, offsetZ = 0.000f)
                    ),
                    segments = 26,
                    colorHex = HAIR_COLOR_FEMALE,
                    slotTag = 0f
                )
                // Elegant sculpted low chignon bun at the back of the head
                builder.addEllipsoid(
                    cx = 0f, cy = p.y(1.576f), cz = -0.098f,
                    rx = 0.042f, ry = 0.046f, rz = 0.042f,
                    colorHex = HAIR_COLOR_FEMALE,
                    slotTag = 0f,
                    stacks = 14,
                    slices = 20
                )
            }
        }
    }

    private fun buildTorsoSkinIfNeeded(
        builder: MeshBuilder,
        p: Proportions,
        top: GarmentItem?,
        outer: GarmentItem?
    ) {
        if (top == null) {
            builder.addLoftedProfile(
                rings = listOf(
                    RingProfile(y = p.y(0.84f), rx = p.hipRx * 0.93f, rz = p.hipRz * 0.93f, backScale = p.gluteBackScale),
                    RingProfile(y = p.y(0.91f), rx = p.hipRx, rz = p.hipRz, backScale = p.gluteBackScale),
                    RingProfile(y = p.y(1.06f), rx = p.waistRx, rz = p.waistRz, offsetZ = if (p.isMale) 0f else 0.008f),
                    RingProfile(y = p.y(1.16f), rx = p.underbustRx, rz = p.underbustRz, frontScale = 1.12f),
                    RingProfile(
                        y = p.y(1.245f),
                        rx = p.chestRx,
                        rz = p.chestRz,
                        frontScale = p.chestFrontScale,
                        bustContour = p.chestContour,
                        squareness = p.shoulderSquare * 0.45f
                    ),
                    RingProfile(
                        y = p.y(1.358f),
                        rx = p.shoulderRx * 0.93f,
                        rz = p.shoulderRz,
                        squareness = p.shoulderSquare
                    ),
                    RingProfile(y = p.y(1.422f), rx = p.neckBaseRx, rz = p.neckBaseRz, offsetZ = -0.004f)
                ),
                segments = 32,
                colorHex = SKIN_COLOR,
                slotTag = 0f
            )
        } else if (top.silhouette == GarmentSilhouette.CROP_BLOUSE && outer == null) {
            // Expose sculpted hourglass waist midriff between crop hem and bottom waistband
            builder.addLoftedProfile(
                rings = listOf(
                    RingProfile(y = p.y(0.932f), rx = p.hipRx * 0.93f, rz = p.hipRz * 0.93f, backScale = p.gluteBackScale * 0.95f),
                    RingProfile(y = p.y(1.010f), rx = p.waistRx * 0.99f, rz = p.waistRz * 0.99f, offsetZ = if (p.isMale) 0f else 0.007f),
                    RingProfile(y = p.y(1.080f), rx = p.waistRx * 1.03f, rz = p.waistRz * 1.03f, offsetZ = if (p.isMale) 0f else 0.006f)
                ),
                segments = 28,
                colorHex = SKIN_COLOR,
                slotTag = 0f
            )
        }
    }

    private fun buildArmsAndHands(
        builder: MeshBuilder,
        p: Proportions,
        top: GarmentItem?,
        outer: GarmentItem?
    ) {
        val topLongSleeve = top != null && (
            top.silhouette == GarmentSilhouette.DRESS_SHIRT ||
                top.silhouette == GarmentSilhouette.HOODIE ||
                top.silhouette == GarmentSilhouette.KNIT_SWEATER
            )
        val armsFullyCovered = outer != null || topLongSleeve

        for (side in listOf(-1f, 1f)) {
            val sx = side * (p.shoulderRx - 0.015f)
            val ux = side * (p.shoulderRx + 0.015f + p.armClearance * 0.5f)
            val ex = side * (p.shoulderRx + 0.038f + p.armClearance)
            val fx = side * (p.shoulderRx + 0.044f + p.armClearance)
            val wx = side * (p.shoulderRx + (if (p.isMale) 0.062f else 0.040f) + p.armClearance)

            val sy = p.y(1.345f)
            val uy = p.y(1.245f)
            val ey = p.y(1.115f)
            val fy = p.y(0.990f)
            val wy = p.y(0.875f)

            if (top == null && outer == null) {
                // Sculpted deltoid cap bridging shoulder socket into upper arm
                builder.addEllipsoid(
                    cx = sx, cy = sy, cz = 0f,
                    rx = p.armUpperRx * 1.04f, ry = p.armUpperRx * 1.06f, rz = p.armUpperRx * 1.02f,
                    colorHex = SKIN_COLOR,
                    slotTag = 0f,
                    stacks = 12,
                    slices = 16
                )
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(sx, sy, 0f, p.armUpperRx, p.armUpperRx),
                        floatArrayOf(ux, uy, -0.006f, p.armUpperRx * 0.88f, p.armUpperRx * 0.90f),
                        floatArrayOf(ex, ey, -0.016f, p.forearmRx * 0.92f, p.forearmRx * 0.94f),
                        floatArrayOf(fx, fy, 0.008f, p.forearmRx, p.forearmRx * 0.96f),
                        floatArrayOf(wx, wy, 0.032f, p.wristRx, p.wristRx * 0.88f)
                    ),
                    segments = 16,
                    colorHex = SKIN_COLOR,
                    slotTag = 0f
                )
            } else if (!armsFullyCovered) {
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(ux, uy, -0.006f, p.armUpperRx * 0.86f, p.armUpperRx * 0.88f),
                        floatArrayOf(ex, ey, -0.016f, p.forearmRx * 0.92f, p.forearmRx * 0.94f),
                        floatArrayOf(fx, fy, 0.008f, p.forearmRx, p.forearmRx * 0.96f),
                        floatArrayOf(wx, wy, 0.032f, p.wristRx, p.wristRx * 0.88f)
                    ),
                    segments = 16,
                    colorHex = SKIN_COLOR,
                    slotTag = 0f
                )
            } else {
                // Wrist emerging cleanly from long sleeve cuff
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(wx - side * 0.004f, p.y(0.902f), 0.022f, p.wristRx * 1.04f, p.wristRx * 0.92f),
                        floatArrayOf(wx, wy, 0.032f, p.wristRx, p.wristRx * 0.88f)
                    ),
                    segments = 14,
                    colorHex = SKIN_COLOR,
                    slotTag = 0f
                )
            }

            // Articulated atelier wrist accent + sculpted anatomical hand
            builder.addEllipsoid(
                cx = wx, cy = wy, cz = 0.032f,
                rx = p.wristRx * 0.98f, ry = 0.008f, rz = p.wristRx * 0.90f,
                colorHex = SKIN_JOINT_COLOR,
                slotTag = 0f,
                stacks = 8,
                slices = 14
            )
            builder.addSculptedHand(
                wristX = wx,
                wristY = wy - 0.004f,
                wristZ = 0.032f,
                side = side,
                scale = p.handScale,
                colorHex = SKIN_COLOR,
                slotTag = 0f
            )
        }
    }

    private fun buildLegsAndBareFeet(
        builder: MeshBuilder,
        p: Proportions,
        bottom: GarmentItem?,
        hasFootwear: Boolean
    ) {
        // When wearing no bottom, emit clean sculpted pelvis-hip junction so thighs join seamlessly
        if (bottom == null) {
            builder.addLoftedProfile(
                rings = listOf(
                    RingProfile(y = p.y(0.755f), rx = p.hipRx * 0.72f, rz = p.hipRz * 0.80f, backScale = p.gluteBackScale * 0.92f),
                    RingProfile(y = p.y(0.815f), rx = p.hipRx * 0.94f, rz = p.hipRz * 0.94f, backScale = p.gluteBackScale),
                    RingProfile(y = p.y(0.875f), rx = p.hipRx * 0.96f, rz = p.hipRz * 0.96f, backScale = p.gluteBackScale)
                ),
                segments = 28,
                colorHex = SKIN_JOINT_COLOR,
                slotTag = 0f
            )
        }

        val minAnkleY = if (hasFootwear) p.y(0.042f) else 0.020f
        val legVisibleTopBaseY = when (bottom?.silhouette) {
            null -> 0.865f
            GarmentSilhouette.TAILORED_SHORTS -> 0.59f
            GarmentSilhouette.PLEATED_SKIRT -> 0.62f
            GarmentSilhouette.MIDI_SKIRT -> 0.36f
            else -> 0.138f
        }
        val legVisibleTopY = p.y(legVisibleTopBaseY)

        for (side in listOf(-1f, 1f)) {
            val legRings = mutableListOf<RingProfile>()

            fun addLegStation(baseY: Float, rx: Float, rz: Float, backScale: Float = 1f) {
                val yy = p.y(baseY)
                legRings += RingProfile(
                    y = yy,
                    rx = rx,
                    rz = rz,
                    offsetX = legCenterX(p, side, baseY),
                    offsetZ = legCenterZ(baseY),
                    backScale = backScale
                )
            }

            // Ankle start
            legRings += RingProfile(
                y = minAnkleY,
                rx = p.ankleRx,
                rz = p.ankleRx * 1.08f,
                offsetX = legCenterX(p, side, 0.04f),
                offsetZ = legCenterZ(0.04f)
            )
            if (legVisibleTopBaseY >= 0.125f) {
                addLegStation(0.125f, p.ankleRx * 1.08f, p.ankleRx * 1.14f)
            }
            if (legVisibleTopBaseY >= 0.28f) {
                addLegStation(0.28f, p.calfRx, p.calfRx * 1.04f, backScale = p.calfBackScale)
            }
            if (legVisibleTopBaseY >= 0.47f) {
                addLegStation(0.47f, p.kneeRx, p.kneeRx * 1.05f, backScale = 1.02f)
            }
            if (legVisibleTopBaseY > 0.48f) {
                val t = ((legVisibleTopBaseY - 0.47f) / 0.395f).coerceIn(0f, 1f)
                addLegStation(
                    legVisibleTopBaseY,
                    lerp(p.kneeRx, p.thighRx, t),
                    lerp(p.kneeRx * 1.05f, p.thighRz, t)
                )
            } else if (legVisibleTopBaseY > 0.125f) {
                val t = ((legVisibleTopBaseY - 0.125f) / 0.155f).coerceIn(0f, 1f)
                addLegStation(
                    legVisibleTopBaseY,
                    lerp(p.ankleRx * 1.08f, p.calfRx, t),
                    lerp(p.ankleRx * 1.14f, p.calfRx * 1.04f, t),
                    backScale = lerp(1f, p.calfBackScale, t)
                )
            }

            if (legRings.size >= 2 && legRings.last().y > legRings.first().y + 0.005f) {
                builder.addLoftedProfile(
                    rings = legRings,
                    segments = 20,
                    colorHex = SKIN_COLOR,
                    slotTag = 0f
                )
            }

            if (!hasFootwear) {
                // Anatomical bare mannequin foot via shoe-last geometry
                val w = p.footWidthScale
                val l = p.footLengthScale
                val archShift = -side * 0.004f
                builder.addSculptedShoeLast(
                    centerX = legCenterX(p, side, 0.04f),
                    stations = listOf(
                        ShoeStation(z = -0.046f * l, halfWidth = 0.024f * w, ySoleBottom = 0.000f, ySoleTop = 0.006f, yUpperTop = 0.036f),
                        ShoeStation(z = -0.022f * l, halfWidth = 0.029f * w, ySoleBottom = 0.000f, ySoleTop = 0.006f, yUpperTop = 0.042f),
                        ShoeStation(z = 0.006f * l, halfWidth = 0.026f * w, ySoleBottom = 0.004f, ySoleTop = 0.009f, yUpperTop = 0.038f, xOffset = archShift),
                        ShoeStation(z = 0.042f * l, halfWidth = 0.035f * w, ySoleBottom = 0.000f, ySoleTop = 0.005f, yUpperTop = 0.028f),
                        ShoeStation(z = 0.078f * l, halfWidth = 0.034f * w, ySoleBottom = 0.001f, ySoleTop = 0.006f, yUpperTop = 0.021f),
                        ShoeStation(z = 0.106f * l, halfWidth = 0.023f * w, ySoleBottom = 0.003f, ySoleTop = 0.007f, yUpperTop = 0.016f)
                    ),
                    upperColorHex = SKIN_COLOR,
                    soleColorHex = SKIN_JOINT_COLOR,
                    slotTag = 0f,
                    radialSegments = 16,
                    toeOutDeg = side * p.toeOutDeg
                )
            }
        }
    }

    private fun buildTopGarment(
        builder: MeshBuilder,
        p: Proportions,
        item: GarmentItem,
        hasOuterwear: Boolean
    ) {
        val color = item.primaryColorHex
        val accent = item.secondaryColorHex
        val isCrop = item.silhouette == GarmentSilhouette.CROP_BLOUSE
        val isTucked = hasOuterwear ||
            item.silhouette == GarmentSilhouette.DRESS_SHIRT ||
            item.silhouette == GarmentSilhouette.POLO
        val isHoodieOrSweater = !hasOuterwear && (
            item.silhouette == GarmentSilhouette.HOODIE ||
                item.silhouette == GarmentSilhouette.KNIT_SWEATER
            )

        val ease = when {
            hasOuterwear -> 0.006f
            item.silhouette == GarmentSilhouette.HOODIE -> 0.023f
            item.silhouette == GarmentSilhouette.KNIT_SWEATER -> 0.017f
            else -> 0.011f
        }

        val bottomBaseY = when {
            isCrop -> 1.065f
            isTucked -> 0.935f
            else -> 0.885f
        }
        val bottomHipEase = if (isTucked) 0.003f else 0.024f

        val waistEaseX = ease + if (isHoodieOrSweater) 0.014f else if (!p.isMale) 0.004f else 0.006f
        val waistEaseZ = ease + if (isHoodieOrSweater) 0.012f else 0.005f
        val waistOffZ = if (p.isMale) 0f else 0.006f

        val rings = mutableListOf<RingProfile>()
        if (!isCrop) {
            rings += RingProfile(
                y = p.y(bottomBaseY),
                rx = p.hipRx + bottomHipEase,
                rz = p.hipRz + bottomHipEase,
                backScale = p.gluteBackScale * 0.95f,
                vCoord = 0.0f
            )
        }
        rings += RingProfile(
            y = p.y(1.065f),
            rx = p.waistRx + waistEaseX,
            rz = p.waistRz + waistEaseZ,
            offsetZ = waistOffZ,
            vCoord = 0.34f
        )
        rings += RingProfile(
            y = p.y(1.160f),
            rx = p.underbustRx + ease,
            rz = p.underbustRz + ease,
            frontScale = 1.12f,
            vCoord = 0.52f
        )
        rings += RingProfile(
            y = p.y(1.248f),
            rx = p.chestRx + ease,
            rz = p.chestRz + ease,
            frontScale = p.chestFrontScale,
            bustContour = if (isHoodieOrSweater) p.chestContour * 0.55f else p.chestContour * 0.88f,
            squareness = p.shoulderSquare * 0.4f,
            vCoord = 0.72f
        )
        rings += RingProfile(
            y = p.y(1.360f),
            rx = p.shoulderRx * 0.94f + ease,
            rz = p.shoulderRz + ease,
            squareness = p.shoulderSquare * 0.85f,
            vCoord = 0.90f
        )
        rings += RingProfile(
            y = p.y(1.425f),
            rx = p.neckBaseRx + 0.005f,
            rz = p.neckBaseRz + 0.004f,
            offsetZ = -0.004f,
            vCoord = 1.0f
        )

        if (item.pattern == GarmentPattern.BRETON_STRIPE) {
            buildStripedTop(builder, p, ease, bottomBaseY, bottomHipEase, color, accent)
        } else {
            builder.addLoftedProfile(rings = rings, segments = 32, colorHex = color, slotTag = 1f)
        }

        // Collar & Neckline Details scaled cleanly to Male/Female neck radius
        when (item.silhouette) {
            GarmentSilhouette.POLO, GarmentSilhouette.DRESS_SHIRT -> {
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(1.415f), rx = p.neckBaseRx + 0.004f, rz = p.neckBaseRz + 0.003f, offsetZ = -0.002f),
                        RingProfile(y = p.y(1.454f), rx = p.neckRx + 0.014f, rz = p.neckRz + 0.012f, offsetZ = 0.002f)
                    ),
                    segments = 24,
                    colorHex = if (item.silhouette == GarmentSilhouette.POLO) accent else color,
                    slotTag = 1f
                )
                val frontZ = p.chestRz * p.chestFrontScale + p.chestContour + ease
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(0f, p.y(1.405f), p.neckBaseRz + 0.004f, 0.011f, 0.004f),
                        floatArrayOf(0f, p.y(1.320f), frontZ * 0.92f, 0.011f, 0.004f),
                        floatArrayOf(0f, p.y(1.220f), frontZ, 0.011f, 0.004f)
                    ),
                    segments = 10,
                    colorHex = accent,
                    slotTag = 1f
                )
            }
            GarmentSilhouette.HOODIE -> {
                builder.addEllipsoid(
                    cx = 0f, cy = p.y(1.445f), cz = -0.072f,
                    rx = p.neckBaseRx + 0.032f, ry = 0.080f, rz = 0.088f,
                    colorHex = color,
                    slotTag = 1f,
                    stacks = 14,
                    slices = 20
                )
                if (!hasOuterwear) {
                    builder.addBeveledBox(
                        cx = 0f, cy = p.y(1.025f), cz = p.waistRz + ease + 0.018f,
                        hx = p.waistRx * 0.56f, hy = 0.046f, hz = 0.010f,
                        colorHex = accent,
                        slotTag = 1f,
                        roundness = 0.65f
                    )
                }
            }
            GarmentSilhouette.CREW_TEE, GarmentSilhouette.KNIT_SWEATER -> {
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(1.418f), rx = p.neckBaseRx + 0.004f, rz = p.neckBaseRz + 0.003f, offsetZ = -0.003f),
                        RingProfile(y = p.y(1.438f), rx = p.neckRx + 0.014f, rz = p.neckRz + 0.012f, offsetZ = 0.001f)
                    ),
                    segments = 24,
                    colorHex = accent,
                    slotTag = 1f
                )
            }
            GarmentSilhouette.CROP_BLOUSE -> {
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(1.400f), rx = p.neckBaseRx + 0.010f, rz = p.neckBaseRz + 0.008f),
                        RingProfile(y = p.y(1.425f), rx = p.neckBaseRx + 0.004f, rz = p.neckBaseRz + 0.003f)
                    ),
                    segments = 24,
                    colorHex = accent,
                    slotTag = 1f
                )
            }
            else -> {}
        }

        // Only emit TOP sleeves when NOT covered by OUTERWEAR
        if (!hasOuterwear) {
            val isLongSleeve = item.silhouette == GarmentSilhouette.DRESS_SHIRT ||
                item.silhouette == GarmentSilhouette.HOODIE ||
                item.silhouette == GarmentSilhouette.KNIT_SWEATER
            val sleeveEase = if (item.silhouette == GarmentSilhouette.HOODIE) 0.016f else 0.010f

            for (side in listOf(-1f, 1f)) {
                val sx = side * (p.shoulderRx - 0.012f)
                val ux = side * (p.shoulderRx + 0.015f + p.armClearance * 0.5f)
                val ex = side * (p.shoulderRx + 0.038f + p.armClearance)
                val wx = side * (p.shoulderRx + (if (p.isMale) 0.062f else 0.040f) + p.armClearance)

                if (isLongSleeve) {
                    builder.addTubeAlongPoints(
                        centers = listOf(
                            floatArrayOf(sx, p.y(1.345f), 0f, p.armUpperRx + sleeveEase, p.armUpperRx + sleeveEase),
                            floatArrayOf(ux, p.y(1.245f), -0.006f, p.armUpperRx * 0.90f + sleeveEase, p.armUpperRx * 0.90f + sleeveEase),
                            floatArrayOf(ex, p.y(1.115f), -0.016f, p.forearmRx + sleeveEase * 0.9f, p.forearmRx + sleeveEase * 0.9f),
                            floatArrayOf(wx - side * 0.004f, p.y(0.912f), 0.020f, p.wristRx + 0.009f, p.wristRx + 0.009f)
                        ),
                        segments = 16,
                        colorHex = color,
                        slotTag = 1f
                    )
                    builder.addTubeAlongPoints(
                        centers = listOf(
                            floatArrayOf(wx - side * 0.004f, p.y(0.915f), 0.020f, p.wristRx + 0.010f, p.wristRx + 0.010f),
                            floatArrayOf(wx, p.y(0.888f), 0.027f, p.wristRx + 0.008f, p.wristRx + 0.008f)
                        ),
                        segments = 14,
                        colorHex = accent,
                        slotTag = 1f
                    )
                } else {
                    builder.addTubeAlongPoints(
                        centers = listOf(
                            floatArrayOf(sx, p.y(1.345f), 0f, p.armUpperRx + 0.010f, p.armUpperRx + 0.010f),
                            floatArrayOf(ux, p.y(1.235f), -0.006f, p.armUpperRx * 0.90f + 0.009f, p.armUpperRx * 0.90f + 0.009f)
                        ),
                        segments = 16,
                        colorHex = color,
                        slotTag = 1f
                    )
                }
            }
        }
    }

    private fun buildStripedTop(
        builder: MeshBuilder,
        p: Proportions,
        ease: Float,
        yMinBase: Float,
        bottomHipEase: Float,
        baseColor: Long,
        stripeColor: Long
    ) {
        val bands = 10
        val yMin = p.y(yMinBase)
        val yMax = p.y(1.425f)
        val yWaist = p.y(1.065f)
        val yUnder = p.y(1.160f)
        val yChest = p.y(1.248f)
        val yShould = p.y(1.360f)

        fun interpRx(y: Float): Float = when {
            y < yWaist -> lerp(p.hipRx + bottomHipEase, p.waistRx + ease + 0.005f, (y - yMin) / (yWaist - yMin).coerceAtLeast(0.01f))
            y < yUnder -> lerp(p.waistRx + ease + 0.005f, p.underbustRx + ease, (y - yWaist) / (yUnder - yWaist))
            y < yChest -> lerp(p.underbustRx + ease, p.chestRx + ease, (y - yUnder) / (yChest - yUnder))
            y < yShould -> lerp(p.chestRx + ease, p.shoulderRx * 0.94f + ease, (y - yChest) / (yShould - yChest))
            else -> lerp(p.shoulderRx * 0.94f + ease, p.neckBaseRx + 0.005f, (y - yShould) / (yMax - yShould))
        }
        fun interpRz(y: Float): Float = when {
            y < yWaist -> lerp(p.hipRz + bottomHipEase, p.waistRz + ease + 0.005f, (y - yMin) / (yWaist - yMin).coerceAtLeast(0.01f))
            y < yUnder -> lerp(p.waistRz + ease + 0.005f, p.underbustRz + ease, (y - yWaist) / (yUnder - yWaist))
            y < yChest -> lerp(p.underbustRz + ease, p.chestRz + ease, (y - yUnder) / (yChest - yUnder))
            y < yShould -> lerp(p.chestRz + ease, p.shoulderRz + ease, (y - yChest) / (yShould - yChest))
            else -> lerp(p.shoulderRz + ease, p.neckBaseRz + 0.004f, (y - yShould) / (yMax - yShould))
        }
        fun interpFrontScale(y: Float): Float = when {
            y < yUnder -> lerp(1.0f, 1.12f, ((y - yWaist) / (yUnder - yWaist)).coerceIn(0f, 1f))
            y < yChest -> lerp(1.12f, p.chestFrontScale, (y - yUnder) / (yChest - yUnder))
            y < yShould -> lerp(p.chestFrontScale, 1.0f, (y - yChest) / (yShould - yChest))
            else -> 1.0f
        }
        for (i in 0 until bands) {
            val y0 = yMin + (yMax - yMin) * (i.toFloat() / bands)
            val y1 = yMin + (yMax - yMin) * ((i + 1).toFloat() / bands)
            val col = if (i % 2 == 0) baseColor else stripeColor
            builder.addLoftedProfile(
                rings = listOf(
                    RingProfile(y = y0, rx = interpRx(y0), rz = interpRz(y0), frontScale = interpFrontScale(y0)),
                    RingProfile(y = y1, rx = interpRx(y1), rz = interpRz(y1), frontScale = interpFrontScale(y1))
                ),
                segments = 28,
                colorHex = col,
                slotTag = 1f,
                capBottom = (i == 0),
                capTop = (i == bands - 1)
            )
        }
    }

    private fun buildOuterwearGarment(
        builder: MeshBuilder,
        p: Proportions,
        item: GarmentItem
    ) {
        val color = item.primaryColorHex
        val accent = item.secondaryColorHex
        val isCropped = item.silhouette == GarmentSilhouette.DENIM_JACKET ||
            item.silhouette == GarmentSilhouette.BOMBER_JACKET
        val ease = when (item.silhouette) {
            GarmentSilhouette.BLAZER -> 0.030f
            GarmentSilhouette.BOMBER_JACKET -> 0.034f
            else -> 0.028f
        }

        val bottomBaseY = if (isCropped) 0.965f else 0.845f
        val waistEase = ease + (if (p.isMale) 0.015f else 0.008f)
        val rings = listOf(
            RingProfile(
                y = p.y(bottomBaseY),
                rx = p.hipRx + ease,
                rz = p.hipRz + ease,
                backScale = p.gluteBackScale * 0.92f,
                vCoord = 0.0f
            ),
            RingProfile(
                y = p.y(1.065f),
                rx = p.waistRx + waistEase,
                rz = p.waistRz + waistEase,
                offsetZ = if (p.isMale) 0f else 0.006f,
                vCoord = 0.35f
            ),
            RingProfile(
                y = p.y(1.248f),
                rx = p.chestRx + ease,
                rz = p.chestRz + ease,
                frontScale = lerp(1.0f, p.chestFrontScale, 0.72f),
                bustContour = p.chestContour * 0.45f,
                squareness = p.shoulderSquare * 0.55f,
                vCoord = 0.68f
            ),
            RingProfile(
                y = p.y(1.368f),
                rx = p.shoulderRx + ease * 0.85f,
                rz = p.shoulderRz + ease,
                squareness = p.shoulderSquare,
                vCoord = 0.90f
            ),
            RingProfile(
                y = p.y(1.430f),
                rx = p.neckBaseRx + 0.016f,
                rz = p.neckBaseRz + 0.014f,
                offsetZ = -0.003f,
                vCoord = 1.0f
            )
        )

        builder.addDoubleWalledLoftedProfile(
            rings = rings,
            thickness = 0.008f,
            segments = 30,
            colorHex = color,
            slotTag = 2f,
            startAngleDeg = 118f,
            sweepAngleDeg = 304f
        )

        // Tailored Lapels hugging the exact open front seam
        val lapelColor = if (item.silhouette == GarmentSilhouette.BLAZER) color else accent
        val openAngles = listOf(118f, 62f)
        val chestFrontZ = (p.chestRz + ease) * lerp(1.0f, p.chestFrontScale, 0.72f) + 0.005f
        for (angDeg in openAngles) {
            val rad = Math.toRadians(angDeg.toDouble()).toFloat()
            val cAng = cos(rad)
            val sAng = sin(rad)
            builder.addTubeAlongPoints(
                centers = listOf(
                    floatArrayOf((p.neckBaseRx + 0.015f) * cAng, p.y(1.425f), (p.neckBaseRz + 0.012f) * sAng, 0.013f, 0.008f),
                    floatArrayOf((p.chestRx + ease) * cAng, p.y(1.270f), chestFrontZ * sAng, 0.021f, 0.009f),
                    floatArrayOf((p.waistRx + waistEase) * cAng, p.y(1.115f), (p.waistRz + waistEase + 0.004f) * sAng, 0.015f, 0.008f)
                ),
                segments = 12,
                colorHex = lapelColor,
                slotTag = 2f
            )
        }

        // Tailored Outerwear Sleeves matched to Male/Female arm anatomy
        for (side in listOf(-1f, 1f)) {
            val sx = side * (p.shoulderRx - 0.005f)
            val ux = side * (p.shoulderRx + 0.015f + p.armClearance * 0.5f)
            val ex = side * (p.shoulderRx + 0.038f + p.armClearance)
            val wx = side * (p.shoulderRx + (if (p.isMale) 0.062f else 0.040f) + p.armClearance)
            builder.addTubeAlongPoints(
                centers = listOf(
                    floatArrayOf(sx, p.y(1.352f), 0f, p.armUpperRx + 0.016f, p.armUpperRx + 0.016f),
                    floatArrayOf(ux, p.y(1.245f), -0.006f, p.armUpperRx + 0.012f, p.armUpperRx + 0.012f),
                    floatArrayOf(ex, p.y(1.115f), -0.016f, p.forearmRx + 0.013f, p.forearmRx + 0.013f),
                    floatArrayOf(wx - side * 0.004f, p.y(0.902f), 0.022f, p.wristRx + 0.014f, p.wristRx + 0.014f)
                ),
                segments = 16,
                colorHex = color,
                slotTag = 2f
            )
        }
    }

    private fun buildBottomGarment(
        builder: MeshBuilder,
        p: Proportions,
        item: GarmentItem
    ) {
        val color = item.primaryColorHex
        val accent = item.secondaryColorHex

        when (item.silhouette) {
            GarmentSilhouette.PLEATED_SKIRT -> {
                builder.addDoubleWalledLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(0.56f), rx = p.hipRx + 0.090f, rz = p.hipRz + 0.082f, pleatAmp = 0.013f, pleatFreq = 18, backScale = 1.12f),
                        RingProfile(y = p.y(0.74f), rx = p.hipRx + 0.046f, rz = p.hipRz + 0.042f, pleatAmp = 0.008f, pleatFreq = 18, backScale = p.gluteBackScale * 0.90f),
                        RingProfile(y = p.y(0.89f), rx = p.hipRx + 0.014f, rz = p.hipRz + 0.014f, pleatAmp = 0.003f, pleatFreq = 18, backScale = p.gluteBackScale),
                        RingProfile(y = p.y(0.96f), rx = p.waistRx + 0.012f, rz = p.waistRz + 0.012f, offsetZ = if (p.isMale) 0f else 0.005f)
                    ),
                    thickness = 0.007f,
                    segments = 42,
                    colorHex = color,
                    slotTag = 3f
                )
            }
            GarmentSilhouette.MIDI_SKIRT -> {
                builder.addDoubleWalledLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(0.30f), rx = p.hipRx + 0.108f, rz = p.hipRz + 0.094f, pleatAmp = 0.012f, pleatFreq = 10, backScale = 1.08f),
                        RingProfile(y = p.y(0.56f), rx = p.hipRx + 0.064f, rz = p.hipRz + 0.056f, pleatAmp = 0.007f, pleatFreq = 10, backScale = p.gluteBackScale * 0.88f),
                        RingProfile(y = p.y(0.85f), rx = p.hipRx + 0.015f, rz = p.hipRz + 0.015f, backScale = p.gluteBackScale),
                        RingProfile(y = p.y(0.96f), rx = p.waistRx + 0.012f, rz = p.waistRz + 0.012f, offsetZ = if (p.isMale) 0f else 0.005f)
                    ),
                    thickness = 0.007f,
                    segments = 38,
                    colorHex = color,
                    slotTag = 3f
                )
            }
            GarmentSilhouette.TAILORED_SHORTS -> {
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(0.79f), rx = p.hipRx + 0.012f, rz = p.hipRz + 0.012f, backScale = p.gluteBackScale),
                        RingProfile(y = p.y(0.89f), rx = p.hipRx + 0.013f, rz = p.hipRz + 0.013f, backScale = p.gluteBackScale),
                        RingProfile(y = p.y(0.955f), rx = lerp(p.hipRx, p.waistRx, 0.55f) + 0.012f, rz = lerp(p.hipRz, p.waistRz, 0.55f) + 0.012f)
                    ),
                    segments = 28,
                    colorHex = color,
                    slotTag = 3f
                )
                for (side in listOf(-1f, 1f)) {
                    builder.addLoftedProfile(
                        rings = listOf(
                            RingProfile(y = p.y(0.56f), rx = p.thighRx + 0.018f, rz = p.thighRz + 0.018f, offsetX = legCenterX(p, side, 0.56f), offsetZ = legCenterZ(0.56f)),
                            RingProfile(y = p.y(0.70f), rx = p.thighRx + 0.016f, rz = p.thighRz + 0.016f, offsetX = legCenterX(p, side, 0.70f), offsetZ = legCenterZ(0.70f)),
                            RingProfile(y = p.y(0.86f), rx = p.thighRx + 0.014f, rz = p.thighRz + 0.014f, offsetX = legCenterX(p, side, 0.86f), offsetZ = legCenterZ(0.86f))
                        ),
                        segments = 20,
                        colorHex = color,
                        slotTag = 3f
                    )
                }
            }
            else -> {
                val isWide = item.silhouette == GarmentSilhouette.TROUSERS
                val isJogger = item.silhouette == GarmentSilhouette.JOGGERS
                val legEase = if (isWide) 0.020f else 0.012f

                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(0.785f), rx = p.hipRx + 0.010f, rz = p.hipRz + 0.010f, backScale = p.gluteBackScale),
                        RingProfile(y = p.y(0.880f), rx = p.hipRx + 0.012f, rz = p.hipRz + 0.012f, backScale = p.gluteBackScale),
                        RingProfile(y = p.y(0.955f), rx = lerp(p.hipRx, p.waistRx, 0.55f) + 0.011f, rz = lerp(p.hipRz, p.waistRz, 0.55f) + 0.011f)
                    ),
                    segments = 28,
                    colorHex = color,
                    slotTag = 3f
                )

                for (side in listOf(-1f, 1f)) {
                    val ankleRx = when {
                        isWide -> p.calfRx + 0.012f
                        isJogger -> p.ankleRx + 0.008f
                        else -> p.calfRx + 0.003f
                    }
                    val calfRx = if (isWide) p.calfRx + 0.018f else p.calfRx + 0.008f
                    val kneeRx = if (isWide) p.thighRx + 0.006f else p.kneeRx + 0.014f

                    builder.addLoftedProfile(
                        rings = listOf(
                            RingProfile(y = p.y(0.115f), rx = ankleRx, rz = ankleRx + 0.002f, offsetX = legCenterX(p, side, 0.115f), offsetZ = legCenterZ(0.115f)),
                            RingProfile(y = p.y(0.28f), rx = calfRx, rz = calfRx + 0.002f, offsetX = legCenterX(p, side, 0.28f), offsetZ = legCenterZ(0.28f), backScale = if (isWide) 1.06f else 1.12f),
                            RingProfile(y = p.y(0.48f), rx = kneeRx, rz = kneeRx + 0.002f, offsetX = legCenterX(p, side, 0.48f), offsetZ = legCenterZ(0.48f)),
                            RingProfile(y = p.y(0.68f), rx = p.thighRx + legEase, rz = p.thighRz + legEase, offsetX = legCenterX(p, side, 0.68f), offsetZ = legCenterZ(0.68f)),
                            RingProfile(y = p.y(0.86f), rx = p.thighRx + legEase, rz = p.thighRz + legEase, offsetX = legCenterX(p, side, 0.86f), offsetZ = legCenterZ(0.86f))
                        ),
                        segments = 22,
                        colorHex = color,
                        slotTag = 3f
                    )
                    if (item.silhouette == GarmentSilhouette.STRAIGHT_JEANS || isJogger) {
                        val cuffX = legCenterX(p, side, 0.115f)
                        val cuffZ = legCenterZ(0.115f)
                        builder.addLoftedProfile(
                            rings = listOf(
                                RingProfile(y = p.y(0.098f), rx = ankleRx + 0.002f, rz = ankleRx + 0.004f, offsetX = cuffX, offsetZ = cuffZ),
                                RingProfile(y = p.y(0.128f), rx = ankleRx + 0.003f, rz = ankleRx + 0.005f, offsetX = cuffX, offsetZ = cuffZ)
                            ),
                            segments = 20,
                            colorHex = accent,
                            slotTag = 3f
                        )
                    }
                }
            }
        }
    }

    private fun buildFootwear(builder: MeshBuilder, p: Proportions, item: GarmentItem) {
        val upper = item.primaryColorHex
        val sole = item.secondaryColorHex
        val w = p.footWidthScale
        val l = p.footLengthScale
        val h = p.heightScale

        for (side in listOf(-1f, 1f)) {
            val fx = legCenterX(p, side, 0.04f)
            val archShift = -side * 0.004f
            val toeOut = side * p.toeOutDeg

            when (item.silhouette) {
                GarmentSilhouette.HEELS -> {
                    builder.addSculptedShoeLast(
                        centerX = fx,
                        stations = listOf(
                            ShoeStation(z = -0.048f * l, halfWidth = 0.022f * w, ySoleBottom = 0.045f * h, ySoleTop = 0.053f * h, yUpperTop = 0.082f * h),
                            ShoeStation(z = -0.024f * l, halfWidth = 0.029f * w, ySoleBottom = 0.036f * h, ySoleTop = 0.044f * h, yUpperTop = 0.072f * h),
                            ShoeStation(z = 0.006f * l, halfWidth = 0.025f * w, ySoleBottom = 0.022f * h, ySoleTop = 0.030f * h, yUpperTop = 0.050f * h, xOffset = archShift),
                            ShoeStation(z = 0.042f * l, halfWidth = 0.036f * w, ySoleBottom = 0.002f, ySoleTop = 0.011f, yUpperTop = 0.044f * h),
                            ShoeStation(z = 0.078f * l, halfWidth = 0.038f * w, ySoleBottom = 0.001f, ySoleTop = 0.010f, yUpperTop = 0.042f * h),
                            ShoeStation(z = 0.110f * l, halfWidth = 0.026f * w, ySoleBottom = 0.005f, ySoleTop = 0.013f, yUpperTop = 0.030f * h),
                            ShoeStation(z = 0.128f * l, halfWidth = 0.012f * w, ySoleBottom = 0.009f, ySoleTop = 0.016f, yUpperTop = 0.024f * h)
                        ),
                        upperColorHex = upper,
                        soleColorHex = sole,
                        slotTag = 4f,
                        radialSegments = 18,
                        toeOutDeg = toeOut
                    )
                    builder.addLoftedProfile(
                        rings = listOf(
                            RingProfile(y = 0.000f, rx = 0.008f, rz = 0.009f, offsetX = fx, offsetZ = -0.038f * l),
                            RingProfile(y = 0.025f * h, rx = 0.010f, rz = 0.012f, offsetX = fx, offsetZ = -0.036f * l),
                            RingProfile(y = 0.048f * h, rx = 0.016f, rz = 0.018f, offsetX = fx, offsetZ = -0.034f * l)
                        ),
                        segments = 14,
                        colorHex = sole,
                        slotTag = 4f
                    )
                }

                GarmentSilhouette.CHELSEA_BOOTS -> {
                    builder.addSculptedShoeLast(
                        centerX = fx,
                        stations = listOf(
                            ShoeStation(z = -0.056f * l, halfWidth = 0.026f * w, ySoleBottom = 0.000f, ySoleTop = 0.024f, yUpperTop = 0.088f * h),
                            ShoeStation(z = -0.030f * l, halfWidth = 0.038f * w, ySoleBottom = 0.000f, ySoleTop = 0.024f, yUpperTop = 0.092f * h),
                            ShoeStation(z = 0.002f * l, halfWidth = 0.034f * w, ySoleBottom = 0.004f, ySoleTop = 0.020f, yUpperTop = 0.088f * h, xOffset = archShift),
                            ShoeStation(z = 0.042f * l, halfWidth = 0.041f * w, ySoleBottom = 0.000f, ySoleTop = 0.018f, yUpperTop = 0.076f * h),
                            ShoeStation(z = 0.082f * l, halfWidth = 0.042f * w, ySoleBottom = 0.001f, ySoleTop = 0.018f, yUpperTop = 0.058f * h),
                            ShoeStation(z = 0.112f * l, halfWidth = 0.030f * w, ySoleBottom = 0.006f, ySoleTop = 0.020f, yUpperTop = 0.042f * h),
                            ShoeStation(z = 0.128f * l, halfWidth = 0.016f * w, ySoleBottom = 0.011f, ySoleTop = 0.023f, yUpperTop = 0.033f * h)
                        ),
                        upperColorHex = upper,
                        soleColorHex = sole,
                        slotTag = 4f,
                        radialSegments = 18,
                        toeOutDeg = toeOut
                    )
                    builder.addLoftedProfile(
                        rings = listOf(
                            RingProfile(y = p.y(0.055f), rx = 0.040f * w, rz = 0.046f * l, offsetX = fx, offsetZ = -0.004f),
                            RingProfile(y = p.y(0.120f), rx = p.ankleRx + 0.008f, rz = p.ankleRx + 0.012f, offsetX = fx, offsetZ = -0.004f),
                            RingProfile(y = p.y(0.175f), rx = p.ankleRx + 0.010f, rz = p.ankleRx + 0.014f, offsetX = fx, offsetZ = -0.004f)
                        ),
                        segments = 22,
                        colorHex = upper,
                        slotTag = 4f
                    )
                }

                GarmentSilhouette.LOAFERS -> {
                    builder.addSculptedShoeLast(
                        centerX = fx,
                        stations = listOf(
                            ShoeStation(z = -0.054f * l, halfWidth = 0.024f * w, ySoleBottom = 0.000f, ySoleTop = 0.018f, yUpperTop = 0.066f * h),
                            ShoeStation(z = -0.028f * l, halfWidth = 0.036f * w, ySoleBottom = 0.000f, ySoleTop = 0.018f, yUpperTop = 0.064f * h),
                            ShoeStation(z = 0.002f * l, halfWidth = 0.031f * w, ySoleBottom = 0.003f, ySoleTop = 0.015f, yUpperTop = 0.058f * h, xOffset = archShift),
                            ShoeStation(z = 0.038f * l, halfWidth = 0.040f * w, ySoleBottom = 0.000f, ySoleTop = 0.013f, yUpperTop = 0.056f * h),
                            ShoeStation(z = 0.076f * l, halfWidth = 0.041f * w, ySoleBottom = 0.001f, ySoleTop = 0.013f, yUpperTop = 0.046f * h),
                            ShoeStation(z = 0.106f * l, halfWidth = 0.029f * w, ySoleBottom = 0.005f, ySoleTop = 0.015f, yUpperTop = 0.034f * h),
                            ShoeStation(z = 0.122f * l, halfWidth = 0.016f * w, ySoleBottom = 0.009f, ySoleTop = 0.018f, yUpperTop = 0.027f * h)
                        ),
                        upperColorHex = upper,
                        soleColorHex = sole,
                        slotTag = 4f,
                        radialSegments = 18,
                        toeOutDeg = toeOut
                    )
                    builder.addTubeAlongPoints(
                        centers = listOf(
                            floatArrayOf(fx - 0.036f * w, 0.040f * h, 0.042f * l, 0.005f, 0.012f),
                            floatArrayOf(fx, 0.058f * h, 0.046f * l, 0.006f, 0.013f),
                            floatArrayOf(fx + 0.036f * w, 0.040f * h, 0.042f * l, 0.005f, 0.012f)
                        ),
                        segments = 10,
                        colorHex = sole,
                        slotTag = 4f
                    )
                }

                GarmentSilhouette.CHUNKY_SNEAKERS -> {
                    builder.addSculptedShoeLast(
                        centerX = fx,
                        stations = listOf(
                            ShoeStation(z = -0.062f * l, halfWidth = 0.032f * w, ySoleBottom = 0.000f, ySoleTop = 0.034f, yUpperTop = 0.088f * h),
                            ShoeStation(z = -0.032f * l, halfWidth = 0.044f * w, ySoleBottom = 0.000f, ySoleTop = 0.033f, yUpperTop = 0.086f * h),
                            ShoeStation(z = 0.004f * l, halfWidth = 0.039f * w, ySoleBottom = 0.003f, ySoleTop = 0.028f, yUpperTop = 0.082f * h, xOffset = archShift),
                            ShoeStation(z = 0.044f * l, halfWidth = 0.047f * w, ySoleBottom = 0.000f, ySoleTop = 0.026f, yUpperTop = 0.072f * h),
                            ShoeStation(z = 0.084f * l, halfWidth = 0.046f * w, ySoleBottom = 0.002f, ySoleTop = 0.026f, yUpperTop = 0.056f * h),
                            ShoeStation(z = 0.112f * l, halfWidth = 0.035f * w, ySoleBottom = 0.008f, ySoleTop = 0.028f, yUpperTop = 0.044f * h),
                            ShoeStation(z = 0.128f * l, halfWidth = 0.021f * w, ySoleBottom = 0.014f, ySoleTop = 0.030f, yUpperTop = 0.037f * h)
                        ),
                        upperColorHex = upper,
                        soleColorHex = sole,
                        slotTag = 4f,
                        radialSegments = 18,
                        toeOutDeg = toeOut
                    )
                    builder.addEllipsoid(fx, 0.082f * h, 0.022f * l, 0.025f * w, 0.016f, 0.022f * l, sole, 4f)
                    for (lz in listOf(0.036f, 0.054f, 0.072f)) {
                        builder.addTubeAlongPoints(
                            centers = listOf(
                                floatArrayOf(fx - 0.019f * w, (0.068f - (lz - 0.036f) * 0.25f) * h, lz * l, 0.003f, 0.003f),
                                floatArrayOf(fx + 0.019f * w, (0.068f - (lz - 0.036f) * 0.25f) * h, lz * l, 0.003f, 0.003f)
                            ),
                            segments = 8,
                            colorHex = sole,
                            slotTag = 4f
                        )
                    }
                }

                else -> {
                    builder.addSculptedShoeLast(
                        centerX = fx,
                        stations = listOf(
                            ShoeStation(z = -0.056f * l, halfWidth = 0.028f * w, ySoleBottom = 0.000f, ySoleTop = 0.022f, yUpperTop = 0.076f * h),
                            ShoeStation(z = -0.028f * l, halfWidth = 0.040f * w, ySoleBottom = 0.000f, ySoleTop = 0.022f, yUpperTop = 0.075f * h),
                            ShoeStation(z = 0.004f * l, halfWidth = 0.036f * w, ySoleBottom = 0.000f, ySoleTop = 0.020f, yUpperTop = 0.072f * h, xOffset = archShift),
                            ShoeStation(z = 0.044f * l, halfWidth = 0.043f * w, ySoleBottom = 0.000f, ySoleTop = 0.019f, yUpperTop = 0.062f * h),
                            ShoeStation(z = 0.082f * l, halfWidth = 0.042f * w, ySoleBottom = 0.001f, ySoleTop = 0.019f, yUpperTop = 0.048f * h),
                            ShoeStation(z = 0.108f * l, halfWidth = 0.032f * w, ySoleBottom = 0.005f, ySoleTop = 0.021f, yUpperTop = 0.038f * h),
                            ShoeStation(z = 0.124f * l, halfWidth = 0.018f * w, ySoleBottom = 0.010f, ySoleTop = 0.023f, yUpperTop = 0.031f * h)
                        ),
                        upperColorHex = upper,
                        soleColorHex = sole,
                        slotTag = 4f,
                        radialSegments = 18,
                        toeOutDeg = toeOut
                    )
                    for (lz in listOf(0.034f, 0.050f, 0.066f)) {
                        builder.addTubeAlongPoints(
                            centers = listOf(
                                floatArrayOf(fx - 0.017f * w, (0.064f - (lz - 0.034f) * 0.25f) * h, lz * l, 0.0025f, 0.0025f),
                                floatArrayOf(fx + 0.017f * w, (0.064f - (lz - 0.034f) * 0.25f) * h, lz * l, 0.0025f, 0.0025f)
                            ),
                            segments = 8,
                            colorHex = sole,
                            slotTag = 4f
                        )
                    }
                }
            }
        }
    }

    private fun buildAccessory(
        builder: MeshBuilder,
        p: Proportions,
        item: GarmentItem
    ) {
        val color = item.primaryColorHex
        val accent = item.secondaryColorHex
        val w = p.headWidthScale

        when (item.silhouette) {
            GarmentSilhouette.BASEBALL_CAP -> {
                builder.addEllipsoid(
                    cx = 0f, cy = p.y(1.675f), cz = 0.005f,
                    rx = 0.087f * w, ry = 0.068f, rz = 0.097f,
                    colorHex = color,
                    slotTag = 5f
                )
                builder.addBeveledBox(
                    cx = 0f, cy = p.y(1.654f), cz = 0.112f,
                    hx = 0.072f * w, hy = 0.007f, hz = 0.050f,
                    colorHex = color,
                    slotTag = 5f,
                    roundness = 0.72f
                )
                builder.addEllipsoid(0f, p.y(1.744f), 0.005f, 0.010f, 0.006f, 0.010f, accent, 5f)
            }
            GarmentSilhouette.SUNGLASSES -> {
                builder.addBeveledBox(-0.031f * w, p.y(1.640f), 0.104f, 0.024f * w, 0.016f, 0.005f, color, 5f, 0.65f)
                builder.addBeveledBox(0.031f * w, p.y(1.640f), 0.104f, 0.024f * w, 0.016f, 0.005f, color, 5f, 0.65f)
                builder.addBeveledBox(-0.031f * w, p.y(1.640f), 0.106f, 0.020f * w, 0.012f, 0.004f, accent, 5f, 0.70f)
                builder.addBeveledBox(0.031f * w, p.y(1.640f), 0.106f, 0.020f * w, 0.012f, 0.004f, accent, 5f, 0.70f)
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(-0.012f * w, p.y(1.645f), 0.105f, 0.003f, 0.003f),
                        floatArrayOf(0.012f * w, p.y(1.645f), 0.105f, 0.003f, 0.003f)
                    ),
                    segments = 8,
                    colorHex = color,
                    slotTag = 5f
                )
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(-0.055f * w, p.y(1.644f), 0.102f, 0.003f, 0.003f),
                        floatArrayOf(-0.075f * w, p.y(1.642f), 0.010f, 0.003f, 0.003f)
                    ),
                    segments = 8,
                    colorHex = color,
                    slotTag = 5f
                )
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(0.055f * w, p.y(1.644f), 0.102f, 0.003f, 0.003f),
                        floatArrayOf(0.075f * w, p.y(1.642f), 0.010f, 0.003f, 0.003f)
                    ),
                    segments = 8,
                    colorHex = color,
                    slotTag = 5f
                )
            }
            GarmentSilhouette.LEATHER_BELT -> {
                val beltRx = lerp(p.hipRx, p.waistRx, 0.50f) + 0.018f
                val beltRz = lerp(p.hipRz, p.waistRz, 0.50f) + 0.018f
                builder.addLoftedProfile(
                    rings = listOf(
                        RingProfile(y = p.y(0.922f), rx = beltRx, rz = beltRz, backScale = p.gluteBackScale * 0.85f),
                        RingProfile(y = p.y(0.954f), rx = beltRx, rz = beltRz, backScale = p.gluteBackScale * 0.85f)
                    ),
                    segments = 30,
                    colorHex = color,
                    slotTag = 5f
                )
                builder.addBeveledBox(0f, p.y(0.938f), beltRz + 0.004f, 0.022f, 0.019f, 0.006f, accent, 5f, 0.50f)
            }
            GarmentSilhouette.CROSSBODY_BAG -> {
                val chestFront = p.chestRz * p.chestFrontScale + p.chestContour + 0.040f
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(-p.neckBaseRx - 0.025f, p.y(1.41f), 0.038f, 0.011f, 0.005f),
                        floatArrayOf(-0.01f, p.y(1.24f), chestFront, 0.011f, 0.005f),
                        floatArrayOf(p.waistRx * 0.85f, p.y(1.04f), p.waistRz + 0.044f, 0.011f, 0.005f),
                        floatArrayOf(p.hipRx + 0.052f, p.y(0.88f), 0.02f, 0.011f, 0.005f)
                    ),
                    segments = 12,
                    colorHex = color,
                    slotTag = 5f
                )
                builder.addBeveledBox(
                    cx = p.hipRx + 0.060f, cy = p.y(0.80f), cz = 0.02f,
                    hx = 0.030f, hy = 0.070f, hz = 0.090f,
                    colorHex = color,
                    slotTag = 5f,
                    roundness = 0.45f
                )
                builder.addBeveledBox(
                    cx = p.hipRx + 0.091f, cy = p.y(0.81f), cz = 0.02f,
                    hx = 0.005f, hy = 0.014f, hz = 0.016f,
                    colorHex = accent,
                    slotTag = 5f,
                    roundness = 0.55f
                )
            }
            GarmentSilhouette.TOTE_BAG -> {
                val wx = -(p.shoulderRx + (if (p.isMale) 0.062f else 0.040f) + p.armClearance)
                val tx = wx - 0.026f
                builder.addTubeAlongPoints(
                    centers = listOf(
                        floatArrayOf(tx - 0.015f, p.y(0.72f), -0.040f, 0.006f, 0.006f),
                        floatArrayOf(tx, p.y(0.82f), -0.012f, 0.006f, 0.006f),
                        floatArrayOf(tx, p.y(0.84f), 0.018f, 0.006f, 0.006f),
                        floatArrayOf(tx, p.y(0.82f), 0.048f, 0.006f, 0.006f),
                        floatArrayOf(tx - 0.015f, p.y(0.72f), 0.078f, 0.006f, 0.006f)
                    ),
                    segments = 10,
                    colorHex = accent,
                    slotTag = 5f
                )
                builder.addBeveledBox(
                    cx = tx - 0.015f, cy = p.y(0.62f), cz = 0.018f,
                    hx = 0.040f, hy = 0.110f, hz = 0.120f,
                    colorHex = color,
                    slotTag = 5f,
                    roundness = 0.38f
                )
                builder.addBeveledBox(
                    cx = tx - 0.015f, cy = p.y(0.722f), cz = 0.018f,
                    hx = 0.042f, hy = 0.012f, hz = 0.122f,
                    colorHex = accent,
                    slotTag = 5f,
                    roundness = 0.42f
                )
            }
            else -> {}
        }
    }

    private fun lerp(a: Float, b: Float, t: Float): Float {
        val ct = t.coerceIn(0f, 1f)
        return a + (b - a) * ct
    }
}
