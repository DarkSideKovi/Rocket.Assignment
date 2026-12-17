package hu.bme.aut.kovi.rocketassignment.libs

import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DateUtilTest {

    @Test
    fun validTimeIsParsed() {
        assertEquals(LocalTime(9, 30), "09:30".toLocalTimeOrNull())
    }

    @Test
    fun hourAbove23IsRejected() {
        assertNull("25:00".toLocalTimeOrNull())
    }
}