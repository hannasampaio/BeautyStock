package com.example.beautystock.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Uma página da apresentação inicial da aplicação.
 *
 * @param imageRes imagem que ocupa a página.
 * @param descriptionRes texto lido pelos leitores de ecrã.
 */
data class OnboardingPage(
    @DrawableRes val imageRes: Int,
    @StringRes val descriptionRes: Int
)
