<template id="user-profile">
  <app-layout>
    <div v-if="noUserFound" class="alert alert-warning">
      We're sorry, we were not able to retrieve this user.
      <a :href="'/users'" class="alert-link">View all users</a>.
    </div>

    <div class="card shadow-sm border-0" v-if="!noUserFound">
      <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
        <h5 class="mb-0 fw-bold">User Profile</h5>
        <div>
          <a href="/users" class="btn btn-primary btn-sm rounded-pill px-3 d-inline-flex align-items-center me-2">
            <i class="fa-solid fa-arrow-left me-1"></i>Back
          </a>
        </div>
      </div>

      <div class="card-body">
        <div class="row g-3">
          <div class="col-md-3">
            <label class="form-label small text-muted">User ID</label>
            <div class="form-control bg-light readonly-box">{{ user.id }}</div>
          </div>
          <div class="col-md-4">
            <label class="form-label small text-muted">Name</label>
            <div class="form-control bg-light readonly-box">{{ user.name }}</div>
          </div>
          <div class="col-md-5">
            <label class="form-label small text-muted">Email</label>
            <div class="form-control bg-light readonly-box">{{ user.email }}</div>
          </div>
        </div>
      </div>

      <div class="card-footer bg-white pb-4">
        <div class="d-flex justify-content-between align-items-center mb-3">
          <p class="text-muted small mb-0" v-if="activities.length === 0">No activities yet...</p>
          <p class="text-muted small mb-0" v-if="activities.length > 0">Activities ({{ activities.length }})</p>
        </div>

        <div class="row g-3" v-if="activities.length > 0">
          <div class="col-12" v-for="activity in activities" :key="activity.id">
            <div class="activity-card border rounded-3 p-3 bg-white shadow-sm">
              <div class="d-flex justify-content-between align-items-start">
                <div>
                  <h6 class="mb-1 fw-bold">{{ activity.description }}</h6>
                  <span class="text-muted small">Activity ID:{{ activity.id }}</span>
                </div>
              </div>

              <div class="row g-2 mt-2 small">
                <div class="col-md-2">
                  <span class="text-muted d-block">Duration</span>
                  <strong>{{ activity.duration }}h</strong>
                </div>
                <div class="col-md-2">
                  <span class="text-muted d-block">Intensity</span>
                  <strong>{{ formatIntensity(activity.intensity) }}</strong>
                </div>
                <div class="col-md-2">
                  <span class="text-muted d-block">Calories</span>
                  <strong>{{ activity.calories }} kcal</strong>
                </div>
                <div class="col-md-2">
                  <span class="text-muted d-block">Electrolytes</span>
                  <strong>{{ activity.electrolytes }} mg</strong>
                </div>
                <div class="col-md-2">
                  <span class="text-muted d-block">Water</span>
                  <strong>{{ activity.water }} ml</strong>
                </div>
                <div class="col-md-2">
                  <span class="text-muted d-block">Metric ID</span>
                  <strong>{{ activity.activityMetricId }}</strong>
                </div>
              </div>

              <div class="row g-2 mt-2 small">
                <div class="col-md-4">
                  <span class="text-muted d-block">Date Started</span>
                  <strong>{{ formatDate(activity.started) }}</strong>
                </div>
                <div class="col-md-4">
                  <span class="text-muted d-block">Date Ended</span>
                  <strong>{{ formatDate(activity.dateEnded) }}</strong>
                </div>
                <div class="col-md-4">
                  <span class="text-muted d-block">Total Days</span>
                  <strong>{{ calcTotalDays(activity.started, activity.dateEnded) }} day(s)</strong>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("user-profile", {
  template: "#user-profile",
  data: () => ({
    user: null,
    noUserFound: false,
    activities: [],
  }),
  created: function () {
    const userId = this.$javalin.pathParams["user-id"];
    const url = `/api/users/${userId}`;
    axios.get(url)
        .then(res => this.user = res.data)
        .catch(error => {
          console.log(error);
          this.noUserFound = true;
        });
    axios.get(url + `/activities`)
        .then(res => this.activities = res.data || [])
        .catch(error => console.log(error));
  },
  methods: {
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
    calcTotalDays: function (started, dateEnded) {
      if (!started || !dateEnded) return 0;
      const start = new Date(started);
      const end = new Date(dateEnded);
      const diff = Math.floor((end - start) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 0;
    },
  }
});
</script>

<style>
.activity-card {
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}
.activity-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(13, 110, 253, 0.08) !important;
}
.readonly-box {
  display: flex;
  align-items: center;
  pointer-events: none;
  user-select: none;
  color: #212529;
}
</style>