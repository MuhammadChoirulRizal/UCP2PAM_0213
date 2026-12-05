package com.example.ternakku.uicontroller.route

interface DestinasiNavigasi {
    val route: String
    val titleRes: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = "Masuk TernakKU"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = "TernakKU"
}

object DestinasiEntry : DestinasiNavigasi {
    override val route = "entry"
    override val titleRes = "Tambah Hewan Ternak"
}

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = "Detail Hewan Ternak"
    const val itemIdArg = "hewanId"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val titleRes = "Edit Hewan Ternak"
    const val itemIdArg = "hewanId"
    val routeWithArgs = "$route/{$itemIdArg}"
}
