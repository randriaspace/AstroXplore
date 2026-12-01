package com.snovibox.astroxplore.features.groups.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@OptIn(ExperimentalSerializationApi::class)
object NullableStringAsEmptySerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("NullableStringAsEmpty", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        return if (decoder.decodeNotNullMark()) {
            decoder.decodeString()
        } else {
            decoder.decodeNull()
            ""
        }
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}

@Serializable
data class GroupModel(
    @SerialName("id") val id: String = "",
    @SerialName("display_id") val displayId: String = "", // Short unique ID for searching/joining
    @SerialName("name") val name: String = "",
    @SerialName("description") val description: String? = null,
    @SerialName("owner_id") val ownerId: String = "",
    @SerialName("focus_area") val focusArea: String? = null,
    @SerialName("member_count") val memberCount: Int = 1,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("visibility") val visibility: String = "private", // "public" or "private"
    @Serializable(with = NullableStringAsEmptySerializer::class)
    @SerialName("meeting_schedule") val meetingSchedule: String = "",
    @Serializable(with = NullableStringAsEmptySerializer::class)
    @SerialName("meeting_location") val meetingLocation: String = "",
    @kotlinx.serialization.Transient val isMember: Boolean = false
)

@Serializable
data class CreateGroupPayload(
    @SerialName("name") val name: String,
    @SerialName("display_id") val displayId: String,
    @SerialName("description") val description: String? = null,
    @SerialName("focus_area") val focusArea: String? = null,
    @SerialName("owner_id") val ownerId: String,
    @SerialName("visibility") val visibility: String = "private",
    @SerialName("status") val status: String = "active",
    @SerialName("is_public") val isPublic: Boolean = false,
    @SerialName("member_count") val memberCount: Int = 1,
    @SerialName("meeting_schedule") val meetingSchedule: String? = null,
    @SerialName("meeting_location") val meetingLocation: String? = null
)

@Serializable
data class GroupMemberInsertPayload(
    @SerialName("group_id") val groupId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("role") val role: String = "admin"
)

@Serializable
data class UpdateGroupPayload(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("focus_area") val focusArea: String? = null,
    @SerialName("meeting_schedule") val meetingSchedule: String? = null,
    @SerialName("meeting_location") val meetingLocation: String? = null
)


@Serializable
data class GroupPaperModel(
    @SerialName("id") val id: String? = null,
    @SerialName("group_id") val groupId: String,
    @SerialName("bibcode") val bibcode: String,
    @SerialName("added_by") val addedBy: String,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("is_voted_by_me") val isVotedByMe: Boolean = false,
    @SerialName("in_voting") val inVoting: Boolean = false,
    @SerialName("added_at") val addedAt: String? = null,
    val title: String? = null,
    val authors: String? = null,
    val year: String? = null
)

@Serializable
data class PresentationModel(
    @SerialName("id") val id: String? = null,
    @SerialName("group_id") val groupId: String,
    @SerialName("bibcode") val bibcode: String,
    @SerialName("presenter_id") val presenterId: String,
    @SerialName("scheduled_at") val scheduledAt: String,
    @SerialName("created_at") val createdAt: String? = null,
    val paperTitle: String? = null,
    val presenterName: String? = "Lead Presenter",
    val meetingLocation: String? = "Virtual Seminar Room",
    val attendeeCount: Int = 1,
    val isCheckedIn: Boolean = false
)

@Serializable
data class GroupMemberModel(
    @SerialName("id") val id: String? = null,
    @SerialName("group_id") val groupId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("role") val role: String = "member", // admin, moderator, member
    @SerialName("joined_at") val joinedAt: String? = null,
    @kotlinx.serialization.Transient val userName: String? = "Fellow Researcher"
)

@Serializable
data class SessionReviewModel(
    @SerialName("id") val id: String? = null,
    @SerialName("group_id") val groupId: String,
    @SerialName("bibcode") val bibcode: String,
    @SerialName("reviewer_id") val reviewerId: String,
    @SerialName("notes") val notes: String,
    @SerialName("rating") val rating: Int = 5,
    @SerialName("created_at") val createdAt: String? = null,
    val paperTitle: String? = null,
    val reviewerName: String? = "Club Member"
)

@Serializable
data class SessionAttendanceModel(
    @SerialName("id") val id: String? = null,
    @SerialName("presentation_id") val presentationId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("checked_in_at") val checkedInAt: String? = null
)

@Serializable
data class GroupKpiModel(
    val totalPapers: Int = 0,
    val totalVotes: Int = 0,
    val totalPresentations: Int = 0,
    val totalMembers: Int = 1,
    val totalReviews: Int = 0,
    val participationScore: Int = 85,
    val meetingStreak: Int = 4
)
