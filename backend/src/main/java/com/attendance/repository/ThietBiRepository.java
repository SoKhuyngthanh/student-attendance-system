package com.attendance.repository;
import com.attendance.entity.ThietBi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional;
public interface ThietBiRepository extends JpaRepository<ThietBi, Long> {
    Optional<ThietBi> findByNguoiDungId(Long nguoiDungId);
    List<ThietBi> findByDeviceFingerprint(String fp);
    boolean existsByDeviceFingerprint(String fp);
}
