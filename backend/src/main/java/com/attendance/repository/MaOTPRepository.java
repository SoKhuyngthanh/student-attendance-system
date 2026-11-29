package com.attendance.repository;
import com.attendance.entity.MaOTP;
import com.attendance.enums.MucDichOTP;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MaOTPRepository extends JpaRepository<MaOTP, Long> {
    List<MaOTP> findByNguoiDungIdAndMucDichAndDaSuDungFalseOrderByThoiDiemTaoDesc(Long nguoiDungId, MucDichOTP mucDich);
}
