package com.attendance.repository;
import com.attendance.entity.PhienDiemDanh;
import com.attendance.enums.TrangThaiPhien;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional;
public interface PhienDiemDanhRepository extends JpaRepository<PhienDiemDanh, Long> {
    Optional<PhienDiemDanh> findByMaPhien(String maPhien);
    List<PhienDiemDanh> findByLopHocPhanId(Long lopId);
    List<PhienDiemDanh> findByLopHocPhanIdAndTrangThai(Long lopId, TrangThaiPhien tt);
    List<PhienDiemDanh> findByTrangThai(TrangThaiPhien tt);
}
