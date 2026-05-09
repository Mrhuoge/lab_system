<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import {
  approveExperimentBooking,
  createDevice,
  createExperiment,
  createUser,
  deleteDevice,
  deleteExperiment,
  deleteUser,
  fetchAdminDashboard,
  rejectExperimentBooking,
  updateDevice,
  updateExperiment,
  updateExperimentStatus,
  updateUser
} from "../services/api";
import { clearSession, getSession } from "../services/session";

const router = useRouter();
const session = getSession();
const loading = ref(false);
const message = ref("管理员工作台已就绪。");
const messageColor = ref("secondary");
const snackbarVisible = ref(false);
const activeSection = ref("dashboard");

const deviceEditVisible = ref(false);
const userEditVisible = ref(false);
const experimentEditVisible = ref(false);
const deleteConfirmVisible = ref(false);
const deleteTarget = ref({ type: "", id: null, name: "" });

const sections = [
  { key: "dashboard", title: "系统总览", icon: "mdi-view-dashboard-outline" },
  { key: "devices", title: "设备管理", icon: "mdi-laptop" },
  { key: "experiments", title: "实验管理", icon: "mdi-flask-outline" },
  { key: "bookings", title: "实验预约审批", icon: "mdi-calendar-check-outline" },
  { key: "users", title: "用户管理", icon: "mdi-account-group-outline" }
];

const dashboard = reactive({
  stats: {},
  devices: [],
  users: [],
  experiments: [],
  experimentBookings: [],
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
  status: "AVAILABLE",
  specifications: ""
});

const userForm = reactive({
  username: "",
  password: "",
  realName: "",
  email: "",
  role: "TEACHER"
});

const experimentForm = reactive(createEmptyExperimentForm());
const editingDevice = reactive({ ...deviceForm, id: null });
const editingUser = reactive({ ...userForm, id: null });
const editingExperiment = reactive({ ...createEmptyExperimentForm(), id: null });

const deviceFilters = reactive({
  keyword: "",
  status: "ALL"
});

const experimentFilters = reactive({
  keyword: "",
  status: "ALL"
});

const bookingFilters = reactive({
  status: "ALL",
  keyword: ""
});

const statsCards = computed(() => [
  { label: "设备总数", value: dashboard.stats.deviceCount ?? "-", tone: "clay" },
  { label: "实验模板", value: dashboard.stats.experimentCount ?? "-", tone: "forest" },
  { label: "实验预约", value: dashboard.stats.experimentBookingCount ?? "-", tone: "ink" },
  { label: "待审批预约", value: dashboard.stats.pendingExperimentBookingCount ?? "-", tone: "amber" },
  { label: "已预约实验", value: dashboard.stats.bookedExperimentCount ?? "-", tone: "sky" },
  { label: "完成实验", value: dashboard.stats.completedExperimentCount ?? "-", tone: "sage" }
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

const filteredExperiments = computed(() =>
  dashboard.experiments.filter((experiment) => {
    const keyword = experimentFilters.keyword.trim().toLowerCase();
    const matchesKeyword =
      keyword === "" ||
      [experiment.name, experiment.code, experiment.category, experiment.location]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(keyword));
    const matchesStatus = experimentFilters.status === "ALL" || experiment.status === experimentFilters.status;
    return matchesKeyword && matchesStatus;
  })
);

const filteredBookings = computed(() =>
  dashboard.experimentBookings.filter((booking) => {
    const keyword = bookingFilters.keyword.trim().toLowerCase();
    const matchesKeyword =
      keyword === "" ||
      [booking.bookingNo, booking.experimentName, booking.realName, booking.username]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(keyword));
    const matchesStatus = bookingFilters.status === "ALL" || booking.bookingStatus === bookingFilters.status;
    return matchesKeyword && matchesStatus;
  })
);

function createEmptyExperimentForm() {
  return {
    code: "",
    name: "",
    summary: "",
    coverUrl: "",
    category: "",
    status: "ENABLED",
    createdByUserId: session?.id ?? null,
    durationMinutes: 90,
    maxParticipants: 1,
    location: "A505",
    precautions: "",
    steps: "",
    approvalRequired: true,
    bookableTimeSlots: "09:00,14:00",
    requirements: [
      {
        deviceId: null,
        requiredQuantity: 1,
        required: true,
        remark: ""
      }
    ]
  };
}

function resetObject(target, source) {
  Object.keys(target).forEach((key) => {
    target[key] = source[key];
  });
}

function resetCreateForms() {
  resetObject(deviceForm, {
    assetNumber: "",
    name: "",
    model: "",
    manufacturer: "",
    purchaseDate: "",
    status: "AVAILABLE",
    specifications: ""
  });
  resetObject(userForm, {
    username: "",
    password: "",
    realName: "",
    email: "",
    role: "TEACHER"
  });
  resetExperimentForm(experimentForm);
}

function resetExperimentForm(target) {
  const next = createEmptyExperimentForm();
  Object.keys(target).forEach((key) => {
    if (Array.isArray(next[key])) {
      target[key] = next[key].map((item) => ({ ...item }));
    } else {
      target[key] = next[key];
    }
  });
}

function normalizeExperimentPayload(formState) {
  return {
    ...formState,
    durationMinutes: Number(formState.durationMinutes),
    maxParticipants: Number(formState.maxParticipants),
    createdByUserId: Number(formState.createdByUserId),
    requirements: formState.requirements
      .filter((item) => item.deviceId)
      .map((item) => ({
        deviceId: Number(item.deviceId),
        requiredQuantity: Number(item.requiredQuantity),
        required: item.required,
        remark: item.remark
      }))
  };
}

function setNotice(text, color = "secondary") {
  message.value = text;
  messageColor.value = color;
  snackbarVisible.value = true;
}

async function loadAll() {
  loading.value = true;
  try {
    const data = await fetchAdminDashboard();
    dashboard.stats = data.stats;
    dashboard.devices = data.devices;
    dashboard.users = data.users;
    dashboard.experiments = data.experiments;
    dashboard.experimentBookings = data.experimentBookings;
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
    setNotice("设备创建成功。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitUser() {
  try {
    await createUser({ ...userForm });
    resetCreateForms();
    await loadAll();
    setNotice("用户创建成功。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitExperiment() {
  try {
    await createExperiment(normalizeExperimentPayload(experimentForm));
    resetCreateForms();
    await loadAll();
    setNotice("实验模板创建成功。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function openDeviceEdit(device) {
  resetObject(editingDevice, {
    id: device.id,
    assetNumber: device.assetNumber,
    name: device.name,
    model: device.model ?? "",
    manufacturer: device.manufacturer ?? "",
    purchaseDate: device.purchaseDate?.slice?.(0, 10) || "",
    status: device.status,
    specifications: device.specifications ?? ""
  });
  deviceEditVisible.value = true;
}

function openUserEdit(user) {
  resetObject(editingUser, {
    id: user.id,
    username: user.username,
    password: user.password,
    realName: user.realName,
    email: user.email ?? "",
    role: user.role
  });
  userEditVisible.value = true;
}

function openExperimentEdit(experiment) {
  editingExperiment.id = experiment.id;
  editingExperiment.code = experiment.code;
  editingExperiment.name = experiment.name;
  editingExperiment.summary = experiment.summary ?? "";
  editingExperiment.coverUrl = experiment.coverUrl ?? "";
  editingExperiment.category = experiment.category ?? "";
  editingExperiment.status = experiment.status;
  editingExperiment.createdByUserId = experiment.createdByUserId ?? session?.id;
  editingExperiment.durationMinutes = experiment.durationMinutes;
  editingExperiment.maxParticipants = experiment.maxParticipants;
  editingExperiment.location = experiment.location ?? "A505";
  editingExperiment.precautions = experiment.precautions ?? "";
  editingExperiment.steps = experiment.steps ?? "";
  editingExperiment.approvalRequired = experiment.approvalRequired;
  editingExperiment.bookableTimeSlots = experiment.bookableTimeSlots ?? "";
  editingExperiment.requirements = (experiment.requirements ?? []).map((item) => ({
    deviceId: item.deviceId,
    requiredQuantity: item.requiredQuantity,
    required: item.required,
    remark: item.remark ?? ""
  }));
  if (editingExperiment.requirements.length === 0) {
    editingExperiment.requirements = [{ deviceId: null, requiredQuantity: 1, required: true, remark: "" }];
  }
  experimentEditVisible.value = true;
}

async function submitDeviceEdit() {
  try {
    await updateDevice(editingDevice.id, { ...editingDevice });
    deviceEditVisible.value = false;
    await loadAll();
    setNotice("设备修改成功。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitUserEdit() {
  try {
    await updateUser(editingUser.id, { ...editingUser });
    userEditVisible.value = false;
    await loadAll();
    setNotice("用户修改成功。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function submitExperimentEdit() {
  try {
    await updateExperiment(editingExperiment.id, normalizeExperimentPayload(editingExperiment));
    experimentEditVisible.value = false;
    await loadAll();
    setNotice("实验模板修改成功。", "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function openDeleteConfirm(type, item) {
  const nameMap = {
    device: item.name,
    user: item.username,
    experiment: item.name
  };
  deleteTarget.value = {
    type,
    id: item.id,
    name: nameMap[type]
  };
  deleteConfirmVisible.value = true;
}

async function confirmDelete() {
  try {
    if (deleteTarget.value.type === "device") {
      await deleteDevice(deleteTarget.value.id);
      setNotice("设备已删除。", "success");
    } else if (deleteTarget.value.type === "user") {
      await deleteUser(deleteTarget.value.id);
      setNotice("用户已删除。", "success");
    } else if (deleteTarget.value.type === "experiment") {
      await deleteExperiment(deleteTarget.value.id);
      setNotice("实验模板已删除。", "success");
    }
    deleteConfirmVisible.value = false;
    await loadAll();
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function toggleExperimentStatus(experiment) {
  try {
    const nextStatus = experiment.status === "ENABLED" ? "DISABLED" : "ENABLED";
    await updateExperimentStatus(experiment.id, nextStatus);
    await loadAll();
    setNotice(`实验已${nextStatus === "ENABLED" ? "启用" : "停用"}。`, "success");
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

async function handleBookingAction(action, id) {
  try {
    if (action === "approve") {
      await approveExperimentBooking(id);
      setNotice(`预约 ${id} 已审批通过。`, "success");
    } else {
      await rejectExperimentBooking(id);
      setNotice(`预约 ${id} 已驳回。`, "success");
    }
    await loadAll();
  } catch (error) {
    setNotice(error.response?.data?.error || error.message, "error");
  }
}

function addRequirement(target) {
  target.requirements.push({
    deviceId: null,
    requiredQuantity: 1,
    required: true,
    remark: ""
  });
}

function removeRequirement(target, index) {
  if (target.requirements.length === 1) {
    target.requirements[0] = { deviceId: null, requiredQuantity: 1, required: true, remark: "" };
    return;
  }
  target.requirements.splice(index, 1);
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
              <div class="text-body-2 drawer-subtitle">管理员工作台</div>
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
                <h1 class="hero-title">实验室设备与实验预约管理后台</h1>
                <p class="hero-copy">
                  这里集中处理设备生命周期、实验模板维护、预约审批和系统基础数据。实验占用已从设备状态中拆分，不再通过设备状态表达临时占用。
                </p>
              </div>
              <div class="hero-panel">
                <div class="hero-panel-label">当前模块</div>
                <div class="hero-panel-title">{{ sections.find((section) => section.key === activeSection)?.title }}</div>
                <div class="hero-panel-hint">优先完成实验模板和预约闭环，其次再补充更细的演示数据和高级配置。</div>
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
                  <v-card-title>设备生命周期状态</v-card-title>
                  <v-card-text>
                    <v-table>
                      <thead>
                        <tr>
                          <th>状态</th>
                          <th>数量</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="(value, key) in dashboard.stats.statusCounts || {}" :key="key">
                          <td>{{ key }}</td>
                          <td>{{ value }}</td>
                        </tr>
                      </tbody>
                    </v-table>
                  </v-card-text>
                </v-card>
              </v-col>
              <v-col cols="12" md="6">
                <v-card class="content-card">
                  <v-card-title>实验预约状态</v-card-title>
                  <v-card-text>
                    <v-list lines="two">
                      <v-list-item title="待审批" :subtitle="`数量：${dashboard.stats.pendingExperimentBookingCount ?? 0}`" />
                      <v-list-item title="已预约" :subtitle="`数量：${dashboard.stats.bookedExperimentCount ?? 0}`" />
                      <v-list-item title="已完成" :subtitle="`数量：${dashboard.stats.completedExperimentCount ?? 0}`" />
                      <v-list-item title="已驳回" :subtitle="`数量：${dashboard.stats.rejectedExperimentBookingCount ?? 0}`" />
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
                        <v-select v-model="deviceForm.status" label="设备状态" :items="['AVAILABLE', 'MAINTENANCE', 'FAULTY', 'SCRAPPED']" />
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
                        :items="['ALL', 'AVAILABLE', 'MAINTENANCE', 'FAULTY', 'SCRAPPED']"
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

          <section v-if="activeSection === 'experiments'" class="mt-6">
            <v-row>
              <v-col cols="12" lg="4">
                <v-card class="content-card form-card">
                  <v-card-title>新增实验模板</v-card-title>
                  <v-card-text>
                    <v-row>
                      <v-col cols="12"><v-text-field v-model="experimentForm.code" label="实验编号" /></v-col>
                      <v-col cols="12"><v-text-field v-model="experimentForm.name" label="实验名称" /></v-col>
                      <v-col cols="12"><v-text-field v-model="experimentForm.category" label="实验分类" /></v-col>
                      <v-col cols="12"><v-text-field v-model="experimentForm.coverUrl" label="封面链接" /></v-col>
                      <v-col cols="12"><v-text-field v-model="experimentForm.location" label="实验地点" /></v-col>
                      <v-col cols="12" md="6"><v-text-field v-model="experimentForm.durationMinutes" label="时长(分钟)" type="number" /></v-col>
                      <v-col cols="12" md="6"><v-text-field v-model="experimentForm.maxParticipants" label="最大参与人数" type="number" /></v-col>
                      <v-col cols="12" md="6"><v-select v-model="experimentForm.status" label="状态" :items="['ENABLED', 'DISABLED']" /></v-col>
                      <v-col cols="12" md="6"><v-switch v-model="experimentForm.approvalRequired" color="primary" label="需要审批" inset /></v-col>
                      <v-col cols="12"><v-text-field v-model="experimentForm.bookableTimeSlots" label="可预约时段（英文逗号分隔）" /></v-col>
                      <v-col cols="12"><v-textarea v-model="experimentForm.summary" label="实验简介" rows="2" /></v-col>
                      <v-col cols="12"><v-textarea v-model="experimentForm.precautions" label="注意事项" rows="2" /></v-col>
                      <v-col cols="12"><v-textarea v-model="experimentForm.steps" label="步骤说明" rows="3" /></v-col>
                    </v-row>

                    <div class="mt-4">
                      <div class="d-flex align-center justify-space-between mb-2">
                        <div class="text-subtitle-2">设备需求</div>
                        <v-btn size="small" variant="tonal" color="primary" @click="addRequirement(experimentForm)">添加设备</v-btn>
                      </div>
                      <v-sheet
                        v-for="(requirement, index) in experimentForm.requirements"
                        :key="`create-${index}`"
                        class="requirement-card pa-3 mb-3"
                        rounded="lg"
                      >
                        <v-row>
                          <v-col cols="12"><v-select v-model="requirement.deviceId" label="设备" :items="dashboard.devices" item-title="name" item-value="id" /></v-col>
                          <v-col cols="12" md="6"><v-text-field v-model="requirement.requiredQuantity" label="每套所需数量" type="number" /></v-col>
                          <v-col cols="12" md="6"><v-switch v-model="requirement.required" color="primary" label="必需设备" inset /></v-col>
                          <v-col cols="12"><v-text-field v-model="requirement.remark" label="备注" /></v-col>
                        </v-row>
                        <div class="d-flex justify-end">
                          <v-btn size="small" variant="text" color="error" @click="removeRequirement(experimentForm, index)">移除</v-btn>
                        </div>
                      </v-sheet>
                    </div>

                    <v-btn color="primary" block @click="submitExperiment">提交实验模板</v-btn>
                  </v-card-text>
                </v-card>
              </v-col>

              <v-col cols="12" lg="8">
                <v-card class="content-card">
                  <v-card-title>实验模板列表</v-card-title>
                  <v-card-text>
                    <div class="toolbar-grid mb-4">
                      <v-text-field
                        v-model="experimentFilters.keyword"
                        label="搜索实验名称 / 编号 / 分类"
                        prepend-inner-icon="mdi-magnify"
                        hide-details
                      />
                      <v-select v-model="experimentFilters.status" label="按状态筛选" :items="['ALL', 'ENABLED', 'DISABLED']" hide-details />
                    </div>

                    <v-row>
                      <v-col v-for="experiment in filteredExperiments" :key="experiment.id" cols="12">
                        <v-card class="device-browser-card" variant="outlined">
                          <v-card-text>
                            <div class="d-flex flex-wrap align-start justify-space-between ga-4">
                              <div class="flex-grow-1">
                                <div class="text-overline">{{ experiment.code }} / {{ experiment.category || "未分类" }}</div>
                                <div class="text-h6 font-weight-bold">{{ experiment.name }}</div>
                                <div class="text-body-2 text-medium-emphasis mt-2">{{ experiment.summary || "暂无简介" }}</div>
                                <div class="text-body-2 mt-3">
                                  时长 {{ experiment.durationMinutes }} 分钟 · 地点 {{ experiment.location }} · {{ experiment.approvalRequired ? "需审批" : "免审批" }}
                                </div>
                                <div class="text-body-2 mt-1">设备需求：{{ experiment.requirements?.length || 0 }} 项</div>
                              </div>
                              <div class="d-flex flex-column align-end ga-2">
                                <v-chip size="small" variant="tonal">{{ experiment.status }}</v-chip>
                                <v-btn size="small" variant="tonal" color="primary" @click="openExperimentEdit(experiment)">修改</v-btn>
                                <v-btn size="small" variant="tonal" :color="experiment.status === 'ENABLED' ? 'warning' : 'success'" @click="toggleExperimentStatus(experiment)">
                                  {{ experiment.status === "ENABLED" ? "停用" : "启用" }}
                                </v-btn>
                                <v-btn size="small" variant="text" color="error" @click="openDeleteConfirm('experiment', experiment)">删除</v-btn>
                              </div>
                            </div>
                          </v-card-text>
                        </v-card>
                      </v-col>
                    </v-row>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>
          </section>

          <section v-if="activeSection === 'bookings'" class="mt-6">
            <v-card class="content-card">
              <v-card-title>实验预约审批</v-card-title>
              <v-card-text>
                <div class="toolbar-grid mb-4">
                  <v-text-field
                    v-model="bookingFilters.keyword"
                    label="搜索预约号 / 实验 / 用户"
                    prepend-inner-icon="mdi-magnify"
                    hide-details
                  />
                  <v-select
                    v-model="bookingFilters.status"
                    label="按预约状态筛选"
                    :items="['ALL', 'PENDING', 'BOOKED', 'CANCELLED', 'COMPLETED', 'REJECTED']"
                    hide-details
                  />
                </div>

                <v-table>
                  <thead>
                    <tr>
                      <th>预约号</th>
                      <th>实验</th>
                      <th>申请人</th>
                      <th>时间</th>
                      <th>状态</th>
                      <th>审批</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="booking in filteredBookings" :key="booking.id">
                      <td>{{ booking.bookingNo }}</td>
                      <td>{{ booking.experimentName }}</td>
                      <td>{{ booking.realName || booking.username }}</td>
                      <td>{{ booking.startTime?.replace('T', ' ') }} ~ {{ booking.endTime?.replace('T', ' ') }}</td>
                      <td><v-chip size="small" variant="tonal">{{ booking.bookingStatus }}</v-chip></td>
                      <td><v-chip size="small" color="info" variant="tonal">{{ booking.approvalStatus }}</v-chip></td>
                      <td>
                        <div class="d-flex flex-wrap ga-2">
                          <v-btn v-if="booking.bookingStatus === 'PENDING'" size="small" color="success" @click="handleBookingAction('approve', booking.id)">通过</v-btn>
                          <v-btn v-if="booking.bookingStatus === 'PENDING'" size="small" color="error" variant="tonal" @click="handleBookingAction('reject', booking.id)">驳回</v-btn>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </v-table>
              </v-card-text>
            </v-card>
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
                    <v-select v-model="editingDevice.status" label="设备状态" :items="['AVAILABLE', 'MAINTENANCE', 'FAULTY', 'SCRAPPED']" />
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

          <v-dialog v-model="experimentEditVisible" max-width="880">
            <v-card class="content-card">
              <v-card-title>修改实验模板</v-card-title>
              <v-card-text>
                <v-row>
                  <v-col cols="12" md="6"><v-text-field v-model="editingExperiment.code" label="实验编号" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingExperiment.name" label="实验名称" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingExperiment.category" label="实验分类" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingExperiment.coverUrl" label="封面链接" /></v-col>
                  <v-col cols="12" md="6"><v-text-field v-model="editingExperiment.location" label="实验地点" /></v-col>
                  <v-col cols="12" md="3"><v-text-field v-model="editingExperiment.durationMinutes" label="时长(分钟)" type="number" /></v-col>
                  <v-col cols="12" md="3"><v-text-field v-model="editingExperiment.maxParticipants" label="最大参与人数" type="number" /></v-col>
                  <v-col cols="12" md="6"><v-select v-model="editingExperiment.status" label="状态" :items="['ENABLED', 'DISABLED']" /></v-col>
                  <v-col cols="12" md="6"><v-switch v-model="editingExperiment.approvalRequired" color="primary" label="需要审批" inset /></v-col>
                  <v-col cols="12"><v-text-field v-model="editingExperiment.bookableTimeSlots" label="可预约时段（英文逗号分隔）" /></v-col>
                  <v-col cols="12"><v-textarea v-model="editingExperiment.summary" label="实验简介" rows="2" /></v-col>
                  <v-col cols="12"><v-textarea v-model="editingExperiment.precautions" label="注意事项" rows="2" /></v-col>
                  <v-col cols="12"><v-textarea v-model="editingExperiment.steps" label="步骤说明" rows="3" /></v-col>
                </v-row>

                <div class="mt-4">
                  <div class="d-flex align-center justify-space-between mb-2">
                    <div class="text-subtitle-2">设备需求</div>
                    <v-btn size="small" variant="tonal" color="primary" @click="addRequirement(editingExperiment)">添加设备</v-btn>
                  </div>
                  <v-sheet
                    v-for="(requirement, index) in editingExperiment.requirements"
                    :key="`edit-${index}`"
                    class="requirement-card pa-3 mb-3"
                    rounded="lg"
                  >
                    <v-row>
                      <v-col cols="12"><v-select v-model="requirement.deviceId" label="设备" :items="dashboard.devices" item-title="name" item-value="id" /></v-col>
                      <v-col cols="12" md="6"><v-text-field v-model="requirement.requiredQuantity" label="每套所需数量" type="number" /></v-col>
                      <v-col cols="12" md="6"><v-switch v-model="requirement.required" color="primary" label="必需设备" inset /></v-col>
                      <v-col cols="12"><v-text-field v-model="requirement.remark" label="备注" /></v-col>
                    </v-row>
                    <div class="d-flex justify-end">
                      <v-btn size="small" variant="text" color="error" @click="removeRequirement(editingExperiment, index)">移除</v-btn>
                    </div>
                  </v-sheet>
                </div>
              </v-card-text>
              <v-card-actions class="px-6 pb-6">
                <v-spacer />
                <v-btn variant="text" @click="experimentEditVisible = false">取消</v-btn>
                <v-btn color="primary" @click="submitExperimentEdit">保存修改</v-btn>
              </v-card-actions>
            </v-card>
          </v-dialog>

          <v-dialog v-model="deleteConfirmVisible" max-width="480">
            <v-card class="content-card">
              <v-card-title>确认删除</v-card-title>
              <v-card-text>
                确认删除 <strong>{{ deleteTarget.type === "device" ? "设备" : deleteTarget.type === "user" ? "用户" : "实验模板" }}</strong>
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
