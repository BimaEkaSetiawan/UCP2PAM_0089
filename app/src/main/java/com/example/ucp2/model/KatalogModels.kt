package com.example.ucp2.model

import com.google.gson.annotations.SerializedName

/**
 * Representasi tabel Katalog pada database MySQL (Sequelize).
 * Menggunakan @SerializedName alternate agar kompatibel dengan variasi penamaan kolom backend.
 */
data class Katalog(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName(value = "nama_hewan", alternate = ["nama", "name", "namaHewan"])
    val namaHewan: String = "",

    @SerializedName(value = "jenis_hewan", alternate = ["jenis", "kategori", "jenisHewan", "type"])
    val jenisHewan: String = "",

    @SerializedName(value = "tanggal_lahir", alternate = ["umur", "usia", "age"])
    val tanggalLahir: String = "",

    @SerializedName(value = "harga", alternate = ["price"])
    val harga: Double = 0.0,

    @SerializedName(value = "status", alternate = ["deskripsi", "keterangan", "description"])
    val status: String = "tersedia"
)

/**
 * Payload Create & Update Katalog Ternak.
 */
data class KatalogRequest(
    @SerializedName("nama")
    val namaHewan: String,

    @SerializedName("jenis")
    val jenisHewan: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,

    @SerializedName("harga")
    val harga: Double,

    @SerializedName("status")
    val status: String
)

data class KatalogListResponse(
    @SerializedName("status")
    val status: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName(value = "data", alternate = ["katalog", "items", "results"])
    val data: List<Katalog>? = null
)

data class KatalogSingleResponse(
    @SerializedName("status")
    val status: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName(value = "data", alternate = ["katalog", "item", "result"])
    val data: Katalog? = null
)

data class MessageResponse(
    @SerializedName("status")
    val status: Boolean? = null,
    @SerializedName("message")
    val message: String? = null
)
