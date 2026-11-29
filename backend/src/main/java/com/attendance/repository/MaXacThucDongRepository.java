package com.attendance.repository;
import com.attendance.entity.MaXacThucDong;
import com.attendance.enums.LoaiMa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional;
public interface MaXacThucDongRepository extends JpaRepository<MaXacThucDong, Long> {
    Optional<MaXacThucDong> findFirstByGiaTriAndLoaiMaOrderByThoiDiemTaoDesc(String giaTri, LoaiMa loaiMa);
    List<MaXacThucDong> findByPhienDiemDanhId(Long phienId);
}
