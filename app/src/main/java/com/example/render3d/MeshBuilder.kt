package com.example.render3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

data class MeshData(
    val vertices: FloatArray, // stride = 12 floats: pos(3), normal(3), color(3), uv(2), slotId(1)
    val indices: ShortArray
)

data class RingProfile(
    val y: Float,
    val rx: Float,
    val rz: Float,
    val offsetX: Float = 0f,
    val offsetZ: Float = 0f,
    val vCoord: Float = 0f,
    val pleatAmp: Float = 0f,
    val pleatFreq: Int = 0,
    val frontScale: Float = 1f,
    val backScale: Float = 1f,
    val bustContour: Float = 0f,
    val noseCrest: Float = 0f,
    val squareness: Float = 0f
)

data class ShoeStation(
    val z: Float,
    val halfWidth: Float,
    val ySoleBottom: Float,
    val ySoleTop: Float,
    val yUpperTop: Float,
    val xOffset: Float = 0f
)

/**
 * Procedural 3D mesh builder with sculpted anatomical ring profiles,
 * exact finite-difference smooth grid normals, double-walled garment shells,
 * anatomical shoe lasts, sculpted hands, and per-part slot tagging.
 */
class MeshBuilder {
    private val verts = ArrayList<Float>(28_000)
    private val idx = ArrayList<Short>(40_000)

    companion object {
        const val FLOATS_PER_VERTEX = 12
    }

    fun build(): MeshData {
        val vArr = FloatArray(verts.size)
        for (i in verts.indices) vArr[i] = verts[i]
        val iArr = ShortArray(idx.size)
        for (i in idx.indices) iArr[i] = idx[i]
        return MeshData(vArr, iArr)
    }

    private fun pushVertex(
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float,
        u: Float, v: Float,
        slotTag: Float
    ): Short {
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
        val index = (verts.size / FLOATS_PER_VERTEX).toShort()
        verts.add(x); verts.add(y); verts.add(z)
        verts.add(nx / len); verts.add(ny / len); verts.add(nz / len)
        verts.add(r); verts.add(g); verts.add(b)
        verts.add(u); verts.add(v)
        verts.add(slotTag)
        return index
    }

    private fun evaluateRingPoint(ring: RingProfile, angle: Float): FloatArray {
        val ca = cos(angle)
        val sa = sin(angle)

        val exp = (1.0f - ring.squareness.coerceIn(0f, 0.55f) * 0.42f)
        val sx = sign(ca) * abs(ca).pow(exp)
        val szBase = sign(sa) * abs(sa).pow(exp)

        val pleat = if (ring.pleatFreq > 0 && ring.pleatAmp != 0f) {
            ring.pleatAmp * sin(ring.pleatFreq * angle)
        } else 0f

        val zScale = if (sa >= 0f) ring.frontScale else ring.backScale

        // Twin anatomical chest/bust shaping on front arc (+Z is around angle = PI/2)
        val bustDelta = if (ring.bustContour != 0f && sa > 0.05f) {
            val frontAngle = angle - (PI.toFloat() * 0.5f)
            // Twin Gaussian peaks at ±30° with subtle center sternum contour
            val leftPeak = exp(-((frontAngle - 0.52f) / 0.34f).pow(2))
            val rightPeak = exp(-((frontAngle + 0.52f) / 0.34f).pow(2))
            val bridge = 0.28f * exp(-(frontAngle / 0.24f).pow(2))
            ring.bustContour * (leftPeak + rightPeak + bridge)
        } else 0f

        // Sculpted nose bridge / brow ridge contour on front face centerline (angle = PI/2)
        val noseDelta = if (ring.noseCrest != 0f && sa > 0.3f) {
            val frontAngle = angle - (PI.toFloat() * 0.5f)
            ring.noseCrest * exp(-(frontAngle / 0.16f).pow(2))
        } else 0f

        val px = ring.offsetX + (ring.rx + pleat) * sx
        val pz = ring.offsetZ + (ring.rz * zScale + pleat) * szBase + bustDelta + noseDelta
        return floatArrayOf(px, ring.y, pz)
    }

    fun addLoftedProfile(
        rings: List<RingProfile>,
        segments: Int = 32,
        colorHex: Long,
        slotTag: Float,
        capBottom: Boolean = true,
        capTop: Boolean = true,
        startAngleDeg: Float = 0f,
        sweepAngleDeg: Float = 360f,
        invertNormals: Boolean = false
    ) {
        if (rings.size < 2) return
        val (r, g, b) = hexToRgb(colorHex)
        val startRad = Math.toRadians(startAngleDeg.toDouble()).toFloat()
        val sweepRad = Math.toRadians(sweepAngleDeg.toDouble()).toFloat()
        val isClosed = sweepAngleDeg >= 359.5f

        val ringStartIndices = IntArray(rings.size)
        val ringPoints = Array(rings.size) { Array(segments + 1) { FloatArray(3) } }

        for (ri in rings.indices) {
            val ring = rings[ri]
            for (si in 0..segments) {
                val frac = si.toFloat() / segments.toFloat()
                val angle = startRad + frac * sweepRad
                ringPoints[ri][si] = evaluateRingPoint(ring, angle)
            }
        }

        val nSign = if (invertNormals) -1f else 1f
        for (ri in rings.indices) {
            ringStartIndices[ri] = verts.size / FLOATS_PER_VERTEX
            val ring = rings[ri]
            for (si in 0..segments) {
                val frac = si.toFloat() / segments.toFloat()
                val p = ringPoints[ri][si]

                // Exact grid tangent vectors for smooth shading across sculpted features
                val siPrev = when {
                    si > 0 -> si - 1
                    isClosed -> segments - 1
                    else -> 0
                }
                val siNext = when {
                    si < segments -> si + 1
                    isClosed -> 1
                    else -> segments
                }
                val pU0 = ringPoints[ri][siPrev]
                val pU1 = ringPoints[ri][siNext]
                val ux = pU1[0] - pU0[0]
                val uy = pU1[1] - pU0[1]
                val uz = pU1[2] - pU0[2]

                val riPrev = (ri - 1).coerceAtLeast(0)
                val riNext = (ri + 1).coerceAtMost(rings.lastIndex)
                val pV0 = ringPoints[riPrev][si]
                val pV1 = ringPoints[riNext][si]
                val vx = pV1[0] - pV0[0]
                val vy = pV1[1] - pV0[1]
                val vz = pV1[2] - pV0[2]

                // dP/dv x dP/du points outward
                var nx = (vy * uz - vz * uy) * nSign
                var ny = (vz * ux - vx * uz) * nSign
                var nz = (vx * uy - vy * ux) * nSign

                val nLen = sqrt(nx * nx + ny * ny + nz * nz)
                if (nLen < 1e-5f) {
                    val angle = startRad + frac * sweepRad
                    nx = cos(angle) * nSign
                    ny = 0f
                    nz = sin(angle) * nSign
                }

                pushVertex(
                    p[0], p[1], p[2],
                    nx, ny, nz,
                    r, g, b,
                    frac, ring.vCoord,
                    slotTag
                )
            }
        }

        for (ri in 0 until rings.lastIndex) {
            val row0 = ringStartIndices[ri]
            val row1 = ringStartIndices[ri + 1]
            for (si in 0 until segments) {
                val a = (row0 + si).toShort()
                val b0 = (row0 + si + 1).toShort()
                val c = (row1 + si).toShort()
                val d = (row1 + si + 1).toShort()
                if (!invertNormals) {
                    idx.add(a); idx.add(c); idx.add(b0)
                    idx.add(b0); idx.add(c); idx.add(d)
                } else {
                    idx.add(a); idx.add(b0); idx.add(c)
                    idx.add(b0); idx.add(d); idx.add(c)
                }
            }
        }

        if (capBottom && isClosed && !invertNormals) {
            val first = rings.first()
            val centerIdx = pushVertex(
                first.offsetX, first.y, first.offsetZ,
                0f, -1f, 0f, r, g, b, 0.5f, 0f, slotTag
            )
            val rimStart = verts.size / FLOATS_PER_VERTEX
            for (si in 0..segments) {
                val p = ringPoints[0][si]
                pushVertex(p[0], p[1], p[2], 0f, -1f, 0f, r, g, b, 0.5f, 0f, slotTag)
            }
            for (si in 0 until segments) {
                idx.add(centerIdx)
                idx.add((rimStart + si).toShort())
                idx.add((rimStart + si + 1).toShort())
            }
        }

        if (capTop && isClosed && !invertNormals) {
            val last = rings.last()
            val centerIdx = pushVertex(
                last.offsetX, last.y, last.offsetZ,
                0f, 1f, 0f, r, g, b, 0.5f, 1f, slotTag
            )
            val rimStart = verts.size / FLOATS_PER_VERTEX
            for (si in 0..segments) {
                val p = ringPoints[rings.lastIndex][si]
                pushVertex(p[0], p[1], p[2], 0f, 1f, 0f, r, g, b, 0.5f, 1f, slotTag)
            }
            for (si in 0 until segments) {
                idx.add(centerIdx)
                idx.add((rimStart + si + 1).toShort())
                idx.add((rimStart + si).toShort())
            }
        }
    }

    /**
     * Builds a watertight solid garment shell with outer fabric, inner lining,
     * hem rim, collar rim, and front-opening vertical edges so open jackets and skirts
     * never show see-through backfaces from any 360-degree angle.
     */
    fun addDoubleWalledLoftedProfile(
        rings: List<RingProfile>,
        thickness: Float = 0.008f,
        segments: Int = 34,
        colorHex: Long,
        liningColorHex: Long = shadeColor(colorHex, 0.78f),
        slotTag: Float,
        startAngleDeg: Float = 0f,
        sweepAngleDeg: Float = 360f
    ) {
        if (rings.size < 2) return
        val innerRings = rings.map {
            it.copy(
                rx = (it.rx - thickness).coerceAtLeast(0.01f),
                rz = (it.rz - thickness).coerceAtLeast(0.01f),
                bustContour = (it.bustContour - thickness * 0.4f).coerceAtLeast(0f)
            )
        }

        addLoftedProfile(
            rings = rings,
            segments = segments,
            colorHex = colorHex,
            slotTag = slotTag,
            capBottom = false,
            capTop = false,
            startAngleDeg = startAngleDeg,
            sweepAngleDeg = sweepAngleDeg,
            invertNormals = false
        )
        addLoftedProfile(
            rings = innerRings,
            segments = segments,
            colorHex = liningColorHex,
            slotTag = slotTag,
            capBottom = false,
            capTop = false,
            startAngleDeg = startAngleDeg,
            sweepAngleDeg = sweepAngleDeg,
            invertNormals = true
        )

        val startRad = Math.toRadians(startAngleDeg.toDouble()).toFloat()
        val sweepRad = Math.toRadians(sweepAngleDeg.toDouble()).toFloat()
        val isClosed = sweepAngleDeg >= 359.5f

        addEdgeRibbon(
            outerRing = rings.first(),
            innerRing = innerRings.first(),
            segments = segments,
            startRad = startRad,
            sweepRad = sweepRad,
            normalY = -1f,
            colorHex = colorHex,
            slotTag = slotTag,
            flipWinding = true,
            pointFn = ::evaluateRingPoint
        )

        addEdgeRibbon(
            outerRing = rings.last(),
            innerRing = innerRings.last(),
            segments = segments,
            startRad = startRad,
            sweepRad = sweepRad,
            normalY = 1f,
            colorHex = colorHex,
            slotTag = slotTag,
            flipWinding = false,
            pointFn = ::evaluateRingPoint
        )

        if (!isClosed) {
            val (r, g, b) = hexToRgb(colorHex)
            val edgeAngles = listOf(startRad to false, (startRad + sweepRad) to true)
            for ((ang, reverse) in edgeAngles) {
                val nx = -sin(ang) * if (reverse) -1f else 1f
                val nz = cos(ang) * if (reverse) -1f else 1f
                val base = verts.size / FLOATS_PER_VERTEX
                for (ri in rings.indices) {
                    val po = evaluateRingPoint(rings[ri], ang)
                    val pi = evaluateRingPoint(innerRings[ri], ang)
                    pushVertex(po[0], po[1], po[2], nx, 0f, nz, r, g, b, 0f, rings[ri].vCoord, slotTag)
                    pushVertex(pi[0], pi[1], pi[2], nx, 0f, nz, r, g, b, 1f, rings[ri].vCoord, slotTag)
                }
                for (ri in 0 until rings.lastIndex) {
                    val a = (base + ri * 2).toShort()
                    val b0 = (base + ri * 2 + 1).toShort()
                    val c = (base + (ri + 1) * 2).toShort()
                    val d = (base + (ri + 1) * 2 + 1).toShort()
                    if (!reverse) {
                        idx.add(a); idx.add(b0); idx.add(c)
                        idx.add(b0); idx.add(d); idx.add(c)
                    } else {
                        idx.add(a); idx.add(c); idx.add(b0)
                        idx.add(b0); idx.add(c); idx.add(d)
                    }
                }
            }
        }
    }

    private fun addEdgeRibbon(
        outerRing: RingProfile,
        innerRing: RingProfile,
        segments: Int,
        startRad: Float,
        sweepRad: Float,
        normalY: Float,
        colorHex: Long,
        slotTag: Float,
        flipWinding: Boolean,
        pointFn: (RingProfile, Float) -> FloatArray
    ) {
        val (r, g, b) = hexToRgb(colorHex)
        val base = verts.size / FLOATS_PER_VERTEX
        for (si in 0..segments) {
            val frac = si.toFloat() / segments.toFloat()
            val ang = startRad + frac * sweepRad
            val po = pointFn(outerRing, ang)
            val pi = pointFn(innerRing, ang)
            pushVertex(po[0], po[1], po[2], 0f, normalY, 0f, r, g, b, frac, 0f, slotTag)
            pushVertex(pi[0], pi[1], pi[2], 0f, normalY, 0f, r, g, b, frac, 1f, slotTag)
        }
        for (si in 0 until segments) {
            val a = (base + si * 2).toShort()
            val b0 = (base + si * 2 + 1).toShort()
            val c = (base + (si + 1) * 2).toShort()
            val d = (base + (si + 1) * 2 + 1).toShort()
            if (!flipWinding) {
                idx.add(a); idx.add(c); idx.add(b0)
                idx.add(b0); idx.add(c); idx.add(d)
            } else {
                idx.add(a); idx.add(b0); idx.add(c)
                idx.add(b0); idx.add(d); idx.add(c)
            }
        }
    }

    /**
     * Sculpted anatomical atelier hand: wrist -> widening palm -> thumb contour -> tapered fingers blade.
     */
    fun addSculptedHand(
        wristX: Float,
        wristY: Float,
        wristZ: Float,
        side: Float, // -1f left, +1f right
        scale: Float,
        colorHex: Long,
        slotTag: Float
    ) {
        // Palm & fingers sculpted along gentle inward/forward hang
        val s = scale
        val palmRings = listOf(
            RingProfile(y = wristY + 0.004f, rx = 0.017f * s, rz = 0.022f * s, offsetX = wristX, offsetZ = wristZ),
            RingProfile(y = wristY - 0.024f * s, rx = 0.015f * s, rz = 0.031f * s, offsetX = wristX - side * 0.002f, offsetZ = wristZ + 0.004f),
            RingProfile(y = wristY - 0.055f * s, rx = 0.013f * s, rz = 0.033f * s, offsetX = wristX - side * 0.004f, offsetZ = wristZ + 0.007f),
            RingProfile(y = wristY - 0.095f * s, rx = 0.010f * s, rz = 0.026f * s, offsetX = wristX - side * 0.007f, offsetZ = wristZ + 0.010f),
            RingProfile(y = wristY - 0.125f * s, rx = 0.006f * s, rz = 0.014f * s, offsetX = wristX - side * 0.009f, offsetZ = wristZ + 0.012f)
        )
        addLoftedProfile(
            rings = palmRings,
            segments = 16,
            colorHex = colorHex,
            slotTag = slotTag
        )
        // Sculpted thumb angled slightly forward & inward
        addTubeAlongPoints(
            centers = listOf(
                floatArrayOf(wristX - side * 0.002f, wristY - 0.018f * s, wristZ + 0.018f * s, 0.009f * s, 0.009f * s),
                floatArrayOf(wristX - side * 0.006f, wristY - 0.044f * s, wristZ + 0.036f * s, 0.0075f * s, 0.0075f * s),
                floatArrayOf(wristX - side * 0.008f, wristY - 0.068f * s, wristZ + 0.042f * s, 0.0055f * s, 0.0055f * s)
            ),
            segments = 10,
            colorHex = colorHex,
            slotTag = slotTag
        )
    }

    /**
     * Builds an organic anatomical 3D shoe last (outsole + upper) along the Z axis
     * using smooth elliptical cross-sections, natural arch curvature, and upturned toe spring.
     */
    fun addSculptedShoeLast(
        centerX: Float,
        stations: List<ShoeStation>,
        upperColorHex: Long,
        soleColorHex: Long,
        slotTag: Float,
        radialSegments: Int = 20,
        toeOutDeg: Float = 0f
    ) {
        if (stations.size < 3) return
        // 1. Outsole mesh (from ySoleBottom to ySoleTop)
        addFootLastLayer(
            centerX = centerX,
            stations = stations,
            yBottomFn = { it.ySoleBottom },
            yTopFn = { it.ySoleTop },
            widthScale = 1.04f,
            colorHex = soleColorHex,
            slotTag = slotTag,
            radialSegments = radialSegments,
            flattenBottom = true,
            toeOutDeg = toeOutDeg
        )
        // 2. Upper mesh (from ySoleTop to yUpperTop, slightly inset)
        addFootLastLayer(
            centerX = centerX,
            stations = stations,
            yBottomFn = { it.ySoleTop - 0.002f },
            yTopFn = { it.yUpperTop },
            widthScale = 0.96f,
            colorHex = upperColorHex,
            slotTag = slotTag,
            radialSegments = radialSegments,
            flattenBottom = false,
            toeOutDeg = toeOutDeg
        )
    }

    private fun addFootLastLayer(
        centerX: Float,
        stations: List<ShoeStation>,
        yBottomFn: (ShoeStation) -> Float,
        yTopFn: (ShoeStation) -> Float,
        widthScale: Float,
        colorHex: Long,
        slotTag: Float,
        radialSegments: Int,
        flattenBottom: Boolean,
        toeOutDeg: Float
    ) {
        val (r, g, b) = hexToRgb(colorHex)
        val ringStarts = IntArray(stations.size)
        val rad = Math.toRadians(toeOutDeg.toDouble()).toFloat()
        val cr = cos(rad)
        val sr = sin(rad)

        for (si in stations.indices) {
            val st = stations[si]
            val yb = yBottomFn(st)
            val yt = yTopFn(st).coerceAtLeast(yb + 0.003f)
            val ym = (yb + yt) * 0.5f
            val ry = (yt - yb) * 0.5f
            val rx = (st.halfWidth * widthScale).coerceAtLeast(0.005f)
            val v = si.toFloat() / (stations.size - 1)
            ringStarts[si] = verts.size / FLOATS_PER_VERTEX

            for (ri in 0..radialSegments) {
                val u = ri.toFloat() / radialSegments
                val angle = u * 2f * PI.toFloat()
                val ca = cos(angle)
                val sa = sin(angle)

                val lx = st.xOffset + rx * ca
                val lz = st.z
                val px = centerX + lx * cr + lz * sr
                val pz = -lx * sr + lz * cr

                var py = ym + ry * sa
                if (flattenBottom && sa < -0.25f) {
                    py = yb + ry * 0.14f * (1f + sa)
                }

                val lnx = ca / rx
                val lny = sa / ry
                val lnz = when {
                    si == 0 -> -0.65f
                    si == stations.lastIndex -> 0.75f
                    else -> 0f
                }
                val nx = lnx * cr + lnz * sr
                val nz = -lnx * sr + lnz * cr
                pushVertex(px, py, pz, nx, lny, nz, r, g, b, u, v, slotTag)
            }
        }

        for (si in 0 until stations.lastIndex) {
            val row0 = ringStarts[si]
            val row1 = ringStarts[si + 1]
            for (ri in 0 until radialSegments) {
                val a = (row0 + ri).toShort()
                val b0 = (row0 + ri + 1).toShort()
                val c = (row1 + ri).toShort()
                val d = (row1 + ri + 1).toShort()
                idx.add(a); idx.add(b0); idx.add(c)
                idx.add(b0); idx.add(d); idx.add(c)
            }
        }

        val first = stations.first()
        val firstY = (yBottomFn(first) + yTopFn(first)) * 0.5f
        val bx0 = centerX + first.xOffset * cr + first.z * sr
        val bz0 = -first.xOffset * sr + first.z * cr
        val backCenter = pushVertex(bx0, firstY, bz0 - 0.004f * cr, -sr, 0f, -cr, r, g, b, 0.5f, 0f, slotTag)
        val r0 = ringStarts[0]
        for (ri in 0 until radialSegments) {
            idx.add(backCenter); idx.add((r0 + ri + 1).toShort()); idx.add((r0 + ri).toShort())
        }

        val last = stations.last()
        val lastY = (yBottomFn(last) + yTopFn(last)) * 0.5f
        val fx0 = centerX + last.xOffset * cr + last.z * sr
        val fz0 = -last.xOffset * sr + last.z * cr
        val frontCenter = pushVertex(fx0, lastY, fz0 + 0.004f * cr, sr, 0f, cr, r, g, b, 0.5f, 1f, slotTag)
        val rLast = ringStarts.last()
        for (ri in 0 until radialSegments) {
            idx.add(frontCenter); idx.add((rLast + ri).toShort()); idx.add((rLast + ri + 1).toShort())
        }
    }

    /**
     * Smooth superellipsoid / beveled box so bags, straps, cap visors, and clasps
     * have soft realistic edges instead of sharp 90-degree cubes.
     */
    fun addBeveledBox(
        cx: Float, cy: Float, cz: Float,
        hx: Float, hy: Float, hz: Float,
        colorHex: Long,
        slotTag: Float,
        roundness: Float = 0.55f,
        rotYDeg: Float = 0f,
        rotZDeg: Float = 0f
    ) {
        val (r, g, b) = hexToRgb(colorHex)
        val stacks = 10
        val slices = 18
        val exp = roundness.coerceIn(0.25f, 1.0f)

        val ry = Math.toRadians(rotYDeg.toDouble()).toFloat()
        val rz = Math.toRadians(rotZDeg.toDouble()).toFloat()
        val cry = cos(ry); val sry = sin(ry)
        val crz = cos(rz); val srz = sin(rz)

        fun signedPow(v: Float, p: Float): Float = sign(v) * abs(v).pow(p)

        val base = verts.size / FLOATS_PER_VERTEX
        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = v * PI.toFloat()
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val sinTheta = sin(theta)
                val cosTheta = cos(theta)

                val lx = hx * signedPow(sinPhi * cosTheta, exp)
                val ly = hy * signedPow(cosPhi, exp)
                val lz = hz * signedPow(sinPhi * sinTheta, exp)

                val x1 = lx * crz - ly * srz
                val y1 = lx * srz + ly * crz
                val x2 = x1 * cry + lz * sry
                val z2 = -x1 * sry + lz * cry

                val nx0 = sinPhi * cosTheta / hx.coerceAtLeast(0.005f)
                val ny0 = cosPhi / hy.coerceAtLeast(0.005f)
                val nz0 = sinPhi * sinTheta / hz.coerceAtLeast(0.005f)
                val nx1 = nx0 * crz - ny0 * srz
                val ny1 = nx0 * srz + ny0 * crz
                val nx2 = nx1 * cry + nz0 * sry
                val nz2 = -nx1 * sry + nz0 * cry

                pushVertex(cx + x2, cy + y1, cz + z2, nx2, ny1, nz2, r, g, b, u, v, slotTag)
            }
        }

        val stride = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (base + i * stride + j).toShort()
                val b0 = (base + i * stride + j + 1).toShort()
                val c = (base + (i + 1) * stride + j).toShort()
                val d = (base + (i + 1) * stride + j + 1).toShort()
                idx.add(a); idx.add(b0); idx.add(c)
                idx.add(b0); idx.add(d); idx.add(c)
            }
        }
    }

    fun addEllipsoid(
        cx: Float, cy: Float, cz: Float,
        rx: Float, ry: Float, rz: Float,
        colorHex: Long,
        slotTag: Float,
        stacks: Int = 14,
        slices: Int = 22
    ) {
        val (r, g, b) = hexToRgb(colorHex)
        val base = verts.size / FLOATS_PER_VERTEX
        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = v * PI.toFloat()
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val sinTheta = sin(theta)
                val cosTheta = cos(theta)
                val x = cx + rx * sinPhi * cosTheta
                val y = cy + ry * cosPhi
                val z = cz + rz * sinPhi * sinTheta
                val nx = sinPhi * cosTheta / rx.coerceAtLeast(0.005f)
                val ny = cosPhi / ry.coerceAtLeast(0.005f)
                val nz = sinPhi * sinTheta / rz.coerceAtLeast(0.005f)
                pushVertex(x, y, z, nx, ny, nz, r, g, b, u, v, slotTag)
            }
        }
        val stride = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (base + i * stride + j).toShort()
                val b0 = (base + i * stride + j + 1).toShort()
                val c = (base + (i + 1) * stride + j).toShort()
                val d = (base + (i + 1) * stride + j + 1).toShort()
                idx.add(a); idx.add(b0); idx.add(c)
                idx.add(b0); idx.add(d); idx.add(c)
            }
        }
    }

    fun addTubeAlongPoints(
        centers: List<FloatArray>, // each: [x, y, z, rx, rz]
        segments: Int = 16,
        colorHex: Long,
        slotTag: Float,
        capStart: Boolean = true,
        capEnd: Boolean = true
    ) {
        if (centers.size < 2) return
        val (r, g, b) = hexToRgb(colorHex)
        val ringStarts = IntArray(centers.size)
        val ringPts = Array(centers.size) { Array(segments + 1) { FloatArray(3) } }

        for (i in centers.indices) {
            val c = centers[i]
            val cx = c[0]; val cy = c[1]; val cz = c[2]
            val rx = c[3]; val rz = c[4]

            val prev = centers[(i - 1).coerceAtLeast(0)]
            val next = centers[(i + 1).coerceAtMost(centers.lastIndex)]
            val tx = next[0] - prev[0]
            val ty = next[1] - prev[1]
            val tz = next[2] - prev[2]
            val tLen = sqrt(tx * tx + ty * ty + tz * tz).coerceAtLeast(1e-5f)
            val ux = tx / tLen; val uy = ty / tLen; val uz = tz / tLen

            var ax = 0f; var ay = 0f; var az = 1f
            if (abs(uz) > 0.9f) { ax = 1f; az = 0f }
            var n1x = uy * az - uz * ay
            var n1y = uz * ax - ux * az
            var n1z = ux * ay - uy * ax
            val n1Len = sqrt(n1x * n1x + n1y * n1y + n1z * n1z).coerceAtLeast(1e-5f)
            n1x /= n1Len; n1y /= n1Len; n1z /= n1Len
            val n2x = uy * n1z - uz * n1y
            val n2y = uz * n1x - ux * n1z
            val n2z = ux * n1y - uy * n1x

            for (s in 0..segments) {
                val u = s.toFloat() / segments
                val angle = u * 2f * PI.toFloat()
                val ca = cos(angle); val sa = sin(angle)
                val ox = n1x * ca * rx + n2x * sa * rz
                val oy = n1y * ca * rx + n2y * sa * rz
                val oz = n1z * ca * rx + n2z * sa * rz
                ringPts[i][s][0] = cx + ox
                ringPts[i][s][1] = cy + oy
                ringPts[i][s][2] = cz + oz
            }
        }

        for (i in centers.indices) {
            ringStarts[i] = verts.size / FLOATS_PER_VERTEX
            val v = i.toFloat() / (centers.size - 1).coerceAtLeast(1)
            val c = centers[i]
            for (s in 0..segments) {
                val u = s.toFloat() / segments
                val p = ringPts[i][s]
                // Smooth radial normal blended with axial slope
                val sPrev = if (s > 0) s - 1 else segments - 1
                val sNext = if (s < segments) s + 1 else 1
                val pU0 = ringPts[i][sPrev]
                val pU1 = ringPts[i][sNext]
                val dux = pU1[0] - pU0[0]; val duy = pU1[1] - pU0[1]; val duz = pU1[2] - pU0[2]

                val iPrev = (i - 1).coerceAtLeast(0)
                val iNext = (i + 1).coerceAtMost(centers.lastIndex)
                val pV0 = ringPts[iPrev][s]
                val pV1 = ringPts[iNext][s]
                val dvx = pV1[0] - pV0[0]; val dvy = pV1[1] - pV0[1]; val dvz = pV1[2] - pV0[2]

                var nx = dvy * duz - dvz * duy
                var ny = dvz * dux - dvx * duz
                var nz = dvx * duy - dvy * dux
                // Ensure outward alignment relative to ring center
                val rx = p[0] - c[0]; val ry = p[1] - c[1]; val rz = p[2] - c[2]
                if (nx * rx + ny * ry + nz * rz < 0f) {
                    nx = -nx; ny = -ny; nz = -nz
                }
                if (nx * nx + ny * ny + nz * nz < 1e-8f) {
                    nx = rx; ny = ry; nz = rz
                }
                pushVertex(p[0], p[1], p[2], nx, ny, nz, r, g, b, u, v, slotTag)
            }
        }

        for (i in 0 until centers.lastIndex) {
            val r0 = ringStarts[i]
            val r1 = ringStarts[i + 1]
            for (s in 0 until segments) {
                val a = (r0 + s).toShort()
                val b0 = (r0 + s + 1).toShort()
                val c = (r1 + s).toShort()
                val d = (r1 + s + 1).toShort()
                idx.add(a); idx.add(c); idx.add(b0)
                idx.add(b0); idx.add(c); idx.add(d)
            }
        }

        if (capStart) {
            val c = centers.first()
            val centerIdx = pushVertex(c[0], c[1], c[2], 0f, 1f, 0f, r, g, b, 0.5f, 0f, slotTag)
            val r0 = ringStarts[0]
            for (s in 0 until segments) {
                idx.add(centerIdx); idx.add((r0 + s).toShort()); idx.add((r0 + s + 1).toShort())
            }
        }
        if (capEnd) {
            val c = centers.last()
            val centerIdx = pushVertex(c[0], c[1], c[2], 0f, -1f, 0f, r, g, b, 0.5f, 1f, slotTag)
            val rLast = ringStarts.last()
            for (s in 0 until segments) {
                idx.add(centerIdx); idx.add((rLast + s + 1).toShort()); idx.add((rLast + s).toShort())
            }
        }
    }

    private fun hexToRgb(hex: Long): Triple<Float, Float, Float> {
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        return Triple(r, g, b)
    }

    private fun shadeColor(hex: Long, factor: Float): Long {
        val r = (((hex shr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
        val g = (((hex shr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
        val b = ((hex and 0xFF) * factor).toInt().coerceIn(0, 255)
        return (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }
}
