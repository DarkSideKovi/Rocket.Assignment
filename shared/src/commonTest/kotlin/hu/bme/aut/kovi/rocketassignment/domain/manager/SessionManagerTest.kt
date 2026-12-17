package hu.bme.aut.kovi.rocketassignment.domain.manager

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionManagerTest {

    @Test
    fun loginAndLogoutReplaceTheStoredId() {
        val session = SessionManager()

        assertNull(session.loggedInUserId.value)

        session.login("student-1")
        assertEquals("student-1", session.loggedInUserId.value)

        session.login("consultant-2")
        assertEquals("consultant-2", session.loggedInUserId.value)

        session.logout()
        assertNull(session.loggedInUserId.value)
    }
}