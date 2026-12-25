package ie.setu.domain.db

import org.jetbrains.exposed.sql.Table

/**
 * Users
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new Users
 */
object Users : Table("users"){
    val id= integer("id").autoIncrement()
    val name = varchar("name", 100)
    val email = varchar("email", 225)
    val password = varchar("password",225)
    override val primaryKey = PrimaryKey(id, name = "PK_Users_Id")
}