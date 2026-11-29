package com.attendance.repository;
import com.attendance.entity.DongWhitelist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DongWhitelistRepository extends JpaRepository<DongWhitelist, Long> {
    List<DongWhitelist> findByLopHocPhanId(Long lopId);
    boolean existsByLopHocPhanIdAndMaSoSinhVien(Long lopId, String mssv);
}
