package com.attendance.repository;
import com.attendance.entity.LanNapDanhSach;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LanNapDanhSachRepository extends JpaRepository<LanNapDanhSach, Long> {
    List<LanNapDanhSach> findByMaTruongOrderByThoiDiemNapDesc(String maTruong);
}
