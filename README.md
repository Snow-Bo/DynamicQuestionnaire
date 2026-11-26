# 動態問卷｜酒館佈告欄

在酒館佈告欄上瀏覽和填寫問卷。問卷建立者可以設定開放日期、編輯題目、儲存草稿及發布，並查看填答紀錄和統計。介面以酒館插畫、羊皮紙書頁和木牌按鈕呈現。

## 功能

- **公開問卷**：依名稱和日期搜尋已發布的問卷，在開放期間填答。填好後可先檢查內容，再送出。
- **問卷管理**：登入後可建立單選、多選和簡答題，設定必填題，預覽後選擇儲存草稿或發布。
- **結果統計**：問卷建立者可查看選項人數、簡答內容和個別填答紀錄。

## 本機環境

| 專案目錄 | 技術 | 開發連接埠 |
| --- | --- | --- |
| `DynamicQuestionnaireSurvey` | Angular 19、TypeScript、SCSS、Chart.js | `4200` |
| `DynamicQuestionnaire` | Java 21、Spring Boot 3.3.2、Spring Security、Spring Data JPA、JWT | `8080` |
| `dynamicquestionnaire` | MySQL 8 資料庫 | `3306` |

準備 JDK 21、Node.js 和 npm。本機前端使用 Node.js 24 驗證過。後端使用專案附帶的 Gradle Wrapper。

## 啟動方式

### 1. 準備 MySQL

啟動 MySQL 後，在 Workbench 或 MySQL 命令列執行：

```sql
CREATE DATABASE IF NOT EXISTS dynamicquestionnaire
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
```

預設連線是 `localhost:3306/dynamicquestionnaire`。後端啟動後，Hibernate 會依目前的 Entity 建立缺少的表。全新資料庫會是空的，請從登入頁使用「建立新帳號」註冊。

### 2. 啟動後端

在 PowerShell 進入 `DynamicQuestionnaire`，用 `java -version` 確認使用 JDK 21。初次使用時，將 `.env.example` 複製成 `.env`，填入可操作問卷資料庫的 MySQL 帳密。`JWT_SECRET` 請為每個環境產生一把獨立的隨機金鑰：

```powershell
Copy-Item .env.example .env
$keyBytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($keyBytes) } finally { $rng.Dispose() }
[BitConverter]::ToString($keyBytes).Replace('-', '')
```

將產生的值填入 `.env` 的 `JWT_SECRET` 後啟動：

```powershell
.\gradlew.bat bootRun
```

IDEA 可直接執行 `DynamicQuestionnaireApplication`，工作目錄設為後端根目錄。也可在執行環境直接設定 `SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`、`JWT_SECRET`，以及選填的 `SPRING_DATASOURCE_URL`。Gradle Wrapper 已設定使用相容的 Gradle 8.14。

後端啟動後，可以開啟 [公開問卷 API](http://localhost:8080/api/front/quiz/list?page=0&size=10)。回傳 `success: true` 表示 API 可讀取列表。

### 3. 啟動前端

用另一個 PowerShell 進入 `DynamicQuestionnaireSurvey` 目錄：

```powershell
npm ci
npm start
```

前端會連到 `http://localhost:8080`。啟動後可開啟：

| 頁面 | 網址 |
| --- | --- |
| 公開問卷 | [localhost:4200/front/list](http://localhost:4200/front/list) |
| 登入與註冊 | [localhost:4200/login](http://localhost:4200/login) |
| 問卷管理 | [localhost:4200/admin/list](http://localhost:4200/admin/list)，需要先登入 |

## 測試登入

新建的資料庫沒有預設帳號。開啟登入頁，選擇「建立新帳號」，用自己的測試 Email 註冊，再登入問卷管理。

提交原始碼時保留 `.env.example`，實際 `.env`、資料庫備份和本機帳號資料放在自己的電腦。

## 操作範例

1. 登入後按「新增問卷」，填寫名稱、說明和開放日期。
2. 新增題目，逐題按「新增題目」後再進入預覽。
3. 選擇「儲存草稿」保留內容，或選擇「發布問卷」讓問卷出現在公開列表。
4. 如果要立刻試填，建立時把開始日期設為今天，結束日期設為今天或之後。從公開列表按「填寫問卷」，檢查內容後按「送出問卷」。
5. 回管理頁，在自己建立的問卷上按「查看統計」，切換「統計結果」或「填答紀錄」。

每份問卷同一個填答信箱只能送出一次。進行中或已結束的問卷無法編輯；草稿和已結束的問卷可以刪除。

## 主要 API

| 動作 | 方法與路徑 |
| --- | --- |
| 註冊、登入 | `POST /api/user/register`、`POST /api/user/login` |
| 讀取公開列表或問卷 | `GET /api/front/quiz/list`、`GET /api/front/quiz/{id}` |
| 送出填答 | `POST /api/front/quiz/submit` |
| 建立、更新問卷 | `POST /api/admin/quiz/create`、`POST /api/admin/quiz/update` |
| 讀取管理端列表 | `GET /api/admin/quiz/list` |
| 查看統計、填答紀錄 | `GET /api/admin/quiz/{id}/statistics`、`GET /api/admin/quiz/{id}/responses` |

管理 API 使用登入取得的 JWT，前端會自動送出 `Authorization: Bearer …`。

## 建置與常見問題

- 前端正式建置執行 `npm run build`，輸出位於 `dist/dynamic-questionnaire-survey/`。
- 後端打包執行 `.\gradlew.bat bootJar`，輸出位於 `build/libs/`。
- **登入頁開得起來但顯示無法連線**：先確認問卷後端的 `8080` 有啟動。若同時使用物流專案，先確認 `4200` 和 `8080` 上跑的是問卷的前後端。
- **後端連不到資料庫**：確認 MySQL 服務已啟動、有 `dynamicquestionnaire` 資料庫，且提供的 MySQL 帳號有權使用它。
- **公開列表沒有問卷**：確認問卷已發布。若找得到但不能填答，確認今天已進入開放期間。
