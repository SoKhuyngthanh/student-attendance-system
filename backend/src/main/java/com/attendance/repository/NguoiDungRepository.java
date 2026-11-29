package com.attendance.repository;

import com.attendance.entity.NguoiDung;
import com.attendance.enums.VaiTro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {
    Optional<NguoiDung> findByTenDangNhapAndMaTruong(String tenDangNhap, String maTruong);
    Optional<NguoiDung> findByEmailAndVaiTro(String email, VaiTro vaiTro);
    boolean existsByEmailAndVaiTro(String email, VaiTro vaiTro);
    Optional<NguoiDung> findByMaSoSinhVienAndMaTruong(String mssv, String maTruong);
    List<NguoiDung> findByVaiTroAndMaTruong(VaiTro vaiTro, String maTruong);
    List<NguoiDung> findByMaTruong(String maTruong);
    boolean existsByMaSoSinhVienAndMaTruong(String mssv, String maTruong);
    long countByVaiTroAndMaTruong(VaiTro vaiTro, String maTruong);
    long countByVaiTroAndMaTruongAndCoDungMatKhauMacDinhTrue(VaiTro vaiTro, String maTruong);

    @Query("SELECT n FROM NguoiDung n WHERE n.maTruong = :maTruong AND (LOWER(n.tenDangNhap) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(n.hoTen) LIKE LOWER(CONCAT('%', :kw, '%')) OR LOWER(n.email) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(n.maSoSinhVien) LIKE LOWER(CONCAT('%', :kw, '%')))")
    List<NguoiDung> searchByKeyword(@Param("maTruong") String maTruong, @Param("kw") String kw);
}
