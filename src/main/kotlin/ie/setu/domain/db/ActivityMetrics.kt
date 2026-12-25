package ie.setu.domain.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

// SRP - Responsibility is to manage one activity.
//       Database wise, this is the table object.

/**
 * Activities
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new Activities
 */
object ActivityMetrics : Table("ActivityMetrics") {
    val id = integer("id").autoIncrement()
    val description = varchar("description", 100)
    val calories = integer("calories")
    val electrolytes = integer("electrolytes")
    val water = integer("water")
    override val primaryKey = PrimaryKey(id, name = "PK_ActivityMetrics_ID")
}
