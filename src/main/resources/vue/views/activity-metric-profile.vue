<template id="activity-metric-profile">
  <app-layout>
    <div v-if="noActivityMetricFound" class="alert alert-warning">
      We're sorry, we were not able to retrieve this activity metric.
      <a href="/activity-metrics" class="alert-link">View all activity metrics</a>.
    </div>

    <div class="card shadow border-0 rounded-4 overflow-hidden" v-if="!noActivityMetricFound">
      <!-- 顶部标题栏 -->
      <div class="card-header custom-header text-white py-3 px-4">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <h5 class="mb-0 fw-semibold">
              <i class="fa-solid fa-chart-line me-2"></i>Activity Metric Profile
            </h5>
            <small class="opacity-75">View or update this activity metric type</small>
          </div>
          <div class="d-flex gap-2">
            <a href="/activity-metrics" class="btn btn-light btn-sm rounded-pill px-3">
              <i class="fa-solid fa-arrow-left me-1"></i>Back
            </a>
            <button class="btn btn-light btn-sm rounded-pill px-3" @click="updateActivityMetric()">
              <i class="fa-regular fa-floppy-disk me-1"></i>Save
            </button>
            <button class="btn btn-outline-light btn-sm rounded-pill px-3" @click="deleteActivityMetric()">
              <i class="fa-solid fa-trash me-1"></i>Delete
            </button>
          </div>
        </div>
      </div>

      <div class="card-body p-4">
        <form>
          <div class="row g-3">
            <div class="col-md-3">
              <label class="form-label fw-medium small text-muted">Metric ID</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activityMetric.id }}
              </div>
            </div>

            <div class="col-md-9">
              <label class="form-label fw-medium small text-muted">Description</label>
              <input type="text" class="form-control form-control-lg"
                     v-model="activityMetric.description" placeholder="Description"/>
            </div>
          </div>

          <div class="row g-3 mt-2">
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Calories(kcal)</label>
              <input type="number" class="form-control form-control-lg"
                     v-model.number="activityMetric.calories" placeholder="Calories"/>
            </div>
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Electrolytes(mg)</label>
              <input type="number" class="form-control form-control-lg"
                     v-model.number="activityMetric.electrolytes" placeholder="Electrolytes"/>
            </div>
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Water(ml)</label>
              <input type="number" class="form-control form-control-lg"
                     v-model.number="activityMetric.water" placeholder="Water"/>
            </div>
          </div>
        </form>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("activity-metric-profile", {
  template: "#activity-metric-profile",
  data: () => ({
    activityMetric: {},
    noActivityMetricFound: false,
  }),
  created: function () {
    const activityMetricId = this.$javalin.pathParams["activity-metric-id"];
    axios.get(`/api/activity-metrics/${activityMetricId}`)
        .then(res => this.activityMetric = res.data)
        .catch(error => {
          console.log(error);
          this.noActivityMetricFound = true;
        });
  },
  methods: {
    updateActivityMetric: function () {
      const activityMetricId = this.$javalin.pathParams["activity-metric-id"];
      axios.patch(`/api/activity-metrics/${activityMetricId}`, {
        description: this.activityMetric.description,
        calories: this.activityMetric.calories,
        electrolytes: this.activityMetric.electrolytes,
        water: this.activityMetric.water
      }).catch(error => console.log(error));
      alert("Activity metric updated!");
    },
    deleteActivityMetric: function () {
      if (confirm("Do you really want to delete this activity metric?")) {
        const activityMetricId = this.$javalin.pathParams["activity-metric-id"];
        axios.delete(`/api/activity-metrics/${activityMetricId}`)
            .then(() => {
              alert("Activity metric deleted");
              window.location.href = '/activity-metrics';
            })
            .catch(error => console.log(error));
      }
    }
  }
});
</script>

<style>
.custom-header {
  background: linear-gradient(135deg, #0d6efd, #3b82f6);
}
.form-control-lg, .form-select-lg {
  border-radius: 10px;
  font-size: 1rem;
}
.card {
  border-radius: 16px !important;
}
.readonly-box {
  display: flex;
  align-items: center;
  pointer-events: none;
  user-select: none;
  color: #212529;
}
</style>