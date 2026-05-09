<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { cancelExperimentBooking, changePassword, createExperimentBooking, fetchUserWorkspace } from "../services/api";
import { clearSession, getSession } from "../services/session";

const router = useRouter();
const session = getSession();
const loading = ref(false);
const message = ref("教师实验预约工作台已就绪。");
const messageColor = ref("secondary");
const snackbarVisible = ref(false);
const bookingDialogVisible = ref(false);
const passwordDialogVisible = ref(false);
const selectedExperiment = ref(null);

const workspace = reactive({
  experiments: [],
  bookings: []
});

const filters = reactive({
  keyword: "",
  category: "ALL"
});

const bookingForm = reactive({
  experimentCount: 1,
  participantCount: 1,
  startDate: "",
  startTime: "09:00",
  remark: ""
});

const passwordForm = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const visibleExperiments = computed(() =>
  workspace.experiments.filter((experiment) => {
    const keyword = filters.keyword.trim().toLowerCase();
    const matchesKeyword =
      keyword === "" ||
      [experiment.name, experiment.code, experiment.category, experiment.location]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(keyword));
    const matchesCategory = filters.category === "ALL" || experiment.category === filters.category;
    return matchesKeyword && matchesCategory;
  })
);

const categoryOptions = computed(() => [
  "ALL",
  ...new Set(workspace.experiments.map((item) => item.category).filter(Boolean))
]);

function todayString() {
  return new Date().toISOString().slice(0, 10);
}

function resetPasswordForm() {
  passwordForm.currentPassword = "";
  passwordForm.newPassword = "";
  passwordForm.confirmPassword = "";
}

function resetBookingForm() {
  bookingForm.experimentCount = 1;
  bookingForm.participantCount = 1;
  bookingForm.startDate = todayString();
  bookingForm.startTime = "09:00";
  bookingForm.remark = "";
}

function setNotice(text, color = "secondary") {
  message.value = text;
  messageColor.value = color;
  snackbarVisible.value = true;
}

async function loadAll() {
  if (!session) {
    return;
  }

  loading.value = true;
  try {
    const data = await fetchUserWorkspace(session.id);
    workspace.experiments = data.experiments;
    workspace.bookings = data.bookings;
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  } finally {
    loading.value = false;
  }
}

function openBookingDialog(experiment) {
  selectedExperiment.value = experiment;
  resetBookingForm();
  if (experiment.bookableTimeSlots) {
    bookingForm.startTime = experiment.bookableTimeSlots.split(",")[0].trim();
  }
  bookingDialogVisible.value = true;
}

function openPasswordDialog() {
  resetPasswordForm();
  passwordDialogVisible.value = true;
}

async function submitExperimentBooking() {
  if (!session || !selectedExperiment.value) {
    setNotice("缺少用户或实验信息。", "error");
    return;
  }

  try {
    const startDateTime = new Date(`${bookingForm.startDate}T${bookingForm.startTime}:00`);
    const endDateTime = new Date(startDateTime.getTime() + selectedExperiment.value.durationMinutes * 60000);
    const startTime = formatLocalDateTime(startDateTime);
    const endTime = formatLocalDateTime(endDateTime);

    await createExperimentBooking({
      experimentId: selectedExperiment.value.id,
      userId: session.id,
      experimentCount: Number(bookingForm.experimentCount),
      participantCount: Number(bookingForm.participantCount),
      startTime,
      endTime,
      remark: bookingForm.remark
    });
    bookingDialogVisible.value = false;
    await loadAll();
    setNotice("实验预约已提交。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitCancelBooking(recordId) {
  try {
    await cancelExperimentBooking(recordId);
    await loadAll();
    setNotice(`预约 ${recordId} 已取消。`, "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitPasswordChange() {
  try {
    await changePassword(session.id, { ...passwordForm });
    passwordDialogVisible.value = false;
    resetPasswordForm();
    setNotice("密码修改成功，请使用新密码重新登录。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function canCancel(status) {
  return status === "PENDING" || status === "BOOKED";
}

function formatLocalDateTime(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  const seconds = String(date.getSeconds()).padStart(2, "0");
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
}

function logout() {
  clearSession();
  router.push("/login");
}

onMounted(() => {
  resetBookingForm();
  loadAll();
});
</script>

<template>
  <v-app>
    <v-layout class="app-shell">
      <v-navigation-drawer permanent width="276" color="secondary" class="text-white shell-drawer">
        <div class="drawer-top pa-6">
          <div class="d-flex align-center ga-4">
            <div class="brand-chip">LS</div>
            <div>
              <div class="text-h5 font-weight-bold">Lab System</div>
              <div class="text-body-2 drawer-subtitle">教师预约工作台</div>
            </div>
          </div>
        </div>

        <div class="px-4 pb-4">
          <v-sheet class="user-identity pa-4" rounded="xl">
            <div class="text-overline">当前教师</div>
            <div class="text-h6 font-weight-bold">{{ session?.realName || session?.username }}</div>
            <div class="text-body-2 text-medium-emphasis">{{ session?.username }} / {{ session?.role }}</div>
          </v-sheet>
        </div>

        <div class="px-4 pb-3">
          <v-btn block color="primary" variant="flat" size="large" :loading="loading" @click="loadAll">刷新我的数据</v-btn>
        </div>

        <div class="px-4 pb-3">
          <v-btn block variant="tonal" color="primary" @click="openPasswordDialog">修改密码</v-btn>
        </div>

        <div class="px-4 pb-4">
          <v-btn block variant="tonal" color="white" @click="logout">退出登录</v-btn>
        </div>
      </v-navigation-drawer>

      <v-main class="main-area">
        <v-container fluid class="pa-6">
          <v-sheet class="hero pa-6 pa-md-8">
            <div class="hero-grid">
              <div>
                <div class="hero-eyebrow">Teacher Workspace</div>
                <h1 class="hero-title">按实验模板发起预约</h1>
                <p class="hero-copy">
                  选择实验、预约时段和实验套数，系统会自动按模板计算设备需求，并根据是否需要审批决定预约状态。
                </p>
              </div>
              <div class="hero-panel">
                <div class="hero-panel-label">我的入口</div>
                <div class="hero-panel-title">{{ session?.realName || session?.username }}</div>
                <div class="hero-panel-hint">本页只展示已启用实验以及当前教师自己的预约记录。</div>
              </div>
            </div>
          </v-sheet>

          <section class="mt-6">
            <v-row>
              <v-col cols="12" lg="8">
                <v-card class="content-card">
                  <v-card-title>可预约实验</v-card-title>
                  <v-card-text>
                    <div class="toolbar-grid mb-4">
                      <v-text-field
                        v-model="filters.keyword"
                        label="搜索实验名称 / 编号 / 地点"
                        prepend-inner-icon="mdi-magnify"
                        hide-details
                      />
                      <v-select
                        v-model="filters.category"
                        label="按分类筛选"
                        :items="categoryOptions"
                        hide-details
                      />
                    </div>

                    <v-row>
                      <v-col v-for="experiment in visibleExperiments" :key="experiment.id" cols="12" md="6">
                        <v-card class="device-browser-card" variant="outlined">
                          <v-card-text>
                            <div class="text-overline">{{ experiment.code }} / {{ experiment.category || "未分类" }}</div>
                            <div class="text-h6 font-weight-bold">{{ experiment.name }}</div>
                            <div class="text-body-2 text-medium-emphasis mt-1">{{ experiment.summary || "暂无简介" }}</div>
                            <div class="mt-4 d-flex flex-column ga-2 text-body-2">
                              <div>时长：{{ experiment.durationMinutes }} 分钟</div>
                              <div>地点：{{ experiment.location }}</div>
                              <div>设备需求：{{ experiment.requirements?.length || 0 }} 项</div>
                              <div>审批方式：{{ experiment.approvalRequired ? "需要管理员审批" : "提交即预约成功" }}</div>
                              <div>可预约时段：{{ experiment.bookableTimeSlots || "未设置" }}</div>
                            </div>
                            <div class="mt-4">
                              <v-btn color="primary" size="small" @click="openBookingDialog(experiment)">发起预约</v-btn>
                            </div>
                          </v-card-text>
                        </v-card>
                      </v-col>
                    </v-row>
                  </v-card-text>
                </v-card>
              </v-col>

              <v-col cols="12" lg="4">
                <v-card class="content-card">
                  <v-card-title>我的实验预约</v-card-title>
                  <v-card-text>
                    <v-list lines="three">
                      <v-list-item
                        v-for="record in workspace.bookings"
                        :key="record.id"
                        :title="record.experimentName"
                        :subtitle="`${record.startTime?.replace('T', ' ')} · ${record.bookingStatus}`"
                      >
                        <template #append>
                          <div class="d-flex align-center ga-2">
                            <v-chip size="small" variant="tonal">{{ record.approvalStatus }}</v-chip>
                            <v-btn
                              v-if="canCancel(record.bookingStatus)"
                              size="small"
                              color="warning"
                              variant="tonal"
                              @click="submitCancelBooking(record.id)"
                            >
                              取消
                            </v-btn>
                          </div>
                        </template>
                      </v-list-item>
                    </v-list>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>
          </section>

          <v-dialog v-model="bookingDialogVisible" max-width="620">
            <v-card class="content-card">
              <v-card-title>提交实验预约</v-card-title>
              <v-card-text>
                <v-alert type="info" variant="tonal" class="mb-4">
                  当前实验：{{ selectedExperiment?.name }} / {{ selectedExperiment?.code }}<br />
                  预约教师：{{ session?.realName || session?.username }}
                </v-alert>

                <v-row>
                  <v-col cols="12" md="6"><v-text-field v-model="bookingForm.startDate" label="预约日期" type="date" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="bookingForm.startTime" label="开始时间" type="time" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="bookingForm.experimentCount" label="实验套数" type="number" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="bookingForm.participantCount" label="参与人数" type="number" /></v-col>
                  <v-col cols="12"><v-textarea v-model="bookingForm.remark" label="备注" rows="3" /></v-col>
                </v-row>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="bookingDialogVisible = false">取消</v-btn>
                <v-btn color="primary" @click="submitExperimentBooking">确认提交</v-btn>
              </v-card-actions>
            </v-card>
          </v-dialog>

          <v-dialog v-model="passwordDialogVisible" max-width="560">
            <v-card class="content-card">
              <v-card-title>修改密码</v-card-title>
              <v-card-text>
                <v-row>
                  <v-col cols="12">
                    <v-text-field v-model="passwordForm.currentPassword" label="当前密码" type="password" />
                  </v-col>
                  <v-col cols="12">
                    <v-text-field v-model="passwordForm.newPassword" label="新密码" type="password" />
                  </v-col>
                  <v-col cols="12">
                    <v-text-field v-model="passwordForm.confirmPassword" label="确认新密码" type="password" />
                  </v-col>
                </v-row>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="passwordDialogVisible = false">取消</v-btn>
                <v-btn color="primary" @click="submitPasswordChange">确认修改</v-btn>
              </v-card-actions>
            </v-card>
          </v-dialog>
        </v-container>
      </v-main>

      <v-snackbar v-model="snackbarVisible" :timeout="2400" :color="messageColor">
        {{ message }}
      </v-snackbar>
    </v-layout>
  </v-app>
</template>
