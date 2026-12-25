<template id="activity-profile">
  <app-layout>
    <div v-if="noActivityFound" class="alert alert-warning">
      We're sorry, we were not able to retrieve this activity.
      <a href="/activities" class="alert-link">View all activities</a>.
    </div>

    <div class="card shadow border-0 rounded-4 overflow-hidden" v-if="!noActivityFound && activity">
      <!-- 顶部标题栏 -->
      <div class="card-header custom-header text-white py-3 px-4">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <h5 class="mb-0 fw-semibold">
              <i class="fa-solid fa-person-running me-2"></i>Activity Profile
            </h5>
            <small class="opacity-75">View, update or delete this activity</small>
          </div>
          <div class="d-flex gap-2">
            <a href="/activities" class="btn btn-light btn-sm rounded-pill px-3">
              <i class="fa-solid fa-arrow-left me-1"></i>Back
            </a>
            <button class="btn btn-light btn-sm rounded-pill px-3" @click="updateActivity()">
              <i class="fa-regular fa-floppy-disk me-1"></i>Save
            </button>
            <button class="btn btn-outline-light btn-sm rounded-pill px-3" @click="deleteActivity()">
              <i class="fa-solid fa-trash me-1"></i>Delete
            </button>
          </div>
        </div>
      </div>

      <div class="card-body p-4">
        <form>
          <!-- 第一排：Activity ID + Description（只读） -->
          <div class="row g-3">
            <div class="col-md-3">
              <label class="form-label fw-medium small text-muted">Activity ID</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activity.id }}
              </div>
            </div>

            <div class="col-md-9">
              <label class="form-label fw-medium small text-muted">Description</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activity.description }}
              </div>
            </div>
          </div>

          <!-- 第二排：Activity Metric + Duration + Intensity -->
          <div class="row g-3 mt-2">
            <div class="col-md-5">
              <label class="form-label fw-medium small text-muted">Activity Metric</label>
              <select class="form-select form-select-lg"
                      v-model.number="activity.activityMetricId"
                      @change="onMetricChanged">
                <option :value="null" disabled>Select an activity metric</option>
                <option v-for="metric in activityMetrics" :key="metric.id" :value="metric.id">
                  {{ metric.description }} ({{ metric.calories }} kcal, {{ metric.electrolytes }} electrolytes, {{ metric.water }} water)
                </option>
              </select>
            </div>

            <div class="col-md-3">
              <label class="form-label fw-medium small text-muted">Duration</label>
              <select class="form-select form-select-lg"
                      v-model.number="activity.duration">
                <option :value="1">1 hour</option>
                <option :value="2">2 hours</option>
                <option :value="3">3 hours</option>
                <option :value="4">4 hours</option>
                <option :value="5">5 hours</option>
              </select>
            </div>

            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Intensity</label>
              <select class="form-select form-select-lg"
                      v-model.number="activity.intensity"
                      @change="recalculate">
                <option :value="1">Low</option>
                <option :value="2">Medium</option>
                <option :value="3">High</option>
              </select>
            </div>
          </div>

          <!-- 第三排：Date + Date Ended + Total Days -->
          <div class="row g-3 mt-2 align-items-end">
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Date</label>
              <input type="date" class="form-control form-control-lg"
                     v-model="startedInput"/>
            </div>

            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Date Ended</label>
              <input type="date" class="form-control form-control-lg"
                     v-model="dateEndedInput"
                     :min="startedInput"
                     @change="validateDates"/>
            </div>

            <div class="col-md-4" v-if="totalDays > 0">
              <label class="form-label fw-medium small text-muted">Total Days</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ totalDays }} day(s)
              </div>
            </div>
          </div>

          <!-- 第四排：计算字段（只读） -->
          <div class="row g-3 mt-3">
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Calories</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activity.calories ?? 0 }}
              </div>
            </div>
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Electrolytes</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activity.electrolytes ?? 0 }}
              </div>
            </div>
            <div class="col-md-4">
              <label class="form-label fw-medium small text-muted">Water</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activity.water ?? 0 }}
              </div>
            </div>
          </div>

          <!-- 第五排：User -->
          <div class="row g-3 mt-2">
            <div class="col-md-6">
              <label class="form-label fw-medium small text-muted">User ID</label>
              <div class="form-control form-control-lg bg-light readonly-box">
                {{ activity.userId }}
              </div>
            </div>
            <div class="col-md-6 d-flex align-items-end">
              <span class="text-muted small">
                View the <a :href="`/users/${activity.userId}`">user</a> who logged this activity.
              </span>
            </div>
          </div>
        </form>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("activity-profile", {
  template: "#activity-profile",
  data: () => ({
    activity: null,
    activityMetrics: [],
    noActivityFound: false,
    startedInput: "",
    dateEndedInput: "",
  }),
  computed: {
    totalDays() {
      if (!this.startedInput || !this.dateEndedInput) return 0;
      const start = new Date(this.startedInput);
      const end = new Date(this.dateEndedInput);
      const diff = Math.floor((end - start) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 0;
    }
  },
  created: function () {
    const activityId = this.$javalin.pathParams["activity-id"];
    const url = `/api/activities/${activityId}`;
    axios.get(url)
        .then(res => {
          this.activity = res.data;
          this.startedInput = this.toInputValue(res.data.started);
          this.dateEndedInput = this.toInputValue(res.data.dateEnded);
        })
        .catch(error => {
          console.log("No activity found: " + error);
          this.noActivityFound = true;
        });

    axios.get("/api/activity-metrics")
        .then(res => this.activityMetrics = res.data || [])
        .catch(error => {
          console.log(error);
          this.activityMetrics = [];
        });
  },
  methods: {
    toInputValue: function (value) {
      if (!value) return "";
      const d = new Date(value);
      if (isNaN(d)) return "";
      const pad = n => String(n).padStart(2, "0");
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    },
    validateDates: function () {
      if (this.startedInput && this.dateEndedInput &&
          this.dateEndedInput <= this.startedInput) {
        alert("Date Ended must be after Date.");
        this.dateEndedInput = null;
      }
    },
    onMetricChanged: function () {
      // Description 不允许改，但选新 metric 时把描述同步成新 metric 的 description（后端字段）
      const metric = this.activityMetrics.find(m => m.id === this.activity.activityMetricId);
      if (metric) {
        this.activity.description = metric.description;
      }
      this.recalculate();
    },
    recalculate: function () {
      const metric = this.activityMetrics.find(m => m.id === this.activity.activityMetricId);
      const multiplier = this.activity.intensity || 1;

      if (metric) {
        this.activity.calories = metric.calories * multiplier;
        this.activity.electrolytes = metric.electrolytes * multiplier;
        this.activity.water = metric.water * multiplier;
      }
    },
    updateActivity: function () {
      if (!this.activity.activityMetricId ||
          !this.activity.duration ||
          !this.activity.intensity ||
          !this.startedInput ||
          !this.dateEndedInput) {
        alert("Please fill all required fields.");
        return;
      }

      const activityId = this.$javalin.pathParams["activity-id"];

      axios.patch(`/api/activities/${activityId}`, {
        description: this.activity.description,
        activityMetricId: this.activity.activityMetricId,
        duration: this.activity.duration,
        started: new Date(this.startedInput).toISOString(),
        dateEnded: new Date(this.dateEndedInput).toISOString(),
        intensity: this.activity.intensity,
        calories: this.activity.calories,
        electrolytes: this.activity.electrolytes,
        water: this.activity.water,
        userId: this.activity.userId
      })
          .then(() => {
            alert("Activity updated!");
          })
          .catch(error => {
            console.log(error);
            alert("Error while updating activity");
          });
    },
    deleteActivity: function () {
      if (confirm("Are you sure you want to delete this activity?")) {
        const activityId = this.$javalin.pathParams["activity-id"];
        axios.delete(`/api/activities/${activityId}`)
            .then(() => {
              alert("Activity deleted");
              window.location.href = '/activities';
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