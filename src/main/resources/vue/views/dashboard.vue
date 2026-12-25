<template id="dashboard">
  <app-layout>
    <div v-if="noUserFound" class="alert alert-warning">
      We're sorry, we were not able to retrieve this user.
      <a :href="'/users'" class="alert-link">View all users</a>.
    </div>

    <div class="card shadow-sm border-0" v-if="!noUserFound">
      <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
        <h5 class="mb-0 fw-bold">Dashboard</h5>
        <div class="d-flex gap-2">
          <a href="/account" class="btn btn-primary btn-sm rounded-pill px-3 d-inline-flex align-items-center">
            <i class="fa-solid fa-arrow-left me-1"></i>Back
          </a>
        </div>
      </div>

      <div class="card-body dashboard-body">
        <div class="d-flex justify-content-between align-items-center mb-2">
          <p class="text-muted small mb-0" v-if="activities.length === 0">No activities yet...</p>
          <p class="text-muted small mb-0" v-if="activities.length > 0">Activities so far ({{ activities.length }})</p>
        </div>

        <!-- 图表区域 -->
        <div v-if="activities.length > 0">

          <!-- ================= 单个 Activity ================= -->
          <div v-if="activities.length === 1">
            <div class="row g-2 mb-2 justify-content-center">
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Overall Completion</h6>
                  <div class="small text-muted text-center mb-2">
                    Total Calories: {{ totalCaloriesAll.toFixed(1) }} kcal |
                    Total Water: {{ totalWaterAll.toFixed(1) }} ml |
                    Total Electrolytes: {{ totalElectrolytesAll.toFixed(1) }} g
                  </div>
                  <div class="chart-canvas-sm">
                    <canvas id="pieSingleCompletion"></canvas>
                  </div>
                </div>
              </div>
            </div>

            <div class="row g-2">
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Calories Cumulative</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="lineSingleCalories"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Water Cumulative</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="lineSingleWater"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Electrolytes Cumulative</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="lineSingleElectrolytes"></canvas>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- ================= 多个 Activities ================= -->
          <div v-else>
            <!-- 1. 三个饼图：各指标总进度（完成 vs 剩余） -->
            <div class="row g-2 mb-2">
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Calories Progress</h6>
                  <div class="small text-muted text-center mb-2">
                    Total: {{ totalCaloriesAll.toFixed(1) }} kcal
                  </div>
                  <div class="chart-canvas-sm">
                    <canvas id="pieProgressCalories"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Water Progress</h6>
                  <div class="small text-muted text-center mb-2">
                    Total: {{ totalWaterAll.toFixed(1) }} ml
                  </div>
                  <div class="chart-canvas-sm">
                    <canvas id="pieProgressWater"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Electrolytes Progress</h6>
                  <div class="small text-muted text-center mb-2">
                    Total: {{ totalElectrolytesAll.toFixed(1) }} g
                  </div>
                  <div class="chart-canvas-sm">
                    <canvas id="pieProgressElectrolytes"></canvas>
                  </div>
                </div>
              </div>
            </div>

            <!-- 2. 三个饼图：每个 Activity 在三个指标中的占比 -->
            <div class="row g-2 mb-2">
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Calories per Activity</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="pieCalories"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Water per Activity</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="pieWater"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Electrolytes per Activity</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="pieElectrolytes"></canvas>
                  </div>
                </div>
              </div>
            </div>

            <!-- 3. 三个折线图：所有活动累计增长（带当前时间虚线） -->
            <div class="row g-2">
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Calories Cumulative</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="lineMultiCalories"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Water Cumulative</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="lineMultiWater"></canvas>
                  </div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="chart-box">
                  <h6 class="chart-title">Electrolytes Cumulative</h6>
                  <div class="chart-canvas-sm">
                    <canvas id="lineMultiElectrolytes"></canvas>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
app.component("dashboard", {
  template: "#dashboard",
  data: () => ({
    user: null,
    noUserFound: false,
    activities: [],
    chartInstances: [],
  }),
  computed: {
    totalCaloriesAll() {
      return this.activities.reduce((sum, a) => {
        const days = this.calcTotalDays(a.started, a.dateEnded);
        return sum + Number(a.calories || 0) * Number(a.duration || 1) * days;
      }, 0);
    },
    totalWaterAll() {
      return this.activities.reduce((sum, a) => {
        const days = this.calcTotalDays(a.started, a.dateEnded);
        return sum + Number(a.water || 0) * Number(a.duration || 1) * days;
      }, 0);
    },
    totalElectrolytesAll() {
      return this.activities.reduce((sum, a) => {
        const days = this.calcTotalDays(a.started, a.dateEnded);
        return sum + Number(a.electrolytes || 0) * Number(a.duration || 1) * days;
      }, 0);
    }
  },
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
      return { days, calories, water, electrolytes };
    },
    completedTotals: function () {
      const yesterday = new Date();
      yesterday.setHours(0, 0, 0, 0);
      yesterday.setDate(yesterday.getDate() - 1);

      let cal = 0, water = 0, elec = 0;
      this.activities.forEach(a => {
        const start = new Date(a.started);
        const end = new Date(a.dateEnded);
        if (start >= yesterday) return;
        const effEnd = end < yesterday ? end : yesterday;
        const days = Math.max(0, Math.floor((effEnd - start) / (1000 * 60 * 60 * 24)));
        const hours = Number(a.duration || 1);
        cal += Number(a.calories || 0) * hours * days;
        water += Number(a.water || 0) * hours * days;
        elec += Number(a.electrolytes || 0) * hours * days;
      });
      return { cal, water, elec };
    },
    destroyCharts: function () {
      this.chartInstances.forEach(c => c && c.destroy());
      this.chartInstances = [];
    },
    renderCharts: function () {
      if (typeof Chart === "undefined") return;
      this.destroyCharts();

      const completed = this.completedTotals();

      // ============ 单个 Activity ============
      if (this.activities.length === 1) {
        const a = this.activities[0];
        const total = this.activityTotals(a);
        const overallDone = (completed.cal + completed.water + completed.elec);
        const overallTotal = (total.calories + total.water + total.electrolytes);
        const pctDone = overallTotal ? Math.min((overallDone / overallTotal) * 100, 100) : 0;
        const pctRemain = 100 - pctDone;

        const ctx = document.getElementById("pieSingleCompletion");
        if (ctx) {
          this.chartInstances.push(new Chart(ctx, {
            type: "pie",
            data: {
              labels: [`Completed ${pctDone.toFixed(0)}%`, `Remaining ${pctRemain.toFixed(0)}%`],
              datasets: [{
                data: [pctDone, pctRemain],
                backgroundColor: ["#0d6efd", "#e9ecef"]
              }]
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { position: "bottom", labels: { boxWidth: 12, font: { size: 11 } } }
              }
            }
          }));
        }

        const start = new Date(a.started);
        const end = new Date(a.dateEnded);
        const totalDays = Math.max(1, Math.floor((end - start) / (1000 * 60 * 60 * 24)));
        const labels = [];
        const daily = {
          calories: Number(a.calories || 0) * Number(a.duration || 1),
          water: Number(a.water || 0) * Number(a.duration || 1),
          electrolytes: Number(a.electrolytes || 0) * Number(a.duration || 1)
        };
        const cum = { calories: [], water: [], electrolytes: [] };
        let cC = 0, cW = 0, cE = 0;
        for (let i = 0; i <= totalDays; i++) {
          const d = new Date(start);
          d.setDate(d.getDate() + i);
          labels.push(d.toLocaleDateString());
          cC += daily.calories;
          cW += daily.water;
          cE += daily.electrolytes;
          cum.calories.push(cC);
          cum.water.push(cW);
          cum.electrolytes.push(cE);
        }

        const todayIndex = Math.min(
            totalDays,
            Math.max(0, Math.floor((new Date() - start) / (1000 * 60 * 60 * 24)))
        );

        const createSingleLine = (id, dataArr, color, label, unit) => {
          const ctx = document.getElementById(id);
          if (!ctx) return;
          const currentLinePlugin = {
            id: 'currentLine_' + id,
            afterDraw(chart) {
              const { ctx, chartArea, scales } = chart;
              const x = scales.x.getPixelForValue(todayIndex);
              ctx.save();
              ctx.beginPath();
              ctx.setLineDash([5, 5]);
              ctx.strokeStyle = color;
              ctx.lineWidth = 1.5;
              ctx.moveTo(x, chartArea.top);
              ctx.lineTo(x, chartArea.bottom);
              ctx.stroke();
              ctx.restore();
            }
          };
          this.chartInstances.push(new Chart(ctx, {
            type: "line",
            data: {
              labels: labels,
              datasets: [{
                label: `${label} (${unit})`,
                data: dataArr,
                borderColor: color,
                backgroundColor: "rgba(0,0,0,0.02)",
                tension: 0.3,
                fill: false
              }]
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { display: true, position: "bottom", labels: { boxWidth: 12, font: { size: 11 } } }
              },
              scales: {
                x: { ticks: { maxTicksLimit: 5, font: { size: 10 } } },
                y: { beginAtZero: true }
              }
            },
            plugins: [currentLinePlugin]
          }));
        };

        createSingleLine("lineSingleCalories", cum.calories, "#0d6efd", "Calories", "kcal");
        createSingleLine("lineSingleWater", cum.water, "#20c997", "Water", "ml");
        createSingleLine("lineSingleElectrolytes", cum.electrolytes, "#fd7e14", "Electrolytes", "g");
        return;
      }

      // ============ 多个 Activities ============
      // 1. 三个总进度饼图（图例带 %）
      const pctCal = this.totalCaloriesAll ? Math.min((completed.cal / this.totalCaloriesAll) * 100, 100) : 0;
      const pctWater = this.totalWaterAll ? Math.min((completed.water / this.totalWaterAll) * 100, 100) : 0;
      const pctElec = this.totalElectrolytesAll ? Math.min((completed.elec / this.totalElectrolytesAll) * 100, 100) : 0;

      const progressConfigs = [
        { id: "pieProgressCalories", done: pctCal, color: "#0d6efd" },
        { id: "pieProgressWater", done: pctWater, color: "#20c997" },
        { id: "pieProgressElectrolytes", done: pctElec, color: "#fd7e14" }
      ];

      progressConfigs.forEach(cfg => {
        const ctx = document.getElementById(cfg.id);
        if (!ctx) return;
        const doneRounded = cfg.done.toFixed(0);
        const remainRounded = (100 - cfg.done).toFixed(0);
        this.chartInstances.push(new Chart(ctx, {
          type: "pie",
          data: {
            labels: [`Completed ${doneRounded}%`, `Remaining ${remainRounded}%`],
            datasets: [{
              data: [cfg.done, 100 - cfg.done],
              backgroundColor: [cfg.color, "#e9ecef"]
            }]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { position: "bottom", labels: { boxWidth: 12, font: { size: 11 } } }
            }
          }
        }));
      });

      // 2. 三个饼图：每个 Activity 占比（图例带 %）
      const totals = this.activities.map(a => this.activityTotals(a));
      const rawLabels = this.activities.map(a => a.description || `Activity #${a.id}`);
      const perActivityConfigs = [
        { id: "pieCalories", key: "calories" },
        { id: "pieWater", key: "water" },
        { id: "pieElectrolytes", key: "electrolytes" }
      ];

      perActivityConfigs.forEach(cfg => {
        const ctx = document.getElementById(cfg.id);
        if (!ctx) return;
        const values = totals.map(t => t[cfg.key]);
        const totalSum = values.reduce((s, v) => s + v, 0);
        const labelsWithPct = rawLabels.map((lbl, i) => {
          const pct = totalSum ? (values[i] / totalSum) * 100 : 0;
          return `${lbl} ${pct.toFixed(0)}%`;
        });
        this.chartInstances.push(new Chart(ctx, {
          type: "pie",
          data: {
            labels: labelsWithPct,
            datasets: [{
              data: values,
              backgroundColor: ["#0d6efd", "#20c997", "#fd7e14", "#6f42c1", "#dc3545", "#ffc107"]
            }]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { position: "bottom", labels: { boxWidth: 12, font: { size: 11 } } }
            }
          }
        }));
      });

      // 3. 折线图：时间跨度从最早开始到最晚结束
      const sorted = [...this.activities].sort((a, b) => new Date(a.started) - new Date(b.started));
      const earliest = new Date(sorted[0].started);
      const latest = sorted.reduce((max, a) => {
        const d = new Date(a.dateEnded);
        return d > max ? d : max;
      }, new Date(sorted[0].dateEnded));

      const totalSpanDays = Math.max(1, Math.floor((latest - earliest) / (1000 * 60 * 60 * 24)));
      const labelsSpan = [];
      const seriesCal = [];
      const seriesWater = [];
      const seriesElec = [];

      let cumCal = 0, cumWater = 0, cumElec = 0;

      for (let i = 0; i <= totalSpanDays; i++) {
        const currentDate = new Date(earliest);
        currentDate.setDate(currentDate.getDate() + i);
        labelsSpan.push(currentDate.toLocaleDateString());

        let dayCal = 0, dayWater = 0, dayElec = 0;
        this.activities.forEach(a => {
          const s = new Date(a.started);
          const e = new Date(a.dateEnded);
          s.setHours(0, 0, 0, 0);
          e.setHours(0, 0, 0, 0);
          const cur = new Date(currentDate);
          cur.setHours(0, 0, 0, 0);

          if (cur >= s && cur <= e) {
            dayCal += Number(a.calories || 0) * Number(a.duration || 1);
            dayWater += Number(a.water || 0) * Number(a.duration || 1);
            dayElec += Number(a.electrolytes || 0) * Number(a.duration || 1);
          }
        });

        cumCal += dayCal;
        cumWater += dayWater;
        cumElec += dayElec;
        seriesCal.push(cumCal);
        seriesWater.push(cumWater);
        seriesElec.push(cumElec);
      }

      const todaySpanIndex = Math.min(
          totalSpanDays,
          Math.max(0, Math.floor((new Date() - earliest) / (1000 * 60 * 60 * 24)))
      );

      const createMultiLine = (id, dataArr, color, label, unit) => {
        const ctx = document.getElementById(id);
        if (!ctx) return;
        const currentLinePlugin = {
          id: 'currentLine_' + id,
          afterDraw(chart) {
            const { ctx, chartArea, scales } = chart;
            const x = scales.x.getPixelForValue(todaySpanIndex);
            ctx.save();
            ctx.beginPath();
            ctx.setLineDash([5, 5]);
            ctx.strokeStyle = color;
            ctx.lineWidth = 1.5;
            ctx.moveTo(x, chartArea.top);
            ctx.lineTo(x, chartArea.bottom);
            ctx.stroke();
            ctx.restore();
          }
        };
        this.chartInstances.push(new Chart(ctx, {
          type: "line",
          data: {
            labels: labelsSpan,
            datasets: [{
              label: `${label} (${unit})`,
              data: dataArr,
              borderColor: color,
              backgroundColor: "rgba(0,0,0,0.02)",
              tension: 0.3,
              fill: false
            }]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { display: true, position: "bottom", labels: { boxWidth: 12, font: { size: 11 } } }
            },
            scales: {
              x: { ticks: { maxTicksLimit: 5, font: { size: 10 } } },
              y: { beginAtZero: true }
            }
          },
          plugins: [currentLinePlugin]
        }));
      };
      createMultiLine("lineMultiCalories", seriesCal, "#0d6efd", "Calories", "kcal");
      createMultiLine("lineMultiWater", seriesWater, "#20c997", "Water", "ml");
      createMultiLine("lineMultiElectrolytes", seriesElec, "#fd7e14", "Electrolytes", "g");
    },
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

/* 布局、间距、卡片、画布高度缩小到原来的 70%，文字和按钮保持原尺寸 */
.dashboard-body {
  padding: 0.7rem 0.85rem;
}
.chart-box {
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 8px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.chart-title {
  font-weight: 600;
  font-size: 0.9rem;
  text-align: center;
  margin-bottom: 5px;
  color: #495057;
}
.chart-canvas-sm {
  height: 126px;
  position: relative;
}
.chart-canvas-line {
  height: 154px;
  position: relative;
}
</style>