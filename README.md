# MRS 宠物店会员管理系统

基于 Spring Boot + Vue 3 的单店宠物店会员管理系统，支持会员管理、宠物档案、寄养管理、积分储值、商品服务、收银开单、预约管理、营销活动、数据报表等核心业务。

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 4.0.6 |
| JDK | Java 17 | - |
| ORM | MyBatis-Plus | 3.5.12 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7 |
| 安全 | Spring Security + JWT | jjwt 0.12.6 |
| 工具库 | Hutool | 5.8.38 |
| API 文档 | Knife4j | 4.5.0 |
| 前端框架 | Vue 3 + Vite | 3.5 / 8.0 |
| UI 组件 | Element Plus | 2.14 |
| 图表 | ECharts | 6.1 |
| 构建工具 | Maven / npm | - |

## 环境要求

### 本地开发

| 工具 | 最低版本 |
|------|---------|
| JDK | 17+ |
| Maven | 3.6+ (项目自带 mvnw 无需安装) |
| Node.js | 18+ |
| npm | 9+ |
| MySQL | 8.0 |
| Redis | 7 |

### 生产部署

- 服务器：2核4G 以上（阿里云 ECS 推荐）
- 系统：CentOS 7+ / Ubuntu 20.04+ / Alibaba Cloud Linux
- Docker 20.10+ & Docker Compose 2.0+（容器化部署）

---

## 一、本地开发启动

### 1.1 克隆项目

```bash
git clone <your-repo-url>
cd MRS
```

### 1.2 初始化数据库

在本地 MySQL 中执行初始化脚本：

```bash
mysql -u root -p < src/main/resources/db/init.sql
```

或使用 Navicat / DBeaver 等工具导入 `src/main/resources/db/init.sql`。

### 1.3 修改配置（如需要）

编辑 `src/main/resources/application.yml`，确认数据库和 Redis 连接信息与本地一致：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mrs_db?...
    username: root
    password: root123    # 修改为你的密码
  data:
    redis:
      host: localhost
      port: 6379
      password:           # 如有密码请填写
```

### 1.4 启动后端

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

后端启动后访问：
- 应用：http://localhost:8080
- API 文档：http://localhost:8080/doc.html

### 1.5 启动前端

```bash
cd mrs-admin
npm install
npm run dev
```

前端启动后访问：http://localhost:5173

> 开发模式下前端请求 `/api` 会自动代理到 `http://localhost:8080`，无需额外配置。

---

## 二、Docker 一键部署

项目根目录提供了 `Dockerfile` 和 `docker-compose.yml`，可一键启动全部服务。

### 2.1 构建并启动

```bash
# 在项目根目录执行
docker compose up -d --build
```

该命令会自动完成：
1. 构建前端（Node.js → Vite 打包）
2. 构建后端（Maven 编译打包）
3. 将前端静态文件嵌入 Spring Boot
4. 启动 MySQL、Redis、应用三个容器

### 2.2 查看运行状态

```bash
docker compose ps
```

正常应看到三个容器均为 `Up` 状态：

```
NAME         STATUS
mrs-mysql    Up (healthy)
mrs-redis    Up (healthy)
mrs-app      Up
```

### 2.3 查看日志

```bash
# 所有服务
docker compose logs -f

# 仅应用
docker compose logs -f app
```

### 2.4 停止服务

```bash
docker compose down
```

### 2.5 完全清理（含数据卷）

```bash
docker compose down -v
```

---

## 三、阿里云部署指南

### 3.1 购买资源

| 产品 | 推荐规格 | 用途 |
|------|---------|------|
| ECS 云服务器 | 2核4G, CentOS 7.9 / Alibaba Cloud Linux 3 | 运行应用 |
| RDS MySQL | 1核2G, MySQL 8.0 | 数据库（生产推荐） |
| Redis | 1G 标准版 | 缓存（生产推荐） |

> 测试/小规模使用可直接在 ECS 上用 Docker 运行 MySQL + Redis，无需单独购买 RDS/Redis。

### 3.2 安全组配置

在阿里云控制台 → ECS → 安全组中添加入方向规则：

| 端口 | 协议 | 来源 | 说明 |
|------|------|------|------|
| 22 | TCP | 你的IP | SSH 远程管理 |
| 8080 | TCP | 0.0.0.0/0 | 应用访问端口 |

> 生产环境建议仅开放 80/443 并通过 Nginx 反向代理到 8080。

### 3.3 服务器环境初始化

```bash
# 连接到 ECS
ssh root@<你的ECS公网IP>

# 安装 Docker
curl -fsSL https://get.docker.com | bash
systemctl enable docker
systemctl start docker

# 安装 Docker Compose（如未自带）
curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
chmod +x /usr/local/bin/docker-compose
```

### 3.4 上传项目并启动

```bash
# 在服务器上
mkdir -p /opt/mrs
cd /opt/mrs

# 上传项目文件（从本地执行）
# scp -r ./* root@<ECS_IP>:/opt/mrs/

# 如果用 RDS + 云 Redis，修改 docker-compose.yml：
#   1. 删除 mysql 和 redis 服务定义
#   2. 修改 app 服务的环境变量指向 RDS/Redis 地址

# 启动
docker compose up -d --build
```

### 3.5 配置 Nginx 反向代理（可选）

```bash
# 安装 Nginx
yum install -y nginx    # CentOS
apt install -y nginx    # Ubuntu

# 配置
cat > /etc/nginx/conf.d/mrs.conf << 'EOF'
server {
    listen 80;
    server_name your-domain.com;  # 替换为你的域名

    client_max_body_size 20m;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
EOF

systemctl enable nginx
systemctl start nginx
```

---

## 四、默认账号

| 角色 | 手机号 | 密码 | 等级 |
|------|--------|------|------|
| 系统管理员 | 13800000000 | admin123 | 钻石会员 |

> 首次登录后建议立即修改密码。BCrypt 加密存储，可通过数据库直接修改。

---

## 五、功能模块清单

| 模块 | 路由 | 功能 |
|------|------|------|
| 工作台 | /dashboard | 今日营收、会员数、寄养数、预约数统计 |
| 会员管理 | /member | 会员注册、搜索、编辑、等级自动升级 |
| 宠物档案 | /pet | 宠物 CRUD、健康记录管理 |
| 寄养管理 | /boarding | 寄养登记、自定义日费、状态跟踪、费用计算 |
| 商品管理 | /product | 商品分类、商品 SKU、库存管理 |
| 服务管理 | /service | 服务项目、会员分级定价 |
| 收银开单 | /order | 购物车、积分抵扣、储值支付、混合支付 |
| 积分储值 | /transaction | 储值充值（含赠送）、积分兑换、交易流水 |
| 预约管理 | /appointment | 月历视图、时段预约、容量控制、状态流转 |
| 营销活动 | /marketing | 优惠券发放、满减券/折扣券、到期管理 |
| 数据报表 | /report | 营收趋势、会员增长、销售排行 ECharts 图表 |

---

## 六、API 接口文档

启动后端后访问 Swagger 文档：

```
http://localhost:8080/doc.html
```

主要接口分组：

| 前缀 | 说明 |
|------|------|
| `/api/auth/**` | 登录认证（无需 Token） |
| `/api/member/**` | 会员管理 |
| `/api/pet/**` | 宠物档案 |
| `/api/boarding/**` | 寄养管理 |
| `/api/product/**` | 商品管理 |
| `/api/service/**` | 服务管理 |
| `/api/order/**` | 订单收银 |
| `/api/transaction/**` | 积分储值 |
| `/api/appointment/**` | 预约管理 |
| `/api/marketing/**` | 营销活动 |
| `/api/report/**` | 数据报表 |

---

## 七、项目结构

```
MRS/
├── pom.xml                          # Maven 配置
├── docker-compose.yml               # Docker 编排
├── Dockerfile                       # 多阶段构建
├── mrs-admin/                       # Vue 3 前端
│   ├── package.json
│   ├── vite.config.ts
│   └── src/
│       ├── api/                     # API 请求封装
│       ├── components/              # 公共组件
│       ├── layout/                  # 布局组件
│       ├── router/                  # 路由配置
│       ├── store/                   # Pinia 状态
│       ├── utils/                   # 工具函数
│       └── views/                   # 页面组件
│           ├── dashboard/           # 工作台
│           ├── member/              # 会员管理
│           ├── pet/                 # 宠物档案
│           ├── boarding/            # 寄养管理
│           ├── product/             # 商品管理
│           ├── order/               # 收银开单
│           ├── appointment/         # 预约管理
│           ├── marketing/           # 营销活动
│           └── report/              # 数据报表
└── src/main/
    ├── java/com/example/mrs/
    │   ├── MrsApplication.java      # 启动类
    │   ├── common/                  # 通用类（Result、异常处理）
    │   ├── config/                  # 配置类（Security、MyBatis-Plus、Redis）
    │   ├── security/                # JWT 认证（过滤器、工具类）
    │   └── module/
    │       ├── member/              # 会员模块
    │       ├── pet/                 # 宠物模块
    │       ├── boarding/            # 寄养模块
    │       ├── product/             # 商品/服务模块
    │       ├── order/               # 订单/交易模块
    │       ├── appointment/         # 预约模块
    │       ├── marketing/           # 营销模块
    │       └── report/              # 报表模块
    └── resources/
        ├── application.yml          # 主配置（dev/prod）
        └── db/init.sql              # 数据库初始化脚本
```

---

## 八、常见问题

### Q: 前端启动报 "Cannot find module @/utils/request"

确认 `tsconfig.app.json` 中配置了路径别名且 `npm install` 已完成。

### Q: 后端启动报数据库连接失败

检查 MySQL 是否已启动，`application.yml` 中的用户名密码是否正确，数据库 `mrs_db` 是否已创建。

### Q: Docker 构建失败

```bash
# 清理 Docker 缓存后重试
docker compose build --no-cache
```

### Q: 如何修改 JWT 密钥

编辑 `application.yml` 中的 `jwt.secret` 字段，生产环境务必修改为随机字符串：

```yaml
jwt:
  secret: 你的随机密钥（至少32字符）
  expiration: 86400000    # Token 过期时间（毫秒），默认24小时
```

### Q: 会员等级自动升级规则

| 累计消费 | 等级 |
|---------|------|
| ¥0 - ¥999 | 普通会员 |
| ¥1,000 - ¥4,999 | 银卡会员 |
| ¥5,000 - ¥19,999 | 金卡会员 |
| ¥20,000+ | 钻石会员 |

### Q: 积分规则

- 消费 1 元 = 获得 1 积分
- 100 积分 = 可抵扣 ¥1
- 积分可通过"积分兑换余额"功能转为储值

---

## 九、生产环境检查清单

- [ ] 修改 MySQL root 密码
- [ ] 修改 JWT secret 为强随机字符串
- [ ] 关闭 Swagger 文档（`knife4j.enable: false`）
- [ ] 配置 HTTPS 证书（通过 Nginx 或阿里云 SSL）
- [ ] 修改默认管理员密码
- [ ] 配置 MySQL 和 Redis 的持久化备份策略
- [ ] 设置防火墙规则，仅开放必要端口
- [ ] 配置 ECS 自动快照策略
