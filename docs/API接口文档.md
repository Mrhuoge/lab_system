# API接口文档

## 1. 说明

- 项目名称：`lab-system`
- 接口基础地址：`http://localhost:8080`
- 数据格式：`application/json`

常见状态码：

- `200 OK`：请求成功
- `201 Created`：创建成功
- `204 No Content`：删除成功，无响应体
- `400 Bad Request`：请求参数错误
- `404 Not Found`：资源不存在
- `409 Conflict`：资源冲突，例如唯一字段重复

---

## 2. 设备管理模块

### 2.1 新增设备

- 方法：`POST`
- 路径：`/device`

请求体示例：

```json
{
  "assetNumber": "EQ-001",
  "name": "Oscilloscope",
  "model": "TDS2024",
  "manufacturer": "Tektronix",
  "purchaseDate": "2026-04-06",
  "status": "IDLE",
  "specifications": "200MHz"
}
```

### 2.2 查询全部设备

- 方法：`GET`
- 路径：`/device`

### 2.3 按ID查询设备

- 方法：`GET`
- 路径：`/device/id/{id}`

示例：

```text
GET /device/id/1
```

### 2.4 按资产编号查询设备

- 方法：`GET`
- 路径：`/device/asset/{assetNumber}`

示例：

```text
GET /device/asset/EQ-001
```

### 2.5 按状态查询设备

- 方法：`GET`
- 路径：`/device/status/{status}`

状态枚举：

- `IN_USE`
- `IDLE`
- `FAULTY`
- `SCRAPPED`

### 2.6 按名称模糊查询设备

- 方法：`GET`
- 路径：`/device/search`
- 查询参数：`name`

示例：

```text
GET /device/search?name=scope
```

### 2.7 设备统计

- 方法：`GET`
- 路径：`/device/stats`

返回内容：

- 设备总数
- 各状态设备数量

### 2.8 修改设备

- 方法：`PUT`
- 路径：`/device/{id}`

请求体示例：

```json
{
  "assetNumber": "EQ-001",
  "name": "Digital Oscilloscope",
  "model": "TDS2024C",
  "manufacturer": "Tektronix",
  "purchaseDate": "2026-04-06",
  "status": "IDLE",
  "specifications": "200MHz updated"
}
```

### 2.9 删除设备

- 方法：`DELETE`
- 路径：`/device/{id}`

---

## 3. 用户管理模块

### 3.1 新增用户

- 方法：`POST`
- 路径：`/user`

请求体示例：

```json
{
  "username": "admin01",
  "password": "123456",
  "realName": "System Admin",
  "email": "admin01@example.com",
  "role": "ADMIN"
}
```

角色枚举：

- `ADMIN`
- `TEACHER`
- `STUDENT`

### 3.2 查询全部用户

- 方法：`GET`
- 路径：`/user`

### 3.3 按ID查询用户

- 方法：`GET`
- 路径：`/user/id/{id}`

### 3.4 按用户名查询用户

- 方法：`GET`
- 路径：`/user/username/{username}`

### 3.5 按角色查询用户

- 方法：`GET`
- 路径：`/user/role/{role}`

### 3.6 修改用户

- 方法：`PUT`
- 路径：`/user/id/{id}`

### 3.7 删除用户

- 方法：`DELETE`
- 路径：`/user/id/{id}`

---

## 4. 领用记录模块

### 4.1 提交领用申请

- 方法：`POST`
- 路径：`/borrow-record`
- 请求DTO：`CreateBorrowRecordRequest`

请求体示例：

```json
{
  "deviceId": 5,
  "borrowerId": 1,
  "borrowReason": "Course experiment",
  "borrowDate": "2026-04-06"
}
```

说明：

- `deviceId`：设备ID
- `borrowerId`：用户ID
- `borrowReason`：借用原因
- `borrowDate`：借用日期

创建成功后，系统自动设置：

- `status = PENDING`

### 4.2 查询全部领用记录

- 方法：`GET`
- 路径：`/borrow-record`

### 4.3 按状态查询领用记录

- 方法：`GET`
- 路径：`/borrow-record/status/{status}`

状态枚举：

- `PENDING`
- `APPROVED`
- `REJECTED`
- `RETURNED`

### 4.4 按用户查询领用记录

- 方法：`GET`
- 路径：`/borrow-record/user/{userId}`

### 4.5 按ID查询领用记录

- 方法：`GET`
- 路径：`/borrow-record/id/{id}`

### 4.6 批准领用申请

- 方法：`PUT`
- 路径：`/borrow-record/id/{id}/approve`

业务规则：

- 只有 `PENDING` 状态的申请可以批准
- 批准后领用记录状态改为 `APPROVED`
- 对应设备状态改为 `IN_USE`

### 4.7 拒绝领用申请

- 方法：`PUT`
- 路径：`/borrow-record/id/{id}/reject`

业务规则：

- 只有 `PENDING` 状态的申请可以拒绝
- 拒绝后领用记录状态改为 `REJECTED`

### 4.8 归还设备

- 方法：`PUT`
- 路径：`/borrow-record/id/{id}/return`

业务规则：

- 只有 `APPROVED` 状态的申请可以归还
- 归还后领用记录状态改为 `RETURNED`
- 系统自动写入 `returnDate`
- 对应设备状态改回 `IDLE`

### 4.9 重复申请限制

业务规则：

- 同一台设备如果已有 `PENDING` 或 `APPROVED` 的申请
- 则不允许再次提交新的领用申请

冲突响应示例：

```json
{
  "status": 409,
  "error": "Device already has an active borrow record"
}
```

---

## 5. 管理员统计模块

### 5.1 仪表盘总览统计

- 方法：`GET`
- 路径：`/admin/stats`

返回内容包括：

- `deviceCount`
- `userCount`
- `borrowRecordCount`
- `pendingBorrowCount`
- `approvedBorrowCount`
- `returnedBorrowCount`
- `rejectedBorrowCount`
- `topBorrowedDevices`
- `topBorrowUsers`

### 5.2 设备借用次数排行

- 方法：`GET`
- 路径：`/admin/stats/devices/borrow-count`

返回字段示例：

```json
[
  {
    "deviceId": 5,
    "assetNumber": "EQ-001",
    "name": "Oscilloscope",
    "borrowCount": 3
  }
]
```

### 5.3 用户借用次数排行

- 方法：`GET`
- 路径：`/admin/stats/users/borrow-count`

返回字段示例：

```json
[
  {
    "userId": 1,
    "username": "student01",
    "realName": "Student One",
    "borrowCount": 3
  }
]
```

---

## 6. 常见错误响应

### 6.1 参数校验失败

```json
{
  "status": 400,
  "error": "Validation failed",
  "fields": {
    "name": "Name must not be blank"
  }
}
```

### 6.2 资源不存在

```json
{
  "status": 404,
  "error": "User not found"
}
```

### 6.3 唯一字段冲突

```json
{
  "status": 409,
  "error": "Username already exists"
}
```
