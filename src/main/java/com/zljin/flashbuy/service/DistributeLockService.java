package com.zljin.flashbuy.service;

import com.zljin.flashbuy.domain.DistributedLock;
import com.zljin.flashbuy.repository.DistributedLockRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class DistributeLockService {

    //添加防重入机制
    private final ThreadLocal<Map<String, String>> threadLocks = ThreadLocal.withInitial(HashMap::new);

    private final DistributedLockRepository lockRepository;

    private static final int LOCK_TIMEOUT = 60;

    public DistributeLockService(DistributedLockRepository lockRepository) {
        this.lockRepository = lockRepository;
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public String tryLock(String lockName) {

        // 检查当前线程是否已持有该锁
        Map<String, String> locks = threadLocks.get();
        if (locks.containsKey(lockName)) {
            return locks.get(lockName); // 直接返回已持有的锁
        }

        String owner = UUID.randomUUID().toString();
        LocalDateTime expireTime = LocalDateTime.now().plusSeconds(LOCK_TIMEOUT);

        try {
            DistributedLock lock = new DistributedLock();
            lock.setLockName(lockName);
            lock.setOwner(owner);
            lock.setExpireTime(expireTime);
            lockRepository.save(lock);

            // 获取锁成功后记录
            locks.put(lockName, owner);
            return owner; //成功获取锁
        } catch (DataIntegrityViolationException e) {
            //只处理唯一约束异常
            DistributedLock existing = lockRepository.findByLockName(lockName).orElse(null);
            if (existing != null && existing.getExpireTime().isBefore(LocalDateTime.now())) {
                existing.setOwner(owner);
                existing.setExpireTime(expireTime);
                lockRepository.save(existing);
                // 获取锁成功后记录
                locks.put(lockName, owner);
                return owner;
            }
            return null; // 锁被占用且未过期
        }
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void unlock(String lockName, String owner) {
        Map<String, String> locks = threadLocks.get();
        if (locks.containsKey(lockName) && locks.get(lockName).equals(owner)) {
            // 原有释放锁逻辑...
            lockRepository.findByLockName(lockName).ifPresent(lock -> {
                if (lock.getOwner().equals(owner)) {
                    lockRepository.delete(lock);
                }
            });
            // 从线程本地存储中移除
            locks.remove(lockName);
        }
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public boolean renewLock(String lockName, String owner) {
        Map<String, String> locks = threadLocks.get();
        if (locks.containsKey(lockName) && locks.get(lockName).equals(owner)) {
            DistributedLock lock = lockRepository.findByLockName(lockName).orElse(null);
            if (lock != null && lock.getOwner().equals(owner)) {
                lock.setExpireTime(LocalDateTime.now().plusSeconds(LOCK_TIMEOUT));
                lockRepository.save(lock);
                return true;
            }
        }
        return false;
    }


}
