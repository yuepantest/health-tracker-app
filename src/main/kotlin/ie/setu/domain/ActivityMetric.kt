package ie.setu.domain

data class ActivityMetric(
    var id: Int,
    var description: String,
    var calories: Int,
    var electrolytes: Int,
    var water: Int,
)
