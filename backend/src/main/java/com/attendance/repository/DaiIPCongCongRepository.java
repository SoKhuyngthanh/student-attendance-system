package com.attendance.repository;
import com.attendance.entity.DaiIPCongCong;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DaiIPCongCongRepository extends JpaRepository<DaiIPCongCong, Long> {
    List<DaiIPCongCong> findByTruongMaTruong(String maTruong);
}
