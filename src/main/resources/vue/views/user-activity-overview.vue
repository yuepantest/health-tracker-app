<template id="user-activity-overview">
  <app-layout>
    <div v-if="noUserFound" class="alert alert-warning">
      We're sorry, we were not able to retrieve this user.
      <a :href="'/users'" class="alert-link">View all users</a>.
    </div>

    <div class="card shadow-sm border-0" v-if="!noUserFound">
      <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
        <h5 class="mb-0 fw-bold">User Dashboard</h5>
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

        <!-- 图表区域 -->
        <div v-if="activities.length > 0" class="mb-4">
          <!-- 多个 Activity：三个紧凑饼图 -->
          <div v-if="activities.length > 1" class="row g-2 mb-3">
            <div class="col-md-4">
              <div class="chart-box">
                <h6 class="chart-title">Calories</h6>
                <div class="chart-canvas-sm">
                  <canvas id="pieCalories"></canvas>
                </div>
              </div>
            </div>
            <div class="col-md-4">
              <div class="chart-box">
                <h6 class="chart-title">Water</h6>
                <div class="chart-canvas-sm">
                  <canvas id="pieWater"></canvas>
                </div>
              </div>
            </div>
            <div class="col-md-4">
              <div class="chart-box">
                <h6 class="chart-title">Electrolytes</h6>
                <div class="chart-canvas-sm">
                  <canvas id="pieElectrolytes"></canvas>
                </div>
              </div>
            </div>
          </div>

          <!-- 单个 Activity：一个饼图居中 -->
          <div v-if="activities.length === 1" class="row g-3 mb-3 justify-content-center">
            <div class="col-md-4">
              <div class="chart-box">
                <h6 class="chart-title">Total Distribution</h6>
                <div class="chart-canvas-sm">
                  <canvas id="pieSingle"></canvas>
                </div>
              </div>
            </div>
          </div>

          <!-- 折线图 -->
          <div class="chart-box">
            <h6 class="chart-title">Cumulative Growth Over Days</h6>
            <div class="chart-canvas-line">
              <canvas id="lineChart"></canvas>
            </div>
          </div>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script src="https://cdn.jsdelivr.net/npm/chart.js">
</script>
<script>
app.component("user-activity-overview", {
  template: "#user-activity-overview",
  data: () => ({
    user: null,
    noUserFound: false,
    activities: [],
    chartInstances: [],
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
        .then(res => {
          this.activities = res.data || [];
          this.$nextTick(() => this.renderCharts());
        })
        .catch(error => console.log(error));
  },
  beforeUnmount() {
    this.destroyCharts();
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
      if (!started || !dateEnded) return 1;
      const start = new Date(started);
      const end = new Date(dateEnded);
      const diff = Math.floor((end - start) / (1000 * 60 * 60 * 24));
      return diff > 0 ? diff : 1;
    },
    activityTotals: function (activity) {
      const days = this.calcTotalDays(activity.started, activity.dateEnded);
      const hours = Number(activity.duration || 1);
      const calories = Number(activity.calories || 0) * hours * days;
      const water = Number(activity.water || 0) * hours * days;
      const electrolytes = Number(activity.electrolytes || 0) * hours * days;
      return {days, calories, water, electrolytes};
    },
    destroyCharts: function () {
      this.chartInstances.forEach(c => c && c.destroy());
      this.chartInstances = [];
    },
    // 计算百分比并生成带百分号的图例
    buildPercentLegend: function (dataArr, labels) {
      const total = dataArr.reduce((sum, val) => sum + Number(val || 0), 0);
      return dataArr.map((val, idx) => {
        const pct = total > 0 ? Math.round((Number(val || 0) / total) * 100) : 0;
        return `${labels[idx]} ${pct}%`;
      });
    },
    renderCharts: function () {
      if (typeof Chart === "undefined") return;
      this.destroyCharts();

      const totals = this.activities.map(a => this.activityTotals(a));
      const labels = this.activities.map((a, i) => a.description || `Activity #${a.id}`);

      if (this.activities.length === 1) {
        const t = totals[0];
        const ctx = document.getElementById("pieSingle");
        if (ctx) {
          this.chartInstances.push(new Chart(ctx, {
            type: "pie",
            data: {
              labels: ["Calories", "Water", "Electrolytes"],
              datasets: [{
                data: [t.calories, t.water, t.electrolytes],
                backgroundColor: ["#0d6efd", "#20c997", "#fd7e14"]
              }]
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: {position: "bottom", labels: {boxWidth: 12, font: {size: 11}}}
              }
            }
          }));
        }
      } else {
        const pieConfigs = [
          {id: "pieCalories", key: "calories"},
          {id: "pieWater", key: "water"},
          {id: "pieElectrolytes", key: "electrolytes"}
        ];

        pieConfigs.forEach(cfg => {
          const ctx = document.getElementById(cfg.id);
          if (!ctx) return;
          const dataValues = totals.map(t => t[cfg.key]);
          const percentLabels = this.buildPercentLegend(dataValues, labels);

          this.chartInstances.push(new Chart(ctx, {
            type: "pie",
            data: {
              labels: percentLabels,
              datasets: [{
                data: dataValues,
                backgroundColor: [
                  "#0d6efd", "#20c997", "#fd7e14", "#6f42c1", "#dc3545", "#ffc107"
                ]
              }]
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: {
                  position: "bottom",
                  labels: {boxWidth: 12, font: {size: 11}}
                },
                tooltip: {
                  callbacks: {
                    label: function (context) {
                      const label = context.label || "";
                      const value = context.raw || 0;
                      const total = context.dataset.data.reduce((a, b) => a + Number(b || 0), 0);
                      const pct = total > 0 ? Math.round((value / total) * 100) : 0;
                      return `${label} (${value.toLocaleString()} / ${pct}%)`;
                    }
                  }
                }
              }
            }
          }));
        });
      }

      const sorted = [...this.activities].sort((a, b) => new Date(a.started) - new Date(b.started));
      let cumCal = 0, cumWater = 0, cumElec = 0;
      const calSeries = [];
      const waterSeries = [];
      const elecSeries = [];

      sorted.forEach(a => {
        const t = this.activityTotals(a);
        const dailyCal = Number(a.calories || 0) * Number(a.duration || 1);
        const dailyWater = Number(a.water || 0) * Number(a.duration || 1);
        const dailyElec = Number(a.electrolytes || 0) * Number(a.duration || 1);

        for (let d = 0; d < t.days; d++) {
          cumCal += dailyCal;
          cumWater += dailyWater;
          cumElec += dailyElec;
          calSeries.push(cumCal);
          waterSeries.push(cumWater);
          elecSeries.push(cumElec);
        }
      });

      const dayLabels = Array.from({length: calSeries.length}, (_, i) => `Day ${i + 1}`);

      const lineCtx = document.getElementById("lineChart");
      if (lineCtx) {
        this.chartInstances.push(new Chart(lineCtx, {
          type: "line",
          data: {
            labels: dayLabels,
            datasets: [
              {
                label: "Calories",
                data: calSeries,
                borderColor: "#0d6efd",
                backgroundColor: "rgba(13, 110, 253, 0.1)",
                tension: 0.3,
                fill: false
              },
              {
                label: "Water",
                data: waterSeries,
                borderColor: "#20c997",
                backgroundColor: "rgba(32, 201, 151, 0.1)",
                tension: 0.3,
                fill: false
              },
              {
                label: "Electrolytes",
                data: elecSeries,
                borderColor: "#fd7e14",
                backgroundColor: "rgba(253, 126, 20, 0.1)",
                tension: 0.3,
                fill: false
              }
            ]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            interaction: {mode: "index", intersect: false},
            plugins: {
              legend: {position: "bottom", labels: {boxWidth: 12, font: {size: 11}}}
            },
            scales: {
              x: {title: {display: true, text: "Day"}},
              y: {title: {display: true, text: "Cumulative Value"}, beginAtZero: true}
            }
          }
        }));
      }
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

.chart-box {
  border: 1px solid #e9ecef;
  border-radius: 12px;
  padding: 12px;
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
}

.chart-title {
  font-weight: 600;
  font-size: 0.9rem;
  text-align: center;
  margin-bottom: 8px;
  color: #495057;
}

.chart-canvas-sm {
  height: 180px;
  position: relative;
}

.chart-canvas-line {
  height: 220px;
  position: relative;
}
</style>