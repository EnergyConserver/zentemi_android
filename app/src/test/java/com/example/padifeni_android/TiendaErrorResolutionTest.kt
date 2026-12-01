package com.example.padifeni_android

import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.presentation.viewmodel.TiendaViewModel
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class TiendaErrorResolutionTest {

    private val unownedItem = TiendaItem(
        id = "item-1",
        imageRes = 0,
        title = "Rosa 500P",
        price = 500,
        asset = "rosa.png",
        owned = false,
        isEquipped = false
    )

    private val ownedItem = unownedItem.copy(title = "Morado", owned = true)

    private fun httpException(code: Int, jsonBody: String): HttpException {
        val body = jsonBody.toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Any>(code, body))
    }

    @Test
    fun insufficientCoins409ShowsInsufficientPointsMessage() {
        val error = httpException(409, """{"error":"insufficient coins"}""")
        val message = TiendaViewModel.resolveStoreActionError(
            error = error,
            item = unownedItem,
            availablePoints = 393
        )
        assertEquals("No tienes suficientes puntos para comprar este artículo", message)
    }

    @Test
    fun priceChanged409ShowsPriceChangedMessage() {
        val error = httpException(409, """{"error":"store item price changed"}""")
        val message = TiendaViewModel.resolveStoreActionError(
            error = error,
            item = unownedItem,
            availablePoints = 600
        )
        assertEquals("El precio del artículo cambió, catálogo actualizado", message)
    }

    @Test
    fun networkErrorWithEnoughPointsShowsConnectToInternetMessage() {
        val message = TiendaViewModel.resolveStoreActionError(
            error = IOException("timeout"),
            item = unownedItem,
            availablePoints = 600
        )
        assertEquals("Conéctate a internet para comprar este artículo", message)
    }

    @Test
    fun networkErrorWithInsufficientLocalPointsShowsInsufficientPointsMessage() {
        val message = TiendaViewModel.resolveStoreActionError(
            error = IOException("timeout"),
            item = unownedItem,
            availablePoints = 393
        )
        assertEquals("No tienes suficientes puntos para comprar este artículo", message)
    }

    @Test
    fun networkErrorOnOwnedItemShowsEquipConnectivityMessage() {
        val message = TiendaViewModel.resolveStoreActionError(
            error = IOException("timeout"),
            item = ownedItem,
            availablePoints = 393
        )
        assertEquals("Conéctate a internet para equipar este artículo", message)
    }
}
