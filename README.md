# 汽车仓库管理系统（WMS）

## 技术栈

| 层 | 技术 | 版本 |
|---|---|---|
| 后端 | SpringBoot + MyBatis-Plus + H2 | 3.2.5 / 3.5.6 |
| 前端 | Vue 3 + Vite + Element Plus | 3.4 / 5.2 / 2.7 |
| 构建 | Maven + npm | — |
| JDK | Java | 21 |

## 快速启动

### 1. 启动后端

```powershell
cd d:\wms\backend
mvn clean spring-boot:run
```

> 首次执行会下载依赖，耗时几分钟。  
> 看到 `Started WmsApplication in x seconds` 即启动成功。  
> 后端运行在 **http://localhost:8080**

### 2. 启动前端

另开一个终端：

```powershell
cd d:\wms\frontend
npm install
npm run dev
```

> 前端运行在 **http://localhost:3000**  
> 已内置代理配置，`/api` 请求自动转发到后端 8080 端口。

### 3. 打开浏览器

访问 http://localhost:3000

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | 管理员 |
| operator | 123456 | 操作员 |

## 生产打包

### 后端打 JAR

```powershell
cd d:\wms\backend
mvn clean package -DskipTests
java -jar target\wms-backend-1.0.0.jar
```

### 前端构建

```powershell
cd d:\wms\frontend
npm run build
```

构建产物在 `frontend\dist\` 目录，部署到 Nginx 即可。

## 项目结构

```
wms/
├── backend/                  # 后端 SpringBoot 项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../         # controller / service / entity / mapper
│       └── resources/
│           ├── application.yml   # 端口 8080、H2 数据库配置
│           ├── schema.sql        # 建表脚本（启动自动执行）
│           └── data.sql          # 初始数据（启动自动执行）
├── frontend/                 # 前端 Vue 项目
│   ├── package.json
│   ├── vite.config.js        # 端口 3000、API 代理配置
│   └── src/
│       ├── api/index.js      # 所有后端接口封装
│       ├── router/index.js   # 路由
│       └── views/            # 页面组件（10 个模块）
└── README.md
```

## 功能模块

| 模块 | 路由 | 说明 |
|---|---|---|
| 登录 | /login | Token 认证 |
| 物料信息 | /material | 零件号、物料名称 CRUD |
| 包装信息 | /packaging | 包装型号、容量管理 |
| 供应商信息 | /supplier | 供应商代码、联系方式 |
| 入库管理 | /inbound | 新建/编辑/删除入库单、扫码入库、打印入库单、库存追溯 |
| 出库管理 | /outbound | 出库单 CRUD、确认出库 |
| 库存管理 | /inventory | 实时库存查看 |
| 需求出库记录 | /demand | 需求单管理 |
| 高低储管理 | /threshold | 库存高低储预警 |
| 看板浏览 | /kanban | 看板 CRUD、打印看板、看板追溯、状态筛选、导出 |

## 注意事项

- 数据库为 H2 文件模式，数据文件自动保存在 `backend\data\wms.mv.db`，无需额外安装数据库
- 如需重置数据，删除 `backend\data\wms.mv.db` 后重启后端即可
- 开发模式下后端端口 **8080**，前端端口 **3000**，前端通过 Vite 代理连接后端
