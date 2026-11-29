package com.attendance.repository;
import com.attendance.entity.BanGhiDanh;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional;
public interface BanGhiDanhRepository extends JpaRepository<BanGhiDanh, Long> {
    Optional<BanGhiDanh> findBySinhVienIdAndLopHocPhanId(Long svId, Long lopId);
    boolean existsBySinhVienIdAndLopHocPhanId(Long svId, Long lopId);
    List<BanGhiDanh> findByLopHocPhanId(Long lopId);
    List<BanGhiDanh> findBySinhVienId(Long svId);
}
