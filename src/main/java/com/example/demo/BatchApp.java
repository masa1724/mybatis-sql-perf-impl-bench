package com.example.demo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.RequiredArgsConstructor;

@SpringBootApplication
@RequiredArgsConstructor
public class BatchApp implements ApplicationRunner {
    private final CounterService service;

    Logger logger = LoggerFactory.getLogger(BatchApp.class);

    public static void main(String[] args) {
        SpringApplication.run(BatchApp.class, args);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // 起動パラメータを取得
        logger.info("#=== Command line args ==============");
        String[] argsList = args.getSourceArgs();
        for (int i = 0; i < argsList.length; i++) {
            System.out.printf("%s:%s\n", i, argsList[i]);
        }
        logger.info("#====================================");
        String mode = args.getOptionValues("mode").get(0);
        String output = args.getOptionValues("output") != null ? args.getOptionValues("output").get(0) : "";

        // 出力ファイルが既に存在した場合、削除
        Path out = null;
        if (mode.toLowerCase().contains("insert_bulk")) {
            out = Path.of(output);
            Files.createDirectories(out.getParent() == null ? Path.of(".") : out.getParent());
            if (Files.exists(out)) {
                Files.delete(out);
            }
        }

        // モードに応じた処理を実行
        LocalDateTime start = LocalDateTime.now();
        logger.info("start {}.", mode);

        if ("agg_kobetsu__insert_bulk".equalsIgnoreCase(mode)) {
            service.agg_kobetsu__insert_bulk(out);
        } else if ("agg_all__insert_bulk".equalsIgnoreCase(mode)) {
            service.agg_all__insert_bulk(out);
        } else if ("agg_all__insert_multi_row".equalsIgnoreCase(mode)) {
            service.agg_all__insert_multi_row();
        } else if ("agg_all__insert_single_row".equalsIgnoreCase(mode)) {
            service.agg_all__insert_single_row();
        } else if ("agg_all__insert_single_row_batch".equalsIgnoreCase(mode)) {
            service.agg_all__insert_single_row_batch();
        } else {
            service.agg_all__insert_direct();
        }

        LocalDateTime end = LocalDateTime.now();
        logger.info("end {}. total time={}s", mode, start.until(end, ChronoUnit.SECONDS));
    }
}