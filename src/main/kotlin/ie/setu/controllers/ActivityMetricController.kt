package ie.setu.controllers

import ie.setu.domain.ActivityMetric
import ie.setu.domain.repository.ActivityMetricDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

/**
 * Activity controller
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new ActivityController
 */
object ActivityMetricController {

    private val activityMetricDAO = ActivityMetricDAO()

    /**
     * Returns the activity by activity id
     *
     * @param ctx
     */
    fun getActivityMetricByActivityMetricId(ctx: Context) {
        val activityMetric = activityMetricDAO.findByActivityMetricId((ctx.pathParam("activity-metric-id").toInt()))
        if (activityMetric != null) {
            ctx.json(activityMetric)
            ctx.status(200)
        } else {
            ctx.status(404)
        }
    }

    /**
     * Returns the all activities
     *
     * @param ctx
     */
    fun getAllActivityMetrics(ctx: Context) {
        val activityMetrics = activityMetricDAO.getAll()
        if (activityMetrics.isNotEmpty()) {
            ctx.status(200)
        } else {
            ctx.status(404)
        }
        ctx.json(activityMetrics)
    }


    fun addActivityMetric(ctx: Context) {
        val activityMetric: ActivityMetric = jsonToObject(ctx.body())
        val activityMetricId = activityMetricDAO.save(activityMetric)
        if (activityMetricId != null) {
            activityMetric.id = activityMetricId
            ctx.json(activityMetric)
            ctx.status(201)
        }
    }


    /**
     * Removes the activity by activity id
     *
     * @param ctx
     */
    fun deleteActivityMetricByActivityMetricId(ctx: Context) {
        if (activityMetricDAO.deleteByActivityMetricId(
                ctx.pathParam("activity-metric-id").toInt()
            ) != 0
        ) ctx.status(204)
        else ctx.status(404)
    }

    /**
     * Sets the activity
     *a
     */
    fun updateActivityMetric(ctx: Context) {
        val activityMetric: ActivityMetric = jsonToObject(ctx.body())
        if (activityMetricDAO.updateByActivityMetricId(
                activityMetricId = ctx.pathParam("activity-metric-id").toInt(), activityMetricToUpdate = activityMetric
            ) != 0
        ) ctx.status(204)
        else ctx.status(404)
    }

}