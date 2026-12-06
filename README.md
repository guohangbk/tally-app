# Tally 塔莉

> 纯离线、功能多、AI 赋能。小莉帮你管好每一笔收支。

[官网](https://tally.guohang.asia) · [下载](https://tally.guohang.asia/download-apk) · [使用指南](https://tally.guohang.asia/guide.html)

> **塔莉 Pro · 限时首发 ¥9.9**：2027-01-01 前，[解锁无限账本、全部皮肤、无限周期与分期、通知自动记账与 AI 提取](https://afdian.com/item/6bccce9aefee11f1ba18525400c8052f)。之后恢复 ¥39.9；一次买断，永久可用，不订阅，离线激活。

<p align="center">
  <img src="site/assets/shot-home.jpg" width="190" alt="首页：预算进度、待确认入口和按天账单">
  <img src="site/assets/shot-stats.jpg" width="190" alt="统计：收支、预算、趋势与分类报表">
  <img src="site/assets/shot-ledgers.jpg" width="190" alt="多账本：日常、装修、买车、旅行">
  <img src="site/assets/shot-chat.jpg" width="190" alt="问小莉：对话返回待确认账单">
</p>

## 塔莉是什么

塔莉是一个单机自用的 Android 记账 App。没有账号，没有服务端，账单、分类、预算、备份都留在本机。

中文 OCR、口语金额解析和关键词规则先在本机跑；AI 是可选增强，默认关闭，外发前先脱敏。机器只负责认字段，不负责替你落账：语音、识图、系统分享、付款通知和问小莉识别出的账单，都要经过待确认卡，点确认才进账本。

## 六种记法

| 方式   | 怎么用               | 处理结果                                     |
| ---- | ----------------- | ---------------------------------------- |
| 手打   | 点中间的 ＋，选分类、输金额、保存 | 4×4 键盘支持 `38+12` 算式，日期、备注、标签、图片和账单时间同页填写 |
| 语音   | 长按 ＋ 上滑，按住说完松手    | 系统语音转写后本机解析金额、日期和关键词，出待确认卡               |
| 识图   | 长按 ＋ 左滑，从相册选图     | 一次最多 9 张，本机 OCR 和规则抽字段；需要时再走 AI 提取       |
| 塔莉速记 | 相册或文件里分享图片到 Tally | 回首页走同一张确认卡，不进对话；超过 9 张只收前 9 张            |
| 付款通知 | 开启通知抓取后照常付款       | Pro 能力；只认支付成功通知，解析金额、商户、订单号后进入待确认        |
| 问小莉  | 长按 ＋ 右滑打开对话       | 打字、说话、发图都可以；小莉给出账单卡，人工确认后才落账             |

## 确认之后才落账

所有自动入口共用一张待确认卡。缺分类的行标红置顶，不允许直接存入；点任意一行进记账页修改。没确认完退出或被杀进程也不丢，下次打开首页继续处理。

<p align="center">
  <img src="site/assets/shot-confirm.jpg" width="260" alt="待确认卡：多来源草稿汇在一处，缺分类的行标红置顶">
  <img src="site/assets/shot-auto.jpg" width="260" alt="自动记账设置：自动入口与 AI 提取按入口分开控制">
</p>

## 主要能力

- **多账本**：日常、装修、买车各记各的；首页和统计可切到「全部账本」看总账。
- **分类、关键词与标签**：两级分类树全机共用；语音和识图保存的备注可沉淀成关键词规则，后续优先命中本机规则；标签跨账本通用。
- **统计与搜索**：月、年、自定义区间；收支总览、预算段、趋势、星期分布、分类报表、日报；搜索支持时间、账本、分类、来源、金额区间与排序。
- **周期、分期、房贷与预算**：房租订阅按计划生成；分期末期自动处理分币尾差；房贷支持等额本息与等额本金；预算支持总额与分类维度。
- **批量操作与回收站**：长按账单进选择态，可批量改分类、标签、日期、备注、账本、报销状态、不计入或删除；删除是软删，可在保留期内恢复。
- **备份与迁移**：`.tally` 加密备份包换机；CSV/XLSX 可导回；支持支付宝、钱迹、咔皮、自有模板导入和 WebDAV 手动快照。
- **外观与桌面组件**：十套纯色皮肤 × 浅深两档，可跟随系统夜间模式；多枚只读组件快速看数；统计和账本概览可导出脱敏长图。

<p align="center">
  <img src="site/assets/shot-budget.jpg" width="190" alt="预算：总额与分类预算进度">
  <img src="site/assets/shot-backup.jpg" width="190" alt="备份：导出、打包、校验、完成">
  <img src="site/assets/shot-widgets.jpg" width="190" alt="桌面组件：近七日、收支速览、快速记账与预算环">
</p>

## 免费版与 Pro

免费版把核心记账完整保留：手动、语音、识图、问小莉、基础统计、搜索、回收站、加密备份、CSV/XLSX 导出和 WebDAV 手动快照都能用。

| 能力     | 免费版 | Pro                   |
| ------ | --- | --------------------- |
| 价格     | ¥0  | 限时 ¥9.9 / 日常 ¥39.9    |
| 账本     | 3 个 | 不限                    |
| 皮肤     | 3 套 | 全部                    |
| 周期记账   | 3 个 | 不限                    |
| 分期管理   | 3 个 | 不限                    |
| 自动记账   | —   | 通知抓取、待确认角标、AI 提取与通知补全 |
| 后续功能   | —   | 新功能抢先体验               |
| 本地记账核心 | 完整  | 完整                    |

塔莉 Pro 是一次买断，永久可用，不订阅。[购买 Pro 激活码](https://afdian.com/item/6bccce9aefee11f1ba18525400c8052f)

## 开源与官方版

从 0.3.0 起，塔莉采用「开源核心 + 官方 Pro」的方式维护。

公开仓保留免费版所需的本地记账核心，方便阅读、审计和自行构建；Pro 的激活与自动记账在私有主仓维护，不随公开仓发布。免费能力不会被收回，公开仓继续接收 Issue 和 PR，修复与核心改进会同步。

公开仓的 Release 放免费版 APK，可直接安装和使用免费核心；该包不提供激活入口。官网下载页放由私有主仓构建的官方 Pro 完整包，购买激活码后在包内解锁；之后从免费版覆盖安装官网包即可，数据保留。公开仓源码只覆盖免费版核心，不包含 Pro 模块。想从源码构建社区版，按下面的本地构建步骤即可。

## 隐私与权限

| 权限    | 用途                        |
| ----- | ------------------------- |
| 网络    | 仅在主动配置 AI、WebDAV 或检查更新时使用 |
| 麦克风   | 语音记账                      |
| 通知    | 到期、失败和待确认提醒               |
| 悬浮窗   | Pro 的待确认角标；不给就不浮，不影响记账    |
| 通知使用权 | 系统里单独授权，Pro 的付款通知自动进入待确认  |

通知原文不落盘、不进日志；自动草稿 30 天没人处理会退出待确认清单。诊断包不含金额、备注、分类名和 API Key。

## 下载与安装

官网的下载地址永远指向当前版本。

| 项   | 要求                       |
| --- | ------------------------ |
| 架构  | 仅 `arm64-v8a`            |
| 系统  | Android 9（API 28）及以上     |
| 安装  | 浏览器下载后直接安装，首次需允许「安装未知应用」 |

> **签名轮换提示**：v0.2.1 及更早版本与后续版本不再使用同一把签名，不能直接覆盖安装。升级前先在旧版导出 `.tally` 备份（勾选包含图片），卸载旧版后再安装新包并恢复。`applicationId` 不变；API Key、WebDAV 口令与偏好不在备份里，需要重新配置。

## 本地构建

优先复用本机已有环境：`GRADLE_USER_HOME=E:\dev\repository\gradle`。Windows 上如遇 Gradle loopback 连接问题，用 `JAVA_TOOL_OPTIONS` 指定一个仓库内临时目录作为 `jdk.net.unixdomain.tmpdir`，跑完删除。

```powershell
$env:GRADLE_USER_HOME='E:\dev\repository\gradle'
.\gradlew.bat :tally-app:assembleFreeRelease
.\gradlew.bat :tally-app:testFreeDebugUnitTest
```

公开仓只注册 `free` 变体，产物在 `tally-app/build/outputs/apk/free/release/tally-app-free-release.apk`。私有主仓额外注册 `pro` 变体，用于官网完整包。

仓库不携带签名钥。正式包在本地用仓库外的私有 keystore 构建，在仓库根 `local.properties` 配置：

```properties
tally.release.keystore=E:/path/to/tally-release.jks
tally.release.storePassword=<keystore 口令>
tally.release.keyAlias=<别名>
tally.release.keyPassword=<别名口令>
```

不配置密钥时，debug 走 Android 默认调试钥匙，release 产出 unsigned 包。CI 不持有私钥，也不上传 APK。

## 文档

- [使用指南](https://tally.guohang.asia/guide.html)
- [对外文档](https://github.com/guohangbk/tally-app/tree/HEAD/docs/release)
- [隐私说明](https://github.com/guohangbk/tally-app/blob/HEAD/PRIVACY.md)

## 支持塔莉

塔莉由一个人维护。如果它帮你省下了一些记账时间，欢迎：

- 点一个 Star，让更多人看到；
- 把遇到的问题写成 Issue，附上版本和复现步骤；
- 有想法就提 PR，一起把免费版做好；
- 如果愿意，也可以[购买 Pro 激活码](https://afdian.com/item/6bccce9aefee11f1ba18525400c8052f)，支持持续开发。

## 许可

BUSL-1.1。源码可读、可改、可自行构建、可个人自用；不得作为商业产品或服务提供给第三方。详见 [LICENSE](LICENSE)。
