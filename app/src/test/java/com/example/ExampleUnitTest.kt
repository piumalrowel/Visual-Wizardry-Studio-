package com.example

import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.DevotionalsAndPlansCatalog
import com.example.data.catalog.JesusChristCatalog
import com.example.data.model.BibleLanguage
import com.example.ui.components.StudioBranding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalog_hasAll66Books_andCorrectTestamentCounts() {
        assertEquals(66, BibleBooksCatalog.books.size)
        assertEquals(39, BibleBooksCatalog.oldTestament().size)
        assertEquals(27, BibleBooksCatalog.newTestament().size)
        assertEquals(1189, BibleBooksCatalog.books.sumOf { it.chapterCount })
    }

    @Test
    fun referenceParser_handlesEnglishAndSinhala() {
        val john = BibleBooksCatalog.parseReference("John 3:16")
        assertNotNull(john)
        assertEquals(43, john?.bookNumber)
        assertEquals(3, john?.chapter)
        assertEquals(16, john?.verse)

        val sinhalaJohn = BibleBooksCatalog.parseReference("යොහන් 3:16")
        assertNotNull(sinhalaJohn)
        assertEquals(43, sinhalaJohn?.bookNumber)
        assertEquals(3, sinhalaJohn?.chapter)
        assertEquals(16, sinhalaJohn?.verse)

        val psalm = BibleBooksCatalog.parseReference("Psalm 23")
        assertNotNull(psalm)
        assertEquals(19, psalm?.bookNumber)
        assertEquals(23, psalm?.chapter)
    }

    @Test
    fun devotionalsAndPlans_haveValidBibleCoordinates() {
        DevotionalsAndPlansCatalog.devotionals.forEach { dev ->
            val book = BibleBooksCatalog.getBook(dev.bookNumber)
            assert(dev.chapter in 1..book.chapterCount)
        }
        DevotionalsAndPlansCatalog.readingPlans.forEach { plan ->
            assert(plan.totalDays > 0)
            plan.readings.forEach { r ->
                val book = BibleBooksCatalog.getBook(r.bookNumber)
                assert(r.startChapter in 1..book.chapterCount)
                assert(r.endChapter in r.startChapter..book.chapterCount)
            }
        }
        assertEquals("John 3:16", BibleBooksCatalog.formatReference(43, 3, 16, BibleLanguage.ENGLISH))
        assertEquals("යොහන් 3:16", BibleBooksCatalog.formatReference(43, 3, 16, BibleLanguage.SINHALA))
    }

    @Test
    fun jesusChristCatalog_has10Categories_validStories_and8WordsTopics() {
        assertEquals(10, JesusChristCatalog.categories.size)
        val catIds = JesusChristCatalog.categories.map { it.id }.toSet()
        catIds.forEach { id ->
            assertTrue("Category $id should have at least 1 story", JesusChristCatalog.storiesForCategory(id).isNotEmpty())
        }
        JesusChristCatalog.stories.forEach { story ->
            assertTrue(story.categoryId in catIds)
            assertTrue(story.englishExplanation.isNotBlank())
            assertTrue(story.sinhalaExplanation.isNotBlank())
            val primaryBook = BibleBooksCatalog.getBook(story.primaryScripture.bookNumber)
            assertTrue(story.primaryScripture.chapter in 1..primaryBook.chapterCount)
            assertTrue(story.importantVerses.isNotEmpty())
            assertTrue(story.relatedReferences.isNotEmpty())
        }

        assertEquals(8, JesusChristCatalog.wordsOfJesusTopics.size)
        val topicIds = JesusChristCatalog.wordsOfJesusTopics.map { it.id }.toSet()
        assertEquals(
            setOf("love", "forgiveness", "faith", "prayer", "peace", "hope", "compassion", "eternal_life"),
            topicIds
        )
        JesusChristCatalog.wordsOfJesusTopics.forEach { topic ->
            assertTrue(topic.verses.isNotEmpty())
            topic.verses.forEach { ref ->
                val book = BibleBooksCatalog.getBook(ref.bookNumber)
                assertTrue(ref.chapter in 1..book.chapterCount)
                assertTrue(ref.startVerse in 1..ref.endVerse)
            }
        }
        assertEquals("© Visual Wizardry Studio", StudioBranding.COPYRIGHT_TEXT)
    }
}
