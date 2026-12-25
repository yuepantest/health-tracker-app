<template id="activity-add">
  <app-layout>
    <div class="card shadow border-0 rounded-4 overflow-hidden">
      <!-- 顶部标题栏 -->
      <div class="card-header custom-header text-white py-3 px-4">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <h5 class="mb-0 fw-semibold"><i class="fa-solid fa-plus-circle me-2"></i>Add Activity</h5>
            <small class="opacity-75">Create a new activity for you</small>
          </div>
          <a :href="backUrl" class="btn btn-light btn-sm rounded-pill px-3">
            <i class="fa-solid fa-arrow-left me-1"></i>Back
          </a>
        </div>
      </div>

      <div class="card-body p-4">
        <form id="addActivity">
          <!-- 第一排 -->
          <div class="row g-3">
            <div class="col-md-6">
              <label class="form-label fw-medium small text-muted">Activity Metric</label>
              <select class="form-select form-select-lg"
                      v-model.number="formData.activityMetricId"
                      @change="recalculate">
                <option :value="null" disabled>Select an activity metric</option>
                <option v-for="metric in activityMetrics" :key="metric.id" :value="metric.id">
                  {{ metric.description }}
                </option>
              </select>
            </div>

            <div class="col-md-3">
              <label class="form-label fw-medium small text-muted">User Name</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ user ? user.name : '' }}
              </div>
            </div>

            <div class="col-md-3">
              <label class="form-label fw-medium small text-muted">User ID</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ formData.userId }}
              </div>
            </div>
          </div>

          <!-- 第二排 -->
          <div class="row g-3 mt-2">
            <div class="col-md-6">
              <label class="form-label fw-medium small text-muted">
                Duration <span class="fw-normal">(How many hours per day)</span>
              </label>
              <select class="form-select form-select-lg"
                      v-model.number="formData.duration">
                <option :value="null" disabled>Select duration</option>
                <option :value="1">1 hour</option>
                <option :value="2">2 hours</option>
                <option :value="3">3 hours</option>
                <option :value="4">4 hours</option>
                <option :value="5">5 hours</option>
              </select>
            </div>

            <div class="col-md-6">
              <label class="form-label fw-medium small text-muted">Intensity</label>
              <select class="form-select form-select-lg"
                      v-model.number="formData.intensity"
                      @change="recalculate">
                <option :value="null" disabled>Select intensity</option>
                <option :value="1">Low</option>
                <option :value="2">Medium</option>
                <option :value="3">High</option>
              </select>
            </div>
          </div>

          <!-- 第三排 -->
          <div class="row g-3 mt-2 align-items-end">
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Date Started</label>
              <input type="date" class="form-control form-control-lg"
                     v-model="formData.started"/>
            </div>

            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Date Ended</label>
              <input type="date" class="form-control form-control-lg"
                     v-model="formData.dateEnded"
                     :min="formData.started"
                     @change="validateDates"/>
            </div>

            <div class="col-md-4" v-if="totalDays > 0">
              <label class="form-label fw-medium small text-muted">Total Days</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ totalDays }} day(s)
              </div>
            </div>
          </div>

          <!-- 计算结果 -->
          <div class="row g-3 mt-3">
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Calories</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ formData.calories ?? 0 }}
              </div>
            </div>
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Electrolytes</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ formData.electrolytes ?? 0 }}
              </div>
            </div>
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Water</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ formData.water ?? 0 }}
              </div>
            </div>
          </div>

          <div class="d-flex justify-content-end mt-4">
            <button type="button" class="btn btn-primary btn-lg rounded-pill px-4"
                    @click="addActivity()">
              <i class="fa-solid fa-check me-2"></i>Add Activity
            </button>
          </div>
        </form>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("activity-add", {
  template: "#activity-add",
  data: () => ({
    activityMetrics: [],
    user: null,
    formData: {},
  }),
  computed: {
    totalDays() {
      if (!this.formData.started || !this.formData.dateEnded) return 0;
      const start = new Date(this.formData.started);
      const end = new Date(this.formData.dateEnded);
      const diff = Math.floor((end - start) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 0;
    },
    backUrl() {
      return '/account';
    }
  },
  created() {
    // 1. 先尝试从 query 参数获取 userId
    const params = new URLSearchParams(window.location.search);
    let userId = params.get("userId");

    // 2. 再尝试从 Javalin pathParams 获取
    if (!userId && this.$javalin && this.$javalin.pathParams) {
      userId = this.$javalin.pathParams["user-id"];
    }

    // 3. 最后尝试从当前登录用户缓存获取
    if (!userId) {
      const stored = localStorage.getItem("currentUser");
      if (stored) {
        const current = JSON.parse(stored);
        userId = current.id;
      }
    }

    if (userId) {
      this.formData.userId = Number(userId);
      axios.get(`/api/users/${userId}`)
          .then(res => this.user = res.data)
          .catch(error => console.log(error));
    }

    axios.get("/api/activity-metrics")
        .then(res => this.activityMetrics = res.data || [])
        .catch(error => {
          console.log(error);
          this.activityMetrics = [];
        });
  },
  methods: {
    validateDates: function () {
      if (this.formData.started && this.formData.dateEnded &&
          this.formData.dateEnded <= this.formData.started) {
        alert("Date Ended must be after Date.");
        this.formData.dateEnded = null;
      }
    },
    recalculate: function () {
      const metric = this.activityMetrics.find(m => m.id === this.formData.activityMetricId);
      const multiplier = this.formData.intensity || 1;

      if (metric) {
        this.formData.calories = metric.calories * multiplier;
        this.formData.electrolytes = metric.electrolytes * multiplier;
        this.formData.water = metric.water * multiplier;
      } else {
        this.formData.calories = 0;
        this.formData.electrolytes = 0;
        this.formData.water = 0;
      }
    },
    addActivity: function () {
      if (!this.formData.activityMetricId) {
        alert("Please select an activity metric.");
        return;
      }
      if (!this.formData.duration) {
        alert("Please select duration.");
        return;
      }
      if (!this.formData.intensity) {
        alert("Please select intensity.");
        return;
      }
      if (!this.formData.started) {
        alert("Please select a start date.");
        return;
      }
      if (!this.formData.dateEnded) {
        alert("Please select an end date.");
        return;
      }
      if (!this.formData.userId) {
        alert("User ID is missing.");
        return;
      }

      const metric = this.activityMetrics.find(m => m.id === this.formData.activityMetricId);

      axios.post(`/api/activities`, {
        description: metric ? metric.description : "",
        activityMetricId: this.formData.activityMetricId,
        duration: this.formData.duration,
        started: this.formData.started ? new Date(this.formData.started).toISOString() : null,
        dateEnded: this.formData.dateEnded ? new Date(this.formData.dateEnded).toISOString() : null,
        intensity: this.formData.intensity,
        calories: this.formData.calories,
        electrolytes: this.formData.electrolytes,
        water: this.formData.water,
        userId: this.formData.userId
      })
          .then(() => {
            // 添加成功后返回 Account 并刷新
            window.location.href = '/account';
          })
          .catch(error => {
            console.log(error);
            alert("Error while adding activity");
          });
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