package ie.setu.domain

/**
 * User
 * Data class — a value holder; `equals`, `hashCode`, `toString` and `copy` are generated.
 *
 * @constructor Creates a new User
 * @property id
 * @property name
 * @property email
 */
data class User (var id: Int, var name: String, var email: String,var password: String)