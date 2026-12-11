package app.rostro.core.recognition

import app.rostro.core.data.model.GalleryEntry
import app.rostro.core.recognition.enroll.EnrollmentPolicy
import app.rostro.core.recognition.enroll.EnrollmentVerdict
import app.rostro.core.recognition.matcher.ConfidencePolicy
import app.rostro.core.recognition.matcher.FaceMatcher
import app.rostro.core.recognition.matcher.IdentityVoter
import app.rostro.core.recognition.matcher.MatchResult
import app.rostro.core.recognition.matcher.Vote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecognitionRulesTest {
    private val ana = floatArrayOf(1f, 0f, 0f)
    private val bia = floatArrayOf(0f, 1f, 0f)
    private val gallery = listOf(GalleryEntry(1, "Ana", ana), GalleryEntry(2, "Bia", bia))

    @Test
    fun matchesNearestPersonUnderThreshold() {
        val result = FaceMatcher(gallery, threshold = 0.5f, margin = 0.1f).match(floatArrayOf(0.95f, 0.1f, 0f))
        assertTrue(result is MatchResult.Known)
        assertEquals(1L, (result as MatchResult.Known).personId)
    }

    @Test
    fun rejectsFaceFarFromEveryone() {
        val result = FaceMatcher(gallery, threshold = 0.5f, margin = 0.1f).match(floatArrayOf(0f, 0f, 1f))
        assertTrue(result is MatchResult.Unknown)
    }

    @Test
    fun rejectsAmbiguousFaceBetweenTwoPeople() {
        val result = FaceMatcher(gallery, threshold = 1.0f, margin = 0.1f).match(floatArrayOf(0.5f, 0.5f, 0f))
        assertTrue(result is MatchResult.Unknown)
    }

    @Test
    fun emptyGalleryIsAlwaysUnknown() {
        assertEquals(MatchResult.Unknown(null), FaceMatcher(emptyList(), 1f, 0.1f).match(ana))
    }

    @Test
    fun confidenceIsSixtyAtThresholdAndHundredAtZero() {
        assertEquals(100, ConfidencePolicy.fromDistance(0f, 1f))
        assertEquals(60, ConfidencePolicy.fromDistance(1f, 1f))
        assertEquals(0, ConfidencePolicy.fromDistance(2f, 1f))
    }

    @Test
    fun voterNeedsRepeatedReadsToConfirm() {
        val voter = IdentityVoter(window = 6, minimum = 3)
        assertEquals(Vote.Undecided, voter.push(1))
        assertEquals(Vote.Undecided, voter.push(1))
        assertEquals(Vote.Confirmed(1), voter.push(1))
        voter.reset()
        voter.push(null)
        voter.push(null)
        assertEquals(Vote.Unknown, voter.push(null))
    }

    @Test
    fun enrollmentFlagsLookalikeAndSpread() {
        val similar = EnrollmentPolicy.evaluate(listOf(floatArrayOf(0.98f, 0.05f, 0f)), gallery, maxSpread = 1f, similarThreshold = 0.5f)
        assertTrue(similar is EnrollmentVerdict.Similar)

        val spread = EnrollmentPolicy.evaluate(listOf(ana, bia), emptyList(), maxSpread = 1f, similarThreshold = 0.5f)
        assertTrue(spread is EnrollmentVerdict.Inconsistent)

        val ok = EnrollmentPolicy.evaluate(listOf(floatArrayOf(0f, 0f, 1f)), gallery, maxSpread = 1f, similarThreshold = 0.5f)
        assertEquals(EnrollmentVerdict.Ok, ok)
    }
}
