# P0 项目骨架搭建 — 设计文档

> 日期：2026-05-27 | 状态：已批准

## 概述

按照 docs/06-dev-standards.md 中 P0 里程碑要求，搭建三个子项目的骨架：Spring Boot 后端、Vue3 管理后台、微信小程序。

## 技术要点

### 后端
- Spring Boot 3 + Java 17 + MyBatis-Plus
- 数据库：Docker mysql8:3306，新建 canteen 库，root/123456
- Flyway 迁移：V1__init_schema.sql（17张表）+ V2__init_data.sql
- JWT 鉴权：jjwt，Spring Security 过滤器链
- 统一响应：Result + ResultCode + GlobalExceptionHandler

### 管理后台
- Vite 5 + Vue 3 + TypeScript + Element Plus + Pinia + Vue Router
- Axios 封装：Token 拦截 + 401 处理
- 基础布局：侧边栏 + 顶栏 + 内容区 + 登录页

### 小程序
- 微信原生框架
- utils/request.js 网络封装
- app.globalData 全局状态管理
- pages/ 目录按规范创建

## 目录结构

严格遵循 docs/06-dev-standards.md 中定义的完整目录树。

## 构建策略

三个项目独立无依赖，完全并行创建，一次性提交。