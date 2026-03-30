package com.zljin.flashbuy.util;

import com.zljin.flashbuy.service.DistributeLockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
public class PollingTask {

    @Autowired
    private DistributeLockService lockService;


    @Scheduled(fixedDelay = 15000) //
    public void doPolling() {
        String lockName = "my_task_lock";
        String owner = lockService.tryLock(lockName); // 锁超时60秒，足够业务执行
        if (owner != null) {
            try {
                log.info("获得锁，执行业务...");
            } finally {
                lockService.unlock(lockName, owner);
            }
        } else {
            log.info("未获得锁，跳过本次执行");
        }
    }
}
