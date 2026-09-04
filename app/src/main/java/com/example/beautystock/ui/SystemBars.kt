package com.example.beautystock.ui

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Afasta o conteúdo dos ecrãs das zonas ocupadas pelo sistema:
 * a barra de estado, o recorte da câmara frontal e a barra de
 * navegação.
 *
 * A partir do Android 15 as aplicações desenham por baixo dessas
 * barras. Sem este ajuste, o cabeçalho ficaria por cima do relógio
 * e a barra de navegação inferior por baixo dos botões do sistema.
 *
 * O espaçamento é somado ao que o layout já tem, e é calculado no
 * momento, para funcionar em qualquer telemóvel.
 */
object SystemBars {

    /**
     * @param root vista de raiz do ecrã.
     * @param aplicarTopo afasta da barra de estado e da câmara.
     * @param aplicarBase afasta da barra de navegação.
     */
    fun apply(
        root: View,
        aplicarTopo: Boolean = true,
        aplicarBase: Boolean = true
    ) {

        // Guarda o espaçamento original do layout, para lhe somar o
        // do sistema sem o substituir.
        val esquerda = root.paddingLeft
        val topo = root.paddingTop
        val direita = root.paddingRight
        val base = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

            val zonas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                esquerda + zonas.left,
                topo + if (aplicarTopo) zonas.top else 0,
                direita + zonas.right,
                base + if (aplicarBase) zonas.bottom else 0
            )

            insets
        }

        ViewCompat.requestApplyInsets(root)
    }
}
