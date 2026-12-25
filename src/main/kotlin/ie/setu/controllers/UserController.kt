package ie.setu.controllers

import ie.setu.domain.Login
import ie.setu.domain.User
import ie.setu.domain.repository.UserDAO
import ie.setu.utils.hash
import ie.setu.utils.jsonToObject
import ie.setu.utils.verify
import io.javalin.http.Context

/**
 * User controller
 * Singleton object — a single shared instance.
 *
 * @constructor Creates a new UserController
 */
object UserController {

    private val userDao = UserDAO()

    /**
     * Returns the all users
     *
     * @param ctx
     */
    fun getAllUsers(ctx: Context) {
        val users = userDao.getAll()
        if (users.isNotEmpty()) {
            ctx.status(200)
        } else {
            ctx.status(404)
        }
        ctx.json(users)
    }

    /**
     * Returns the user by user id
     *
     * @param ctx
     */
    fun getUserByUserId(ctx: Context) {
        val user = userDao.findById(ctx.pathParam("user-id").toInt())
        if (user != null) {
            ctx.json(user)
            ctx.status(200)
        } else {
            ctx.status(404)
        }
    }

    /**
     * Adds the user
     *
     * @param ctx
     */
    fun addUser(ctx: Context) {
        val user: User = jsonToObject(ctx.body())
        if (user.name.isBlank() || user.email.isBlank() || user.password.isBlank()) {
            ctx.status(400)
            ctx.json(mapOf("error" to "Name and Email are required"))
            return
        }
        user.password = hash(user.password)
        val userId = userDao.save(user)
        if (userId != null) {
            user.id = userId
            ctx.json(user)
            ctx.status(201)
        } else {
            ctx.status(409)
            ctx.json(mapOf("message" to "This email is already registered."))
        }
    }

    /**
     * Returns the user by email
     *
     * @param ctx
     */
    fun getUserByEmail(ctx: Context) {
        val user = userDao.findByEmail(ctx.pathParam("email"))
        if (user != null) {
            ctx.json(user)
            ctx.status(200)
        } else {
            ctx.status(404)
        }
    }

    /**
     * Removes the user
     *
     * @param ctx
     */
    fun deleteUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        if (userDao.delete(userId) != 0) ctx.status(204)
        else ctx.status(404)
    }

    /**
     * Sets the user
     *
     * @param ctx
     */
    fun updateUser(ctx: Context) {
        val user: User = jsonToObject(ctx.body())
        val userId = ctx.pathParam("user-id").toInt()
        if (userDao.update(userId, user) != 0) ctx.status(204)
        else ctx.status(404)
    }

    fun login(ctx: Context) {
        val login: Login = jsonToObject(ctx.body())
        val email = login.email
        val password = login.password
        if (email.isBlank() || password.isBlank()) {
            ctx.status(400)
        } else {
            val user = userDao.login(email)
            if (user != null && verify(password, user.password)) {
                user.password = ""
                ctx.json(user)
                ctx.status(200)
            } else {
                ctx.status(401)
                ctx.json(mapOf("message" to "Email or Password is incorrect"))
            }
        }

    }

}