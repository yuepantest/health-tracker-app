package ie.setu.domain.repository

import ie.setu.domain.User
import ie.setu.domain.db.Users
import ie.setu.utils.mapToUser
import jnr.posix.Passwd
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

/**
 * User dao
 *
 * @constructor Creates a new UserDAO
 */
class UserDAO {

    /**
     * Returns the all
     *
     * @return the array list
     */
    fun getAll(): ArrayList<User> {
        val userList: ArrayList<User> = arrayListOf()
        transaction {
            Users.selectAll().map {
                userList.add(mapToUser(it))
            }
        }
        return userList
    }

    /**
     * Returns the by id
     *
     * @param id
     * @return the user
     */
    fun findById(id: Int): User? {
        return transaction {
            Users.selectAll().where { Users.id eq id }.map { mapToUser(it) }.firstOrNull()
        }
    }

    /**
     * Sets
     *
     * @param user
     * @return the int
     */
    fun save(user: User): Int? {
        /**
         * Saves a user if the email is not already registered.
         * Returns the new user id, or null if email already exists.
         */
        return transaction {
            // 1. whether the email has been registered?
            val existing = Users.selectAll().where { Users.email eq user.email }.map { mapToUser(it) }.firstOrNull()
            if (existing != null) {
                return@transaction null
            }
            // 2. add
            Users.insert {
                it[name] = user.name
                it[email] = user.email
                it[password] = user.password

            }[Users.id]
        }
    }

    /**
     * Returns the by email
     *
     * @param email
     * @return the user
     */
    fun findByEmail(email: String): User? {
        return transaction {
            Users.selectAll().where { Users.email eq email }.map { mapToUser(it) }.firstOrNull()
        }
    }

    /**
     * Removes
     *
     * @param id
     * @return the int
     */
    fun delete(id: Int): Int {
        return transaction {
            Users.deleteWhere { Users.id eq id }
        }
    }

    /**
     * Sets
     *
     * @param id
     * @param user
     * @return the int
     */
    fun update(id: Int, user: User): Int {
        return transaction {
            Users.update({
                Users.id eq id
            }) {
                it[name] = user.name
                it[email] = user.email
            }
        }
    }

    fun login(email: String): User? {
        return transaction {
            Users.selectAll().where { Users.email eq email }.map { mapToUser(it) }.firstOrNull()
        }
    }
}
