<template id="account">
  <app-layout>
    <div v-if="user" class="account-container">
      <!-- 1. My Account 个人信息 -->
      <div class="card shadow-sm border-0 mb-2">
        <div class="card-header bg-white d-flex justify-content-between align-items-center py-1 px-2 flex-wrap gap-2">
          <h5 class="mb-0 fw-bold">My Account</h5>
          <div class="d-flex gap-2 flex-wrap">
            <button v-if="!isEditing" class="btn btn-outline-primary btn-sm rounded-pill px-3" @click="startEdit()">
              <i class="fa fa-pencil me-1"></i> Edit
            </button>
            <button v-if="isEditing" class="btn btn-success btn-sm rounded-pill px-3" @click="saveProfile()">
              <i class="fa fa-check me-1"></i> Save
            </button>
            <button v-if="isEditing" class="btn btn-outline-secondary btn-sm rounded-pill px-3" @click="cancelEdit()">
              Cancel
            </button>

            <a :href="`/account/${user.id}/activities/add`" class="btn btn-primary btn-sm rounded-pill px-3">
              <i class="fa fa-plus me-1"></i> Add Activity
            </a>

            <a v-if="activities.length > 0" :href="`account/${user.id}/dashboard/`" class="btn btn-outline-info btn-sm rounded-pill px-3">
              <i class="fa fa-chart-pie me-1"></i> Dashboard
            </a>

            <button class="btn btn-outline-danger btn-sm rounded-pill px-3" @click="logout()">
              <i class="fa-solid fa-right-from-bracket me-1"></i> Logout
            </button>
          </div>
        </div>

        <div class="card-body compact-body">
          <div class="row g-1">
            <div class="col-md-4">
              <label class="form-label small text-muted mb-1">User ID</label>
              <div class="form-control bg-light readonly-box">{{ user.id }}</div>
            </div>
            <div class="col-md-4">
              <label class="form-label small text-muted mb-1">Name</label>
              <div v-if="!isEditing" class="form-control bg-light readonly-box">{{ user.name }}</div>
              <input v-else type="text" class="form-control" v-model.trim="editForm.name" placeholder="Name"/>
            </div>
            <div class="col-md-4">
              <label class="form-label small text-muted mb-1">Email</label>
              <div v-if="!isEditing" class="form-control bg-light readonly-box">{{ user.email }}</div>
              <input v-else type="email" class="form-control" v-model.trim="editForm.email" placeholder="Email"/>
            </div>
          </div>
        </div>
      </div>

      <!-- 2. Goals 区域 -->
      <div class="card shadow-sm border-0 mb-2">
        <div class="card-header bg-white py-1 px-2">
          <h6 class="mb-0 fw-bold">Goals(target )</h6>
        </div>
        <div class="card-body compact-body">
          <div v-if="activities.length === 0" class="text-muted">
            You don't have any activities yet. Please add an activity to view and track your goals.
          </div>
          <div v-else>
            <div class="row g-1 mb-1">
              <div class="col-md-3">
                <div class="p-1 h-100 rounded-3 compact-box" style="background: #f8f9fa; border-left: 3px solid #0d6efd;">
                  <small class="text-muted d-block mb-1">Total Duration</small>
                  <strong class="d-block mb-1">{{ totalDays }} day(s)</strong>
                  <div class="small text-muted">
                    From {{ formatDate(earliestStart) }} to {{ formatDate(latestEnd) }}
                  </div>
                </div>
              </div>
              <div class="col-md-3">
                <div class="p-1 h-100 rounded-3 compact-box" style="background: #f8f9fa; border-left: 3px solid #20c997;">
                  <small class="text-muted d-block mb-1">Total Calories</small>
                  <strong>{{ totalCalories.toFixed(1) }} kcal</strong>
                </div>
              </div>
              <div class="col-md-3">
                <div class="p-1 h-100 rounded-3 compact-box" style="background: #f8f9fa; border-left: 3px solid #6f42c1;">
                  <small class="text-muted d-block mb-1">Total Water</small>
                  <strong>{{ totalWater.toFixed(1) }} ml</strong>
                </div>
              </div>
              <div class="col-md-3">
                <div class="p-1 h-100 rounded-3 compact-box" style="background: #f8f9fa; border-left: 3px solid #fd7e14;">
                  <small class="text-muted d-block mb-1">Total Electrolytes (Carbs)</small>
                  <strong>{{ totalElectrolytes.toFixed(1) }} mg</strong>
                </div>
              </div>
            </div>

            <div class="small text-muted mt-1">
              All totals and progress data are aggregated from all of your recorded activities.
            </div>
          </div>
        </div>
      </div>

      <!-- 3. Progress 区域 -->
      <div class="card shadow-sm border-0 mb-2">
        <div class="card-header bg-white py-1 px-2">
          <h6 class="mb-0 fw-bold">Progress</h6>
        </div>
        <div class="card-body compact-body">
          <div v-if="activities.length === 0" class="text-muted">
            No activities to calculate progress. Please add your activities first.
          </div>
          <div v-else class="row g-1">
            <div class="col-md-4">
              <div class="border rounded-3 p-1 compact-box">
                <small class="text-muted d-block">Calories Completion</small>
                <div class="progress mb-1" style="height: 6px;">
                  <div class="progress-bar bg-primary" :style="{ width: completionCalories + '%' }"></div>
                </div>
                <strong>{{ completionCalories.toFixed(1) }}%</strong>
                <div class="small text-muted mt-1">
                  Remaining: {{ remainingCalories.toFixed(1) }} kcal
                </div>
                <div class="small text-muted">
                  Rate: {{ rateCalories.toFixed(1) }} kcal/day
                </div>
              </div>
            </div>
            <div class="col-md-4">
              <div class="border rounded-3 p-1 compact-box">
                <small class="text-muted d-block">Water Completion</small>
                <div class="progress mb-1" style="height: 6px;">
                  <div class="progress-bar bg-success" :style="{ width: completionWater + '%' }"></div>
                </div>
                <strong>{{ completionWater.toFixed(1) }}%</strong>
                <div class="small text-muted mt-1">
                  Remaining: {{ remainingWater.toFixed(1) }} ml
                </div>
                <div class="small text-muted">
                  Rate: {{ rateWater.toFixed(1) }} ml/day
                </div>
              </div>
            </div>
            <div class="col-md-4">
              <div class="border rounded-3 p-1 compact-box">
                <small class="text-muted d-block">Electrolytes Completion</small>
                <div class="progress mb-1" style="height: 6px;">
                  <div class="progress-bar bg-warning" :style="{ width: completionElectrolytes + '%' }"></div>
                </div>
                <strong>{{ completionElectrolytes.toFixed(1) }}%</strong>
                <div class="small text-muted mt-1">
                  Remaining: {{ remainingElectrolytes.toFixed(1) }} mg
                </div>
                <div class="small text-muted">
                  Rate: {{ rateElectrolytes.toFixed(1) }} mg/day
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 4. Activity 列表 -->
      <div class="card shadow-sm border-0 mb-3">
        <div class="card-header bg-white py-1 px-2">
          <h6 class="mb-0 fw-bold">My Activities</h6>
        </div>
        <div class="card-body p-0">
          <div v-if="activities.length === 0" class="p-2 text-muted">
            No activities yet. Click "Add Activity" to create your first activity.
          </div>
          <div v-else class="list-group list-group-flush">
            <div class="list-group-item d-flex justify-content-between align-items-center py-1 px-2"
                 v-for="activity in activities" :key="activity.id">
              <div>
                <h6 class="mb-1 fw-bold">{{ activity.description }}</h6>
                <span class="text-muted small">ID: {{ activity.id }}</span>
                <div class="small text-muted mt-1">
                  Duration: {{ activity.duration }}h per day | Intensity: {{ formatIntensity(activity.intensity) }}
                  | Calories: {{ activity.calories }} kcal | Water: {{ activity.water }} ml | Electrolytes: {{ activity.electrolytes }} mg
                </div>
                <div class="small text-muted">
                  From {{ formatDate(activity.started) }} to {{ formatDate(activity.dateEnded) }}
                  ({{ calcTotalDays(activity.started, activity.dateEnded) }} day(s))
                </div>
              </div>
              <button class="btn btn-sm btn-outline-danger icon-btn" title="Delete"
                      @click="deleteActivity(activity)">
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="pb-3 mb-3"></div>
    </div>

    <div v-else class="alert alert-warning">
      You are not logged in.
      <a href="/login" class="alert-link">Go to Login</a>
    </div>
  </app-layout>
</template>

<script>
app.component("account", {
  template: "#account",
  data: () => ({
    user: null,
    isEditing: false,
    editForm: { name: "", email: "" },
    activities: []
  }),
  computed: {
    earliestStart() {
      if (!this.activities.length) return null;
      return this.activities.reduce((min, a) => {
        const d = new Date(a.started);
        return d < min ? d : min;
      }, new Date(this.activities[0].started));
    },
    latestEnd() {
      if (!this.activities.length) return null;
      return this.activities.reduce((max, a) => {
        const d = new Date(a.dateEnded);
        return d > max ? d : max;
      }, new Date(this.activities[0].dateEnded));
    },
    totalDays() {
      if (!this.earliestStart || !this.latestEnd) return 0;
      const diff = Math.floor((this.latestEnd - this.earliestStart) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 1;
    },
    completedCalories() { return this.calcCompleted("calories"); },
    completedWater() { return this.calcCompleted("water"); },
    completedElectrolytes() { return this.calcCompleted("electrolytes"); },
    totalCalories() { return this.calcTotal("calories"); },
    totalWater() { return this.calcTotal("water"); },
    totalElectrolytes() { return this.calcTotal("electrolytes"); },
    remainingCalories() {
      return Math.max(this.totalCalories - this.completedCalories, 0);
    },
    remainingWater() {
      return Math.max(this.totalWater - this.completedWater, 0);
    },
    remainingElectrolytes() {
      return Math.max(this.totalElectrolytes - this.completedElectrolytes, 0);
    },
    completionCalories() {
      if (!this.totalCalories) return 0;
      return Math.min((this.completedCalories / this.totalCalories) * 100, 100);
    },
    completionWater() {
      if (!this.totalWater) return 0;
      return Math.min((this.completedWater / this.totalWater) * 100, 100);
    },
    completionElectrolytes() {
      if (!this.totalElectrolytes) return 0;
      return Math.min((this.completedElectrolytes / this.totalElectrolytes) * 100, 100);
    },
    rateCalories() {
      if (!this.totalDays) return 0;
      return this.totalCalories / this.totalDays;
    },
    rateWater() {
      if (!this.totalDays) return 0;
      return this.totalWater / this.totalDays;
    },
    rateElectrolytes() {
      if (!this.totalDays) return 0;
      return this.totalElectrolytes / this.totalDays;
    }
  },
  created() {
    const stored = localStorage.getItem("currentUser");
    if (!stored) {
      window.location.href = "/login";
      return;
    }
    this.user = JSON.parse(stored);
    this.editForm = {
      name: this.user.name || "",
      email: this.user.email || ""
    };
    this.fetchActivities();
  },
  methods: {
    fetchActivities() {
      axios.get(`/api/users/${this.user.id}/activities`)
          .then(res => this.activities = res.data || [])
          .catch(error => console.log(error));
    },
    daysUntilYesterday(activity) {
      const start = new Date(activity.started);
      const end = new Date(activity.dateEnded);
      const yesterday = new Date();
      yesterday.setHours(0, 0, 0, 0);
      yesterday.setDate(yesterday.getDate() - 1);

      if (start >= yesterday) return 0;

      const effectiveEnd = end < yesterday ? end : yesterday;
      const diff = Math.floor((effectiveEnd - start) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 0;
    },
    calcCompleted(field) {
      return this.activities.reduce((sum, a) => {
        const days = this.daysUntilYesterday(a);
        return sum + Number(a[field] || 0) * Number(a.duration || 1) * days;
      }, 0);
    },
    calcTotal(field) {
      return this.activities.reduce((sum, a) => {
        const days = this.calcTotalDays(a.started, a.dateEnded);
        return sum + Number(a[field] || 0) * Number(a.duration || 1) * days;
      }, 0);
    },
    startEdit() {
      this.editForm = {
        name: this.user.name || "",
        email: this.user.email || ""
      };
      this.isEditing = true;
    },
    cancelEdit() {
      this.isEditing = false;
    },
    saveProfile() {
      if (!this.editForm.name || !this.editForm.email) {
        alert("Name and Email are required.");
        return;
      }
      axios.patch(`/api/users/${this.user.id}`, {
        id: this.user.id,
        name: this.editForm.name,
        email: this.editForm.email,
        password: ""
      })
          .then(res => {
            const updated = res.data || {
              ...this.user,
              name: this.editForm.name,
              email: this.editForm.email
            };
            this.user = updated;
            localStorage.setItem("currentUser", JSON.stringify(updated));
            this.isEditing = false;
          })
          .catch(error => {
            console.log(error);
            if (error.response && error.response.status === 409) {
              alert("This email is already registered.");
            } else {
              alert("Error while updating profile");
            }
          });
    },
    deleteActivity(activity) {
      if (confirm("Are you sure you want to delete this activity?")) {
        axios.delete(`/api/activities/${activity.id}`)
            .then(() => {
              this.activities = this.activities.filter(a => a.id !== activity.id);
            })
            .catch(error => console.log(error));
      }
    },
    formatDate(value) {
      if (!value) return "-";
      const d = new Date(value);
      return isNaN(d) ? value : d.toLocaleDateString();
    },
    formatIntensity(value) {
      if (value === 1) return "Low";
      if (value === 2) return "Medium";
      if (value === 3) return "High";
      return value ?? "-";
    },
    calcTotalDays(started, dateEnded) {
      if (!started || !dateEnded) return 1;
      const start = new Date(started);
      const end = new Date(dateEnded);
      const diff = Math.floor((end - start) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 1;
    },
    logout() {
      localStorage.removeItem("currentUser");
      window.location.href = "/login";
    }
  }
});
</script>

<style>
.readonly-box {
  display: flex;
  align-items: center;
  pointer-events: none;
  user-select: none;
  color: #212529;
}
.icon-btn {
  width: 34px;
  height: 34px;
  border-radius: 50% !important;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 !important;
}

/* 视觉布局、间距、卡片内边距、阴影、进度条高度缩小到原来的 60%，文字和按钮大小不变 */
.account-container {
  font-size: inherit;
}
.account-container .card {
  border-radius: 8px !important;
  box-shadow: 0 1px 5px rgba(0, 0, 0, 0.03) !important;
}
.account-container .card-header {
  padding: 0.35rem 0.65rem;
}
.account-container .compact-body {
  padding: 0.5rem 0.65rem;
}
.account-container .compact-box {
  padding: 0.35rem 0.45rem !important;
  border-radius: 6px !important;
}
.account-container .progress {
  border-radius: 3px;
  height: 6px !important;
}
.account-container .list-group-item {
  padding: 0.4rem 0.65rem !important;
}
.account-container .row.g-1 > * {
  padding-right: 0.25rem;
  padding-left: 0.25rem;
}
</style>