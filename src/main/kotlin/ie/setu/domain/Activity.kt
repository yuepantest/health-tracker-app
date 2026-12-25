package ie.setu.domain

import org.joda.time.DateTime

/**
 * Activity
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new Activity
 * @property id
 * @property description
 * @property duration
 * @property calories
 * @property started
 * @property userId the user id
 */
data class Activity(
    var id: Int,
    var userId: Int,
    var activityMetricId: Int,
    var description: String,
    var duration: Double,
    var calories: Int,
    var started: DateTime,
    var intensity: Int,
    var dateEnded: DateTime,
    var electrolytes: Int,
    var water: Int,

)
