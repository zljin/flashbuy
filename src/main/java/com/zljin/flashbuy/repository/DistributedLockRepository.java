package com.zljin.flashbuy.repository;

import com.zljin.flashbuy.domain.DistributedLock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DistributedLockRepository extends JpaRepository<DistributedLock, Integer> {

    Optional<DistributedLock> findByLockName(String lockName);

}
