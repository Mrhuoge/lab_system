<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { changePassword, createBorrowRecord, fetchDashboard, returnBorrowRecord } from "../services/api";
import { clearSession, getSession } from "../services/session";

const router = useRouter();
const session = getSession();
const loading = ref(false);
const message = ref("用户界面已就绪");
const messageColor = ref("secondary");
const snackbarVisible = ref(false);
const borrowDialogVisible = ref(false);
const passwordDialogVisible = ref(false);
const selectedDevice = ref(null);

const dashboard = reactive({
  devices: [],
  borrowRecords: []
});

const filters = reactive({
  keyword: "",
  status: "IDLE"
});

const borrowForm = reactive({
  borrowReason: "",
  borrowDate: todayString()
});

const passwordForm = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const currentUserBorrowRecords = computed(() =>
  dashboard.borrowRecords.filter((record) => record.borrower?.id === session?.id)
);

const availableDevices = computed(() =>
  dashboard.devices.filter((device) => {
    const keyword = filters.keyword.trim().toLowerCase();
    const matchesKeyword =
      keyword === "" ||
      [device.assetNumber, device.name, device.model, device.manufacturer]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(keyword));

    const matchesStatus = filters.status === "ALL" || device.status === filters.status;
    return matchesKeyword && matchesStatus;
  })
);

function todayString() {
  return new Date().toISOString().slice(0, 10);
}

function resetPasswordForm() {
  passwordForm.currentPassword = "";
  passwordForm.newPassword = "";
  passwordForm.confirmPassword = "";
}

function setNotice(text, color = "secondary") {
  message.value = text;
  messageColor.value = color;
  snackbarVisible.value = true;
}

async function loadAll() {
  loading.value = true;
  try {
    const data = await fetchDashboard();
    dashboard.devices = data.devices;
    dashboard.borrowRecords = data.borrowRecords;
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  } finally {
    loading.value = false;
  }
}

function openBorrowDialog(device) {
  selectedDevice.value = device;
  borrowForm.borrowReason = "";
  borrowForm.borrowDate = todayString();
  borrowDialogVisible.value = true;
}

function openPasswordDialog() {
  resetPasswordForm();
  passwordDialogVisible.value = true;
}

async function submitBorrowRecord() {
  if (!session || !selectedDevice.value) {
    setNotice("缺少用户或设备信息", "error");
    return;
  }

  try {
    await createBorrowRecord({
      deviceId: selectedDevice.value.id,
      borrowerId: session.id,
      borrowReason: borrowForm.borrowReason,
      borrowDate: borrowForm.borrowDate
    });
    borrowDialogVisible.value = false;
    await loadAll();
    setNotice("领用申请已提交", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitReturn(recordId) {
  try {
    await returnBorrowRecord(recordId);
    await loadAll();
    setNotice(`记录 ${recordId} 已归还`, "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitPasswordChange() {
  try {
    await changePassword(session.id, { ...passwordForm });
    passwordDialogVisible.value = false;
    resetPasswordForm();
    setNotice("密码修改成功，请使用新密码重新登录", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function canReturn(status) {
  return status === "APPROVED";
}

function statusColor(status) {
  if (status === "PENDING") return "warning";
  if (status === "APPROVED" || status === "IDLE") return "success";
  if (status === "REJECTED" || status === "FAULTY") return "error";
  if (status === "RETURNED") return "info";
  if (status === "IN_USE") return "warning";
  return "secondary";
}

function logout() {
  clearSession();
  router.push("/login");
}

onMounted(loadAll);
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
              <div class="text-body-2 drawer-subtitle">用户界面</div>
            </div>
          </div>
        </div>

        <div class="px-4 pb-4">
          <v-sheet class="user-identity pa-4" rounded="xl">
            <div class="text-overline">当前用户</div>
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
                <div class="hero-eyebrow">User Workspace</div>
                <h1 class="hero-title">设备浏览与领用申请</h1>
                <p class="hero-copy">从设备列表中直接发起领用申请，系统会自动带入当前用户与当天日期。</p>
              </div>
              <div class="hero-panel">
                <div class="hero-panel-label">当前身份</div>
                <div class="hero-panel-title">{{ session?.realName || session?.username }}</div>
                <div class="hero-panel-hint">当前用户只看到自己的领用记录，不再手动输入用户 ID。</div>
              </div>
            </div>
          </v-sheet>

          <section class="mt-6">
            <v-row>
              <v-col cols="12" lg="8">
                <v-card class="content-card">
                  <v-card-title>可申请设备</v-card-title>
                  <v-card-text>
                    <div class="toolbar-grid mb-4">
                      <v-text-field
                        v-model="filters.keyword"
                        label="搜索设备名称 / 编号 / 型号"
                        prepend-inner-icon="mdi-magnify"
                        hide-details
                      />
                      <v-select
                        v-model="filters.status"
                        label="按设备状态筛选"
                        :items="['ALL', 'IDLE', 'IN_USE', 'FAULTY', 'SCRAPPED']"
                        hide-details
                      />
                    </div>

                    <v-row>
                      <v-col v-for="device in availableDevices" :key="device.id" cols="12" md="6">
                        <v-card class="device-browser-card" variant="outlined">
                          <v-card-text>
                            <div class="text-overline">{{ device.assetNumber }}</div>
                            <div class="text-h6 font-weight-bold">{{ device.name }}</div>
                            <div class="text-body-2 text-medium-emphasis mt-1">
                              {{ device.model || "未填写型号" }} / {{ device.manufacturer || "未填写制造商" }}
                            </div>
                            <div class="mt-4 d-flex align-center justify-space-between">
                              <v-chip size="small" :color="statusColor(device.status)" variant="tonal">{{ device.status }}</v-chip>
                              <v-btn color="primary" size="small" :disabled="device.status !== 'IDLE'" @click="openBorrowDialog(device)">
                                申请领用
                              </v-btn>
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
                  <v-card-title>我的申请记录</v-card-title>
                  <v-card-text>
                    <v-list lines="three">
                      <v-list-item
                        v-for="record in currentUserBorrowRecords"
                        :key="record.id"
                        :title="record.device?.name || `设备 ${record.device?.id}`"
                        :subtitle="`日期：${record.borrowDate?.slice(0, 10)} · 状态：${record.status}`"
                      >
                        <template #append>
                          <div class="d-flex align-center ga-2">
                            <v-chip size="small" :color="statusColor(record.status)" variant="tonal">
                              {{ record.status }}
                            </v-chip>
                            <v-btn
                              v-if="canReturn(record.status)"
                              size="small"
                              color="warning"
                              variant="tonal"
                              @click="submitReturn(record.id)"
                            >
                              归还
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

          <v-dialog v-model="borrowDialogVisible" max-width="560">
            <v-card class="content-card">
              <v-card-title>提交领用申请</v-card-title>
              <v-card-text>
                <v-alert type="info" variant="tonal" class="mb-4">
                  当前设备：{{ selectedDevice?.name }} / {{ selectedDevice?.assetNumber }}<br />
                  当前用户：{{ session?.realName || session?.username }}
                </v-alert>

                <v-row>
                  <v-col cols="12"><v-text-field v-model="borrowForm.borrowDate" label="借用日期" type="date" /></v-col>
                  <v-col cols="12"><v-textarea v-model="borrowForm.borrowReason" label="借用原因" rows="4" /></v-col>
                </v-row>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="borrowDialogVisible = false">取消</v-btn>
                <v-btn color="primary" @click="submitBorrowRecord">确认提交</v-btn>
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
