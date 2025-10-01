# SMSピジョン (SMS Pigeon)

Android用SMS転送アプリ

## 概要

SMSピジョンは、受信したSMSメッセージを指定した条件に基づいてフィルタリングし、メールで転送するAndroidアプリケーションです。

## 主な機能

- SMS受信の監視
- カスタマイズ可能なフィルタリングルール
- メール転送機能
- 送信履歴の管理

## 技術仕様

- **パッケージ名**: `org.terukusu.smsfoward`
- **最小SDK**: 27 (Android 8.1)
- **ターゲットSDK**: 36
- **コンパイルSDK**: 36
- **Java版**: 11

## 開発環境

### 必要な権限

- `RECEIVE_SMS` - SMS受信の監視
- `READ_SMS` - SMS読み取り
- `SEND_SMS` - SMS送信（必要に応じて）

### ビルドコマンド

```bash
# プロジェクトビルド
./gradlew build

# デバッグAPKのインストール
./gradlew installDebug

# テスト実行
./gradlew test

# リントチェック
./gradlew lint
```

## アーキテクチャ

- **Navigation Component**: 単一アクティビティ、複数フラグメント
- **View Binding**: タイプセーフなビュー参照
- **Room Database**: ローカルデータストレージ
- **MVVM パターン**: ViewModelを使用したアーキテクチャ

## 主要依存関係

- AndroidX Core KTX
- AndroidX AppCompat
- Material Design Components
- Navigation Component
- Room Database
- ConstraintLayout

## ライセンス

MIT