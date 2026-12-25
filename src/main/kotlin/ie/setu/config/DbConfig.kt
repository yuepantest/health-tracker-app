package ie.setu.config

import ie.setu.domain.db.Activities
import ie.setu.domain.db.ActivityMetrics
import ie.setu.domain.db.Users
import ie.setu.utils.hash
import io.github.oshai.kotlinlogging.KotlinLogging
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.postgresql.util.PSQLException

class DbConfig {

    private val logger = KotlinLogging.logger {}
    private lateinit var dbConfig: Database

    fun getDbConnection(): Database {

        val rawHost = System.getenv("POSTGRESQL_HOST") ?: "localhost"
        val PGHOST = rawHost.substringAfterLast("://")
        val PGPORT = System.getenv("POSTGRESQL_SERVICE_PORT") ?: "5432"
        val PGDATABASE = System.getenv("POSTGRESQL_DATABASE") ?: ""
        val PGUSER = System.getenv("POSTGRESQL_USER") ?: "sa"
        val PGPASSWORD = System.getenv("POSTGRESQL_PASSWORD") ?: ""

        try {
            logger.info { "Starting DB Connection...PGHOST: $PGHOST" }

            if (PGHOST == "localhost") {
                logger.info { "Using local h2 instance for development." }
                dbConfig = Database.connect(
                    url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
                    driver = "org.h2.Driver",
                    user = PGUSER,
                    password = PGPASSWORD
                )
                transaction {
                    SchemaUtils.create(Users)
                    SchemaUtils.create(Activities)
                    SchemaUtils.create(ActivityMetrics)
                    // 初始化数据（只在表为空时插入，避免重复）
                    if (Users.selectAll().empty()) {
                        Users.insert {
                            it[name] = "Alice"
                            it[email] = "alice@example.com"
                            it[password] = hash("123456")
                        }
                        Users.insert {
                            it[name] = "Bob"
                            it[email] = "bob@example.com"
                            it[password] = hash("666666")
                        }
                        Users.insert {
                            it[name] = "PanYue"
                            it[email] = "yuepantest@gmail.com"
                            it[password] = hash("111111")
                        }
                    }
                    val usersList = transaction {
                        Users.selectAll().map { row ->
                            mapOf(
                                "id" to row[Users.id],
                                "name" to row[Users.name],
                                "email" to row[Users.email],
                                "password" to row[Users.password]
                            )
                        }
                    }
                    logger.info { "Local H2 users: $usersList" }
                    if (ActivityMetrics.selectAll().empty()) {
                        ActivityMetrics.insert {
                            it[description] = "swimming"
                            it[calories] = 235
                            it[electrolytes] = 250
                            it[water] = 275
                        }
                        ActivityMetrics.insert {
                            it[description] = "running"
                            it[calories] = 400
                            it[electrolytes] = 350
                            it[water] = 400
                        }
                        ActivityMetrics.insert {
                            it[description] = "cycling"
                            it[calories] = 200
                            it[electrolytes] = 260
                            it[water] = 300
                        }
                    }
                }
            } else {
                logger.info { "Using remote PostgreSQL instance." }
                // JDBC connection string format
                val dbUrl = "jdbc:postgresql://$rawHost:$PGPORT/$PGDATABASE"

                dbConfig = Database.connect(
                    url = dbUrl, driver = "org.postgresql.Driver", user = PGUSER, password = PGPASSWORD
                )
            }

            transaction {
                exec("SELECT 1;") // Forces a real connection to test validity
            }
            logger.info { "DB Connected Successfully to $PGDATABASE at $rawHost:$PGPORT" }

        } catch (e: PSQLException) {
            logger.error(e) { "Error in DB Connection: ${e.message}" }
            logger.info { "Env vars used: host=$PGHOST, port=$PGPORT, user=$PGUSER, db=$PGDATABASE" }
        }

        return dbConfig
    }
}
