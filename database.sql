
use master;

-- 親テーブル 元
CREATE TABLE Parent (
    manage_id CHAR(30) NOT NULL,
    base_id CHAR(30) NOT NULL,
    bk1 CHAR(4) NOT NULL,
    bk2 CHAR(4) NOT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    PRIMARY KEY (manage_id, base_id)
);

-- 親テーブル 新
CREATE TABLE ParentNew (
    manage_id CHAR(30) NOT NULL,
    base_id CHAR(30) NOT NULL,
    bk1 CHAR(4) NOT NULL,
    bk2 CHAR(4) NOT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    PRIMARY KEY (manage_id, base_id)
);

-- カウンタ 元
CREATE TABLE Counter (
    manage_id CHAR(30) NOT NULL,
    base_id CHAR(30) NOT NULL,
    k1 CHAR(4) NOT NULL,
    k2 CHAR(4) NOT NULL,
    cnt BIGINT NOT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    PRIMARY KEY (manage_id, base_id, k1, k2),
    CONSTRAINT FK_Counter_Parent FOREIGN KEY (manage_id, base_id) REFERENCES Parent(manage_id, base_id)
);

-- カウンタ 新
CREATE TABLE CounterNew (
    manage_id CHAR(30) NOT NULL,
    base_id CHAR(30) NOT NULL,
    k1 CHAR(4) NOT NULL,
    k2 CHAR(4) NOT NULL,
    cnt BIGINT NOT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    PRIMARY KEY (manage_id, base_id, k1, k2),
    CONSTRAINT FK_CounterNew_ParentNew FOREIGN KEY (manage_id, base_id) REFERENCES ParentNew(manage_id, base_id)
);

-- 認証モードを「混合モード」に変更 ※実行後、要DB再起動
-- (デフォルトだとWindowsのみとなっており、SQL Server認証が利用できないため。)
EXEC xp_instance_regwrite
    N'HKEY_LOCAL_MACHINE',
    N'Software\Microsoft\MSSQLServer\MSSQLServer',
    N'LoginMode',
    REG_DWORD,
    2;  -- 1=Windowsのみ, 2=混合モード

-- 認証モード変更の反映結果を確認
SELECT SERVERPROPERTY('IsIntegratedSecurityOnly') AS WinOnly; -- 1=Windowsのみ / 0=混合

-- SQL Server 認証ログインを作成
CREATE LOGIN AppUser WITH PASSWORD = '4D26Q9N56qWvCzH', DEFAULT_DATABASE = master;

-- データベース接続ユーザを作成
CREATE USER AppUser FOR LOGIN AppUser;

-- 作成したユーザへレコード操作権限を付与
GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::dbo TO AppUser;

-- 作成したユーザへBULK INSERT権限を付与
GRANT ADMINISTER BULK OPERATIONS TO AppUser;


-- SQL Serverからファイルへのアクセスを許可。
-- - /inheritance:e：フォルダ配下のファイルが作成された時点で、フォルダの権限を継承させる。
-- ★★★ `./.vscode/launch.json`の`output`を各自ローカルのパスに修正し、
-- ★★★ 下記の第1引数を、上記パスのフォルダのパスに修正する。
icacls ＜ローカルのフォルダパス＞\mybatis-sql-perf-impl-bench\output /grant "NT SERVICE\MSSQLSERVER:(OI)(CI)(RX)" /T /inheritance:e
