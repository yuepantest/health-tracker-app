package ie.setu.repository

import ie.setu.domain.ActivityMetric
import ie.setu.domain.db.ActivityMetrics
import ie.setu.domain.repository.ActivityMetricDAO
import ie.setu.helpers.activityMetrics
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

val metric1 = activityMetrics[0]
val metric2 = activityMetrics[1]
val metric3 = activityMetrics[2]

class ActivityMetricDAOTest {

    companion object {
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:metric_test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    internal fun populateActivityMetricTable(): ActivityMetricDAO {
        SchemaUtils.create(ActivityMetrics)
        val metricDAO = ActivityMetricDAO()
        metricDAO.save(metric1)
        metricDAO.save(metric2)
        metricDAO.save(metric3)
        return metricDAO
    }

    @Nested
    inner class CreateActivityMetrics {
        @Test
        fun `multiple activity metrics added to table can be retrieved successfully`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                assertEquals(3, metricDAO.getAll().size)
                assertEquals(metric1, metricDAO.findByActivityMetricId(metric1.id))
                assertEquals(metric2, metricDAO.findByActivityMetricId(metric2.id))
                assertEquals(metric3, metricDAO.findByActivityMetricId(metric3.id))
            }
        }
    }

    @Nested
    inner class ReadActivityMetrics {
        @Test
        fun `getting all activity metrics from a populated table returns all rows`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                assertEquals(3, metricDAO.getAll().size)
            }
        }

        @Test
        fun `get activity metric by id that doesn't exist, results in no metric returned`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                assertEquals(null, metricDAO.findByActivityMetricId(4))
            }
        }

        @Test
        fun `get activity metric by id that exists, results in a correct metric returned`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                assertEquals(metric3, metricDAO.findByActivityMetricId(metric3.id))
            }
        }

        @Test
        fun `get all activity metrics over empty table returns none`() {
            transaction {
                SchemaUtils.create(ActivityMetrics)
                val metricDAO = ActivityMetricDAO()
                assertEquals(0, metricDAO.getAll().size)
            }
        }
    }

    @Nested
    inner class UpdateActivityMetrics {
        @Test
        fun `updating existing activity metric in table results in successful update`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                val metric3Updated = ActivityMetric(
                    id = 3,
                    description = "Updated Metric",
                    calories = 500,
                    electrolytes = 400,
                    water = 300
                )
                metricDAO.updateByActivityMetricId(metric3.id, metric3Updated)
                assertEquals(metric3Updated, metricDAO.findByActivityMetricId(3))
            }
        }

        @Test
        fun `updating non-existent activity metric in table results in no updates`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                val metric4Updated = ActivityMetric(
                    id = 4,
                    description = "Updated Metric",
                    calories = 500,
                    electrolytes = 400,
                    water = 300
                )
                metricDAO.updateByActivityMetricId(4, metric4Updated)
                assertEquals(null, metricDAO.findByActivityMetricId(4))
                assertEquals(3, metricDAO.getAll().size)
            }
        }
    }

    @Nested
    inner class DeleteActivityMetrics {
        @Test
        fun `deleting a non-existent activity metric in table results in no deletion`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                assertEquals(3, metricDAO.getAll().size)
                metricDAO.deleteByActivityMetricId(4)
                assertEquals(3, metricDAO.getAll().size)
            }
        }

        @Test
        fun `deleting an existing activity metric in table results in record being deleted`() {
            transaction {
                val metricDAO = populateActivityMetricTable()
                assertEquals(3, metricDAO.getAll().size)
                metricDAO.deleteByActivityMetricId(metric3.id)
                assertEquals(2, metricDAO.getAll().size)
            }
        }
    }
}