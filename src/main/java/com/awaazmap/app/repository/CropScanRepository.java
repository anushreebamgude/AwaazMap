
package com.awaazmap.app.repository;

import com.awaazmap.app.model.CropScan;
import com.awaazmap.app.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CropScanRepository extends JpaRepository<CropScan, Long> {

    List<CropScan> findByUserOrderByScannedAtDesc(User user);

    @Modifying
    @Query("DELETE FROM CropScan c WHERE c.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}
