package ie.setu

import ie.setu.config.DbConfig
import ie.setu.config.ServerConfig

/**
 * Main
 *
 */
fun main() {
    DbConfig().getDbConnection()
    ServerConfig().startJavalinService()
}
