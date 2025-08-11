package com.example.demo;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.example.demo.mapper.CounterAggRow;
import com.example.demo.mapper.CounterMapper;
import com.example.demo.mapper.CounterNewMapper;
import com.example.demo.mapper.ParentMapper;
import com.example.demo.mapper.ParentNewMapper;
import com.example.demo.mapper.ParentNewRow;
import com.example.demo.mapper.ParentRow;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CounterService {
    private final ParentMapper parentMapper;
    private final CounterMapper counterMapper;
    private final ParentNewMapper parentNewMapper;
    private final CounterNewMapper counterNewMapper;
    private final SqlSessionFactory sqlSessionFactory;

    Logger logger = LoggerFactory.getLogger(CounterService.class);

    final String oldManageId = "MO1000000000000000000000000000";
    final String newManageId = "MN1000000000000000000000000000";
    final LocalDateTime sysdate = LocalDateTime.now();

    @Transactional
    public void agg_kobetsu__insert_bulk(Path out) throws IOException {
        // [親テーブルの登録]
        Map<String, List<ParentRow>> parentRowsGroped = insertParentNew(oldManageId, newManageId, sysdate);

        // [子テーブルをID別に集計・取得し、CSV出力、その後にDBへバルク登録]
        logger.info("start aggCounter + Write csv");
        try (BufferedWriter w = Files.newBufferedWriter(out);) {
            w.write("manageId,baseId,k1,k2,cnt,createdAt,updatedAt");
            w.newLine();

            final int allCallCount = parentRowsGroped.size();
            int callCount = 0;
            int seqNo = 0;

            for (Map.Entry<String, List<ParentRow>> entry : parentRowsGroped.entrySet()) {

                List<String> baseIds = entry.getValue().stream().map(x -> x.getBaseId()).toList();
                logger.info("call({}/{} baseIds.size()={})", ++callCount, allCallCount, baseIds.size());

                List<CounterAggRow> rows = counterMapper.aggCounterByBaseIds(oldManageId, baseIds);

                for (CounterAggRow row : rows) {
                    row.setManageId(newManageId);
                    row.setBaseId(String.format("BN1%027d", ++seqNo));
                    row.setCreatedAt(sysdate);
                    row.setUpdatedAt(sysdate);
                    w.write(row.csvLine());
                    w.newLine();
                }
            }
        }
        logger.info("end aggCounter + Write csv");

        // [子テーブルのCSVを読み込んで、DB登録]
        logger.info("start bulk insert");
        counterNewMapper.bulkInsert(out.toString());
        logger.info("end bulk insert");

        logger.info("start setRollback");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        logger.info("end setRollback");
    }

    @Transactional
    public void agg_all__insert_bulk(Path out) throws IOException {
        // [親テーブルの登録]
        insertParentNew(oldManageId, newManageId, sysdate);

        // [子テーブルを全ID一括で集計し、AP側で一定行数ずつ取得し、CSV出力、その後にDBへバルク登録]
        logger.info("start aggCounter + Write csv");
        try (BufferedWriter w = Files.newBufferedWriter(out)) {
            w.write("manageId,baseId,k1,k2,cnt,createdAt,updatedAt");
            w.newLine();

            try (Cursor<CounterAggRow> cursor = counterMapper.aggCounterAll(oldManageId, newManageId)) {
                for (CounterAggRow row : cursor) {
                    row.setCreatedAt(sysdate);
                    row.setUpdatedAt(sysdate);
                    w.write(row.csvLine());
                    w.newLine();
                }
            }
        }
        logger.info("end aggCounter + Write csv");

        // [子テーブルのCSVを読み込んで、DB登録]
        logger.info("start bulk insert");
        counterNewMapper.bulkInsert(out.toString());
        logger.info("end bulk insert");

        logger.info("start setRollback");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        logger.info("end setRollback");
    }

    @Transactional
    public void agg_all__insert_multi_row() throws IOException {
        // [親テーブルの登録]
        insertParentNew(oldManageId, newManageId, sysdate);

        // [子テーブルを全ID一括で集計し、AP側で一定行数ずつ取得し、DBに登録]
        logger.info("start aggCounter + Insert");
        long insCnt = 0;
        List<CounterAggRow> rows = new ArrayList<>();

        try (Cursor<CounterAggRow> cursor = counterMapper.aggCounterAll(oldManageId, newManageId)) {
            for (CounterAggRow row : cursor) {
                row.setCreatedAt(sysdate);
                row.setUpdatedAt(sysdate);
                rows.add(row);
                insCnt++;
                if (rows.size() == 299) { // 1SQLのパラメータ数上限が2100個、CounterAggRowが7カラムのため、"299"を指定
                    counterNewMapper.insertMultiRow(rows);
                    rows.clear();
                }
            }
        }
        logger.info("insCnt={}", insCnt);
        logger.info("end aggCounter + Insert");

        logger.info("start setRollback");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        logger.info("end setRollback");
    }

    @Transactional
    public void agg_all__insert_single_row() throws IOException {
        // [親テーブルの登録]
        insertParentNew(oldManageId, newManageId, sysdate);

        // [子テーブルを全ID一括で集計し、AP側で一定行数ずつ取得し、バッチモードでDBに登録]
        logger.info("start aggCounter + Insert");
        long insCnt = 0;

        try (Cursor<CounterAggRow> cursor = counterMapper.aggCounterAll(oldManageId, newManageId)) {
            for (CounterAggRow row : cursor) {
                row.setCreatedAt(sysdate);
                row.setUpdatedAt(sysdate);
                counterNewMapper.insert(row);
                insCnt++;
            }
        }

        logger.info("insCnt={}", insCnt);
        logger.info("end aggCounter + Insert");

        logger.info("start setRollback");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        logger.info("end setRollback");
    }

    @Transactional
    public void agg_all__insert_single_row_batch() throws IOException {
        // [親テーブルの登録]
        insertParentNew(oldManageId, newManageId, sysdate);

        // [子テーブルを全ID一括で集計し、AP側で一定行数ずつ取得し、バッチモードでDBに登録]
        logger.info("start aggCounter + Insert");
        long insCnt = 0;

        try (SqlSession session = sqlSessionFactory.openSession(ExecutorType.BATCH)) {
            // バッチモードで取得
            CounterNewMapper counterNewMapper_BatchMode = session.getMapper(CounterNewMapper.class);

            try (Cursor<CounterAggRow> cursor = counterMapper.aggCounterAll(oldManageId, newManageId)) {
                for (CounterAggRow row : cursor) {
                    row.setCreatedAt(sysdate);
                    row.setUpdatedAt(sysdate);
                    counterNewMapper_BatchMode.insert(row);
                    insCnt++;

                    if (insCnt % 2000 == 0) {
                        session.flushStatements();
                    }
                }
            }
        }
        logger.info("insCnt={}", insCnt);
        logger.info("end aggCounter + Insert");

        logger.info("start setRollback");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        logger.info("end setRollback");
    }

    @Transactional
    public void agg_all__insert_direct() throws IOException {
        // [親テーブルの登録]
        insertParentNew(oldManageId, newManageId, sysdate);

        // [子テーブルを全ID一括で集計し、AP側で取得せずに直接DBに登録]
        logger.info("start aggCounter + Insert");
        int insCnt = counterNewMapper.aggAllAndInsert(oldManageId, newManageId, sysdate);
        logger.info("insCnt={}", insCnt);
        logger.info("end aggCounter + Insert");

        logger.info("start setRollback");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        logger.info("end setRollback");
    }

    // [親テーブルの登録]
    private Map<String, List<ParentRow>> insertParentNew(String oldManageId, String newManageId,
            LocalDateTime sysdate) {

        logger.info("start selectParentByManageId");
        List<ParentRow> parentRows = parentMapper.selectParentByManageId(oldManageId);
        logger.info("parentRows.size()=" + parentRows.size());
        logger.info("end selectParentByManageId");

        logger.info("start parentRows.groupingBy");
        Map<String, List<ParentRow>> parentRowsGroped = parentRows.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getBk1() + "_" + r.getBk2()));
        logger.info("parentRowsGroped.size()=" + parentRowsGroped.size());
        logger.info("end parentRows.groupingBy");

        List<ParentNewRow> parentNewRows = new ArrayList<>();
        int seqNo = 0;

        logger.info("start create ParentNewRows");
        for (Map.Entry<String, List<ParentRow>> entry : parentRowsGroped.entrySet()) {
            ParentNewRow row = new ParentNewRow();
            row.setManageId(newManageId);
            row.setBaseId(String.format("BN1%027d", ++seqNo));
            row.setBk1(entry.getValue().get(0).getBk1());
            row.setBk2(entry.getValue().get(0).getBk2());
            row.setCreatedAt(sysdate);
            row.setUpdatedAt(sysdate);
            parentNewRows.add(row);
        }
        logger.info("end create ParentNewRows");

        logger.info("start insert ParentNewRows");
        List<List<ParentNewRow>> chunk = CollectionUtils.chunk(parentNewRows, 100);
        logger.info("chunk.size()=" + chunk.size());
        for (List<ParentNewRow> item : chunk) {
            // logger.info("item.size()=" + item.size());
            parentNewMapper.insertMultiRow(item);
        }
        logger.info("end insert ParentNewRows");

        return parentRowsGroped;
    }
}