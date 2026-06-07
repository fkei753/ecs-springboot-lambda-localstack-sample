# ECS Spring Boot Lambda LocalStack Sample

ECSで起動するSpring BootアプリからLambdaを呼び出す構成を、ローカルで再現して検証するサンプルです。

## このリポジトリでできること

- Spring Boot + AWS SDK v2でLambda invoke実装
- ローカル開発でMockベースの高速テスト
- LocalStack(Testcontainers)を使った疑似AWS結合テスト

## 前提環境

- Java 17
- Gradle 8.x 以上
- Docker Desktop (LocalStackテスト実行時)

## 構成

- `src/main/java/.../service/LambdaInvokeService.java`
- Lambda同期/非同期呼び出しの本体
- `src/test/java/.../service/LambdaInvokeServiceTest.java`
- Mockitoを使った単体テスト
- `src/test/java/.../integration/LocalStackLambdaIntegrationTest.java`
- LocalStackを使った疑似結合テスト
- `LOCALSTACK_GUIDE.md`
- 実運用向け手順と注意点

## クイックスタート

```bash
gradle clean build
```

LocalStackを使うテストだけ実行する場合:

```bash
gradle test --tests com.example.lambdainvoke.integration.LocalStackLambdaIntegrationTest
```

## アプリ起動

```bash
gradle bootRun
```

サンプルAPI:

```bash
curl -X POST localhost:8080/lambda/sync \
  -H 'Content-Type: application/json' \
  -d '{"message":"hello"}'
```

## ECS本番運用時のポイント

- `DefaultCredentialsProvider`を使用し、資格情報をコード埋め込みしない
- ECSタスクロールに`lambda:InvokeFunction`を付与する
- 同期(`RequestResponse`)は`functionError`も必ず確認する
- 非同期(`Event`)は再試行・DLQ設計をセットで行う

## GitHub公開手順

このプロジェクトはローカルで`git init`済みです。`gh`認証後に次を実行してください。

```bash
gh auth login
gh repo create ecs-springboot-lambda-localstack-sample --public --source=. --remote=origin --push
```

既存リポジトリへpushする場合:

```bash
git remote add origin <YOUR_GITHUB_REPO_URL>
git push -u origin main
```
