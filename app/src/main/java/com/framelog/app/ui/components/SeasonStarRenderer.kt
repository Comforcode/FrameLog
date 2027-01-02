package com.framelog.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.framelog.app.R
import com.framelog.app.data.SpectrumSlice
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

class SeasonStarBaseAssets(
    val size: Int,
    val bodyPixels: IntArray,
    val specPixels: IntArray,
    val maskGrid: FloatArray
)

class RawSeasonStarBitmaps(
    val starBitmap: Bitmap,
    val glowBitmap: Bitmap
)

fun loadSeasonStarBaseAssets(context: Context): SeasonStarBaseAssets {
    val opts = BitmapFactory.Options().apply {
        inScaled = false
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val rawBody = BitmapFactory.decodeResource(context.resources, R.drawable.star_season_3d_body, opts)
    val rawSpec = BitmapFactory.decodeResource(context.resources, R.drawable.star_season_3d_spec, opts)

    val sz = 240
    val bodyBmp = if (rawBody.width == sz && rawBody.height == sz) rawBody
    else Bitmap.createScaledBitmap(rawBody, sz, sz, true)
    val specBmp = if (rawSpec.width == sz && rawSpec.height == sz) rawSpec
    else Bitmap.createScaledBitmap(rawSpec, sz, sz, true)

    val bodyPixels = IntArray(sz * sz)
    val specPixels = IntArray(sz * sz)
    bodyBmp.getPixels(bodyPixels, 0, sz, 0, 0, sz, sz)
    specBmp.getPixels(specPixels, 0, sz, 0, 0, sz, sz)

    val g = 56
    val smallBody = Bitmap.createScaledBitmap(bodyBmp, g, g, true)
    val smallPx = IntArray(g * g)
    smallBody.getPixels(smallPx, 0, g, 0, 0, g, g)
    val maskGrid = FloatArray(g * g) { i ->
        ((smallPx[i] ushr 24) and 0xFF) / 255f
    }

    return SeasonStarBaseAssets(
        size = sz,
        bodyPixels = bodyPixels,
        specPixels = specPixels,
        maskGrid = maskGrid
    )
}

/**
 * Composites Version A (温润磨砂 3D Star) as raw Android ARGB_8888 Bitmaps
 * for both 60fps Jetpack Compose UI and 1080px Share Poster export!
 */
fun buildRawSeasonStarBitmaps(
    base: SeasonStarBaseAssets,
    slices: List<SpectrumSlice>
): RawSeasonStarBitmaps {
    val activeSlices = slices.ifEmpty {
        listOf(SpectrumSlice("未点亮", 100, 0xFF8EA2BC))
    }

    val kCount = activeSlices.size
    val totalPct = activeSlices.sumOf { it.percent }.coerceAtLeast(1).toFloat()
    val targets = FloatArray(kCount) { i ->
        (activeSlices[i].percent.toFloat() / totalPct).coerceAtLeast(0.005f)
    }
    val sliceR = FloatArray(kCount) { i -> ((activeSlices[i].colorHex shr 16) and 0xFFL).toFloat() }
    val sliceG = FloatArray(kCount) { i -> ((activeSlices[i].colorHex shr 8) and 0xFFL).toFloat() }
    val sliceB = FloatArray(kCount) { i -> (activeSlices[i].colorHex and 0xFFL).toFloat() }

    val g = 56
    val n = g * g
    val kernels = Array(kCount) { FloatArray(n) }
    val startAng = (128.0 * PI / 180.0).toFloat()
    val sigma2 = 2f * 0.43f * 0.43f
    val rEmit = 0.76f
    var cumA = 0f

    for (k in 0 until kCount) {
        val spanA = targets[k] * (2f * PI.toFloat())
        val a0 = startAng + cumA + spanA * 0.20f
        val a1 = startAng + cumA + spanA * 0.50f
        val a2 = startAng + cumA + spanA * 0.80f
        cumA += spanA

        val ex0 = cos(a0) * rEmit
        val ey0 = sin(a0) * rEmit
        val ex1 = cos(a1) * rEmit
        val ey1 = sin(a1) * rEmit
        val ex2 = cos(a2) * rEmit
        val ey2 = sin(a2) * rEmit

        val kArr = kernels[k]
        var idx = 0
        val center = (g - 1) * 0.5f
        val invScale = 1f / (g * 0.42f)
        for (y in 0 until g) {
            val ny = (y - center) * invScale
            for (x in 0 until g) {
                val nx = (x - center) * invScale
                val d0 = (nx - ex0) * (nx - ex0) + (ny - ey0) * (ny - ey0)
                val d1 = (nx - ex1) * (nx - ex1) + (ny - ey1) * (ny - ey1)
                val d2 = (nx - ex2) * (nx - ex2) + (ny - ey2) * (ny - ey2)
                kArr[idx++] = (exp(-d0 / sigma2) + exp(-d1 / sigma2) + exp(-d2 / sigma2)) / 3f
            }
        }
    }

    val masses = targets.copyOf()
    if (kCount > 1) {
        val actual = FloatArray(kCount)
        repeat(12) {
            actual.fill(0f)
            var validCnt = 0
            for (idx in 0 until n) {
                if (base.maskGrid[idx] <= 0.25f) continue
                validCnt++
                var denom = 1e-7f
                for (k in 0 until kCount) denom += masses[k] * kernels[k][idx]
                for (k in 0 until kCount) actual[k] += (masses[k] * kernels[k][idx]) / denom
            }
            if (validCnt > 0) {
                var mSum = 0f
                for (k in 0 until kCount) {
                    val avg = actual[k] / validCnt.toFloat()
                    val ratio = (targets[k] / avg.coerceAtLeast(1e-5f)).coerceIn(0.25f, 4f)
                    masses[k] *= ratio
                    mSum += masses[k]
                }
                if (mSum > 0f) {
                    for (k in 0 until kCount) masses[k] /= mSum
                }
            }
        }
    }

    val meshPx56 = IntArray(n)
    val probs = FloatArray(kCount)
    for (idx in 0 until n) {
        var denom = 1e-7f
        for (k in 0 until kCount) {
            val w = masses[k] * kernels[k][idx]
            probs[k] = w
            denom += w
        }
        var r = 0f
        var gr = 0f
        var b = 0f
        var maxP = 0f
        for (k in 0 until kCount) {
            val p = probs[k] / denom
            if (p > maxP) maxP = p
            r += p * sliceR[k]
            gr += p * sliceG[k]
            b += p * sliceB[k]
        }
        val overlap = (1f - maxP).coerceIn(0f, 0.5f) * 2f
        val meanL = (r + gr + b) / 3f
        val satBoost = 1.14f + 0.24f * overlap
        r = meanL + (r - meanL) * satBoost
        gr = meanL + (gr - meanL) * satBoost
        b = meanL + (b - meanL) * satBoost

        r = r * (1f - 0.14f * overlap) + 255f * 0.18f * overlap
        gr = gr * (1f - 0.14f * overlap) + 240f * 0.18f * overlap
        b = b * (1f - 0.14f * overlap) + 220f * 0.18f * overlap

        val ri = r.toInt().coerceIn(0, 255)
        val gi = gr.toInt().coerceIn(0, 255)
        val bi = b.toInt().coerceIn(0, 255)
        meshPx56[idx] = (0xFF shl 24) or (ri shl 16) or (gi shl 8) or bi
    }

    val sz = base.size
    val mesh56Bmp = Bitmap.createBitmap(meshPx56, g, g, Bitmap.Config.ARGB_8888)
    val meshSzBmp = Bitmap.createScaledBitmap(mesh56Bmp, sz, sz, true)
    val meshSzPx = IntArray(sz * sz)
    meshSzBmp.getPixels(meshSzPx, 0, sz, 0, 0, sz, sz)

    val outStarPx = IntArray(sz * sz)
    for (i in 0 until (sz * sz)) {
        val bPx = base.bodyPixels[i]
        val bodyA = (bPx ushr 24) and 0xFF
        if (bodyA == 0) continue

        val shade = ((bPx ushr 16) and 0xFF).coerceAtLeast(if (bodyA < 16) 195 else 0)
        val mPx = meshSzPx[i]
        val mr = (mPx ushr 16) and 0xFF
        val mg = (mPx ushr 8) and 0xFF
        val mb = mPx and 0xFF

        val cr = (mr * shade) / 255
        val cg = (mg * shade) / 255
        val cb = (mb * shade) / 255

        val specA = (base.specPixels[i] ushr 24) and 0xFF
        val invSpec = 255 - specA
        val lr = (255 - ((255 - cr) * invSpec) / 255).coerceIn(0, 255)
        val lg = (255 - ((255 - cg) * invSpec) / 255).coerceIn(0, 255)
        val lb = (255 - ((255 - cb) * invSpec) / 255).coerceIn(0, 255)

        outStarPx[i] = (bodyA shl 24) or (lr shl 16) or (lg shl 8) or lb
    }
    val starBmp = Bitmap.createBitmap(outStarPx, sz, sz, Bitmap.Config.ARGB_8888)

    val coreSz = 64
    val pad = 12
    val glowSz = coreSz + pad * 2
    val smallStar = Bitmap.createScaledBitmap(starBmp, coreSz, coreSz, true)
    val smallStarPx = IntArray(coreSz * coreSz)
    smallStar.getPixels(smallStarPx, 0, coreSz, 0, 0, coreSz, coreSz)

    val glowPx = IntArray(glowSz * glowSz)
    for (y in 0 until coreSz) {
        val dstRow = (y + pad) * glowSz + pad
        val srcRow = y * coreSz
        for (x in 0 until coreSz) {
            glowPx[dstRow + x] = smallStarPx[srcRow + x]
        }
    }
    blurPremultipliedRgba(glowPx, glowSz, glowSz, radius = 5)
    val glowBmp = Bitmap.createBitmap(glowPx, glowSz, glowSz, Bitmap.Config.ARGB_8888)

    return RawSeasonStarBitmaps(
        starBitmap = starBmp,
        glowBitmap = glowBmp
    )
}

private fun blurPremultipliedRgba(px: IntArray, w: Int, h: Int, radius: Int) {
    val len = w * h
    val ca = IntArray(len)
    val cr = IntArray(len)
    val cg = IntArray(len)
    val cb = IntArray(len)

    for (i in 0 until len) {
        val c = px[i]
        val a = (c ushr 24) and 0xFF
        ca[i] = a
        cr[i] = (((c ushr 16) and 0xFF) * a) / 255
        cg[i] = (((c ushr 8) and 0xFF) * a) / 255
        cb[i] = ((c and 0xFF) * a) / 255
    }

    val ta = IntArray(len)
    val tr = IntArray(len)
    val tg = IntArray(len)
    val tb = IntArray(len)
    val win = radius * 2 + 1

    repeat(3) {
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                var sa = 0
                var sr = 0
                var sg = 0
                var sb = 0
                for (k in -radius..radius) {
                    val xx = (x + k).coerceIn(0, w - 1)
                    val idx = row + xx
                    sa += ca[idx]
                    sr += cr[idx]
                    sg += cg[idx]
                    sb += cb[idx]
                }
                val dst = row + x
                ta[dst] = sa / win
                tr[dst] = sr / win
                tg[dst] = sg / win
                tb[dst] = sb / win
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) {
                var sa = 0
                var sr = 0
                var sg = 0
                var sb = 0
                for (k in -radius..radius) {
                    val yy = (y + k).coerceIn(0, h - 1)
                    val idx = yy * w + x
                    sa += ta[idx]
                    sr += tr[idx]
                    sg += tg[idx]
                    sb += tb[idx]
                }
                val dst = y * w + x
                ca[dst] = sa / win
                cr[dst] = sr / win
                cg[dst] = sg / win
                cb[dst] = sb / win
            }
        }
    }

    for (i in 0 until len) {
        val a = ca[i].coerceIn(0, 255)
        if (a <= 0) {
            px[i] = 0
        } else {
            val r = ((cr[i] * 255) / a).coerceIn(0, 255)
            val g = ((cg[i] * 255) / a).coerceIn(0, 255)
            val b = ((cb[i] * 255) / a).coerceIn(0, 255)
            px[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
        }
    }
}
