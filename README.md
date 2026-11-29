# ♨ サ活ノート バックエンド

行ったサウナの感想と、次に行きたいサウナを管理する「サ活ノート」の REST API です。
画面(Next.js)は別リポジトリ `sakatsu_notes_front` で管理しています。

- Java 21 + Spring Boot 3.5(Web / Data JPA / Validation)
- MySQL 8.4(Docker Compose)、スキーマ管理は Flyway

## 起動方法

前提: Java 21 以上、Maven、Docker

```bash
# 0. 接続情報を用意する(初回のみ)。.env を開いて値を自分で決めて書く
cp .env.example .env

# 1. MySQL を起動(既定はホストの 3307 番で公開)
docker compose up -d

# 2. API を起動(http://localhost:8080)。プロジェクト直下で実行すること
mvn spring-boot:run
```

テーブルは起動時に Flyway (`src/main/resources/db/migration`) が作成します。

### 接続情報(`.env`)と環境変数

DB の接続情報はリポジトリに書かず、プロジェクト直下の `.env` に置きます(`.env` は `.gitignore` 済み)。
`docker compose` と Spring Boot(`spring.config.import`)の両方が同じ `.env` を読みます。

| 変数 | 既定値 | 用途 |
|---|---|---|
| `DB_NAME` | なし(必須) | データベース名 |
| `DB_USERNAME` / `DB_PASSWORD` | なし(必須) | アプリが接続するユーザー |
| `DB_ROOT_PASSWORD` | なし(必須) | MySQL の root パスワード(コンテナ作成時のみ使用) |
| `DB_PORT` | `3307` | ホスト側の MySQL ポート |
| `PORT` | `8080` | API のポート |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | CORS を許可するフロントのオリジン(カンマ区切りで複数指定可) |

> MySQL コンテナは**初回作成時だけ** `.env` の値でユーザーと DB を作ります。あとから値を変えたら `docker compose down -v` でコンテナとデータを作り直す必要があります(登録データは消えます)。

## テスト

```bash
mvn test   # H2(MySQLモード)で API の結合テスト
```

## データモデル

- **saunas**: サウナ施設(名前・都道府県・エリア・URL・メモ)
- **visits**: 訪問記録。訪問日、サウナ室/水風呂の温度、セット数、5項目の評価(サウナ室・水風呂・休憩/外気浴・施設/清潔感・ととのい度、各1〜5)、混雑度(1〜5)、総合評価(1〜5)、感想
- **wishlist_items**: 行きたいリスト。1施設につき1件。ステータス(`NEXT` 次に行く / `WANT` 行きたい / `VISITED` 行った)、優先度(1〜3)、予定日、理由

記録を登録すると、その施設の行きたいリストは自動で `VISITED` になります。
施設を削除すると、その施設の記録と行きたいリストも削除されます。

## API

| メソッド | パス | 説明 |
|---|---|---|
| GET | `/api/saunas` | 施設一覧(`visitCount`・`averageOverall`・`lastVisitedOn`・`wishlistStatus` 付き) |
| POST | `/api/saunas` | 施設を登録 |
| GET/PUT/DELETE | `/api/saunas/{id}` | 施設の取得・更新・削除 |
| GET | `/api/visits[?saunaId=]` | 記録一覧(訪問日の新しい順) |
| POST | `/api/visits` | 記録を登録 |
| GET/PUT/DELETE | `/api/visits/{id}` | 記録の取得・更新・削除 |
| GET | `/api/wishlist[?status=NEXT\|WANT\|VISITED]` | 行きたいリスト(ステータス → 優先度 → 予定日の順) |
| POST | `/api/wishlist` | 追加(同じ施設の二重登録は `409`) |
| PUT/DELETE | `/api/wishlist/{id}` | 更新・削除 |

### リクエスト例

```bash
curl -X POST localhost:8080/api/visits -H 'Content-Type: application/json' -d '{
  "saunaId": 1, "visitedOn": "2026-11-28",
  "saunaTemp": 95, "waterTemp": 16, "setCount": 3,
  "ratingSauna": 4, "ratingWater": 5, "ratingRest": 4, "ratingFacility": 3, "ratingTotonoi": 5,
  "crowdLevel": 2, "overall": 4, "comment": "外気浴が最高"
}'
```

### エラー応答

[RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457) 形式で返します。入力エラーは `400` で、項目ごとのメッセージを `errors` に入れます。

```json
{ "status": 400, "detail": "入力内容に誤りがあります", "errors": { "overall": "総合評価は必須です" } }
```

## フロントエンドからの呼び出し(CORS)

フロント(`sakatsu_notes_front`)はブラウザからこの API を直接呼び出します。
`/api/**` に対して CORS を設定しており(`common/CorsConfig.java`)、許可するオリジンは環境変数 `CORS_ALLOWED_ORIGINS` で指定します。

- 許可メソッド: `GET` / `POST` / `PUT` / `DELETE` / `OPTIONS`
- 許可ヘッダー: `Content-Type` / `Accept`
- Cookie などの認証情報は扱いません(`allowCredentials` は無効)

```bash
# 例: 本番のフロントのドメインも許可する
CORS_ALLOWED_ORIGINS=http://localhost:3000,https://sakatsu.example.com mvn spring-boot:run
```

許可されていないオリジンからのプリフライトは `403` になります。
