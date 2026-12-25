package ie.setu.helpers

import ie.setu.domain.Activity
import ie.setu.domain.ActivityMetric
import ie.setu.domain.User
import ie.setu.domain.db.Activities
import ie.setu.domain.db.ActivityMetrics
import ie.setu.domain.db.Users
import ie.setu.domain.repository.ActivityDAO
import ie.setu.domain.repository.ActivityMetricDAO
import ie.setu.domain.repository.UserDAO
import ie.setu.utils.mapToActivityMetric
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.deleteAll
import org.joda.time.DateTime

val nonExistingEmail = "112233445566778testUser@xxxxx.xx"
val validName = "Test User 1"
val validEmail = "testuser1@test.com"
val updatedDescription = "Updated Description"
val updatedDuration = 30.0
val updatedCalories = 945
val updatedStarted = DateTime.parse("2020-06-11T05:59:27.258Z")

val users = arrayListOf(
    User(name = "Alice Wonderland", email = "alice@wonderland.com", id = 1, password = "123456"),
    User(name = "Bob Cat", email = "bob@cat.ie", id = 2, password = "123456"),
    User(name = "Mary Contrary", email = "mary@contrary.com", id = 3, password = "123456"),
    User(name = "Carol Singer", email = "carol@singer.com", id = 4, password = "123456")
)
val activityMetrics = arrayListOf(
    ActivityMetric(id = 1, description = "Running", calories = 200, electrolytes = 100, water = 300),
    ActivityMetric(
        id = 2, description = "Cycling", calories = 210, electrolytes = 300, water = 400
    ),
    ActivityMetric(
        id = 3, description = "Swimming", calories = 230, electrolytes = 290, water = 300
    ),
)
val activities = arrayListOf(
    Activity(
        id = 1,
        description = "Running",
        duration = 22.0,
        calories = 230,
        started = DateTime.now(),
        userId = 1,
        activityMetricId = 1,
        intensity = 1,
        dateEnded = DateTime.now().plusWeeks(1),
        electrolytes = 200,
        water = 100
    ), Activity(
        id = 2,
        description = "Hopping",
        duration = 10.5,
        calories = 80,
        started = DateTime.now(),
        userId = 1,
        activityMetricId = 1,
        intensity = 2,
        dateEnded = DateTime.now().plusWeeks(1),
        electrolytes = 200,
        water = 100
    ), Activity(
        id = 3,
        description = "Walking",
        duration = 12.0,
        calories = 120,
        started = DateTime.now(),
        userId = 2,
        activityMetricId = 1,
        intensity = 2,
        dateEnded = DateTime.now().plusWeeks(1),
        electrolytes = 200,
        water = 100
    )
)

/**
 * Populate user table
 *
 * @return the user dao
 */
fun populateUserTable(): UserDAO {
    SchemaUtils.create(Users)
    val userDAO = UserDAO()
    Users.deleteAll()
    userDAO.save(users[0])
    userDAO.save(users[1])
    userDAO.save(users[2])
    return userDAO
}

/**
 * Populate activity table
 *
 * @return the activity dao
 */
fun populateActivityTable(): ActivityDAO {
    SchemaUtils.create(Activities)
    val activityDAO = ActivityDAO()
    activityDAO.save(activities[0])
    activityDAO.save(activities[1])
    activityDAO.save(activities[2])
    return activityDAO
}

fun populateActivityMetricTable(): ActivityMetricDAO {
    SchemaUtils.create(ActivityMetrics)
    val activityMetricDAO = ActivityMetricDAO()
    activityMetricDAO.save(activityMetrics[0])
    activityMetricDAO.save(activityMetrics[1])
    activityMetricDAO.save(activityMetrics[2])
    return activityMetricDAO
}
