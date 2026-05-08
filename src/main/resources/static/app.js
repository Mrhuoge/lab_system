const messageBar = document.getElementById("messageBar");

const endpoints = {
    devices: "/device",
    users: "/user",
    borrowRecords: "/borrow-record",
    adminStats: "/admin/stats",
    deviceRanking: "/admin/stats/devices/borrow-count",
    userRanking: "/admin/stats/users/borrow-count"
};

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    });

    if (response.status === 204) {
        return null;
    }

    const data = await response.json();

    if (!response.ok) {
        const errorMessage = data.error || "Request failed";
        throw new Error(errorMessage);
    }

    return data;
}

function setMessage(message, isError = false) {
    messageBar.textContent = message;
    messageBar.style.background = isError ? "rgba(122, 32, 16, 0.94)" : "rgba(31, 26, 23, 0.92)";
}

function formatDate(value) {
    if (!value) {
        return "-";
    }
    return value.toString().slice(0, 10);
}

function fillStats(statistics) {
    document.getElementById("deviceCount").textContent = statistics.deviceCount ?? 0;
    document.getElementById("userCount").textContent = statistics.userCount ?? 0;
    document.getElementById("borrowRecordCount").textContent = statistics.borrowRecordCount ?? 0;
    document.getElementById("pendingBorrowCount").textContent = statistics.pendingBorrowCount ?? 0;
    document.getElementById("approvedBorrowCount").textContent = statistics.approvedBorrowCount ?? 0;
    document.getElementById("returnedBorrowCount").textContent = statistics.returnedBorrowCount ?? 0;
}

function renderDevices(devices) {
    const tbody = document.getElementById("deviceTableBody");
    tbody.innerHTML = devices.map(device => `
        <tr>
            <td>${device.id}</td>
            <td>${device.assetNumber}</td>
            <td>${device.name}</td>
            <td>${device.status}</td>
        </tr>
    `).join("");
}

function renderUsers(users) {
    const tbody = document.getElementById("userTableBody");
    tbody.innerHTML = users.map(user => `
        <tr>
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>${user.realName}</td>
            <td>${user.role}</td>
        </tr>
    `).join("");
}

function buildBorrowActions(record) {
    if (record.status === "PENDING") {
        return `
            <button class="action-button approve" type="button" data-action="approve" data-id="${record.id}">批准</button>
            <button class="action-button reject" type="button" data-action="reject" data-id="${record.id}">拒绝</button>
        `;
    }

    if (record.status === "APPROVED") {
        return `
            <button class="action-button return" type="button" data-action="return" data-id="${record.id}">归还</button>
        `;
    }

    return `<span>-</span>`;
}

function renderBorrowRecords(records) {
    const tbody = document.getElementById("borrowTableBody");
    tbody.innerHTML = records.map(record => `
        <tr>
            <td>${record.id}</td>
            <td>${record.device?.id ?? "-"}</td>
            <td>${record.borrower?.id ?? "-"}</td>
            <td>${record.status}</td>
            <td>${formatDate(record.borrowDate)}</td>
            <td><div class="row-actions">${buildBorrowActions(record)}</div></td>
        </tr>
    `).join("");
}

function renderRanking(targetId, rows, primaryKey, secondaryKey) {
    const list = document.getElementById(targetId);
    list.innerHTML = rows.map(row => `
        <li>
            <span>${row[primaryKey]} / ${row[secondaryKey]}</span>
            <strong>${row.borrowCount}</strong>
        </li>
    `).join("");
}

async function loadDashboard() {
    const [statistics, devices, users, borrowRecords, deviceRanking, userRanking] = await Promise.all([
        request(endpoints.adminStats),
        request(endpoints.devices),
        request(endpoints.users),
        request(endpoints.borrowRecords),
        request(endpoints.deviceRanking),
        request(endpoints.userRanking)
    ]);

    fillStats(statistics);
    renderDevices(devices);
    renderUsers(users);
    renderBorrowRecords(borrowRecords);
    renderRanking("deviceRankingList", deviceRanking, "assetNumber", "name");
    renderRanking("userRankingList", userRanking, "username", "realName");
}

async function submitJsonForm(form, url, payloadBuilder) {
    form.addEventListener("submit", async event => {
        event.preventDefault();

        try {
            const payload = payloadBuilder(new FormData(form));
            await request(url, {
                method: "POST",
                body: JSON.stringify(payload)
            });
            form.reset();
            await loadDashboard();
            setMessage("操作成功，数据已刷新。");
        } catch (error) {
            setMessage(error.message, true);
        }
    });
}

function registerActionButtons() {
    document.getElementById("borrowTableBody").addEventListener("click", async event => {
        const button = event.target.closest("button[data-action]");
        if (!button) {
            return;
        }

        const action = button.dataset.action;
        const id = button.dataset.id;

        try {
            await request(`${endpoints.borrowRecords}/id/${id}/${action}`, {
                method: "PUT"
            });
            await loadDashboard();
            setMessage(`领用记录 ${id} 操作成功。`);
        } catch (error) {
            setMessage(error.message, true);
        }
    });
}

function registerRefreshButtons() {
    document.getElementById("refreshAllButton").addEventListener("click", async () => {
        try {
            await loadDashboard();
            setMessage("全部数据已刷新。");
        } catch (error) {
            setMessage(error.message, true);
        }
    });

    ["refreshDevicesButton", "refreshUsersButton", "refreshBorrowRecordsButton", "refreshRankingsButton"]
        .forEach(id => {
            document.getElementById(id).addEventListener("click", async () => {
                try {
                    await loadDashboard();
                    setMessage("数据已刷新。");
                } catch (error) {
                    setMessage(error.message, true);
                }
            });
        });
}

submitJsonForm(document.getElementById("deviceForm"), endpoints.devices, formData => ({
    assetNumber: formData.get("assetNumber"),
    name: formData.get("name"),
    model: formData.get("model"),
    manufacturer: formData.get("manufacturer"),
    purchaseDate: formData.get("purchaseDate"),
    status: formData.get("status"),
    specifications: formData.get("specifications")
}));

submitJsonForm(document.getElementById("userForm"), endpoints.users, formData => ({
    username: formData.get("username"),
    password: formData.get("password"),
    realName: formData.get("realName"),
    email: formData.get("email"),
    role: formData.get("role")
}));

submitJsonForm(document.getElementById("borrowForm"), endpoints.borrowRecords, formData => ({
    deviceId: Number(formData.get("deviceId")),
    borrowerId: Number(formData.get("borrowerId")),
    borrowReason: formData.get("borrowReason"),
    borrowDate: formData.get("borrowDate")
}));

registerActionButtons();
registerRefreshButtons();

loadDashboard()
    .then(() => setMessage("系统已就绪。"))
    .catch(error => setMessage(error.message, true));
