package com.snovibox.astroxplore.features.groups.data

import com.snovibox.astroxplore.core.database.entity.toEntity
import com.snovibox.astroxplore.features.groups.model.*
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupRepositoryMappingTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `normalizeJoinInput handles hyphens, underscores, spaces, and case`() {
        val input = " astro_jwst-01 \t"
        val normalized = GroupRepository.normalizeJoinInput(input)
        assertEquals("ASTROJWST01", normalized)
    }

    @Test
    fun `GroupModel toEntity preserves sync status and fields accurately`() {
        val model = GroupModel(
            id = "grp-123",
            displayId = "EXO99",
            name = "Exoplanet Atmospheres",
            description = "Transmission spectroscopy",
            ownerId = "owner-456",
            focusArea = "Exoplanets",
            memberCount = 5,
            createdAt = "2026-10-03T12:00:00",
            meetingSchedule = "Fridays at 3pm",
            meetingLocation = "Room 404",
            isMember = true
        )

        val unsyncedEntity = model.toEntity(isSynced = false)
        assertFalse(unsyncedEntity.isSynced)
        assertEquals(model.id, unsyncedEntity.id)
        assertEquals(model.displayId, unsyncedEntity.displayId)
        assertEquals(model.name, unsyncedEntity.name)

        val restoredModel = unsyncedEntity.toDomainModel()
        assertEquals(model.id, restoredModel.id)
        assertEquals(model.displayId, restoredModel.displayId)
        assertEquals(model.name, restoredModel.name)
        assertEquals(model.meetingSchedule, restoredModel.meetingSchedule)
        assertEquals(model.meetingLocation, restoredModel.meetingLocation)
        assertTrue(restoredModel.isMember)
    }

    @Test
    fun `GroupPaperModel toEntity preserves voting, inVoting flag, and sync flag`() {
        val paper = GroupPaperModel(
            id = "paper-789",
            groupId = "grp-123",
            bibcode = "2026ApJ...123..456A",
            addedBy = "user-1",
            voteCount = 4,
            isVotedByMe = true,
            inVoting = true,
            title = "Atmospheric Detection of CO2",
            authors = "Smith et al.",
            year = "2026"
        )

        val entity = paper.toEntity(isSynced = true)
        assertTrue(entity.isSynced)
        assertEquals(4, entity.voteCount)
        assertTrue(entity.isVotedByMe)
        assertTrue(entity.inVoting)

        val restored = entity.toDomainModel()
        assertEquals(paper.id, restored.id)
        assertEquals(paper.groupId, restored.groupId)
        assertEquals(paper.bibcode, restored.bibcode)
        assertEquals(4, restored.voteCount)
        assertTrue(restored.isVotedByMe)
        assertTrue(restored.inVoting)
    }

    @Test
    fun `Two-stage paper voting workflow correctly distinguishes shelf backlog from active ballot`() {
        val shelfPaper = GroupPaperModel(
            id = "paper-shelf-1",
            groupId = "grp-100",
            bibcode = "2024arXiv24010001A",
            addedBy = "user-1",
            voteCount = 0,
            isVotedByMe = false,
            inVoting = false,
            title = "A Backlog Paper"
        )

        val nominatedPaper = GroupPaperModel(
            id = "paper-voting-1",
            groupId = "grp-100",
            bibcode = "2024arXiv24010002B",
            addedBy = "user-2",
            voteCount = 3,
            isVotedByMe = true,
            inVoting = true,
            title = "Nominated Paper Under Vote"
        )

        val allPapers = listOf(shelfPaper, nominatedPaper)
        val votingBallot = allPapers.filter { it.inVoting }

        assertEquals(1, votingBallot.size)
        assertEquals("paper-voting-1", votingBallot.first().id)
        assertTrue(votingBallot.first().inVoting)
    }

    @Test
    fun `Consensus ranking correctly sorts active voting ballot by vote count`() {
        val paper1 = GroupPaperModel(id = "1", groupId = "g", bibcode = "p1", addedBy = "u1", voteCount = 2, inVoting = true)
        val paper2 = GroupPaperModel(id = "2", groupId = "g", bibcode = "p2", addedBy = "u1", voteCount = 8, inVoting = true)
        val paper3 = GroupPaperModel(id = "3", groupId = "g", bibcode = "p3", addedBy = "u1", voteCount = 5, inVoting = true)

        val sorted = listOf(paper1, paper2, paper3).sortedByDescending { it.voteCount }
        assertEquals("2", sorted[0].id) // Leading #1 paper
        assertEquals(8, sorted[0].voteCount)
        assertEquals("3", sorted[1].id)
        assertEquals("1", sorted[2].id)

        val maxVotes = (sorted.maxOfOrNull { it.voteCount } ?: 1).coerceAtLeast(1)
        val leaderConsensus = (sorted[0].voteCount.toFloat() / maxVotes.toFloat())
        assertEquals(1.0f, leaderConsensus, 0.001f)
    }

    @Test
    fun `GroupPaperModel serialization and deserialization preserves in_voting field`() {
        val paper = GroupPaperModel(
            id = "uuid-test-01",
            groupId = "grp-01",
            bibcode = "2024ApJ...001...01Z",
            addedBy = "user-uuid",
            voteCount = 3,
            isVotedByMe = true,
            inVoting = true,
            addedAt = "2026-10-30T21:00:00Z",
            title = "Test Paper",
            authors = "Doe et al.",
            year = "2024"
        )

        val serialized = json.encodeToString(GroupPaperModel.serializer(), paper)
        assertTrue(serialized.contains("\"in_voting\":true"))

        val deserialized = json.decodeFromString(GroupPaperModel.serializer(), serialized)
        assertEquals(paper.id, deserialized.id)
        assertTrue(deserialized.inVoting)
        assertEquals(3, deserialized.voteCount)
    }

    @Test
    fun `PresentationModel toEntity preserves check-in and scheduling`() {
        val presentation = PresentationModel(
            id = "pres-1",
            groupId = "grp-123",
            bibcode = "2026ApJ...123..456A",
            presenterId = "user-1",
            scheduledAt = "2026-10-10T15:00:00",
            paperTitle = "Atmospheric Detection of CO2",
            presenterName = "Dr. Smith",
            meetingLocation = "Virtual Room A",
            attendeeCount = 12,
            isCheckedIn = true
        )

        val entity = presentation.toEntity(isSynced = false)
        assertFalse(entity.isSynced)
        assertTrue(entity.isCheckedIn)
        assertEquals(12, entity.attendeeCount)

        val restored = entity.toDomainModel()
        assertEquals(presentation.id, restored.id)
        assertEquals(presentation.scheduledAt, restored.scheduledAt)
        assertTrue(restored.isCheckedIn)
        assertEquals(12, restored.attendeeCount)
    }

    @Test
    fun `SessionReviewModel toEntity preserves ratings and notes`() {
        val review = SessionReviewModel(
            id = "rev-1",
            groupId = "grp-123",
            bibcode = "2026ApJ...123..456A",
            reviewerId = "user-2",
            notes = "Great discussion on data reductions.",
            rating = 5,
            paperTitle = "Atmospheric Detection of CO2",
            reviewerName = "Researcher Jane"
        )

        val entity = review.toEntity(isSynced = true)
        assertTrue(entity.isSynced)
        assertEquals(5, entity.rating)
        assertEquals("Great discussion on data reductions.", entity.notes)

        val restored = entity.toDomainModel()
        assertEquals(review.id, restored.id)
        assertEquals(5, restored.rating)
        assertEquals(review.notes, restored.notes)
    }
}
