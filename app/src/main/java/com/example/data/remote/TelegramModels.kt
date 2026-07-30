package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TelegramUserResponse(
    @Json(name = "ok") val ok: Boolean,
    @Json(name = "result") val result: TelegramUserResult?,
    @Json(name = "description") val description: String?
)

@JsonClass(generateAdapter = true)
data class TelegramUserResult(
    @Json(name = "id") val id: Long,
    @Json(name = "is_bot") val isBot: Boolean,
    @Json(name = "first_name") val firstName: String,
    @Json(name = "username") val username: String?,
    @Json(name = "can_join_groups") val canJoinGroups: Boolean?,
    @Json(name = "can_read_all_group_messages") val canReadAllGroupMessages: Boolean?,
    @Json(name = "supports_inline_queries") val supportsInlineQueries: Boolean?
)
