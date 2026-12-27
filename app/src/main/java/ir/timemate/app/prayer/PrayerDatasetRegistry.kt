package ir.timemate.app.prayer

import java.time.LocalDate

data class PrayerDatasetDescriptor(
    val id: String,
    val persianYear: Int,
    val version: Int,
    val validFrom: LocalDate,
    val validThrough: LocalDate,
    val supportedCityIds: Set<String>,
    val sourcePublisher: String,
    val sourceDocument: String,
    val sourceUrl: String,
    val sourceSha256: String
) {
    init {
        require(id.isNotBlank())
        require(persianYear > 0 && version > 0)
        require(!validThrough.isBefore(validFrom))
        require(supportedCityIds.isNotEmpty())
        require(sourcePublisher.isNotBlank() && sourceDocument.isNotBlank())
        require(sourceUrl.startsWith("https://"))
        require(sourceSha256.matches(Regex("^[a-fA-F0-9]{64}$")))
    }

    fun covers(date: LocalDate): Boolean =
        !date.isBefore(validFrom) && !date.isAfter(validThrough)
}

enum class PrayerTimesDataOrigin {
    OFFICIAL_REFERENCE,
    LIVE_CALCULATION,
    FALLBACK
}

sealed interface PrayerDatasetResolution {
    data class Selected(val dataset: PrayerDatasetDescriptor) : PrayerDatasetResolution
    data object NoDatasetForDate : PrayerDatasetResolution
    data class CityNotCovered(val availableCityIds: Set<String>) : PrayerDatasetResolution
}

/** Resolves datasets by Gregorian date and city; adjacent-year inference is forbidden. */
class PrayerDatasetResolver(datasets: Collection<PrayerDatasetDescriptor>) {
    private val entries = datasets.toList()

    init {
        require(entries.map { it.id }.distinct().size == entries.size) {
            "Prayer dataset IDs must be unique."
        }
        require(entries.map { it.persianYear to it.version }.distinct().size == entries.size) {
            "A Persian year/version pair must identify exactly one dataset."
        }
        entries.groupBy { it.persianYear }.values.forEach { yearEntries ->
            yearEntries.sortedBy { it.validFrom }.zipWithNext().forEach { (left, right) ->
                require(left.validThrough.isBefore(right.validFrom)) {
                    "Datasets for the same Persian year must not overlap."
                }
            }
        }
    }

    fun resolve(cityId: String, date: LocalDate): PrayerDatasetResolution {
        val covering = entries.filter { it.covers(date) }
        if (covering.isEmpty()) return PrayerDatasetResolution.NoDatasetForDate
        val selected = covering.singleOrNull { cityId in it.supportedCityIds }
        return if (selected != null) {
            PrayerDatasetResolution.Selected(selected)
        } else {
            PrayerDatasetResolution.CityNotCovered(
                covering.flatMapTo(sortedSetOf()) { it.supportedCityIds }
            )
        }
    }
}

/** Only verified datasets belong here. 1406 remains absent until its official PDF is validated. */
object PrayerDatasetRegistry {
    val datasets: List<PrayerDatasetDescriptor> = listOf(
        PrayerDatasetDescriptor(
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
    )

    val resolver = PrayerDatasetResolver(datasets)
}
