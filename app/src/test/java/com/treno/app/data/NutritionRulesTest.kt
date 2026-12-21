package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.nutrition.PAISES_NUTRICION
import com.treno.app.data.nutrition.TipoDiaEntreno
import com.treno.app.data.nutrition.esPaisValido
import com.treno.app.data.nutrition.nombrePais
import com.treno.app.data.nutrition.nutritionProfileComplete
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.nutritionTargetForDay
import com.treno.app.data.nutrition.tipoDiaEntreno
import com.treno.app.data.nutrition.paisSugeridoPorRegion
import com.treno.app.data.nutrition.ritmoOpciones
import com.treno.app.data.nutrition.ritmoPorDefecto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionRulesTest {
    private fun perfil(
        pesoKg: Double? = 80.0,
        alturaCm: Int? = 180,
        edad: Int? = 30,
        sexo: Sexo? = Sexo.HOMBRE,
        actividad: NivelActividad? = NivelActividad.LIGERO,
        objetivo: ObjetivoNutricion? = ObjetivoNutricion.MANTENIMIENTO,
        ritmo: Int = 0,
        pais: String? = "CO",
    ) = ProfileEntity(
        pesoKg = pesoKg,
        alturaCm = alturaCm,
        edad = edad,
        sexo = sexo,
        actividadDiaria = actividad,
        objetivoNutricion = objetivo,
        ritmoNutricion = ritmo,
        pais = pais,
    )

    @Test
    fun paisesYRegionSeReconocen() {
        assertTrue(PAISES_NUTRICION.any { it.codigo == "CO" && it.nombre == "Colombia" })
        assertTrue(PAISES_NUTRICION.any { it.codigo == "MX" && it.nombre == "México" })
        assertTrue(PAISES_NUTRICION.any { it.codigo == "OT" })
        assertEquals("México", nombrePais("MX"))
        assertNull(nombrePais("XX"))
        assertTrue(esPaisValido("CO"))
        assertFalse(esPaisValido(null))
        assertFalse(esPaisValido("US"))
        assertEquals("CO", paisSugeridoPorRegion("co"))
        assertNull(paisSugeridoPorRegion("US"))
        assertNull(paisSugeridoPorRegion("OT"))
        assertNull(paisSugeridoPorRegion(null))
    }

    @Test
    fun perfilCompletoYRitmosPorObjetivo() {
        assertFalse(nutritionProfileComplete(null))
        assertFalse(nutritionProfileComplete(perfil(pais = null)))
        assertFalse(nutritionProfileComplete(perfil(objetivo = null)))
        assertTrue(nutritionProfileComplete(perfil()))

        assertEquals(listOf(-250, -500, -750), ritmoOpciones(ObjetivoNutricion.DEFICIT).map { it.kcal })
        assertEquals(-250, ritmoPorDefecto(ObjetivoNutricion.DEFICIT))
        assertEquals(listOf(200, 350), ritmoOpciones(ObjetivoNutricion.VOLUMEN).map { it.kcal })
        assertEquals(200, ritmoPorDefecto(ObjetivoNutricion.VOLUMEN))
        assertEquals(listOf(0), ritmoOpciones(ObjetivoNutricion.MANTENIMIENTO).map { it.kcal })
        assertEquals(0, ritmoPorDefecto(ObjetivoNutricion.MANTENIMIENTO))
    }

    @Test
    fun objetivoMantenimientoCalculaKcalYMacros() {
        // BMR = 800 + 1125 - 150 + 5 = 1780; GET = 1780 × 1,375 = 2447,5 → 2448
        val target = nutritionTargetFor(perfil())
        assertNotNull(target)
        target!!
        assertEquals(1780, target.bmr)
        assertEquals(2448, target.tdee)
        assertEquals(2448, target.kcal)
        assertEquals(144, target.proteinG) // 1,8 g/kg × 80
        assertEquals(72, target.fatG) // 0,9 g/kg × 80
        assertEquals(306, target.carbsG)
        assertEquals(34, target.fiberG)
        assertFalse(target.ajustado)
        assertNull(target.nota)
    }

    @Test
    fun deficitModeradoResta500KcalYSubeProteina() {
        val target = nutritionTargetFor(
            perfil(objetivo = ObjetivoNutricion.DEFICIT, ritmo = -500),
        )!!
        assertEquals(2448, target.tdee)
        assertEquals(1948, target.kcal)
        assertFalse(target.ajustado)
        assertEquals(160, target.proteinG) // 2,0 g/kg × 80
        assertEquals(72, target.fatG)
        assertEquals(165, target.carbsG)
        assertEquals(27, target.fiberG)
    }

    @Test
    fun deficitIntensoResta750KcalPeroRespetaElSuelo() {
        val target = nutritionTargetFor(
            perfil(objetivo = ObjetivoNutricion.DEFICIT, ritmo = -750),
        )!!
        assertEquals(2448, target.tdee)
        assertEquals(1698, target.kcal) // 2448 - 750
        assertFalse(target.ajustado)
        assertEquals(160, target.proteinG)
        assertEquals(25, target.fiberG)
        // Con un perfil pequeño el déficit intenso se recorta al mínimo seguro
        val recortado = nutritionTargetFor(
            perfil(
                pesoKg = 60.0, alturaCm = 160, edad = 35, sexo = Sexo.MUJER,
                actividad = NivelActividad.SEDENTARIO,
                objetivo = ObjetivoNutricion.DEFICIT, ritmo = -750,
            ),
        )!!
        assertTrue(recortado.kcal >= 1200)
        assertTrue(recortado.ajustado)
        assertNotNull(recortado.nota)
    }

    @Test
    fun deficitRespetaSueloDeSeguridad() {
        // Mujer 50 kg, 150 cm, 40 años: BMR 1077; GET sedentario 1292; déficit -500 → 792
        val target = nutritionTargetFor(
            perfil(
                pesoKg = 50.0,
                alturaCm = 150,
                edad = 40,
                sexo = Sexo.MUJER,
                actividad = NivelActividad.SEDENTARIO,
                objetivo = ObjetivoNutricion.DEFICIT,
                ritmo = -500,
            ),
        )!!
        assertEquals(1077, target.bmr)
        assertEquals(1292, target.tdee)
        assertEquals(1200, target.kcal) // suelo de 1.200 kcal
        assertTrue(target.ajustado)
        assertNotNull(target.nota)
        assertTrue(target.nota!!.contains("1200"))
        assertEquals(25, target.fiberG)
        // Los macros cuadran con las kcal ajustadas
        val kcalMacros = target.proteinG * 4 + target.carbsG * 4 + target.fatG * 9
        assertTrue(kotlin.math.abs(kcalMacros - target.kcal) <= 8)
    }

    @Test
    fun volumenModeradoSuma350YPeroNoSuperaEl15PorCiento() {
        val normal = nutritionTargetFor(
            perfil(objetivo = ObjetivoNutricion.VOLUMEN, ritmo = 350),
        )!!
        assertEquals(2798, normal.kcal) // 2448 + 350
        assertFalse(normal.ajustado)
        assertEquals(160, normal.proteinG)

        // Un ritmo absurdo se recorta al techo del 115 % del GET (2815)
        val exagerado = nutritionTargetFor(
            perfil(objetivo = ObjetivoNutricion.VOLUMEN, ritmo = 2000),
        )!!
        assertEquals(2815, exagerado.kcal)
        assertTrue(exagerado.ajustado)
        assertTrue(exagerado.nota!!.contains("2815"))
    }

    @Test
    fun sinDatosCorporalesOObjetivoNoHayCalculo() {
        assertNull(nutritionTargetFor(perfil(pesoKg = null)))
        assertNull(nutritionTargetFor(perfil(alturaCm = null)))
        assertNull(nutritionTargetFor(perfil(edad = null)))
        // El sexo es opcional: sin él se usa la fórmula neutra (Sexo.OTRO)
        val sinSexo = nutritionTargetFor(perfil(sexo = null))
        assertNotNull(sinSexo)
        assertEquals(nutritionTargetFor(perfil(sexo = Sexo.OTRO)), sinSexo)
        assertNull(nutritionTargetFor(perfil(objetivo = null)))
        assertNull(nutritionTargetFor(null))
    }

    @Test
    fun backupConservaElPerfilDeNutricion() {
        val data = BackupData(
            profile = ProfileEntity(
                nombre = "Mauricio",
                pais = "CO",
                objetivoNutricion = ObjetivoNutricion.DEFICIT,
                ritmoNutricion = -500,
                comidasPorDia = 4,
                restriccionesNutricion = listOf(
                    RestriccionNutricion.SIN_LACTOSA,
                    RestriccionNutricion.ALERGIA_FRUTOS_SECOS,
                ),
                alimentosEvitados = listOf("Cebolla", "Hígado"),
                actividadDiaria = NivelActividad.MODERADO,
                recordatorioComidasActivo = true,
                recordatorioComidaHora = 12,
                recordatorioComidaMinuto = 30,
                resumenSemanalNutricion = true,
                nutricionOnboardingDone = true,
                macrosPorTipoDia = true,
                objetivoEntrenoKcal = 2500,
                objetivoEntrenoProteG = 160,
                objetivoEntrenoCarbG = 300,
                objetivoEntrenoGrasG = 75,
                objetivoDescansoKcal = 2000,
                objetivoDescansoProteG = 150,
                objetivoDescansoCarbG = 200,
                objetivoDescansoGrasG = 70,
            ),
        )
        val decodificado = BackupCodec.decode(BackupCodec.encode(data))!!
        assertEquals(data.profile, decodificado.profile)
        val perfil = decodificado.profile!!
        assertEquals("CO", perfil.pais)
        assertEquals(ObjetivoNutricion.DEFICIT, perfil.objetivoNutricion)
        assertEquals(-500, perfil.ritmoNutricion)
        assertEquals(4, perfil.comidasPorDia)
        assertEquals(
            listOf(RestriccionNutricion.SIN_LACTOSA, RestriccionNutricion.ALERGIA_FRUTOS_SECOS),
            perfil.restriccionesNutricion,
        )
        assertEquals(listOf("Cebolla", "Hígado"), perfil.alimentosEvitados)
        assertEquals(NivelActividad.MODERADO, perfil.actividadDiaria)
        assertEquals(12, perfil.recordatorioComidaHora)
        assertEquals(30, perfil.recordatorioComidaMinuto)
        assertTrue(perfil.nutricionOnboardingDone)
        assertTrue(perfil.macrosPorTipoDia)
        assertEquals(2500, perfil.objetivoEntrenoKcal)
        assertEquals(160, perfil.objetivoEntrenoProteG)
        assertEquals(300, perfil.objetivoEntrenoCarbG)
        assertEquals(75, perfil.objetivoEntrenoGrasG)
        assertEquals(2000, perfil.objetivoDescansoKcal)
        assertEquals(150, perfil.objetivoDescansoProteG)
        assertEquals(200, perfil.objetivoDescansoCarbG)
        assertEquals(70, perfil.objetivoDescansoGrasG)
    }

    @Test
    fun objetivosPorTipoDeDiaSeAplicanSoloCuandoCorresponde() {
        val base = perfil()
        val general = nutritionTargetFor(base)!!
        // Sin la opción activada siempre se usa el objetivo general
        assertEquals(general, nutritionTargetForDay(base, TipoDiaEntreno.ENTRENO))
        assertEquals(general, nutritionTargetForDay(base, null))

        val personalizado = base.copy(
            macrosPorTipoDia = true,
            objetivoEntrenoKcal = 2600,
            objetivoEntrenoProteG = 170,
            objetivoEntrenoCarbG = 310,
            objetivoEntrenoGrasG = 80,
            objetivoDescansoKcal = 2100,
            objetivoDescansoProteG = 150,
            objetivoDescansoCarbG = 210,
            objetivoDescansoGrasG = 70,
        )
        val entreno = nutritionTargetForDay(personalizado, TipoDiaEntreno.ENTRENO)!!
        assertEquals(2600, entreno.kcal)
        assertEquals(170, entreno.proteinG)
        assertEquals(310, entreno.carbsG)
        assertEquals(80, entreno.fatG)
        assertEquals(35, entreno.fiberG)
        assertTrue(entreno.nota!!.contains("entrenamiento"))

        val descanso = nutritionTargetForDay(personalizado, TipoDiaEntreno.DESCANSO)!!
        assertEquals(2100, descanso.kcal)
        assertEquals(150, descanso.proteinG)
        assertEquals(210, descanso.carbsG)
        assertEquals(70, descanso.fatG)
        assertEquals(29, descanso.fiberG)
        assertTrue(descanso.nota!!.contains("descanso"))

        // Sin plan para el día o sin kcal propias se vuelve al objetivo general
        assertEquals(general, nutritionTargetForDay(personalizado, null))
        val sinKcalEntreno = personalizado.copy(objetivoEntrenoKcal = null)
        assertEquals(general, nutritionTargetForDay(sinKcalEntreno, TipoDiaEntreno.ENTRENO))
        // Macros que falten usan los del objetivo general
        val soloKcal = personalizado.copy(objetivoDescansoProteG = null)
        val descansoSoloKcal = nutritionTargetForDay(soloKcal, TipoDiaEntreno.DESCANSO)!!
        assertEquals(general.proteinG, descansoSoloKcal.proteinG)
        assertNull(nutritionTargetForDay(null, TipoDiaEntreno.ENTRENO))
    }

    @Test
    fun tipoDeDiaSeClasificaPorElPlanSemanal() {
        assertNull(tipoDiaEntreno(null))
        assertNull(tipoDiaEntreno(emptyList()))
        assertEquals(TipoDiaEntreno.DESCANSO, tipoDiaEntreno(listOf(WorkoutType.DESCANSO)))
        assertEquals(TipoDiaEntreno.ENTRENO, tipoDiaEntreno(listOf(WorkoutType.PIERNAS)))
        assertEquals(
            TipoDiaEntreno.ENTRENO,
            tipoDiaEntreno(listOf(WorkoutType.CARDIO, WorkoutType.DESCANSO)),
        )
    }
}
