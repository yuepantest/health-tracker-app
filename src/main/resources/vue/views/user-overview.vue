<template id="user-overview">
  <app-layout>
    <div class="card shadow-sm border-0 mb-4">
      <div class="card-header bg-white d-flex justify-content-between align-items-center py-3 flex-wrap gap-2">
        <h5 class="mb-0 fw-bold">Users</h5>

        <div class="d-flex align-items-center gap-2">
          <div class="input-group" style="width: 400px;">
            <span class="input-group-text bg-light">
              <i class="fa fa-search text-muted"></i>
            </span>
            <input
                type="email"
                class="form-control"
                style="font-size: 1rem; height: 42px;"
                placeholder="Search by Email..."
                v-model="searchEmail"
                @keyup.enter="searchByEmail()"
            />
            <button
                class="btn btn-outline-primary"
                type="button"
                style="font-size: 1rem; padding: 0 18px;"
                @click="searchByEmail()">
              Search
            </button>
            <button
                v-if="isSearching"
                class="btn btn-outline-secondary"
                type="button"
                style="font-size: 1rem; padding: 0 14px;"
                @click="clearSearch()">
              Clear
            </button>
          </div>

          <button
              class="btn btn-primary rounded-pill"
              style="height: 42px; padding: 0 18px; font-size: 1rem;"
              @click="hideForm = !hideForm">
            <i class="fa fa-plus me-1"></i> Add User
          </button>
        </div>
      </div>

      <!-- 默认隐藏，点击 Add User 才显示 -->
      <div class="card-body" :class="{ 'd-none': hideForm }">
        <form id="addUser">
          <div class="row g-3">
            <div class="col-md-5">
              <label class="form-label small text-muted">Name</label>
              <input type="text" class="form-control" v-model="formData.name" name="name" placeholder="Name"/>
            </div>
            <div class="col-md-5">
              <label class="form-label small text-muted">Email</label>
              <input type="email" class="form-control" v-model="formData.email" name="email" placeholder="Email"/>
            </div>
            <div class="col-md-2 d-flex align-items-end">
              <button type="button" class="btn btn-success w-100" @click="addUser()">Add User</button>
            </div>
          </div>
        </form>
      </div>
    </div>

    <div class="card shadow-sm border-0">
      <div class="list-group list-group-flush">
        <div v-if="displayedUsers.length === 0" class="list-group-item text-muted py-3">
          {{ isSearching ? 'No matching user found.' : 'No users yet...' }}
        </div>

        <div class="list-group-item d-flex justify-content-between align-items-center py-3"
             v-for="(user, index) in displayedUsers" :key="user.id || index">
          <div>
            <a :href="`/users/${user.id}`" class="fw-semibold text-decoration-none text-primary">
              {{ user.name }}
            </a>
            <span class="text-muted ms-2">({{ user.email }})</span>
            <span class="badge bg-light text-muted ms-2">ID: {{ user.id }}</span>
          </div>
          <div class="d-flex gap-2">
            <a :href="`/users/${user.id}`"
               class="btn btn-sm btn-outline-primary icon-btn" title="Edit">
              <i class="fa fa-eye"></i>
            </a>
            <!-- 详情按钮：进入用户详情页 -->
            <a :href="`/users/${user.id}/activities`"
               class="btn btn-sm btn-outline-info icon-btn"
               title="Details">
              <i class="fa fa-chart-pie"></i>
            </a>
          </div>
        </div>
      </div>
    </div>
  </app-layout>
</template>

<script>
app.component("user-overview", {
  template: "#user-overview",
  data: () => ({
    users: [],
    searchResult: [],
    searchEmail: "",
    isSearching: false,
    formData: {},
    hideForm: true,
  }),
  computed: {
    displayedUsers() {
      return this.isSearching ? this.searchResult : this.users;
    }
  },
  created() {
    this.fetchUsers();
  },
  methods: {
    fetchUsers: function () {
      axios.get("/api/users")
          .then(res => {
            this.users = res.data || [];
            if (!this.isSearching) {
              this.searchResult = [];
            }
          })
          .catch(() => alert("Error while fetching users"));
    },
    searchByEmail: function () {
      const email = this.searchEmail.trim();
      if (!email) {
        alert("Please enter an email address.");
        return;
      }

      this.isSearching = true;

      axios.get(`/api/users/email/${encodeURIComponent(email)}`)
          .then(res => {
            this.searchResult = res.data ? [res.data] : [];
          })
          .catch(() => {
            this.searchResult = [];
          });
    },
    clearSearch: function () {
      this.searchEmail = "";
      this.searchResult = [];
      this.isSearching = false;
    },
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