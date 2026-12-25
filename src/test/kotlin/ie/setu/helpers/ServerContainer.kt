package ie.setu.helpers
import ie.setu.config.ServerConfig

/**
 * Server container
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new ServerContainer
 */
object ServerContainer {

    val instance by lazy {
        startServerContainer()
    }

    private fun startServerContainer() = ServerConfig().startJavalinService()

}