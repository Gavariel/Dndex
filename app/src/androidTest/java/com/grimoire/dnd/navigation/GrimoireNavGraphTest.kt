package com.grimoire.dnd.navigation

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.grimoire.dnd.MainActivity
import com.grimoire.dnd.R
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Parcours essentiel : accueil -> bestiaire -> retour. Utilise le vrai graphe Hilt (base Room
 * réelle, alimentée par le jeu de données de démonstration) : c'est un test d'intégration léger,
 * pas un test unitaire isolé.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class GrimoireNavGraphTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun navigueDeLAccueilVersLeBestiaireEtRetour() {
        val bestiaryTitle = composeRule.activity.getString(R.string.bestiary_title)
        val homeOpenBestiary = composeRule.activity.getString(R.string.home_open_bestiary)

        composeRule.onNodeWithText(homeOpenBestiary).performClick()
        composeRule.onNodeWithText(bestiaryTitle).assertExists()

        composeRule.activity.onBackPressedDispatcher.onBackPressed()

        val homeTitle = composeRule.activity.getString(R.string.home_title)
        composeRule.onNodeWithText(homeTitle).assertExists()
    }
}
