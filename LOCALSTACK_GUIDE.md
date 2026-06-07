# LocalStack 前提のローカル検証ガイド

このドキュメントは、ECS上で動くSpring BootからLambdaを呼ぶ構成を、ローカルで安全に再現するための手順です。

## 1. 検証方針

ローカル検証は次の3段階で使い分けます。

1. 単体テスト: `LambdaClient`をMockしてロジック検証
2. APIテスト: `@WebMvcTest`でControllerの入出力検証
3. 疑似結合テスト: LocalStack + TestcontainersでLambda API実動確認

日常開発は1と2、重要変更時だけ3を回す運用が現実的です。

## 2. LocalStackを使う理由

- AWS費用をかけずにLambda invoke経路を検証できる
- CIでも同じ環境を再現しやすい
- IAM/ネットワーク以外のアプリロジックを早期に検証できる

## 3. 前提

- Docker Desktopが起動していること
- Java 17 / Gradle 8.x+
- テスト依存関係に`org.testcontainers:localstack`が含まれること

## 4. 実行手順

プロジェクトルートで実行:

```bash
gradle test
```

LocalStackテストのみ:

```bash
gradle test --tests com.example.lambdainvoke.integration.LocalStackLambdaIntegrationTest
```

## 5. サンプルテストの流れ

`LocalStackLambdaIntegrationTest`では次を実行します。

1. LocalStackコンテナ起動 (Lambdaサービス有効)
2. テスト内で簡易Python LambdaをZIP生成
3. `CreateFunction`で関数作成
4. `Invoke`で関数呼び出し
5. ステータスコードとレスポンスJSONを検証

## 6. よくある失敗

- Docker未起動
- Apple Silicon環境で古いLocalStackイメージを使っている
- Lambda Runtime指定がLocalStack対応外

## 7. ECS本番との差分

- LocalStackではIAMの厳密評価やVPC接続は本番完全一致ではない
- 本番前に最終確認としてステージングECSから実Lambdaへの疎通確認は必要

## 8. おすすめ運用

1. PR時: Mockテスト + APIテストを必須
2. mainマージ前: LocalStackテストを必須
3. リリース前: ステージングECSから実Lambda invoke疎通
