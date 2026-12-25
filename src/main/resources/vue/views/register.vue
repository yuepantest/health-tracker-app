<template id="register">
  <div class="full-window d-flex align-items-center justify-content-center">
    <div class="card shadow border-0 rounded-4 p-4" style="width: 440px;">
      <h4 class="fw-bold mb-1 text-center">Register</h4>
      <p class="text-muted small text-center mb-4">Create a new account</p>

      <form @submit.prevent="register()">
        <div class="mb-3">
          <label class="form-label small text-muted">Name</label>
          <input type="text" class="form-control" v-model.trim="form.name" placeholder="Name" required />
        </div>
        <div class="mb-3">
          <label class="form-label small text-muted">Email</label>
          <input type="email" class="form-control" v-model.trim="form.email" placeholder="Email" required />
        </div>
        <div class="mb-3">
          <label class="form-label small text-muted">Password</label>
          <input type="password" class="form-control" v-model="form.password" placeholder="Password" required />
        </div>
        <button type="submit" class="btn btn-success w-100 mb-3">Create Account</button>
      </form>

      <div class="text-center">
        <span class="text-muted small">Already have an account?</span>
        <a href="/login" class="btn btn-outline-primary btn-sm ms-2">Login</a>
      </div>
    </div>
  </div>
</template>

<script>
app.component("register", {
  template: "#register",
  data: () => ({
    form: { name: "", email: "", password: "" }
  }),
  methods: {
    register: function () {
      if (!this.form.name || !this.form.email || !this.form.password) {
        alert("All fields are required.");
        return;
      }
      axios.post("/api/users", this.form)
          .then(() => {
            alert("Account created! Please login.");
            window.location.href = "/login";
          })
          .catch(err => {
            console.log(err);
            if (err.response && err.response.status === 409) {
              alert("This email is already registered.");
            } else {
              alert("Error while creating account");
            }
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