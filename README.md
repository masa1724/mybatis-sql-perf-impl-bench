
# 計測結果（結論）
agg_kobetsu__insert_bulk ・・・・・（計測中断。1時間経っても終わらないため。）
agg_all__insert_bulk ・・・・・・・all:82秒 、rb:2.5秒
agg_all__insert_multi_row・・・・・all:252秒、rb:38秒
agg_all__insert_single_row ・・・・all:677秒、rb:38秒
agg_all__insert_single_row_batch ・all:202秒、rb:39秒
agg_all__insert_direct・・・・・・・all:32秒 、rb:3秒


# ローカル環境構築
## 1. VSCode拡張機能のインストール
1. 下記の拡張機能をインストールする。
 - Lombok Annotations Support for VS Code
　　※他に、VSCodeがおすすめ表示してきたJavaに関する拡張機能を入れたような気もする。

## 2. Javaのインストール
1. 下記ページより「Windows 11 x64 Java Development Kit」を押下し、JDK（openjdk-17.0.0.1+2_windows-x64_bin.zip）を取得
　　https://jdk.java.net/java-se-ri/17-MR1
2. JDK（openjdk-17.0.0.1+2_windows-x64_bin.zip）を任意のフォルダに解凍
3. `./.vscode/settings.json`の `java.configuration.runtimes`の`path`を、2の解凍先フォルダのパス + `/jdk-17.0.0.1`に書き換え

## 3. SQL Serverのインストール
1. 下記ページより「SQL Server 2022 Developer」の「今すぐダウンロード」を押下し、インストーラー（SQL2022-SSEI-Dev.exe）を取得
　　https://www.microsoft.com/ja-jp/sql-server/sql-server-downloads
2. インストーラー（SQL2022-SSEI-Dev.exe）を実行し、インストールの種類で「基本」を選択し、残りは変更せずインストールを進める。

## 4. SSMS（SQL Server Management Studio）のインストール
1. 下記ページより「SQL Server Management Studio (SSMS) 21 のダウンロード」を押下し、インストーラー（vs_SSMS.exe）を取得
　　https://learn.microsoft.com/ja-jp/ssms/release-notes-21
2. インストーラー（vs_SSMS.exe）を実行し、選択肢は変更せずインストールを進める。

## 5. SQL Serverへプログラムから接続するための設定 1.DB接続用ユーザの作成
1. Windowsのスタートメニューから「SQL Server Management Studio 21」を起動
    ※プレビュー版の機能を利用しますかという選択肢はOKを選んだ。
2. 「接続」のダイアログが表示されたら、「Trust Server Certificate」にチェックをつけて、「接続」を押下
3. 左側のサイドメニュー「コンピュータ名」⇒「データベース」⇒「システム データベース」⇒「master」を右クリックし、「新しいクエリ」を選択
4. 3で表示されるクエリタブで、`./database.sql`を ★★★ の部分を修正の上、実行

## 6. SQL Serverへプログラムから接続するための設定 2.TCPポート有効化
1. Windowsのスタートメニューから「SQL Server 2022 構成マネージャー」を起動
2. 「SQL Server ネットワークの構成」⇒「MSSQLSERVERのプロトコル」⇒「TCP/IP」を右クリックし、「有効にする」を選択
3. SSMSの左側のサイドメニュー「コンピュータ名」を右クリックし、「再起動」を選択し、以降の選択肢も全て "はい" を選択

## 7. テストデータの投入 
1. SSMSのクエリで、`./database-generate-testdata.sql`を実行


# VSCodeでJavaプログラムの実行
1. `Ctrl` + `Shift` + `D` を押下し、左側のサイドメニューに「実行（Run）」を表示
2. 上部の「RUN AND DEBUG」のプルダウンで実行したモードを選択し、再生ボタン or `F5`を押下

※サイドメニューをエクスプローラに戻したい場合は、`Ctrl` + `Shift` + `D` を押下
