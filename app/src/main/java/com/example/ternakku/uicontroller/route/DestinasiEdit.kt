package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val titleRes = R.string.edit_judul
    const val ID_ARG = "id"
    val routeWithArgs = "$route/{$ID_ARG}"

    fun buatRoute(id: Int) = "$route/$id"
}