# AI地方特色美食文化传承网站前端

这是基于 `Vue 3 + Vite + Vue Router + Pinia + Axios` 的前端工程，视觉风格参考 `stitch_ai` 目录中的 Stitch 页面模板，并已对接同仓库里的 Spring Boot 后端接口。

## 运行方式

```bash
cd frontend
npm install
npm run dev
```

默认开发地址：

- [http://localhost:5173](http://localhost:5173)

Vite 开发环境已经代理：

- `/api` -> `http://localhost:8080`
- `/uploads` -> `http://localhost:8080`

所以本地联调时，只需要先启动后端，再启动前端即可。

## 构建

```bash
npm run build
```

构建产物输出到：

- `frontend/dist`

## 页面说明

- `/` 首页
- `/login` 登录/注册
- `/ai-recognition` AI 图片识别
- `/archives` 美食档案列表
- `/archives/:id` 美食档案详情
- `/map` 美食地图
- `/profile` 个人中心
- `/admin` 管理员后台

## 后端账号

- 管理员：`admin / 123456`
- 普通用户：`zhangsan / 123456`
- 普通用户：`lisi / 123456`

## 可选环境变量

如果你不是通过 Vite 代理访问后端，也可以自行增加 `.env`：

```bash
VITE_API_BASE_URL=http://localhost:8080
```
