package ie.setu.domain.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

/**
 * Activities
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new Activities
 */
object Activities : Table("activities") {
    val id = integer("id").autoIncrement()
    val description = varchar("description", 100)
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val activityMetricId = integer("activity_metric_id").references(ActivityMetrics.id, onDelete = ReferenceOption.CASCADE)
    val duration = double("duration")
    val started = datetime("started")
    val dateEnded = datetime("date_ended")
    val intensity = integer("intensity")
    val calories = integer("calories")
    val electrolytes = integer("electrolytes")
    val water = integer("water")
    override val primaryKey = PrimaryKey(id, name = "PK_Activities_ID")
}
