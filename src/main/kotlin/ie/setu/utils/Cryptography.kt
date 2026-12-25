package ie.setu.utils
import at.favre.lib.crypto.bcrypt.BCrypt

// 注册 / 改密时调用：返回存进数据库的 password_hash
fun hash(rawPassword: String, cost: Int = 12): String {
    return BCrypt.withDefaults().hashToString(cost, rawPassword.toCharArray())
}

// 登录校验时调用：返回 true 表示密码匹配
fun verify(rawPassword: String, storedHash: String): Boolean {
    val result = BCrypt.verifyer().verify(rawPassword.toCharArray(), storedHash)
    return result.verified
}