<template id="home-page">
  <app-layout>
    <div class="row g-4">
      <div class="col-md-4">
        <div class="card h-100">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0 fw-bold">Registered Users</h5>
          </div>
          <div class="card-body">
            <h3 class="fw-bold text-primary mb-2">{{ users.length }}</h3>
            <p class="text-muted small mb-3">Total users in the system</p>
            <a href="/users" class="btn btn-primary">More Details...</a>
          </div>
        </div>
      </div>

      <div class="col-md-4">
        <div class="card h-100">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0 fw-bold">Total Activity Metrics</h5>
          </div>
          <div class="card-body">
            <h3 class="fw-bold text-primary mb-2">{{ activityMetrics.length }}</h3>
            <p class="text-muted small mb-3">Available activity metric types</p>
            <a href="/activity-metrics" class="btn btn-primary">More Details...</a>
          </div>
        </div>
      </div>

      <div class="col-md-4">
        <div class="card h-100">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0 fw-bold">Total Activities</h5>
          </div>
          <div class="card-body">
            <h3 class="fw-bold text-primary mb-2">{{ activities.length }}</h3>
            <p class="text-muted small mb-3">All activities logged</p>
            <a href="/activities" class="btn btn-primary">More Details...</a>
          </div>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component('home-page', {
  template: "#home-page",
  data: () => ({
    users: [],
    activities: [],
    activityMetrics: []
  }),
  created() {
    axios.get("/api/users")
        .then(res => this.users = res.data || [])
        .catch(() => this.users = []);
    axios.get("/api/activities")
        .then(res => this.activities = res.data || [])
        .catch(() => this.activities = []);
    axios.get("/api/activity-metrics")
        .then(res => this.activityMetrics = res.data || [])
        .catch(() => this.activityMetrics = []);
  }
});
</script>