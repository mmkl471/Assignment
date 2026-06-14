# UAV Management System - 无人机智能管理系统

## 项目结构

```
├── backend/     # 后端代码（Spring Boot + MyBatis + Shiro + PostgreSQL）
└── src/         # 前端代码（Vue 3 + Element Plus + Vite）
```

## 技术栈

**后端:** Spring Boot 2.7.18 | MyBatis | Apache Shiro | PostgreSQL | Maven
**前端:** Vue 3 | Vite | Element Plus | Axios | Vue Router

## 功能特性

- 无人机设备 CRUD 管理
- AI 智能生成设备参数
- 分页查询、状态筛选
- 用户登录认证（Shiro Session）

## 快速开始

### 后端
```bash
cd backend
mvn spring-boot:run
```

### 前端
```bash
npm install
npm run dev
```

## 数据库

使用 `backend/docs/init-postgresql.sql` 初始化 PostgreSQL 数据库。
