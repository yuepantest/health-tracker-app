<template id="app-layout">
  <div class="app-layout">
    <div class="container">
      <nav class="navbar navbar-expand-lg custom-navbar">
        <a class="navbar-brand brand-home"
           :class="{ active: windowPath === '/' }"
           href="/">
          <i class="fa-solid fa-house me-2"></i>Home
        </a>

        <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent"
                aria-expanded="false" aria-label="Toggle navigation">
          <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navbarSupportedContent">
          <ul class="navbar-nav ms-auto align-items-center gap-2">
            <li class="nav-item">
              <a class="nav-link nav-pill"
                 :class="{ active: isActive('/users') }"
                 href="/users">Users</a>
            </li>
            <li class="nav-item">
              <a class="nav-link nav-pill"
                 :class="{ active: isActive('/activity-metrics') }"
                 href="/activity-metrics">Activity Metrics</a>
            </li>
            <li class="nav-item">
              <a class="nav-link nav-pill"
                 :class="{ active: isActive('/activities') }"
                 href="/activities">Activities</a>
            </li>

            <!-- My Account / Login or Register -->
            <li class="nav-item" v-if="currentUser">
              <a class="nav-link nav-pill"
                 :class="{ active: isActive('/account') }"
                 href="/account">My Account</a>
            </li>
            <li class="nav-item" v-else>
              <a class="nav-link nav-pill"
                 :class="{ active: isActive('/login') || isActive('/register') }"
                 href="/login">Login / Register</a>
            </li>
          </ul>
        </div>
      </nav>

      <div class="content mt-3">
        <div class="container-fluid">
          <slot></slot>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
app.component("app-layout", {
  template: "#app-layout",
  data: () => ({
    windowPath: window.location.pathname,
    currentUser: JSON.parse(localStorage.getItem("currentUser") || "null")
  }),
  created() {
    window.addEventListener("storage", this.syncUser);
  },
  beforeUnmount() {
    window.removeEventListener("storage", this.syncUser);
  },
  methods: {
    isActive(path) {
      return this.windowPath === path || this.windowPath.startsWith(path + '/');
    },
    syncUser() {
      this.currentUser = JSON.parse(localStorage.getItem("currentUser") || "null");
    }
  }
});
</script>

<style>
/* 保留你原来的样式 */
.navbar.custom-navbar {
  background: linear-gradient(90deg, #0d6efd 0%, #3b82f6 100%);
  border-radius: 14px;
  padding: 0.7rem 1.25rem;
  box-shadow: 0 4px 14px rgba(13, 110, 253, 0.18);
  margin-bottom: 1.25rem;
  margin-top: 1rem;
}
.brand-home {
  color: #ffffff !important;
  font-weight: 700;
  font-size: 1.3rem;
  letter-spacing: 0.2px;
  padding: 0.4rem 0.9rem !important;
  border-radius: 8px;
  transition: background 0.2s ease;
}
.brand-home:hover { background-color: rgba(255, 255, 255, 0.14); }
.brand-home.active { background-color: #ffffff; color: #0d6efd !important; }
.nav-pill {
  color: rgba(255, 255, 255, 0.92) !important;
  font-weight: 500;
  padding: 0.45rem 0.95rem !important;
  border-radius: 8px;
  transition: all 0.2s ease;
  position: relative;
}
.nav-pill:hover {
  color: #ffffff !important;
  background-color: rgba(255, 255, 255, 0.15);
}
.nav-pill.active {
  background-color: #ffffff !important;
  color: #0d6efd !important;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.12);
}
.navbar-toggler { border-color: rgba(255, 255, 255, 0.5); }
</style>