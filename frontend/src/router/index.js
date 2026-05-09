import { createRouter, createWebHashHistory } from "vue-router";
import AdminView from "../views/AdminView.vue";
import LoginView from "../views/LoginView.vue";
import UserView from "../views/UserView.vue";
import { clearSession, getSession } from "../services/session";

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: "/",
      redirect: "/login"
    },
    {
      path: "/login",
      component: LoginView,
      meta: { public: true }
    },
    {
      path: "/admin",
      component: AdminView,
      meta: { requiresAuth: true, role: "ADMIN" }
    },
    {
      path: "/user",
      component: UserView,
      meta: { requiresAuth: true, role: "TEACHER" }
    }
  ]
});

router.beforeEach((to) => {
  const session = getSession();

  if (to.meta.public) {
    if (to.path === "/login" && session) {
      return session.role === "ADMIN" ? "/admin" : "/user";
    }
    return true;
  }

  if (!session) {
    return "/login";
  }

  if (to.meta.role === "ADMIN" && session.role !== "ADMIN") {
    return "/user";
  }

  if (to.meta.role === "TEACHER" && session.role === "ADMIN") {
    return "/admin";
  }

  if (to.meta.role === "TEACHER" && session.role !== "TEACHER") {
    clearSession();
    return "/login";
  }

  if (!["ADMIN", "TEACHER", "STUDENT"].includes(session.role)) {
    clearSession();
    return "/login";
  }

  return true;
});

export default router;
