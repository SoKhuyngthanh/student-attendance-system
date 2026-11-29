package com.attendance.repository;

import com.attendance.entity.LopHocPhan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LopHocPhanRepository extends JpaRepository<LopHocPhan, Long> {
    List<LopHocPhan> findByGiangVienId(Long giangVienId);
    List<LopHocPhan> findByMaTruong(String maTruong);
    Optional<LopHocPhan> findByMaQRTinh(String maQRTinh);
    long countByMaTruong(String maTruong);
}
