# 教学管理系统（Tlias）

一个前后端分离的教学管理后台，包含部门、员工、班级、学员管理，数据报表，操作日志，以及基于 JWT 的登录鉴权和阿里云 OSS 文件上传。项目使用 Docker Compose 编排，克隆后一条命令即可启动完整环境（MySQL + Spring Boot 后端 + Vue 前端）。

## 技术栈

- **后端**：Java 17、Spring Boot、MyBatis、PageHelper、MySQL 8、JWT（jjwt）、阿里云 OSS SDK、AOP 操作日志
- **前端**：Vue 3、Vue Router、Element Plus、Axios、ECharts、Vite
- **部署**：Docker、Docker Compose、Nginx（前端托管与 `/api/` 反向代理）

## 功能模块

- 登录鉴权：JWT 令牌签发与校验，拦截器统一拦截未登录请求
- 部门管理、员工管理（含工作经历）、班级管理、学员管理：增删改查与分页条件查询
- 数据报表：员工与学员相关统计图表
- 文件上传：头像等文件上传至阿里云 OSS
- 操作日志：AOP 切面记录关键操作，可分页查询

## 快速启动（Docker）

前置条件：安装 Docker Desktop（或 Docker Engine + Compose）。

```bash
# 1. 复制环境变量模板并按需修改（不改也能以演示配置启动，文件上传功能需要填 OSS 配置）
cp .env.example .env

# 2. 构建并启动全部服务（首次启动会自动建库并导入演示数据）
docker compose up -d --build
```

启动后访问 http://localhost 使用系统；后端接口在 http://localhost:8080 ，MySQL 在 `127.0.0.1:3307`。

停止服务：

```bash
docker compose down
```

## 环境变量

真实配置通过根目录 `.env` 或系统环境变量注入，仓库中不保存任何密钥（`.env` 已被 `.gitignore` 忽略）。

| 变量 | 说明 |
| --- | --- |
| `MYSQL_ROOT_PASSWORD` | MySQL root 密码，后端连接自动使用同一个值 |
| `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET` | 阿里云 OSS 凭证，文件上传功能需要 |
| `JWT_SECRET` | JWT 签名密钥（Base64，至少 32 字节）；不填使用代码中的演示密钥 |

## 本地开发

后端（需要本地 MySQL，并已导入 `docker/mysql/init/tlias.sql`）：

```bash
cd backend
# 设置数据库密码等环境变量后运行
DB_PASSWORD=your-password mvn spring-boot:run
```

前端（开发服务器已配置 `/api` 代理到 `localhost:8080`）：

```bash
cd frontend
npm install
npm run dev
```

## 目录结构

```text
.
├── backend/                 # Spring Boot 后端源码（含多阶段 Dockerfile）
├── frontend/                # Vue 3 前端源码（含多阶段 Dockerfile 与 Nginx 配置）
├── docker/mysql/
│   ├── init/tlias.sql       # 首次启动自动执行的建库脚本（演示数据已脱敏）
│   ├── conf/                # MySQL 自定义配置（可为空）
│   └── data/                # 数据库数据（运行生成，不进仓库）
├── docker-compose.yml       # 三个服务的编排，密钥经环境变量注入
└── .env.example             # 环境变量模板
```
