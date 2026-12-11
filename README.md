# Quliu / 去留 · 照片整理与随机回顾

中文：「去留」Web 与原生 Android 客户端复刻版。用随机照片盲盒、上滑动态模糊删废片、抖音式刷自己的短视频、EXIF 详情与「回到那天」同日故事，以及无心理压力的 Done List 统计，让相册瘦身轻松有趣。纯本地离线运行，零网络权限。

English: A local-first Web/PWA and native Android recreation of **Quliu (Linger)** for effortless photo & video decluttering. Features a randomized blind-box card deck with adaptive ambient colors, upward motion-blur swipe-to-trash, a vertical short-video feed, 4-box EXIF & offline map details, "Back to That Day" burst cleanup, and a zero-stress Done List dashboard.

![去留在线预览](./assets/screenshot.png)

## 在线体验与下载 / Live Demo & Android APK

- [Cloudflare Demo](https://quliu.xiaosang.cc/)
- [Android APK v1.1.2 Download](https://github.com/holynova/quliu-clone/releases/download/v1.1.2/Quliu-v1.1.2-release.apk)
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
