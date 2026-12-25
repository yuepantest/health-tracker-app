package ie.setu.controllers

import ie.setu.domain.ActivityMetric
import ie.setu.domain.db.ActivityMetrics
import ie.setu.helpers.ServerContainer
import ie.setu.utils.jsonNodeToObject
import kong.unirest.core.HttpResponse
import kong.unirest.core.JsonNode
import kong.unirest.core.Unirest
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertEquals

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ActivityMetricControllerTest {

    private val app = ServerContainer.instance
    private val origin = "http://localhost:" + app.port()

    companion object {
        @BeforeAll
        @JvmStatic
        fun setupInMemoryDatabase() {
            Database.connect(
                url = "jdbc:h2:mem:metric_controller_test;DB_CLOSE_DELAY=-1",
                driver = "org.h2.Driver",
                user = "sa",
                password = ""
            )
            transaction {
                SchemaUtils.create(ActivityMetrics)
            }
        }
    }

    @BeforeEach
    fun clearMetrics() {
        transaction {
            ActivityMetrics.deleteAll()
        }
    }

    @Nested
    inner class CreateAndReadActivityMetrics {

        @Test
        fun `add a metric returns 201 and can be retrieved by id`() {
            val addResponse = addMetric("Running", 200, 100, 300)
            assertEquals(201, addResponse.status)

            val added = jsonNodeToObject<ActivityMetric>(addResponse)
            val getResponse = Unirest.get("$origin/api/activity-metrics/${added.id}").asString()
            assertEquals(200, getResponse.status)
        }

        @Test
        fun `get all metrics returns 200 when populated`() {
            addMetric("Running", 200, 100, 300)
            addMetric("Cycling", 210, 300, 400)

            val response = Unirest.get("$origin/api/activity-metrics").asString()
            assertEquals(200, response.status)
        }

        @Test
        fun `get all metrics returns 404 when empty`() {
            val response = Unirest.get("$origin/api/activity-metrics").asString()
            assertEquals(404, response.status)
        }

        @Test
        fun `get metric by id when not found returns 404`() {
            val response = Unirest.get("$origin/api/activity-metrics/-1").asString()
            assertEquals(404, response.status)
        }
    }

    @Nested
    inner class UpdateActivityMetrics {

        @Test
        fun `update existing metric returns 204`() {
            val added = jsonNodeToObject<ActivityMetric>(addMetric("Running", 200, 100, 300))

            val updateResponse = Unirest.patch("$origin/api/activity-metrics/${added.id}")
                .body("""
                    {
                      "description":"Updated",
                      "calories":500,
                      "electrolytes":400,
                      "water":300
                    }
                """.trimIndent())
                .asJson()

            assertEquals(204, updateResponse.status)
        }

        @Test
        fun `update non-existent metric returns 404`() {
            val updateResponse = Unirest.patch("$origin/api/activity-metrics/-1")
                .body("""
                    {
                      "description":"Updated",
                      "calories":500,
                      "electrolytes":400,
                      "water":300
                    }
                """.trimIndent())
                .asJson()

            assertEquals(404, updateResponse.status)
        }
    }

    @Nested
    inner class DeleteActivityMetrics {

        @Test
        fun `delete existing metric returns 204`() {
            val added = jsonNodeToObject<ActivityMetric>(addMetric("Running", 200, 100, 300))
            val deleteResponse = Unirest.delete("$origin/api/activity-metrics/${added.id}").asString()
            assertEquals(204, deleteResponse.status)
        }

        @Test
        fun `delete non-existent metric returns 404`() {
            val deleteResponse = Unirest.delete("$origin/api/activity-metrics/-1").asString()
            assertEquals(404, deleteResponse.status)
        }
    }

    private fun addMetric(
        description: String,
        calories: Int,
        electrolytes: Int,
        water: Int
    ): HttpResponse<JsonNode> {
        return Unirest.post("$origin/api/activity-metrics")
            .body("""
                {
                  "description":"$description",
                  "calories":$calories,
                  "electrolytes":$electrolytes,
                  "water":$water
                }
            """.trimIndent())
            .asJson()
    }
}