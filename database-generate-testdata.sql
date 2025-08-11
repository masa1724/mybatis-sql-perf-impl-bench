/* ==========================================
   テストデータ作成スクリプト
   ========================================== */
SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRAN;

-----------------------------------------------
-- 0) 既存データ削除（子→親）
-----------------------------------------------
DELETE FROM Counter;
DELETE FROM Parent;

-----------------------------------------------
-- 1) Parent を 80,000 件投入
--    bk1: 1..200、bk2: 1..400 を直積
--    base_id は 1..80,000 の連番を 30桁固定長で付与
-----------------------------------------------
DECLARE @ManageId CHAR(30) = 'MO1000000000000000000000000000';

DECLARE @BK1Count INT = 200;
DECLARE @BK2Count INT = 400;

WITH bk1 AS (
    SELECT CAST(value AS INT) AS bk1 FROM GENERATE_SERIES(1, @BK1Count)
),
bk2 AS (
    SELECT CAST(value AS INT) AS bk2 FROM GENERATE_SERIES(1, @BK2Count)
),
p AS (
    SELECT
        @ManageId AS manage_id,
        -- base_id を 1..80000 の連番で生成
        CAST(CONCAT('BO1', FORMAT(ROW_NUMBER() OVER (ORDER BY b1.bk1, b2.bk2), REPLICATE('0',27))) AS CHAR(30)) AS base_id,
        CAST(FORMAT(b1.bk1, REPLICATE('0',4)) AS CHAR(4)) AS bk1,
        CAST(FORMAT(b2.bk2, REPLICATE('0',4)) AS CHAR(4)) AS bk2
    FROM bk1 b1
    CROSS JOIN bk2 b2 -- bk1 と bk2 の掛け算分のレコードを生成する = 200 x 400 = 80000件
    ORDER BY b1.bk1, b2.bk2
)
INSERT INTO Parent (manage_id, base_id, bk1, bk2, created_at, updated_at)
SELECT manage_id, base_id, bk1, bk2, SYSUTCDATETIME(), SYSUTCDATETIME()
FROM p;

-----------------------------------------------
-- 2) Counter を 5,040,000 件投入
-----------------------------------------------
WITH P AS (
    SELECT
        ROW_NUMBER() OVER (ORDER BY base_id) AS idx,  -- 1..80000
        base_id
    FROM Parent
    WHERE manage_id = @ManageId
),
-- 各親ごとに 63 レコード生成
Seq AS (
    SELECT (value - 1) AS offset FROM GENERATE_SERIES(1, 63)
)
INSERT INTO Counter (manage_id, base_id, k1, k2, cnt, created_at, updated_at)
SELECT
    @ManageId,
    p.base_id,
    CAST(FORMAT(((p.idx - 1) * 63 + s.offset) % 100 + 1, '0000') AS CHAR(4)) AS k1,
    CAST(FORMAT(((p.idx - 1) * 63 + s.offset) % 50 + 1, '0000') AS CHAR(4)) AS k2,
    1 AS cnt,
    SYSUTCDATETIME(),
    SYSUTCDATETIME()
FROM P
CROSS JOIN Seq s -- P と Seq の掛け算分のレコードを生成する = 80000 x 63 = 5,040,000件
OPTION (MAXDOP 1);

COMMIT;


-----------------------------------------------
-- 3) 件数確認
-----------------------------------------------
SELECT COUNT(*) AS parent_rows FROM Parent;
SELECT COUNT(*) AS parent_rows FROM Parent WHERE manage_id = @ManageId;    -- 80,000
SELECT * FROM Parent WHERE manage_id = @ManageId ORDER BY base_id;

SELECT COUNT(*) AS counter_rows FROM Counter;
SELECT COUNT(*) AS counter_rows FROM Counter WHERE manage_id = @ManageId;  -- 5,040,000
SELECT * FROM Counter WHERE manage_id = @ManageId ORDER BY base_id, k1, k2;

-- bk1,bk2/k1,k2 の分布チェック例（任意）
-- SELECT bk1, COUNT(*) FROM Parent GROUP BY bk1 ORDER BY bk1;
-- SELECT k1, COUNT(*) FROM Counter GROUP BY k1 ORDER BY k1;
