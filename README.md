# 车险政策在线搜索系统

一个基于 Vue3 + Spring Boot + MySQL 的车险政策管理系统，支持 Docker 容器化部署。

## 功能特性

- 🚗 **车险政策管理**: 支持政策的增删改查
- 📋 **车型管理**: 车型字典维护
- 🏢 **承保公司管理**: 承保公司字典维护
- 🌍 **承保区域管理**: 承保区域字典维护
- 🔍 **高级搜索**: 多条件组合查询

## 技术栈

### 前端

- Vue 3 + Composition API
- Vite
- Element Plus
- Axios

### 后端

- Java 17
- Spring Boot 3.2
- MyBatis-Plus
- MySQL 8.0

### 部署

- Docker
- Docker Compose

## 快速开始

### 使用 Docker Compose 一键部署

```bash
cd insurance-policy-app
docker-compose up -d --build
```

### 访问地址

- 前端: http://localhost:8080
- 后端 API: http://localhost:8081/api
- MySQL: localhost:3306

### 停止服务

```bash
docker-compose down
```

## 项目结构

```
insurance-policy-app/
├── frontend/                 # Vue3 前端项目
│   ├── src/
│   │   ├── api/             # API 接口
│   │   ├── components/      # 公共组件
│   │   ├── views/           # 页面视图
│   │   ├── router/          # 路由配置
│   │   └── App.vue
│   ├── Dockerfile
│   └── nginx.conf
├── backend/                  # Spring Boot 后端项目
│   ├── src/main/java/
│   │   └── com/insurance/
│   │       ├── controller/  # 控制器
│   │       ├── service/     # 服务层
│   │       ├── mapper/      # 数据访问层
│   │       ├── entity/      # 实体类
│   │       └── config/      # 配置类
│   ├── src/main/resources/
│   └── Dockerfile
├── mysql/
│   └── init.sql             # 数据库初始化脚本
├── docker-compose.yml
└── README.md
```

## API 接口文档

### 车险政策接口

| 方法   | 路径               | 描述             |
| ------ | ------------------ | ---------------- |
| GET    | /api/policies      | 分页查询政策列表 |
| GET    | /api/policies/{id} | 获取政策详情     |
| POST   | /api/policies      | 新增政策         |
| PUT    | /api/policies/{id} | 更新政策         |
| DELETE | /api/policies/{id} | 删除政策         |

### 车型接口

| 方法   | 路径                | 描述         |
| ------ | ------------------- | ------------ |
| GET    | /api/car-types      | 获取所有车型 |
| POST   | /api/car-types      | 新增车型     |
| PUT    | /api/car-types/{id} | 更新车型     |
| DELETE | /api/car-types/{id} | 删除车型     |

### 承保公司接口

| 方法   | 路径                          | 描述             |
| ------ | ----------------------------- | ---------------- |
| GET    | /api/insurance-companies      | 获取所有承保公司 |
| POST   | /api/insurance-companies      | 新增承保公司     |
| PUT    | /api/insurance-companies/{id} | 更新承保公司     |
| DELETE | /api/insurance-companies/{id} | 删除承保公司     |

### 承保区域接口

| 方法   | 路径                     | 描述             |
| ------ | ------------------------ | ---------------- |
| GET    | /api/coverage-areas      | 获取所有承保区域 |
| POST   | /api/coverage-areas      | 新增承保区域     |
| PUT    | /api/coverage-areas/{id} | 更新承保区域     |
| DELETE | /api/coverage-areas/{id} | 删除承保区域     |

## 默认账户信息

- MySQL: root / Qq@123456

## License

MIT License
