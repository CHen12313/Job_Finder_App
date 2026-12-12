package com.example.job_finder_app.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonTransformingSerializer

object StringOrListSerializer : JsonTransformingSerializer<List<String>>(ListSerializer(String.serializer())) {
    override fun transformDeserialize(element: JsonElement): JsonElement = when (element) {
        is JsonArray -> element
        is JsonNull -> JsonArray(emptyList())
        is JsonPrimitive ->
            if (element.content.isBlank()) JsonArray(emptyList()) else JsonArray(listOf(element))
        else -> element
    }
}

@Serializable
data class SearchParameters(
    @Serializable(with = StringOrListSerializer::class) val region: List<String> = emptyList(),
    @Serializable(with = StringOrListSerializer::class) val query: List<String> = emptyList(),
    @Serializable(with = StringOrListSerializer::class) val where: List<String> = emptyList(),
    @SerialName("extra_parameters") val extraParameters: JsonObject? = null
)

/** Company filter rules (`user_rules`). */
@Serializable
data class FilterRules(
    @SerialName("filter_mode") val filterMode: String = "off",
    @SerialName("blacklist_companies") val blacklistCompanies: List<String> = emptyList(),
    @SerialName("whitelist_companies") val whitelistCompanies: List<String> = emptyList()
)

@Serializable
data class UploadParametersRequest(
    val region: List<String> = emptyList(),
    val query: List<String> = emptyList(),
    val where: List<String> = emptyList(),
    @SerialName("extra_parameters") val extraParameters: JsonObject? = null,
    @SerialName("filter_mode") val filterMode: String,
    @SerialName("blacklist_companies") val blacklistCompanies: List<String>,
    @SerialName("whitelist_companies") val whitelistCompanies: List<String>
    )

@Serializable
data class UploadParametersResponse(
    val success: Boolean,
    val error: String? = null,
    val parameters: SearchParameters? = null,
    @SerialName("user_rules") val rules: FilterRules? = null
)


@Serializable
data class GetSearchParametersResponse(
    val success: Boolean,
    @SerialName("search_parameters") val searchParameters: SearchParameters? = null,
    @SerialName("user_filter_parameters") val filterRules: FilterRules? = null,
    @SerialName("user_subscription_type") val subscriptionType: String = "free"
)