package com.attendance.repository;
import com.attendance.entity.BaoCaoXuat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BaoCaoXuatRepository extends JpaRepository<BaoCaoXuat, Long> {
    List<BaoCaoXuat> findByLopHocPhanId(Long lopId);
}
