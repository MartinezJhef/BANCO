package com.example.appbanco_s8

import com.example.appbanco_s8.data.model.ClientePreaprobado
import com.example.appbanco_s8.data.model.FichaCampo
import com.example.appbanco_s8.data.model.ScoringCampo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringCampoTest {
    @Test
    fun vetoDescalificaSinImportarScore() {
        val resultado = ScoringCampo.calcularCampo(FichaCampo(caracterResultado = "veto"))

        assertTrue(resultado.descalificado)
        assertEquals("Veto por caracter del cliente", resultado.motivo)
    }

    @Test
    fun visitaFavorableAlcanzaPremierPeroRespetaTecho() {
        val cliente = ClientePreaprobado(scoreTransaccional = 650, ingresoPromedio = 10000.0)
        val campo = ScoringCampo.calcularCampo(
            FichaCampo(
                antiguedadNegocio = "mas_3_anios",
                tenenciaLocal = "propio",
                ventasDiariasRango = "mas_300",
                ratioGastos = "menos_50pct",
                tieneDeudaInformal = "no",
                participaPandero = "no",
                stockVisible = "abundante",
                activosHogar = "al_menos_uno"
            )
        )

        val propuesta = ScoringCampo.calcularPropuesta(cliente, campo)

        assertEquals("PREMIER", propuesta.segmento)
        assertEquals(5000.0, propuesta.montoMaximo, 0.01)
        assertEquals(12, propuesta.plazoMaximo)
    }
}
