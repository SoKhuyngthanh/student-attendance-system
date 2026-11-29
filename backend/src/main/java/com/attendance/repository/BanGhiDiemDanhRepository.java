package com.attendance.repository;
import com.attendance.entity.BanGhiDiemDanh;
import com.attendance.enums.TrangThaiBanGhi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional;
public interface BanGhiDiemDanhRepository extends JpaRepository<BanGhiDiemDanh, Long> {
    List<BanGhiDiemDanh> findByPhienDiemDanhId(Long phienId);
    List<BanGhiDiemDanh> findByPhienDiemDanhIdAndTrangThai(Long phienId, TrangThaiBanGhi tt);
    List<BanGhiDiemDanh> findBySinhVienId(Long svId);
    boolean existsByPhienDiemDanhIdAndSinhVienId(Long phienId, Long svId);
    Optional<BanGhiDiemDanh> findByPhienDiemDanhIdAndSinhVienId(Long phienId, Long svId);
    List<BanGhiDiemDanh> findByDeviceFingerprint(String fp);
}
