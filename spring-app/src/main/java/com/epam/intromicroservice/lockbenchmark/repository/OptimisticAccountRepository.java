package com.epam.intromicroservice.lockbenchmark.repository;

import com.epam.intromicroservice.lockbenchmark.domain.OptimisticAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptimisticAccountRepository extends JpaRepository<OptimisticAccount, Long> {
}

