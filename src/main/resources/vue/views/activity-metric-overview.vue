<template id="activity-metric-overview">
  <app-layout>
    <div class="card shadow-sm border-0 mb-4">
      <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
        <h5 class="mb-0 fw-bold">Activity Metrics</h5>
        <button class="btn btn-primary btn-sm rounded-pill px-3" @click="hideForm = !hideForm">
          <i class="fa fa-plus me-1"></i> Add Metric
        </button>
      </div>

      <div class="card-body" :class="{ 'd-none': hideForm }">
        <form id="addActivityMetric">
          <div class="row g-3">
            <div class="col-md-3">
              <label class="form-label small text-muted">Description</label>
              <input type="text" class="form-control" v-model="formData.description" placeholder="Description"/>
            </div>
            <div class="col-md-3">
              <label class="form-label small text-muted">Calories</label>
              <input type="number" class="form-control" v-model.number="formData.calories" placeholder="Calories"/>
            </div>
            <div class="col-md-3">
              <label class="form-label small text-muted">Electrolytes</label>
              <input type="number" class="form-control" v-model.number="formData.electrolytes" placeholder="Electrolytes"/>
            </div>
            <div class="col-md-3">
              <label class="form-label small text-muted">Water</label>
              <input type="number" class="form-control" v-model.number="formData.water" placeholder="Water"/>
            </div>
          </div>
          <button type="button" class="btn btn-success mt-3" @click="addActivityMetric()">Add Metric</button>
        </form>
      </div>
    </div>

    <div class="card shadow-sm border-0">
      <div class="list-group list-group-flush">
        <div class="list-group-item d-flex justify-content-between align-items-center py-3"
             v-for="(metric, index) in activityMetrics" :key="index">
          <div>
            <a :href="`/activity-metrics/${metric.id}`" class="fw-semibold text-decoration-none text-primary">
              {{ metric.description }}
            </a>
            <span class="text-muted ms-2">
              ({{ metric.calories }} kcal, {{ metric.electrolytes }} electrolytes, {{ metric.water }} water)
            </span>
          </div>
          <div class="d-flex gap-2">
            <a :href="`/activity-metrics/${metric.id}`"
               class="btn btn-sm btn-outline-primary icon-btn" title="Edit">
              <i class="fa fa-pencil"></i>
            </a>
            <button class="btn btn-sm btn-outline-danger icon-btn" title="Delete"
                    @click="deleteActivityMetric(metric, index)">
              <i class="fas fa-trash"></i>
            </button>
          </div>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("activity-metric-overview", {
  template: "#activity-metric-overview",
  data: () => ({
    activityMetrics: [],
    formData: {},
    hideForm: true,
  }),
  created() {
    this.fetchActivityMetrics();
  },
  methods: {
    fetchActivityMetrics: function () {
      axios.get("/api/activity-metrics")
          .then(res => this.activityMetrics = res.data || [])
          .catch(() => this.activityMetrics = []);
    },
    deleteActivityMetric: function (metric, index) {
      if (confirm('Delete this activity metric?')) {
        axios.delete(`/api/activity-metrics/${metric.id}`)
            .then(() => this.activityMetrics.splice(index, 1))
            .catch(error => console.log(error));
      }
    },
    addActivityMetric: function () {
      const f = this.formData;

      // 判断每个输入框是否为空
      if (!f.description || String(f.description).trim() === "") {
        alert("Please enter Description.");
        return;
      }
      if (f.calories === null || f.calories === undefined || f.calories === "") {
        alert("Please enter Calories.");
        return;
      }
      if (f.electrolytes === null || f.electrolytes === undefined || f.electrolytes === "") {
        alert("Please enter Electrolytes.");
        return;
      }
      if (f.water === null || f.water === undefined || f.water === "") {
        alert("Please enter Water.");
        return;
      }

      axios.post("/api/activity-metrics", {
        description: String(f.description).trim(),
        calories: Number(f.calories),
        electrolytes: Number(f.electrolytes),
        water: Number(f.water)
      })
          .then(response => {
            this.activityMetrics.push(response.data);
            this.formData = {};
            this.hideForm = true;
          })
          .catch(error => console.log(error));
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