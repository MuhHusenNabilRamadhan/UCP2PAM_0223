package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = R.string.detail_judul
    const val ID_ARG = "id"
    val routeWithArgs = "$route/{$ID_ARG}"

    fun buatRoute(id: Int) = "$route/$id"
}