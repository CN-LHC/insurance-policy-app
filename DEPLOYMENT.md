# 保险政策管理系统 - 阿里云部署完整指南

> 本文档详细介绍如何将保险政策管理系统部署到阿里云 ECS 服务器

---

## 📋 目录

1. [准备工作](#1-准备工作)
2. [购买阿里云 ECS 服务器](#2-购买阿里云-ecs-服务器)
3. [配置安全组规则](#3-配置安全组规则)
4. [连接服务器](#4-连接服务器)
5. [安装 Docker 环境](#5-安装-docker-环境)
6. [上传项目代码](#6-上传项目代码)
7. [配置生产环境](#7-配置生产环境)
8. [启动应用服务](#8-启动应用服务)
9. [验证部署结果](#9-验证部署结果)
10. [配置域名和 HTTPS](#10-配置域名和-https)
11. [日常运维命令](#11-日常运维命令)
12. [常见问题排查](#12-常见问题排查)
13. [数据备份与恢复](#13-数据备份与恢复)

---

## 1. 准备工作

### 1.1 注册阿里云账号

1. 访问 [阿里云官网](https://www.aliyun.com/)
2. 点击右上角「免费注册」
3. 完成手机号验证和实名认证（必须完成实名认证才能购买服务器）

### 1.2 账户充值

1. 登录阿里云控制台
2. 点击右上角「费用」→「充值」
3. 建议充值 100-200 元（按量付费）或直接购买包年包月服务器

### 1.3 本地环境准备

确保你的 Windows 电脑上已安装以下工具（任选其一）：

- **SSH 客户端**：Windows 10/11 自带 OpenSSH，或安装 [PuTTY](https://www.putty.org/)
- **文件传输工具**：[WinSCP](https://winscp.net/) 或 [FileZilla](https://filezilla-project.org/)

---

## 2. 购买阿里云 ECS 服务器

### 2.1 进入 ECS 控制台

1. 登录 [阿里云控制台](https://home.console.aliyun.com/)
2. 在搜索框输入「ECS」，点击「云服务器 ECS」
3. 点击「创建实例」

### 2.2 基础配置

| 配置项       | 推荐选择                           | 说明                             |
| ------------ | ---------------------------------- | -------------------------------- |
| **付费模式** | 按量付费（测试）/ 包年包月（生产） | 按量付费适合测试，包年包月更划算 |
| **地域**     | 华东 1（杭州）或华东 2（上海）     | 选择离用户最近的地域             |
| **可用区**   | 随机分配                           | 默认即可                         |
| **实例规格** | ecs.t6-c1m2.large（2 核 4G）       | 最低配置，可根据需求升级         |
| **镜像**     | Ubuntu 22.04 64 位                 | 推荐使用 Ubuntu，命令更简单      |
| **系统盘**   | ESSD 云盘 40GB                     | 足够使用                         |

### 2.3 网络和安全组

| 配置项       | 推荐选择             | 说明             |
| ------------ | -------------------- | ---------------- |
| **网络**     | 默认专有网络 VPC     | 使用默认配置     |
| **公网 IP**  | 分配公网 IPv4 地址 ✓ | 必须勾选！       |
| **带宽计费** | 按固定带宽           | 更稳定           |
| **带宽峰值** | 5 Mbps               | 可根据访问量调整 |
| **安全组**   | 新建安全组           | 稍后配置规则     |

### 2.4 系统配置

| 配置项       | 推荐选择         | 说明                           |
| ------------ | ---------------- | ------------------------------ |
| **登录凭证** | 自定义密码       | 设置 root 密码，务必记住！     |
| **登录密码** | 设置强密码       | 包含大小写字母、数字、特殊字符 |
| **实例名称** | insurance-server | 便于识别                       |
| **主机名**   | insurance-server | 便于识别                       |

### 2.5 确认订单

1. 检查配置信息
2. 勾选「《云服务器 ECS 服务条款》」
3. 点击「确认下单」完成购买

### 2.6 记录服务器信息

购买成功后，进入 ECS 实例列表，记录以下信息：

```
服务器公网 IP：____________（例如：47.96.123.456）
服务器用户名：root
服务器密码：____________（你设置的密码）
```

---

## 3. 配置安全组规则

> ⚠️ 这一步非常重要！如果不配置，将无法访问网站

### 3.1 进入安全组配置

1. 在 ECS 控制台，点击左侧「网络与安全」→「安全组」
2. 找到你的安全组，点击「配置规则」
3. 点击「入方向」→「手动添加」

### 3.2 添加安全组规则

依次添加以下规则：

| 规则 | 授权策略 | 优先级 | 协议类型   | 端口范围  | 授权对象  | 描述         |
| ---- | -------- | ------ | ---------- | --------- | --------- | ------------ |
| 1    | 允许     | 1      | 自定义 TCP | 22/22     | 0.0.0.0/0 | SSH 远程连接 |
| 2    | 允许     | 1      | 自定义 TCP | 8080/8080 | 0.0.0.0/0 | 前端访问     |
| 3    | 允许     | 1      | 自定义 TCP | 8081/8081 | 0.0.0.0/0 | 后端 API     |
| 4    | 允许     | 1      | ICMP(IPv4) | -1/-1     | 0.0.0.0/0 | Ping 测试    |

### 3.3 验证安全组配置

添加完成后，规则列表应该如下图所示：

```
┌────────────┬──────────┬────────────┬────────────┐
│ 协议类型   │ 端口范围 │ 授权对象   │ 描述       │
├────────────┼──────────┼────────────┼────────────┤
│ 自定义TCP  │ 22/22    │ 0.0.0.0/0  │ SSH        │
│ 自定义TCP  │ 8080/8080│ 0.0.0.0/0  │ 前端       │
│ 自定义TCP  │ 8081/8081│ 0.0.0.0/0  │ 后端API    │
│ ICMP(IPv4) │ -1/-1    │ 0.0.0.0/0  │ Ping       │
└────────────┴──────────┴────────────┴────────────┘
```

---

## 4. 连接服务器

### 4.1 方法一：使用 Windows PowerShell（推荐）

1. 按 `Win + X`，选择「Windows PowerShell」或「终端」
2. 输入以下命令连接服务器：

```powershell
ssh root@<你的服务器公网IP>
```

示例：

```powershell
ssh root@47.96.123.456
```

3. 首次连接会提示确认指纹，输入 `yes` 回车
4. 输入服务器密码（输入时不会显示字符，正常现象）
5. 看到类似以下提示表示连接成功：

```
Welcome to Ubuntu 22.04.3 LTS (GNU/Linux 5.15.0-86-generic x86_64)
root@insurance-server:~#
```

### 4.2 方法二：使用 PuTTY

1. 下载并安装 [PuTTY](https://www.putty.org/)
2. 打开 PuTTY，配置如下：
   - Host Name：填写服务器公网 IP
   - Port：22
   - Connection type：SSH
3. 点击「Open」
4. 输入用户名 `root` 和密码

### 4.3 方法三：使用阿里云网页终端

1. 在 ECS 实例列表，找到你的服务器
2. 点击「远程连接」→「Workbench 远程连接」
3. 输入用户名 root 和密码

---

## 5. 安装 Docker 环境

> 以下所有命令都在服务器上执行

### 5.1 更新系统软件包

```bash
# 更新软件包索引
apt update

# 升级已安装的软件包
apt upgrade -y
```

等待执行完成，可能需要 1-2 分钟。

### 5.2 安装 Docker

```bash
# 安装必要的依赖
apt install -y apt-transport-https ca-certificates curl software-properties-common

# 添加 Docker 官方 GPG 密钥
curl -fsSL https://mirrors.aliyun.com/docker-ce/linux/ubuntu/gpg | gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

# 添加 Docker 软件源（使用阿里云镜像加速）
echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://mirrors.aliyun.com/docker-ce/linux/ubuntu $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null

# 更新软件包索引
apt update

# 安装 Docker
apt install -y docker-ce docker-ce-cli containerd.io
```

### 5.3 配置 Docker 镜像加速

```bash
# 创建 Docker 配置目录
mkdir -p /etc/docker

# 配置阿里云镜像加速器
cat > /etc/docker/daemon.json <<EOF
{
  "registry-mirrors": [
    "https://registry.cn-hangzhou.aliyuncs.com",
    "https://mirror.ccs.tencentyun.com"
  ],
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "100m",
    "max-file": "3"
  }
}
EOF

# 重启 Docker 服务
systemctl daemon-reload
systemctl restart docker
```

### 5.4 安装 Docker Compose

```bash
# 下载 Docker Compose
curl -L "https://github.com/docker/compose/releases/download/v2.24.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose

# 添加执行权限
chmod +x /usr/local/bin/docker-compose

# 创建软链接
ln -s /usr/local/bin/docker-compose /usr/bin/docker-compose
```

### 5.5 验证安装

```bash
# 验证 Docker 版本
docker --version

# 期望输出类似：Docker version 24.0.7, build afdd53b

# 验证 Docker Compose 版本
docker-compose --version

# 期望输出类似：Docker Compose version v2.24.0

# 验证 Docker 服务状态
systemctl status docker

# 应该看到 "active (running)" 字样
```

### 5.6 设置 Docker 开机自启

```bash
systemctl enable docker
```

---

## 6. 上传项目代码

### 6.1 方法一：使用 Git（推荐）

如果你的代码已经托管在 GitHub/Gitee：

```bash
# 安装 Git
apt install -y git

# 进入用户目录
cd ~

# 克隆项目代码
git clone <你的仓库地址> insurance-policy-app

# 例如：
# git clone https://github.com/yourname/insurance-policy-app.git
# 或
# git clone https://gitee.com/yourname/insurance-policy-app.git

# 进入项目目录
cd insurance-policy-app

# 查看文件列表，确认上传成功
ls -la
```

### 6.2 方法二：使用 SCP 命令上传

在你的 **Windows 电脑**上打开 PowerShell：

```powershell
# 上传整个项目文件夹
scp -r C:\Users\liuhanchuan\Desktop\insurance-policy-app root@<服务器IP>:/root/

# 例如：
scp -r C:\Users\liuhanchuan\Desktop\insurance-policy-app root@47.96.123.456:/root/
```

输入服务器密码后，等待上传完成。

### 6.3 方法三：使用 WinSCP 图形界面上传

1. 下载并安装 [WinSCP](https://winscp.net/eng/downloads.php)

2. 打开 WinSCP，新建站点：

   - 文件协议：SFTP
   - 主机名：服务器公网 IP
   - 端口号：22
   - 用户名：root
   - 密码：你的服务器密码

3. 点击「登录」连接服务器

4. 左侧是本地电脑，右侧是服务器

   - 左侧导航到：`C:\Users\liuhanchuan\Desktop\`
   - 右侧导航到：`/root/`

5. 将左侧的 `insurance-policy-app` 文件夹拖动到右侧

6. 等待上传完成

### 6.4 验证上传结果

在服务器上执行：

```bash
# 进入项目目录
cd /root/insurance-policy-app

# 查看文件结构
ls -la

# 应该看到以下文件和文件夹：
# backend/
# frontend/
# mysql/
# docker-compose.yml
# README.md
```

---

## 7. 配置生产环境

### 7.1 修改数据库密码（强烈推荐）

```bash
cd /root/insurance-policy-app

# 编辑 docker-compose.yml
nano docker-compose.yml
```

找到以下内容，将 `Qq@123456` 改为你自己的强密码：

```yaml
# 修改前
MYSQL_ROOT_PASSWORD: Qq@123456

# 修改后（示例，请使用你自己的密码）
MYSQL_ROOT_PASSWORD: YourSecurePassword@2024
```

同时修改 backend 服务中的密码：

```yaml
# 修改前
MYSQL_PASSWORD: Qq@123456

# 修改后
MYSQL_PASSWORD: YourSecurePassword@2024
```

按 `Ctrl + O` 保存，按 `Ctrl + X` 退出编辑器。

### 7.2 修改后端 Dockerfile 中的默认密码

```bash
nano backend/Dockerfile
```

修改：

```dockerfile
ENV MYSQL_PASSWORD=YourSecurePassword@2024
```

保存并退出。

### 7.3 检查端口配置

确认 docker-compose.yml 中的端口配置：

```yaml
ports:
  - '8080:80' # 前端：访问 http://IP:8080
  - '8081:8081' # 后端：访问 http://IP:8081/api
  - '3306:3306' # MySQL（生产环境建议注释掉此行）
```

> 💡 安全建议：如果不需要外部直接访问数据库，可以注释掉 MySQL 的端口映射

---

## 8. 启动应用服务

### 8.1 构建并启动所有服务

```bash
cd /root/insurance-policy-app

# 构建并后台启动所有服务
docker-compose up -d --build
```

首次执行会比较慢（需要下载镜像和构建），预计需要 5-15 分钟，请耐心等待。

你会看到类似以下输出：

```
[+] Building 180.5s (25/25) FINISHED
 => [backend builder 1/6] FROM docker.io/library/maven:3.9-eclipse-temurin-17
 => [frontend builder 1/6] FROM docker.io/library/node:20-alpine
 ...
[+] Running 4/4
 ✔ Network insurance-policy-app_insurance-network  Created
 ✔ Container insurance-mysql                        Started
 ✔ Container insurance-backend                      Started
 ✔ Container insurance-frontend                     Started
```

### 8.2 查看服务状态

```bash
# 查看所有容器状态
docker-compose ps
```

正常输出：

```
NAME                  IMAGE                           STATUS                   PORTS
insurance-backend     insurance-policy-app-backend    Up 2 minutes (healthy)   0.0.0.0:8081->8081/tcp
insurance-frontend    insurance-policy-app-frontend   Up 2 minutes             0.0.0.0:8080->80/tcp
insurance-mysql       mysql:8.0                       Up 3 minutes (healthy)   0.0.0.0:3306->3306/tcp
```

### 8.3 查看服务日志

```bash
# 查看所有服务的日志
docker-compose logs

# 实时查看日志（按 Ctrl+C 退出）
docker-compose logs -f

# 只看某个服务的日志
docker-compose logs backend
docker-compose logs frontend
docker-compose logs mysql
```

### 8.4 等待服务完全启动

MySQL 和后端服务需要一些时间初始化，请等待 2-3 分钟后再访问。

可以通过以下命令检查后端是否就绪：

```bash
# 检查后端健康状态
curl http://localhost:8081/api/car-types

# 如果返回 JSON 数据，说明后端已就绪
```

---

## 9. 验证部署结果

### 9.1 测试前端访问

在浏览器中访问：

```
http://<你的服务器公网IP>:8080
```

例如：`http://47.96.123.456:8080`

你应该能看到保险政策管理系统的首页。

### 9.2 测试后端 API

在浏览器中访问：

```
http://<你的服务器公网IP>:8081/api/car-types
```

应该返回 JSON 格式的车辆类型数据。

### 9.3 测试其他 API 接口

| 接口         | 地址                                     |
| ------------ | ---------------------------------------- |
| 车辆类型列表 | `http://IP:8081/api/car-types`           |
| 保险公司列表 | `http://IP:8081/api/insurance-companies` |
| 覆盖区域列表 | `http://IP:8081/api/coverage-areas`      |
| 保险政策列表 | `http://IP:8081/api/insurance-policies`  |

### 9.4 常见问题

**问题 1：无法访问网站**

- 检查安全组是否正确配置了 8080 和 8081 端口
- 检查服务是否正常运行：`docker-compose ps`

**问题 2：后端返回数据库连接错误**

- 等待 MySQL 完全启动（约 1-2 分钟）
- 重启后端服务：`docker-compose restart backend`

---

## 10. 配置域名和 HTTPS

### 10.1 购买域名（可选）

1. 在阿里云控制台搜索「域名」
2. 注册一个域名（如 `insurance.example.com`）
3. 完成域名实名认证

### 10.2 配置域名解析

1. 进入「域名」→「域名列表」
2. 点击域名后的「解析」
3. 添加解析记录：

| 记录类型 | 主机记录 | 记录值            |
| -------- | -------- | ----------------- |
| A        | @        | 你的服务器公网 IP |
| A        | www      | 你的服务器公网 IP |

等待 5-10 分钟生效后，可以通过域名访问。

### 10.3 申请免费 SSL 证书

1. 在阿里云控制台搜索「SSL 证书」
2. 点击「免费证书」→「创建证书」
3. 选择「DV 单域名证书（免费试用）」
4. 填写域名信息并提交审核
5. 按提示完成域名验证
6. 下载证书（选择 Nginx 格式）

### 10.4 配置 Nginx HTTPS

将下载的证书上传到服务器：

```bash
# 创建证书目录
mkdir -p /root/insurance-policy-app/nginx/ssl

# 使用 WinSCP 或 SCP 将证书文件上传到此目录
# 文件包括：xxx.pem 和 xxx.key
```

创建 Nginx 配置文件：

```bash
cat > /root/insurance-policy-app/nginx/nginx-ssl.conf <<'EOF'
server {
    listen 80;
    server_name your-domain.com www.your-domain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com www.your-domain.com;

    ssl_certificate /etc/nginx/ssl/your-domain.pem;
    ssl_certificate_key /etc/nginx/ssl/your-domain.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://backend:8081/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
EOF
```

修改 `docker-compose.yml` 中的 frontend 配置以支持 HTTPS。

---

## 11. 日常运维命令

### 11.1 服务管理

```bash
# 进入项目目录
cd /root/insurance-policy-app

# 查看所有容器状态
docker-compose ps

# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 重启所有服务
docker-compose restart

# 重启单个服务
docker-compose restart backend
docker-compose restart frontend
docker-compose restart mysql

# 重新构建并启动（代码更新后使用）
docker-compose up -d --build
```

### 11.2 日志查看

```bash
# 查看所有日志
docker-compose logs

# 实时查看日志
docker-compose logs -f

# 查看最近100行日志
docker-compose logs --tail=100

# 查看指定服务的日志
docker-compose logs backend
docker-compose logs frontend
docker-compose logs mysql
```

### 11.3 进入容器内部

```bash
# 进入后端容器
docker exec -it insurance-backend sh

# 进入前端容器
docker exec -it insurance-frontend sh

# 进入 MySQL 容器
docker exec -it insurance-mysql bash

# 在 MySQL 容器中连接数据库
mysql -uroot -p<你的密码>
```

### 11.4 系统资源查看

```bash
# 查看容器资源使用情况
docker stats

# 查看磁盘使用情况
df -h

# 查看内存使用情况
free -h

# 清理无用的 Docker 资源
docker system prune -a
```

---

## 12. 常见问题排查

### 12.1 服务无法启动

**症状**：`docker-compose up` 后容器反复重启

**排查步骤**：

```bash
# 查看具体错误日志
docker-compose logs backend
docker-compose logs mysql

# 常见原因：
# 1. MySQL 密码配置不一致
# 2. 端口被占用
# 3. 内存不足
```

### 12.2 无法连接数据库

**症状**：后端日志显示 `Connection refused` 或 `Access denied`

**解决方案**：

```bash
# 1. 等待 MySQL 完全启动
docker-compose logs mysql | grep "ready for connections"

# 2. 检查密码是否一致
grep -r "Qq@123456" .

# 3. 重启后端服务
docker-compose restart backend
```

### 12.3 前端无法访问后端 API

**症状**：页面加载，但数据为空

**解决方案**：

```bash
# 1. 检查后端是否正常运行
curl http://localhost:8081/api/car-types

# 2. 检查 Nginx 代理配置
docker exec insurance-frontend cat /etc/nginx/conf.d/default.conf

# 3. 检查后端日志
docker-compose logs backend
```

### 12.4 磁盘空间不足

```bash
# 查看磁盘使用情况
df -h

# 清理 Docker 缓存
docker system prune -a

# 清理日志
truncate -s 0 /var/lib/docker/containers/*/*-json.log
```

### 12.5 内存不足

```bash
# 查看内存使用
free -h

# 查看各容器内存占用
docker stats --no-stream

# 如果内存不足，考虑：
# 1. 升级服务器配置
# 2. 减少 JVM 内存占用（修改 backend/Dockerfile 中的 JAVA_OPTS）
```

---

## 13. 数据备份与恢复

### 13.1 手动备份数据库

```bash
# 创建备份目录
mkdir -p /root/backups

# 备份数据库
docker exec insurance-mysql mysqldump -uroot -p<你的密码> insurance_db > /root/backups/backup_$(date +%Y%m%d_%H%M%S).sql

# 查看备份文件
ls -la /root/backups/
```

### 13.2 恢复数据库

```bash
# 恢复数据库
docker exec -i insurance-mysql mysql -uroot -p<你的密码> insurance_db < /root/backups/backup_20240115_120000.sql
```

### 13.3 设置自动备份（Cron）

```bash
# 编辑 crontab
crontab -e

# 添加以下行（每天凌晨3点自动备份）
0 3 * * * docker exec insurance-mysql mysqldump -uroot -p<你的密码> insurance_db > /root/backups/backup_$(date +\%Y\%m\%d).sql

# 添加以下行（只保留最近7天的备份）
0 4 * * * find /root/backups -name "backup_*.sql" -mtime +7 -delete
```

### 13.4 备份整个应用

```bash
# 备份整个项目（包括代码和数据）
cd /root
tar -czvf insurance-backup-$(date +%Y%m%d).tar.gz insurance-policy-app

# 备份 Docker 数据卷
docker run --rm -v insurance-policy-app_mysql_data:/data -v /root/backups:/backup alpine tar -czvf /backup/mysql-data-$(date +%Y%m%d).tar.gz /data
```

---

## 📞 获取帮助

如果遇到问题无法解决：

1. **阿里云工单**：登录控制台 → 工单 → 提交工单
2. **阿里云社区**：https://developer.aliyun.com/
3. **Docker 官方文档**：https://docs.docker.com/

---

## ✅ 部署检查清单

- [ ] 阿里云账号已注册并实名认证
- [ ] ECS 服务器已购买
- [ ] 安全组已配置 22、8080、8081 端口
- [ ] SSH 可以连接服务器
- [ ] Docker 和 Docker Compose 已安装
- [ ] 项目代码已上传
- [ ] 生产环境密码已修改
- [ ] 所有服务已启动（docker-compose ps 显示 Up）
- [ ] 前端页面可以访问
- [ ] 后端 API 可以访问
- [ ] 数据库备份已配置

---

**文档版本**：v1.0  
**最后更新**：2026 年 1 月
