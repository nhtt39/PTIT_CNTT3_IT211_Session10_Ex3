package btvn.it211_ss10_ex3.repository;

import btvn.it211_ss10_ex3.entity.WarehouseKeeper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WarehouseKeeperRepository extends JpaRepository<WarehouseKeeper, Long> {}