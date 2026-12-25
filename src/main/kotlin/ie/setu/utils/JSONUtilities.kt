package ie.setu.utils

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.joda.JodaModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import kong.unirest.core.HttpResponse
import kong.unirest.core.JsonNode

/**
 * Json object mapper
 *
 * @return the object mapper
 */
fun jsonObjectMapper(): ObjectMapper
        = ObjectMapper()
    .registerModule(JavaTimeModule())
    .registerModule(JodaModule())
    .registerModule(KotlinModule.Builder().build())
    .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
/**
 * Json to object
 *
 * @param T
 * @param json
 * @return the t
 */
inline fun <reified T: Any> jsonToObject(json: String): T =
    jsonObjectMapper().readValue<T>(json)

/**
 * Json node to object
 *
 * @param T
 * @param jsonNode the json node
 * @return the t
 */
inline fun <reified T: Any>  jsonNodeToObject(jsonNode : HttpResponse<JsonNode>) : T {
    return jsonToObject<T>(jsonNode.body.toString())
}