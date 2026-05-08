<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { login, register } from "../services/api";
import { saveSession } from "../services/session";

const router = useRouter();
const loading = ref(false);
const message = ref("请输入用户名和密码登录");
const messageColor = ref("secondary");
const registerVisible = ref(false);

const form = reactive({
  username: "",
  password: ""
});

const registerForm = reactive({
  username: "",
  password: "",
  realName: "",
  email: "",
  role: "STUDENT"
});

async function submitLogin() {
  loading.value = true;
  try {
    const response = await login({ ...form });
    const user = response.data;
    saveSession(user);
    router.push(user.role === "ADMIN" ? "/admin" : "/user");
  } catch (error) {
    message.value = error.response?.data?.error || error.message;
    messageColor.value = "error";
  } finally {
    loading.value = false;
  }
}

async function submitRegister() {
  loading.value = true;
  try {
    await register({ ...registerForm });
    registerVisible.value = false;
    form.username = registerForm.username;
    form.password = registerForm.password;
    message.value = "注册成功，请使用新账号登录";
    messageColor.value = "success";
  } catch (error) {
    message.value = error.response?.data?.error || error.message;
    messageColor.value = "error";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <v-app>
    <v-container fluid class="login-page fill-height">
      <v-row align="center" justify="center">
        <v-col cols="12" md="10" lg="8">
          <div class="login-grid">
            <div class="login-promo">
              <div class="login-badge">Lab System</div>
              <h1 class="login-title">实验室设备管理系统</h1>
              <p class="login-copy">
                你现在可以直接注册普通用户账号，再使用用户名和密码登录系统。
              </p>
              <div class="login-points">
                <div>管理员进入后台总览、设备管理、用户管理和审批中心。</div>
                <div>教师和学生进入用户侧设备浏览与申请界面。</div>
                <div>公开注册仅允许创建教师或学生账号。</div>
              </div>
            </div>

            <v-card class="login-card">
              <v-card-title class="text-h5">登录</v-card-title>
              <v-card-text>
                <v-text-field v-model="form.username" label="用户名" prepend-inner-icon="mdi-account-outline" />
                <v-text-field
                  v-model="form.password"
                  class="mt-2"
                  label="密码"
                  type="password"
                  prepend-inner-icon="mdi-lock-outline"
                  @keyup.enter="submitLogin"
                />

                <v-alert :color="messageColor" variant="tonal" class="mt-4">
                  {{ message }}
                </v-alert>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-btn variant="text" @click="registerVisible = true">注册账号</v-btn>
                <v-spacer />
                <v-btn color="primary" size="large" :loading="loading" @click="submitLogin">进入系统</v-btn>
              </v-card-actions>
            </v-card>
          </div>
        </v-col>
      </v-row>

      <v-dialog v-model="registerVisible" max-width="640">
        <v-card class="login-card">
          <v-card-title class="text-h5">注册普通用户</v-card-title>
          <v-card-text>
            <v-row>
              <v-col cols="12" md="6">
                <v-text-field v-model="registerForm.username" label="用户名" />
              </v-col>
              <v-col cols="12" md="6">
                <v-text-field v-model="registerForm.password" label="密码" type="password" />
              </v-col>
              <v-col cols="12" md="6">
                <v-text-field v-model="registerForm.realName" label="真实姓名" />
              </v-col>
              <v-col cols="12" md="6">
                <v-text-field v-model="registerForm.email" label="邮箱" />
              </v-col>
              <v-col cols="12">
                <v-select v-model="registerForm.role" label="角色" :items="['STUDENT', 'TEACHER']" />
              </v-col>
            </v-row>
          </v-card-text>
          <v-card-actions class="px-6 pb-6">
            <v-spacer />
            <v-btn variant="text" @click="registerVisible = false">取消</v-btn>
            <v-btn color="primary" :loading="loading" @click="submitRegister">确认注册</v-btn>
          </v-card-actions>
        </v-card>
      </v-dialog>
    </v-container>
  </v-app>
</template>
