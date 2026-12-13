package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.BuyerUser
import com.example.data.model.CategoryConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MY DELIVERY", appName)
    }

    @Test
    fun `buyer user enforces buyer role`() {
        val buyer = BuyerUser(id = "u1", fullName = "Amina", email = "amina@example.com")
        assertEquals("buyer", buyer.role)
    }

    @Test
    fun `category config prohibits pharmacy`() {
        assertThrows(IllegalArgumentException::class.java) {
            CategoryConfig(id = "c1", name = "Pharmacy", displayOrder = 1)
        }
    }
}
