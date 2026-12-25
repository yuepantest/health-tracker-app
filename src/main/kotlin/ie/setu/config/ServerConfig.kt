package ie.setu.config

import ie.setu.controllers.ActivityController
import ie.setu.controllers.ActivityMetricController
import ie.setu.controllers.UserController
import ie.setu.utils.jsonObjectMapper
import io.javalin.Javalin
import io.javalin.config.JavalinConfig
import io.javalin.json.JavalinJackson
import io.javalin.plugin.bundled.JavalinVuePlugin
import io.javalin.vue.VueComponent

/**
 * Server config
 *
 * @constructor Creates a new ServerConfig
 */
class ServerConfig {

    /**
     * Starts the javalin service
     *
     * @return the javalin
     */
    fun startJavalinService(): Javalin {
        val app = Javalin.create { config ->
            config.jsonMapper(
                JavalinJackson(jsonObjectMapper())
            )
            config.registerPlugin(
                JavalinVuePlugin { vue ->
                    vue.vueInstanceNameInJs = "app"
                })
            config.staticFiles.add("/META-INF/resources")
            config.routes.exception(Exception::class.java) { e, ctx ->
                e.printStackTrace()
            }
            config.routes.error(404) { ctx ->
                ctx.json("404 - Not Found")
            }
            registerRoutes(config)
        }.start(getRemoteAssignedPort())
        return app
    }

    /**
     * Adds the routes
     *
     * @param config
     */
    private fun registerRoutes(config: JavalinConfig) {
        config.routes.post("/api/login", UserController::login)
        config.routes.get("/api/users", UserController::getAllUsers)
        config.routes.get("/api/users/{user-id}", UserController::getUserByUserId)
        config.routes.post("/api/users", UserController::addUser)
        config.routes.get("/api/users/email/{email}", UserController::getUserByEmail)
        config.routes.delete("/api/users/{user-id}", UserController::deleteUser)
        config.routes.patch("/api/users/{user-id}", UserController::updateUser)
        //activity metrics
        config.routes.get("/api/activity-metrics", ActivityMetricController::getAllActivityMetrics)
        config.routes.get(
            "/api/activity-metrics/{activity-metric-id}", ActivityMetricController::getActivityMetricByActivityMetricId
        )
        config.routes.post("/api/activity-metrics", ActivityMetricController::addActivityMetric)
        config.routes.delete(
            "/api/activity-metrics/{activity-metric-id}",
            ActivityMetricController::deleteActivityMetricByActivityMetricId
        )
        config.routes.patch(
            "/api/activity-metrics/{activity-metric-id}", ActivityMetricController::updateActivityMetric
        )
        // activity
        config.routes.get("/api/activities", ActivityController::getAllActivities)
        config.routes.post("/api/activities", ActivityController::addActivity)
        config.routes.get("/api/users/{user-id}/activities", ActivityController::getActivitiesByUserId)
        config.routes.delete("/api/users/{user-id}/activities", ActivityController::deleteActivityByUserId)
        config.routes.delete("/api/activities/{activity-id}", ActivityController::deleteActivityByActivityId)
        config.routes.patch("/api/activities/{activity-id}", ActivityController::updateActivity)
        config.routes.get("/api/activities/{activity-id}", ActivityController::getActivityByActivityId)

        // The @routeComponent that we added in layout.html earlier will be replaced
        // by the String inside the VueComponent. This means a call to / will load
        // the layout and display our <home-page> component.
        config.routes.get("/", VueComponent("<home-page></home-page>"))
        config.routes.get("/login", VueComponent("<login></login>"))
        config.routes.get("/register", VueComponent("<register></register>"))
        config.routes.get("/account", VueComponent("<account></account>"))
        config.routes.get("/account/{user-id}/dashboard", VueComponent("<dashboard></dashboard>"))
        config.routes.get("/account/{user-id}/activities/add", VueComponent("<activity-add></activity-add>"))

        config.routes.get("/users", VueComponent("<user-overview></user-overview>"))
        config.routes.get("/users/{user-id}", VueComponent("<user-profile></user-profile>"))
        config.routes.get(
            "/users/{user-id}/activities", VueComponent("<user-activity-overview></user-activity-overview>")
        )

        config.routes.get("/activities", VueComponent("<activity-overview></activity-overview>"))
        config.routes.get("/activities/{activity-id}", VueComponent("<activity-profile></activity-profile>"))

        // 新增 activity metrics 页面
        config.routes.get("/activity-metrics", VueComponent("<activity-metric-overview></activity-metric-overview>"))
        config.routes.get(
            "/activity-metrics/{activity-metric-id}",
            VueComponent("<activity-metric-profile></activity-metric-profile>")
        )
    }
    
    /**
     * Returns the remote assigned port
     *
     * @return the int
     */
    private fun getRemoteAssignedPort(): Int {
        val remotePort = System.getenv("PORT")
        return if (remotePort != null) {
            Integer.parseInt(remotePort)
        } else 8080
    }
}
