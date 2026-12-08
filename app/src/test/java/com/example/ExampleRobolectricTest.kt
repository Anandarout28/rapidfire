package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.QuestionDifficulty
import com.example.data.seed.CuratedQuestionBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RapidFire", appName)
    }

    @Test
    fun `every built-in category has both quick fire and deep dive questions`() {
        assertEquals(14, CuratedQuestionBank.builtInCategories.size)
        CuratedQuestionBank.builtInCategories.forEach { category ->
            val quick = CuratedQuestionBank.getQuestionsForCategory(
                category.id,
                QuestionDifficulty.QUICK_FIRE
            )
            val deep = CuratedQuestionBank.getQuestionsForCategory(
                category.id,
                QuestionDifficulty.DEEP_DIVE
            )
            assertTrue("Missing quick fire for ${category.name}", quick.isNotEmpty())
            assertTrue("Missing deep dive for ${category.name}", deep.isNotEmpty())
        }
    }
}
