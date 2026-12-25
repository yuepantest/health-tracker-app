package ie.setu.config

import io.javalin.Javalin
import io.javalin.config.JavalinConfig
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

            // Allow the front-end app (a different domain on OpenShift) to call this REST API.
            // To test quickly you can replace the rule with: it.anyHost()
            config.bundledPlugins.enableCors { cors ->
                cors.addRule {
                    it.allowHost("https://health-tracker-app-git-agile-26-pan-yue.apps.ocp-rh-ai.waltoninstitute.ie")
                }
            }

            config.registerPlugin(
                JavalinVuePlugin { vue ->
                    vue.vueInstanceNameInJs = "app"
                })
            config.staticFiles.add("/META-INF/resources")

            // Return a real 500 instead of an empty 200 when something goes wrong
            config.routes.exception(Exception::class.java) { e, ctx ->
                e.printStackTrace()
                ctx.status(500).json("500 - Internal Server Error")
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

        // activity metrics pages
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