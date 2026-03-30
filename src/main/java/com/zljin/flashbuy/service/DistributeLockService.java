package com.zljin.flashbuy.service;

import com.zljin.flashbuy.domain.DistributedLock;
import com.zljin.flashbuy.repository.DistributedLockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DistributeLockService {

    private final DistributedLockRepository lockRepository;

    private static final int LOCK_TIMEOUT = 60;

    public DistributeLockService(DistributedLockRepository lockRepository) {
        this.lockRepository = lockRepository;
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public String tryLock(String lockName) {
        String owner = UUID.randomUUID().toString();
        LocalDateTime expireTime = LocalDateTime.now().plusSeconds(LOCK_TIMEOUT);
        DistributedLock lock = new DistributedLock();
        lock.setLockName(lockName);
        lock.setOwner(owner);
        lock.setExpireTime(expireTime);

        try {
            lockRepository.save(lock);
        } catch (Exception e) {
            DistributedLock existing = lockRepository.findByLockName(lockName).orElse(null);
            if (existing != null && existing.getExpireTime().isBefore(LocalDateTime.now())) {
                existing.setOwner(owner);
                existing.setExpireTime(expireTime);
                lockRepository.save(existing);
            }
        }
        return owner;
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void unlock(String lockName, String owner) {
        lockRepository.findByLockName(lockName).ifPresent(lock -> {
            if (lock.getOwner().equals(owner)) {
                lockRepository.delete(lock);
            }
        });
    }


}
