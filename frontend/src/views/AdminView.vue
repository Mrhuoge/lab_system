<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { Bar, Pie } from "vue-chartjs";
import {
  ArcElement,
  BarElement,
  CategoryScale,
  Chart as ChartJS,
  Legend,
  LinearScale,
  Title,
  Tooltip
} from "chart.js";
import {
  approveBorrowRecord,
  createDevice,
  createUser,
  deleteDevice,
  deleteUser,
  fetchDashboard,
  rejectBorrowRecord,
  returnBorrowRecord,
  updateDevice,
  updateUser
} from "../services/api";
import { clearSession, getSession } from "../services/session";

ChartJS.register(ArcElement, BarElement, CategoryScale, Legend, LinearScale, Title, Tooltip);

const router = useRouter();
const session = getSession();
const loading = ref(false);
const message = ref("管理员后台已就绪");
const messageColor = ref("secondary");
const snackbarVisible = ref(false);
const activeSection = ref("dashboard");

const deviceEditVisible = ref(false);
const userEditVisible = ref(false);
const deleteConfirmVisible = ref(false);
const deleteTarget = ref({ type: "", id: null, name: "" });

const sections = [
  { key: "dashboard", title: "系统总览", icon: "mdi-view-dashboard-outline" },
  { key: "devices", title: "设备管理", icon: "mdi-laptop" },
  { key: "users", title: "用户管理", icon: "mdi-account-group-outline" },
  { key: "borrow", title: "审批中心", icon: "mdi-clipboard-text-clock-outline" }
];

const dashboard = reactive({
  stats: {},
  devices: [],
  users: [],
  borrowRecords: [],
  deviceRanking: [],
  userRanking: []
});

const deviceForm = reactive({
  assetNumber: "",
  name: "",
  model: "",
  manufacturer: "",
  purchaseDate: "",
  status: "IDLE",
  specifications: ""
});

const userForm = reactive({
  username: "",
  password: "",
  realName: "",
  email: "",
  role: "STUDENT"
});

const editingDevice = reactive({
  id: null,
  assetNumber: "",
  name: "",
  model: "",
  manufacturer: "",
  purchaseDate: "",
  status: "IDLE",
  specifications: ""
});

const editingUser = reactive({
  id: null,
  username: "",
  password: "",
  realName: "",
  email: "",
  role: "STUDENT"
});

const deviceFilters = reactive({
  keyword: "",
  status: "ALL"
});

const borrowFilters = reactive({
  status: "ALL"
});

const statsCards = computed(() => [
  { label: "设备总数", value: dashboard.stats.deviceCount ?? "-", tone: "clay" },
  { label: "用户总数", value: dashboard.stats.userCount ?? "-", tone: "forest" },
  { label: "申请总数", value: dashboard.stats.borrowRecordCount ?? "-", tone: "ink" },
  { label: "待审批", value: dashboard.stats.pendingBorrowCount ?? "-", tone: "amber" },
  { label: "已批准", value: dashboard.stats.approvedBorrowCount ?? "-", tone: "sky" },
  { label: "已归还", value: dashboard.stats.returnedBorrowCount ?? "-", tone: "sage" }
]);

const filteredDevices = computed(() =>
  dashboard.devices.filter((device) => {
    const keyword = deviceFilters.keyword.trim().toLowerCase();
    const matchesKeyword =
      keyword === "" ||
      [device.assetNumber, device.name, device.model, device.manufacturer]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(keyword));
    const matchesStatus = deviceFilters.status === "ALL" || device.status === deviceFilters.status;
    return matchesKeyword && matchesStatus;
  })
);

const filteredBorrowRecords = computed(() =>
  dashboard.borrowRecords.filter((record) => borrowFilters.status === "ALL" || record.status === borrowFilters.status)
);

const deviceStatusChartData = computed(() => {
  const counts = {
    IDLE: 0,
    IN_USE: 0,
    FAULTY: 0,
    SCRAPPED: 0
  };

  dashboard.devices.forEach((device) => {
    if (counts[device.status] !== undefined) {
      counts[device.status] += 1;
    }
  });

  return {
    labels: ["空闲", "使用中", "故障", "报废"],
    datasets: [
      {
        backgroundColor: ["#2f7d4b", "#b66e14", "#9b2d20", "#596273"],
        data: [counts.IDLE, counts.IN_USE, counts.FAULTY, counts.SCRAPPED],
        borderWidth: 0
      }
    ]
  };
});

const deviceBorrowChartData = computed(() => ({
  labels: dashboard.deviceRanking.map((item) => item.name || item.assetNumber),
  datasets: [
    {
      label: "借用次数",
      backgroundColor: "#9f3f24",
      borderRadius: 8,
      data: dashboard.deviceRanking.map((item) => item.borrowCount)
    }
  ]
}));

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: "bottom"
    }
  }
};

const barChartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      display: false
    }
  },
  scales: {
    y: {
      beginAtZero: true,
      ticks: {
        precision: 0
      }
    }
  }
};

function resetObject(target, source) {
  Object.keys(target).forEach((key) => {
    target[key] = source[key] ?? "";
  });
}

function resetCreateForms() {
  resetObject(deviceForm, {
    assetNumber: "",
    name: "",
    model: "",
    manufacturer: "",
    purchaseDate: "",
    status: "IDLE",
    specifications: ""
  });
  resetObject(userForm, {
    username: "",
    password: "",
    realName: "",
    email: "",
    role: "STUDENT"
  });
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
    dashboard.stats = data.stats;
    dashboard.devices = data.devices;
    dashboard.users = data.users;
    dashboard.borrowRecords = data.borrowRecords;
    dashboard.deviceRanking = data.deviceRanking;
    dashboard.userRanking = data.userRanking;
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  } finally {
    loading.value = false;
  }
}

async function submitDevice() {
  try {
    await createDevice({ ...deviceForm });
    resetCreateForms();
    await loadAll();
    setNotice("设备创建成功", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitUser() {
  try {
    await createUser({ ...userForm });
    resetCreateForms();
    await loadAll();
    setNotice("用户创建成功", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function openDeviceEdit(device) {
  resetObject(editingDevice, {
    id: device.id,
    assetNumber: device.assetNumber,
    name: device.name,
    model: device.model,
    manufacturer: device.manufacturer,
    purchaseDate: device.purchaseDate?.slice?.(0, 10) || "",
    status: device.status,
    specifications: device.specifications
  });
  deviceEditVisible.value = true;
}

function openUserEdit(user) {
  resetObject(editingUser, {
    id: user.id,
    username: user.username,
    password: user.password,
    realName: user.realName,
    email: user.email,
    role: user.role
  });
  userEditVisible.value = true;
}

async function submitDeviceEdit() {
  try {
    await updateDevice(editingDevice.id, { ...editingDevice });
    deviceEditVisible.value = false;
    await loadAll();
    setNotice("设备修改成功", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitUserEdit() {
  try {
    await updateUser(editingUser.id, { ...editingUser });
    userEditVisible.value = false;
    await loadAll();
    setNotice("用户修改成功", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function openDeleteConfirm(type, item) {
  deleteTarget.value = {
    type,
    id: item.id,
    name: type === "device" ? item.name : item.username
  };
  deleteConfirmVisible.value = true;
}

async function confirmDelete() {
  try {
    if (deleteTarget.value.type === "device") {
      await deleteDevice(deleteTarget.value.id);
      setNotice("设备已删除", "success");
    } else if (deleteTarget.value.type === "user") {
      await deleteUser(deleteTarget.value.id);
      setNotice("用户已删除", "success");
    }
    deleteConfirmVisible.value = false;
    await loadAll();
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function handleBorrowAction(action, id) {
  try {
    if (action === "approve") {
      await approveBorrowRecord(id);
      setNotice(`记录 ${id} 已批准`, "success");
    } else if (action === "reject") {
      await rejectBorrowRecord(id);
      setNotice(`记录 ${id} 已拒绝`, "success");
    } else {
      await returnBorrowRecord(id);
      setNotice(`记录 ${id} 已归还`, "success");
    }
    await loadAll();
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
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
              <div class="text-body-2 drawer-subtitle">管理员后台</div>
            </div>
          </div>
        </div>

        <div class="px-4 pb-4">
          <v-sheet class="user-identity pa-4" rounded="xl">
            <div class="text-overline">当前管理员</div>
            <div class="text-h6 font-weight-bold">{{ session?.realName || session?.username }}</div>
            <div class="text-body-2 text-medium-emphasis">{{ session?.username }} / {{ session?.role }}</div>
          </v-sheet>
        </div>

        <div class="px-4 pb-3">
          <v-btn block color="primary" variant="flat" size="large" :loading="loading" @click="loadAll">刷新全部数据</v-btn>
        </div>

        <div class="px-4 pb-4">
          <v-btn block variant="tonal" color="white" @click="logout">退出登录</v-btn>
        </div>

        <v-list nav density="comfortable" class="px-3">
          <v-list-item
            v-for="section in sections"
            :key="section.key"
            rounded="xl"
            :active="activeSection === section.key"
            :prepend-icon="section.icon"
            :title="section.title"
            @click="activeSection = section.key"
          />
        </v-list>
      </v-navigation-drawer>

      <v-main class="main-area">
        <v-container fluid class="pa-6">
          <v-sheet class="hero pa-6 pa-md-8">
            <div class="hero-grid">
              <div>
                <div class="hero-eyebrow">Admin Workspace</div>
                <h1 class="hero-title">实验室设备管理后台</h1>
                <p class="hero-copy">用于设备、用户、审批和统计的集中管理</p>
              </div>
              <div class="hero-panel">
                <div class="hero-panel-label">当前模块</div>
                <div class="hero-panel-title">{{ sections.find((section) => section.key === activeSection)?.title }}</div>
                <div class="hero-panel-hint"></div>
              </div>
            </div>
          </v-sheet>

          <section v-if="activeSection === 'dashboard'" class="mt-6">
            <v-row>
              <v-col v-for="card in statsCards" :key="card.label" cols="12" sm="6" md="4" lg="2">
                <v-card class="stat-card" :class="`stat-card--${card.tone}`">
                  <v-card-text>
                    <div class="text-caption">{{ card.label }}</div>
                    <div class="text-h4 font-weight-bold mt-2">{{ card.value }}</div>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>

            <v-row class="mt-2">
              <v-col cols="12" md="6">
                <v-card class="content-card">
                  <v-card-title>设备状态分布</v-card-title>
                  <v-card-text>
                    <div class="chart-stage">
                      <Pie :data="deviceStatusChartData" :options="chartOptions" />
                    </div>
                  </v-card-text>
                </v-card>
              </v-col>
              <v-col cols="12" md="6">
                <v-card class="content-card">
                  <v-card-title>设备借用频率</v-card-title>
                  <v-card-text>
                    <div class="chart-stage">
                      <Bar :data="deviceBorrowChartData" :options="barChartOptions" />
                    </div>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>

            <v-row class="mt-2">
              <v-col cols="12" md="6">
                <v-card class="content-card">
                  <v-card-title>设备借用排行</v-card-title>
                  <v-card-text>
                    <v-list lines="two">
                      <v-list-item
                        v-for="item in dashboard.deviceRanking"
                        :key="item.deviceId"
                        :title="`${item.assetNumber} / ${item.name}`"
                        :subtitle="`借用次数：${item.borrowCount}`"
                      />
                    </v-list>
                  </v-card-text>
                </v-card>
              </v-col>
              <v-col cols="12" md="6">
                <v-card class="content-card">
                  <v-card-title>用户借用排行</v-card-title>
                  <v-card-text>
                    <v-list lines="two">
                      <v-list-item
                        v-for="item in dashboard.userRanking"
                        :key="item.userId"
                        :title="`${item.username} / ${item.realName}`"
                        :subtitle="`借用次数：${item.borrowCount}`"
                      />
                    </v-list>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>
          </section>

          <section v-if="activeSection === 'devices'" class="mt-6">
            <v-row>
              <v-col cols="12" lg="4">
                <v-card class="content-card form-card">
                  <v-card-title>新增设备</v-card-title>
                  <v-card-text>
                    <v-row>
                      <v-col cols="12"><v-text-field v-model="deviceForm.assetNumber" label="资产编号" /></v-col>
                      <v-col cols="12"><v-text-field v-model="deviceForm.name" label="设备名称" /></v-col>
                      <v-col cols="12" md="6"><v-text-field v-model="deviceForm.model" label="型号" /></v-col>
                      <v-col cols="12" md="6"><v-text-field v-model="deviceForm.manufacturer" label="制造商" /></v-col>
                      <v-col cols="12" md="6"><v-text-field v-model="deviceForm.purchaseDate" label="购入日期" type="date" /></v-col>
                      <v-col cols="12" md="6">
                        <v-select v-model="deviceForm.status" label="设备状态" :items="['IDLE', 'IN_USE', 'FAULTY', 'SCRAPPED']" />
                      </v-col>
                      <v-col cols="12"><v-textarea v-model="deviceForm.specifications" label="规格说明" rows="2" /></v-col>
                    </v-row>
                    <v-btn color="primary" block @click="submitDevice">提交设备</v-btn>
                  </v-card-text>
                </v-card>
              </v-col>

              <v-col cols="12" lg="8">
                <v-card class="content-card">
                  <v-card-title>设备列表</v-card-title>
                  <v-card-text>
                    <div class="toolbar-grid mb-4">
                      <v-text-field
                        v-model="deviceFilters.keyword"
                        label="搜索设备名称 / 编号 / 型号"
                        prepend-inner-icon="mdi-magnify"
                        hide-details
                      />
                      <v-select
                        v-model="deviceFilters.status"
                        label="按状态筛选"
                        :items="['ALL', 'IDLE', 'IN_USE', 'FAULTY', 'SCRAPPED']"
                        hide-details
                      />
                    </div>

                    <v-table>
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>资产编号</th>
                          <th>名称</th>
                          <th>型号</th>
                          <th>状态</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="device in filteredDevices" :key="device.id">
                          <td>{{ device.id }}</td>
                          <td>{{ device.assetNumber }}</td>
                          <td>{{ device.name }}</td>
                          <td>{{ device.model || "-" }}</td>
                          <td><v-chip size="small" variant="tonal">{{ device.status }}</v-chip></td>
                          <td>
                            <div class="d-flex ga-2">
                              <v-btn size="small" variant="tonal" color="primary" @click="openDeviceEdit(device)">修改</v-btn>
                              <v-btn icon="mdi-close" size="small" variant="text" color="error" @click="openDeleteConfirm('device', device)" />
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </v-table>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>
          </section>

          <section v-if="activeSection === 'users'" class="mt-6">
            <v-row>
              <v-col cols="12" lg="4">
                <v-card class="content-card form-card">
                  <v-card-title>新增用户</v-card-title>
                  <v-card-text>
                    <v-row>
                      <v-col cols="12"><v-text-field v-model="userForm.username" label="用户名" /></v-col>
                      <v-col cols="12"><v-text-field v-model="userForm.password" label="密码" /></v-col>
                      <v-col cols="12"><v-text-field v-model="userForm.realName" label="真实姓名" /></v-col>
                      <v-col cols="12"><v-text-field v-model="userForm.email" label="邮箱" /></v-col>
                      <v-col cols="12"><v-select v-model="userForm.role" label="角色" :items="['ADMIN', 'TEACHER', 'STUDENT']" /></v-col>
                    </v-row>
                    <v-btn color="primary" block @click="submitUser">提交用户</v-btn>
                  </v-card-text>
                </v-card>
              </v-col>

              <v-col cols="12" lg="8">
                <v-card class="content-card">
                  <v-card-title>用户列表</v-card-title>
                  <v-card-text>
                    <v-table>
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>用户名</th>
                          <th>真实姓名</th>
                          <th>邮箱</th>
                          <th>角色</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="user in dashboard.users" :key="user.id">
                          <td>{{ user.id }}</td>
                          <td>{{ user.username }}</td>
                          <td>{{ user.realName }}</td>
                          <td>{{ user.email || "-" }}</td>
                          <td><v-chip size="small" variant="tonal">{{ user.role }}</v-chip></td>
                          <td>
                            <div class="d-flex ga-2">
                              <v-btn size="small" variant="tonal" color="primary" @click="openUserEdit(user)">修改</v-btn>
                              <v-btn icon="mdi-close" size="small" variant="text" color="error" @click="openDeleteConfirm('user', user)" />
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </v-table>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>
          </section>

          <section v-if="activeSection === 'borrow'" class="mt-6">
            <v-card class="content-card">
              <v-card-title>审批中心</v-card-title>
              <v-card-text>
                <div class="toolbar-grid toolbar-grid--single mb-4">
                  <v-select
                    v-model="borrowFilters.status"
                    label="按领用状态筛选"
                    :items="['ALL', 'PENDING', 'APPROVED', 'REJECTED', 'RETURNED']"
                    hide-details
                  />
                </div>
                <v-table>
                  <thead>
                    <tr>
                      <th>记录 ID</th>
                      <th>设备</th>
                      <th>借用人</th>
                      <th>借用日期</th>
                      <th>状态</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="record in filteredBorrowRecords" :key="record.id">
                      <td>{{ record.id }}</td>
                      <td>{{ record.device?.name || `设备 ${record.device?.id}` }}</td>
                      <td>{{ record.borrower?.realName || record.borrower?.username || `用户 ${record.borrower?.id}` }}</td>
                      <td>{{ record.borrowDate?.slice(0, 10) }}</td>
                      <td><v-chip size="small" :color="statusColor(record.status)" variant="tonal">{{ record.status }}</v-chip></td>
                      <td>
                        <div class="d-flex flex-wrap ga-2">
                          <v-btn v-if="record.status === 'PENDING'" size="small" color="success" @click="handleBorrowAction('approve', record.id)">批准</v-btn>
                          <v-btn v-if="record.status === 'PENDING'" size="small" color="error" variant="tonal" @click="handleBorrowAction('reject', record.id)">拒绝</v-btn>
                          <v-btn v-if="record.status === 'APPROVED'" size="small" color="warning" @click="handleBorrowAction('return', record.id)">归还</v-btn>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </v-table>
              </v-card-text>
            </v-card>
          </section>

          <v-dialog v-model="deviceEditVisible" max-width="680">
            <v-card class="content-card">
              <v-card-title>修改设备</v-card-title>
              <v-card-text>
                <v-row>
                  <v-col cols="12" md="6"><v-text-field v-model="editingDevice.assetNumber" label="资产编号" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingDevice.name" label="设备名称" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingDevice.model" label="型号" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingDevice.manufacturer" label="制造商" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingDevice.purchaseDate" label="购入日期" type="date" /></v-col>
                  <v-col cols="12" md="6">
                    <v-select v-model="editingDevice.status" label="设备状态" :items="['IDLE', 'IN_USE', 'FAULTY', 'SCRAPPED']" />
                  </v-col>
                  <v-col cols="12"><v-textarea v-model="editingDevice.specifications" label="规格说明" rows="3" /></v-col>
                </v-row>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="deviceEditVisible = false">取消</v-btn>
                <v-btn color="primary" @click="submitDeviceEdit">保存修改</v-btn>
              </v-card-actions>
            </v-card>
          </v-dialog>

          <v-dialog v-model="userEditVisible" max-width="680">
            <v-card class="content-card">
              <v-card-title>修改用户</v-card-title>
              <v-card-text>
                <v-row>
                  <v-col cols="12" md="6"><v-text-field v-model="editingUser.username" label="用户名" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingUser.password" label="密码" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingUser.realName" label="真实姓名" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingUser.email" label="邮箱" /></v-col>
                  <v-col cols="12"><v-select v-model="editingUser.role" label="角色" :items="['ADMIN', 'TEACHER', 'STUDENT']" /></v-col>
                </v-row>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="userEditVisible = false">取消</v-btn>
                <v-btn color="primary" @click="submitUserEdit">保存修改</v-btn>
              </v-card-actions>
            </v-card>
          </v-dialog>

          <v-dialog v-model="deleteConfirmVisible" max-width="480">
            <v-card class="content-card">
              <v-card-title>确认删除</v-card-title>
              <v-card-text>
                确认删除 <strong>{{ deleteTarget.type === "device" ? "设备" : "用户" }}</strong>
                “{{ deleteTarget.name }}”吗？此操作不可撤销。
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="deleteConfirmVisible = false">取消</v-btn>
                <v-btn color="error" @click="confirmDelete">确认删除</v-btn>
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
