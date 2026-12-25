package ie.setu.repository

import ie.setu.domain.User
import ie.setu.domain.db.Users
import ie.setu.domain.repository.UserDAO
import ie.setu.helpers.nonExistingEmail
import ie.setu.helpers.users
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
val user1 = users[0]
val user2 = users[1]
val user3 = users[2]

/**
 * User dao test
 *
 * @constructor Creates a new UserDAOTest
 */
class UserDAOTest {

    /**
     * Companion object — holds factory methods and constants for the enclosing class.
     *
     * @constructor Creates a new Companion
     */
    companion object {

        /**
         * Initialises the in memory database connection
         *
         *///Make a connection to a local, in memory H2 database.
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    /**
     * Populate user table
     *
     * @return the user dao
     */
    internal fun populateUserTable(): UserDAO{
        SchemaUtils.create(Users)
        val userDAO = UserDAO()
        userDAO.save(user1)
        userDAO.save(user2)
        userDAO.save(user3)
        return userDAO
    }

    /**
     * Creates a new users
     *
     * @constructor Creates a new CreateUsers
     */
    @Nested
    inner class CreateUsers {

        /**
         * Multiple users added to table can be retrieved successfully
         *
         */
        @Test
        fun `multiple users added to table can be retrieved successfully`() {
            transaction {
                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()
                //Act & Assert
                assertEquals(3, userDAO.getAll().size)
                assertEquals(user1, userDAO.findById(user1.id))
                assertEquals(user2, userDAO.findById(user2.id))
                assertEquals(user3, userDAO.findById(user3.id))
            }
        }
    }

    /**
     * Returns the users
     *
     * @constructor Creates a new ReadUsers
     */
    @Nested
    inner class ReadUsers {

        /**
         * Getting all users from a populated table returns all rows
         *
         */
        @Test
        fun `getting all users from a populated table returns all rows`() {
            transaction {
                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(3, userDAO.getAll().size)
            }
        }

        /**
         * Returns the user by id that doesn't exist, results in no user returned
         *
         */
        @Test
        fun `get user by id that doesn't exist, results in no user returned`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(null, userDAO.findById(4))
            }
        }

        /**
         * Returns the user by id that exists, results in a correct user returned
         *
         */
        @Test
        fun `get user by id that exists, results in a correct user returned`() {
            transaction {
                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(user3, userDAO.findById(user3.id))
            }

        }

        /**
         * Returns the all users over empty table returns none
         *
         */
        @Test
        fun `get all users over empty table returns none`() {
            transaction {

                //Arrange - create and setup userDAO object
                SchemaUtils.create(Users)
                val userDAO = UserDAO()

                //Act & Assert
                assertEquals(0, userDAO.getAll().size)
            }
        }

        /**
         * Returns the user by email that doesn't exist, results in no user returned
         *
         */
        @Test
        fun `get user by email that doesn't exist, results in no user returned`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(null, userDAO.findByEmail(nonExistingEmail))
            }
        }

        /**
         * Returns the user by email that exists, results in correct user returned
         *
         */
        @Test
        fun `get user by email that exists, results in correct user returned`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(user2, userDAO.findByEmail(user2.email))
            }
        }

    }

    /**
     * Removes the users
     *
     * @constructor Creates a new DeleteUsers
     */
    @Nested
    inner class DeleteUsers {

        /**
         * Deleting a non existant user in table results in no deletion
         *
         */
        @Test
        fun `deleting a non-existant user in table results in no deletion`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(3, userDAO.getAll().size)
                userDAO.delete(4)
                assertEquals(3, userDAO.getAll().size)
            }
        }

        /**
         * Deleting an existing user in table results in record being deleted
         *
         */
        @Test
        fun `deleting an existing user in table results in record being deleted`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                assertEquals(3, userDAO.getAll().size)
                userDAO.delete(user3.id)
                assertEquals(2, userDAO.getAll().size)
            }
        }
    }

    /**
     * Sets the users
     *
     * @constructor Creates a new UpdateUsers
     */
    @Nested
    inner class UpdateUsers {

        /**
         * Updating existing user in table results in successful update
         *
         */
        @Test
        fun `updating existing user in table results in successful update`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                val user3Updated = User(3, "new username", "new@email.ie", password = "123456")
                userDAO.update(user3.id, user3Updated)
                assertEquals(user3Updated, userDAO.findById(3))
            }
        }

        /**
         * Updating non existant user in table results in no updates
         *
         */
        @Test
        fun `updating non-existant user in table results in no updates`() {
            transaction {

                //Arrange - create and populate table with three users
                val userDAO = populateUserTable()

                //Act & Assert
                val user4Updated = User(4, "new username", "new@email.ie", password = "123")
                userDAO.update(4, user4Updated)
                assertEquals(null, userDAO.findById(4))
                assertEquals(3, userDAO.getAll().size)
            }
        }
    }

}
