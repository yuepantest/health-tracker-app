<template id="login">
  <div class="full-window d-flex align-items-center justify-content-center">
    <div class="card shadow border-0 rounded-4 p-4" style="width: 420px;">
      <h4 class="fw-bold mb-1 text-center">Login</h4>
      <p class="text-muted small text-center mb-4">Sign in to your account</p>

      <form @submit.prevent="login()">
        <div class="mb-3">
          <label class="form-label small text-muted">Email</label>
          <input type="email" class="form-control" v-model.trim="form.email" placeholder="Email" required />
        </div>
        <div class="mb-3">
          <label class="form-label small text-muted">Password</label>
          <input type="password" class="form-control" v-model="form.password" placeholder="Password" required />
        </div>
        <button type="submit" class="btn btn-primary w-100 mb-3">Login</button>
      </form>

      <div class="text-center">
        <span class="text-muted small">Don't have an account?</span>
        <a href="/register" class="btn btn-outline-primary btn-sm ms-2">Register</a>
      </div>
    </div>
  </div>
</template>

<script>
app.component("login", {
  template: "#login",
  data: () => ({
    form: { email: "", password: "" }
  }),
  methods: {
    login: function () {
      if (!this.form.email || !this.form.password) {
        alert("Please enter email and password.");
        return;
      }
      axios.post("/api/login", this.form)
          .then(res => {
            localStorage.setItem("currentUser", JSON.stringify(res.data));
            window.location.href = "/";
          })
          .catch(err => {
            console.log(err);
            alert(err.response?.data?.message || "Invalid email or password");
          });
    }
  }
});
</script>

<style>
.full-window {
  min-height: 100vh;
  width: 100%;
  background: linear-gradient(135deg, #eef4ff, #ffffff);
}
</style>