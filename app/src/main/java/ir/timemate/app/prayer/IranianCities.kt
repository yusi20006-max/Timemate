package ir.timemate.app.prayer

/**
 * Starter city registry. Coordinates are WGS84 and rounded for city-level prayer
 * calculations. Data is attributed to GeoNames (CC BY 4.0); review/validation
 * against official UT tables is tracked separately before claiming precision.
 */
data class IranianCity(
    val id: String,
    val nameFa: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = PrayerTimeZone.IRAN_DEFAULT_ID,
)

object IranianCities {
    val all: List<IranianCity> = listOf(
        IranianCity("tehran", "تهران", 35.6892, 51.3890),
        IranianCity("mashhad", "مشهد", 36.2972, 59.6067),
        IranianCity("isfahan", "اصفهان", 32.6546, 51.6680),
        IranianCity("shiraz", "شیراز", 29.5918, 52.5837),
        IranianCity("tabriz", "تبریز", 38.0962, 46.2738),
        IranianCity("ahvaz", "اهواز", 31.3183, 48.6706),
        IranianCity("qom", "قم", 34.6416, 50.8746),
        IranianCity("kerman", "کرمان", 30.2832, 57.0788),
        IranianCity("rasht", "رشت", 37.2808, 49.5832),
        IranianCity("zahedan", "زاهدان", 29.4963, 60.8629),
        IranianCity("yazd", "یزد", 31.8974, 54.3569),
        IranianCity("bandar-abbas", "بندرعباس", 27.1865, 56.2808),
        IranianCity("sanandaj", "سنندج", 35.3149, 46.9988),
        IranianCity("urmia", "ارومیه", 37.5527, 45.0761),
        IranianCity("ardabil", "اردبیل", 38.2498, 48.2933),
        IranianCity("gorgan", "گرگان", 36.8427, 54.4439),
        IranianCity("bushehr", "بوشهر", 28.9234, 50.8203),
        IranianCity("ilam", "ایلام", 33.6374, 46.4227),
        IranianCity("birjand", "بیرجند", 32.8663, 59.2211),
        IranianCity("bojnurd", "بجنورد", 37.4747, 57.3290),
    )

    fun byId(id: String): IranianCity? = all.firstOrNull { it.id == id }
}
