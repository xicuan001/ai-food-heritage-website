# AI地方特色美食文化传承网站

一个基于 `Spring Boot 3 + MySQL 8 + Vue 3` 的前后端分离项目，主题是“地方特色美食文化传承 + AI 图像识别 + 本土美食非遗展示”。

项目定位偏学生毕业设计/课程设计，重点实现 3 个核心模块：

- AI 小吃识别
- 美食非遗数字档案
- 美食地图导航

## 1. 项目特点

- 前后端分离，后端提供 RESTful API
- JWT 登录认证，角色分为普通用户和管理员
- 支持本地图片、音频上传与访问
- 接入智普视觉模型，可识别美食图片
- AI 识别结果可自动匹配本地档案库
- 对于未入库的识别结果，管理员可一键加入数据库
- 使用真实地图点位展示门店信息

## 2. 技术栈

### 后端

- JDK 17
- Spring Boot 3
- MyBatis-Plus
- MySQL 8
- Maven
- JWT
- Lombok
- Hutool

### 前端

- Vue 3
- Vite
- Vue Router
- Pinia
- Axios
- Leaflet

## 3. 功能模块

### 3.1 用户与登录

- 用户注册
- 用户登录
- 获取当前登录用户信息
- 修改个人信息
- 查看我的收藏
- 查看我的 AI 识别历史

### 3.2 AI 小吃识别

- 上传地方小吃图片
- 调用智普视觉模型识别内容
- 返回美食名称、置信度、简介、传承历史、主要用料、民俗文化、制作工艺等信息
- 自动匹配本地档案库
- 保存识别记录
- 未入库时支持管理员一键入库

### 3.3 美食非遗数字档案

- 档案分页列表
- 分类筛选
- 名称模糊搜索
- 档案详情
- 图片展示
- 音频讲解
- 收藏档案
- 后台档案和分类增删改查

### 3.4 美食地图导航

- 门店分页列表
- 名称搜索
- 分类筛选
- 门店详情
- 地图点位展示
- 营业时间、电话、地址展示
- 评论与评分
- 第三方地图导航链接

## 4. 项目结构

```text
ai地方特色美食文化传承网站
├── frontend                 # Vue 3 前端
├── src/main/java            # Spring Boot 后端代码
├── src/main/resources
│   ├── application.yml      # 后端配置
│   └── sql                  # 数据库脚本
├── uploads                  # 本地上传资源
├── docs                     # 技术文稿、演示台词稿
├── 素材                     # 项目素材
└── pom.xml
```

## 5. 环境要求

- JDK 17
- Maven 3.9+
- MySQL 8
- Node.js 18+
- npm 9+

## 6. 数据库初始化

### 6.1 创建数据库

```sql
CREATE DATABASE ai_food_heritage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 6.2 导入脚本

执行以下脚本：

```bash
mysql -uroot -p ai_food_heritage < src/main/resources/sql/ai_food_heritage.sql
```

如果你之前已导入过旧版本结构，再执行一次补丁：

```bash
mysql -uroot -p ai_food_heritage < src/main/resources/sql/patch_20260418_ai_recognition_record.sql
```

## 7. 后端启动

### 7.1 修改数据库配置

编辑 `src/main/resources/application.yml`，确认以下配置正确：

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`

当前示例配置中数据库名为 `ai_food_heritage`。

### 7.2 配置智普 AI

项目默认读取环境变量 `ZHIPU_API_KEY`：

```bash
export ZHIPU_API_KEY="你的智普 API Key"
```

相关配置：

- `ai.mock-enabled=false` 表示启用真实 AI
- `ai.api-url=https://open.bigmodel.cn/api/paas/v4/chat/completions`
- `ai.model=glm-4.5v`

如果你不想调用真实 AI，可以把 `application.yml` 中：

```yaml
ai:
  mock-enabled: true
```

### 7.3 启动后端

```bash
mvn spring-boot:run
```

默认端口：

- 后端：`http://localhost:8080`

如果本机 `8080` 已被其他项目占用，也可以临时改端口：

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

## 8. 前端启动

进入前端目录：

```bash
cd frontend
```

安装依赖：

```bash
npm install
```

启动开发环境：

```bash
npm run dev
```

默认端口：

- 前端：`http://localhost:5173`

如果需要避开其他系统，可自定义端口并指定后端代理端口：

```bash
VITE_BACKEND_PORT=8081 VITE_FRONTEND_PORT=5174 npm run dev -- --host 0.0.0.0 --port 5174
```

## 9. 默认账号

- 管理员：`admin / 123456`
- 普通用户：`zhangsan / 123456`
- 普通用户：`lisi / 123456`

## 10. 接口分组

- `/api/auth`：注册、登录、当前用户
- `/api/user`：个人信息、收藏、识别历史
- `/api/archive`：美食档案
- `/api/category`：分类管理
- `/api/ai-recognition`：AI 识别
- `/api/shop`：门店与地图
- `/api/comment`：门店评论
- `/api/upload`：文件上传
- `/api/admin`：后台总览与管理辅助接口

## 11. 演示说明

建议按以下顺序演示：

1. 首页查看系统入口
2. 登录管理员账号
3. 进入 AI 识别页面上传美食图片
4. 查看识别结果与文化介绍
5. 对未入库结果执行“一键加入数据库”
6. 进入档案页查看详情和音频讲解
7. 打开地图页查看门店真实点位
8. 进入个人中心查看收藏和识别历史

## 12. 说明

- 本项目上传文件采用本地存储，目录为 `uploads/`
- 项目包含演示素材和测试数据，导入数据库后即可直接演示
- 当前仓库适合课程设计、毕业设计展示与二次开发

