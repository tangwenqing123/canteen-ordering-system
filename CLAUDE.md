# 食堂订餐小程序 — CLAUDE.md

> 本文件是 Claude Code 的项目上下文入口，AI 在每次会话启动时自动读取。

## 项目概述

食堂订餐小程序，面向企业/校园食堂场景，员工通过微信小程序在线订餐、查看菜谱、填写问卷、反馈意见；管理员通过 Web 后台管理菜品、订单、人员、问卷和通知。

## 技术栈

| 层 | 选型 | 说明 |
|---|------|------|
| 小程序前端 | 微信小程序原生 / Uni-app | 员工端 |
| 管理后台 | Vue 3 + Element Plus | 管理端 |
| 后端服务 | Spring Boot 3 + Java 17 | RESTful API |
| 数据库 | MySQL 8.0 | 主存储 |
| 缓存 | Redis 7 | Session / 热数据 |
| 文件存储 | MinIO / OSS | 图片、附件 |
| 消息队列 | RabbitMQ（可选） | 通知推送 |

## 项目结构

```
食堂订餐小程序/
├── CLAUDE.md                  # ← 你正在读的文件
├── docs/                      # 规范文档
│   ├── 01-architecture.md     # 系统架构设计
│   ├── 02-sdd.md              # 软件设计文档 (SDD)
│   ├── 03-database-design.md  # 数据库设计
│   ├── 04-api-spec.md         # API 接口规范
│   ├── 05-frontend-spec.md    # 前端页面与交互规范
│   └── 06-dev-standards.md    # 开发规范与工程化
├── canteen-miniapp/           # 微信小程序源码
├── canteen-admin/             # Vue3 管理后台源码
└── canteen-server/            # Spring Boot 后端源码
```

## 核心业务规则

1. 登录：手机号 + 验证码，仅后台录入的内部员工可登录
2. 订餐：每人每天仅一条预定记录
3. 订单状态：已预约 → 已取餐 / 已取消
4. 过期订单自动隐藏
5. 消息推送触发点：问卷推送、库存变动、菜单修改

## 开发原则

- 严格按原型 1:1 还原，不增减跳转节点
- 前端表单校验 + 后端二次校验
- 接口出入参严格匹配前端调用规范
- 异常统一返回标准格式

## 关键文件

- 原型：墨刀 https://modao.cc/proto/5DpnFoJit96y2dhP5jVqb/
- 设计稿：Figma（见项目群分享）
- 开发要求：桌面 `项目/开发要求.docx`
