package com.grimoire.dnd.ui.common

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Reflète le réglage système "Échelle de durée d'animation". Compose n'y obéit pas
 * automatiquement (contrairement aux animations basées sur les Views) : chaque animation de
 * l'application doit donc consulter cette valeur pour se réduire quand l'utilisateur l'a demandé.
 */
@Composable
fun rememberAnimationDurationScale(): Float {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }
}

@Composable
fun animationDurationMillis(defaultMillis: Int): Int {
    val scale = rememberAnimationDurationScale()
    return if (scale <= 0f) 0 else defaultMillis
}
