# Quliu / 去留 · 照片整理与随机回顾

中文：「去留」Web 复刻版。用随机照片盲盒、上滑动态模糊删废片、抖音式刷自己的短视频、EXIF 详情与「回到那天」同日故事，以及无心理压力的 Done List 统计，让相册瘦身轻松有趣。支持零上传导入本地相册文件夹，离线解析 EXIF 与拍摄城市。

English: A local-first Web/PWA recreation of **Quliu (Linger)** for effortless photo & video decluttering. Features a randomized blind-box card deck with adaptive ambient colors, upward motion-blur swipe-to-trash, a vertical short-video feed, 4-box EXIF & offline map details, "Back to That Day" burst cleanup, and a zero-stress Done List dashboard. Supports zero-upload local folder import.

![去留在线预览](./assets/screenshot.png)

## 在线体验 / Live Demo

- [Cloudflare Demo](https://quliu.xiaosang.cc/)
- [GitHub Repo](https://github.com/holynova/quliu-clone)

<img src="./assets/qr.png" width="180" alt="扫码访问 Cloudflare 在线体验">

## 本地运行 / Run locally

```bash
pnpm install
pnpm run dev
```

## 发布 / Deploy

```bash
pnpm run deploy
```

Cloudflare Pages · Custom Domain: `quliu.xiaosang.cc`

源码与部署配置均在同一主分支 `main` 维护，在本地手动发布，不创建 Cloudflare 专用分支或 GitHub Action。
