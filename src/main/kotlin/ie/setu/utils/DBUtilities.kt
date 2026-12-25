package ie.setu.utils

import ie.setu.domain.Activity
import ie.setu.domain.ActivityMetric
import ie.setu.domain.User
import ie.setu.domain.db.Activities
import ie.setu.domain.db.ActivityMetrics
import ie.setu.domain.db.Users
import org.jetbrains.exposed.sql.ResultRow

/**
 * Converts the to user
 *
 * @param it
 * @return the user
 */
fun mapToUser(it: ResultRow) = User(
    id = it[Users.id],
    name = it[Users.name],
    email = it[Users.email],
    password = it[Users.password]
)

/**
 * Converts the to activity
 *
 * @param it
 * @return the activity
 */
fun mapToActivity(it: ResultRow) = Activity(
    id = it[Activities.id],
    description = it[Activities.description],
    userId = it[Activities.userId],
    activityMetricId = it[Activities.activityMetricId],
    duration = it[Activities.duration],
    started = it[Activities.started],
    dateEnded = it[Activities.dateEnded],
    intensity = it[Activities.intensity],
    calories = it[Activities.calories],
    electrolytes = it[Activities.electrolytes],
    water = it[Activities.water],
)

fun mapToActivityMetric(it: ResultRow) = ActivityMetric(
    id = it[ActivityMetrics.id],
    description = it[ActivityMetrics.description],
    calories = it[ActivityMetrics.calories],
    electrolytes = it[ActivityMetrics.electrolytes],
    water = it[ActivityMetrics.water]
)
