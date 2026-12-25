<template id="activity-overview">
  <app-layout>
    <div class="card shadow-sm border-0">
      <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
        <h5 class="mb-0 fw-bold">Activities</h5>
      </div>

      <div class="card-body p-0">
        <div v-if="activities.length === 0" class="p-4 text-muted">
          No activities yet...
        </div>

        <div class="table-responsive" v-if="activities.length > 0">
          <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
              <th>ID</th>
              <th>Description</th>
              <th>User</th>
              <th>Duration</th>
              <th>Intensity</th>
              <th>Calories</th>
              <th>Electrolytes</th>
              <th>Water</th>
              <th>Started</th>
              <th>Ended</th>
              <th></th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="activity in activities" :key="activity.id">
              <td>{{ activity.id }}</td>
              <td>{{ activity.description }}</td>
              <td>
                <a v-if="activity.userId" :href="`/users/${activity.userId}`"
                   class="text-decoration-none">
                  UserID: {{ activity.userId }}
                </a>
                <span v-else>-</span>
              </td>
              <td>{{ activity.duration }}h per day</td>
              <td>{{ formatIntensity(activity.intensity) }}</td>
              <td>{{ activity.calories }} kcal</td>
              <td>{{ activity.electrolytes }} mg</td>
              <td>{{ activity.water }} ml</td>
              <td>{{ formatDate(activity.started) }}</td>
              <td>{{ formatDate(activity.dateEnded) }}</td>
              <td class="text-end">
                <a :href="`/activities/${activity.id}`"
                   class="btn btn-sm btn-outline-primary icon-btn me-1" title="View">
                  <i class="fa fa-eye"></i>
                </a>
                <button class="btn btn-sm btn-outline-danger icon-btn" title="Delete"
                        @click="deleteActivity(activity, $index)">
                  <i class="fas fa-trash"></i>
                </button>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("activity-overview", {
  template: "#activity-overview",
  data: () => ({
    activities: [],
  }),
  created() {
    this.fetchActivities();
  },
  methods: {
    fetchActivities: function () {
      axios.get("/api/activities")
          .then(res => this.activities = res.data || [])
          .catch(error => console.log(error));
    },
    formatDate: function (value) {
      if (!value) return "-";
      const d = new Date(value);
      return isNaN(d) ? value : d.toLocaleDateString();
    },
    formatIntensity: function (value) {
      if (value === 1) return "Low";
      if (value === 2) return "Medium";
      if (value === 3) return "High";
      return value ?? "-";
    },
    deleteActivity: function (activity, index) {
      if (confirm("Are you sure you want to delete this activity?")) {
        axios.delete(`/api/activities/${activity.id}`)
            .then(() => this.activities.splice(index, 1))
            .catch(error => console.log(error));
      }
    }
  }
});
</script>

<style>
.icon-btn {
  width: 34px;
  height: 34px;
  border-radius: 50% !important;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 !important;
}
</style>