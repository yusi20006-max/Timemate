package ir.timemate.app.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PrayerDatasetResolverTest {
    private val tehran1405 = PrayerDatasetDescriptor(
        id = "ut-tehran-1405-v1",
        persianYear = 1405,
        version = 1,
        validFrom = LocalDate.parse("2026-03-21"),
        validThrough = LocalDate.parse("2027-03-20"),
        supportedCityIds = setOf("tehran"),
        sourcePublisher = "Geophysics Institute, University of Tehran",
        sourceDocument = "Tehran prayer times 1405",
        sourceUrl = PrayerTimesSource.OFFICIAL_PAGE,
        sourceSha256 = "2035e940740b28f5f2722274c64b1fff6bcf9892de77fcd3f662a027effa3540"
    )

    private val resolver = PrayerDatasetResolver(listOf(tehran1405))

    @Test fun selectsDatasetOnBothInclusiveValidityBoundaries() {
        assertEquals(tehran1405, (resolver.resolve("tehran", LocalDate.parse("2026-03-21")) as PrayerDatasetResolution.Selected).dataset)
        assertEquals(tehran1405, (resolver.resolve("tehran", LocalDate.parse("2027-03-20")) as PrayerDatasetResolution.Selected).dataset)
    }

    @Test fun doesNotExtendDatasetIntoAdjacentSolarYear() {
        assertEquals(PrayerDatasetResolution.NoDatasetForDate, resolver.resolve("tehran", LocalDate.parse("2027-03-21")))
        assertEquals(PrayerDatasetResolution.NoDatasetForDate, resolver.resolve("tehran", LocalDate.parse("2026-03-20")))
    }

    @Test fun distinguishesUnsupportedCityFromMissingDate() {
        assertEquals(PrayerDatasetResolution.CityNotCovered(setOf("tehran")), resolver.resolve("mashhad", LocalDate.parse("2026-06-01")))
        assertEquals(PrayerDatasetResolution.NoDatasetForDate, resolver.resolve("mashhad", LocalDate.parse("2027-04-01")))
    }

    @Test fun productionRegistryContainsOnlyVerified1405AndNoInvented1406() {
        assertEquals(listOf(1405), PrayerDatasetRegistry.datasets.map { it.persianYear })
        assertEquals("ut-tehran-1405-v1", PrayerDatasetRegistry.datasets.single().id)
        assertTrue(PrayerDatasetRegistry.datasets.all { it.sourceSha256.length == 64 })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateDatasetIds() {
        PrayerDatasetResolver(listOf(tehran1405, tehran1405.copy(persianYear = 1406)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOverlappingVersionsWithinOnePersianYear() {
        PrayerDatasetResolver(listOf(
            tehran1405,
            tehran1405.copy(id = "ut-tehran-1405-v2", version = 2, validFrom = LocalDate.parse("2027-01-01"))
        ))
    }
}
