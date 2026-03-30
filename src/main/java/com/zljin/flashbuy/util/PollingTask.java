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


    //fixedDelay 应大于或等于单次任务的最大执行时间，应小于锁的过期时间
    //- 高频任务 ：如实时监控、数据同步等， fixedDelay 可设置为 5-10 秒
    //- 低频任务 ：如数据清理、报表生成等， fixedDelay 可设置为分钟级或小时级
    @Scheduled(fixedDelay = 15000) // 15秒执行一次
    public void doPolling() {
        String lockName = "my_task_lock";
        String owner = lockService.tryLock(lockName); // 锁超时60秒，足够业务执行
        if (owner != null) {
            long startTime = System.currentTimeMillis();
            try {
                log.info("获得锁，执行业务...");
                // 模拟业务逻辑执行
                // 如果业务逻辑执行时间较长，考虑使用续期机制
                // 例如：每10秒续期一次
                // for (int i = 0; i < 5; i++) {
                //     Thread.sleep(10000);
                //     lockService.renewLock(lockName, owner);
                //     log.info("锁续期成功");
                // }
                // 实际业务逻辑
                Thread.sleep(2000); // 模拟业务执行时间
                log.info("业务执行完成");
            } catch (Exception e) {
                log.error("业务执行失败", e);
            } finally {
                lockService.unlock(lockName, owner);
                log.info("释放锁，业务执行耗时: {}ms", System.currentTimeMillis() - startTime);
            }
        } else {
            log.info("未获得锁，跳过本次执行");
        }
    }
}
