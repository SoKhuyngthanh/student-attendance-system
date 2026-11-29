#Requires -Version 5.1
<#
  Kịch bản dựng dữ liệu demo cho Hệ thống Điểm danh Sinh viên.
  Chạy khi backend đang ở http://127.0.0.1:8080 và MySQL đang chạy.
  Có thể chạy lại nhiều lần (idempotent cho hầu hết bước).
#>
param(
    [string]$BaseUrl = 'http://127.0.0.1:8080',
    [string]$MaTruong = 'UED',
    [string]$AdminMatKhau = 'Admin@123',
    [string]$GvEmail = 'gv.demo@ued.udn.vn',
    [string]$GvMatKhau = 'Demo@123',
    [string]$MaLop = 'IT101_N1',
    [double]$CenterLat = 16.054407,
    [double]$CenterLng = 108.202167
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Web

$script:Results = New-Object System.Collections.ArrayList

function Invoke-Api {
    param([string]$Method, [string]$Path, $Body = $null, [string]$Token = $null, [string]$Form = '')

    $headers = @{}
    if ($Token) { $headers['Authorization'] = "Bearer $Token" }

    $reqArgs = @{
        Uri             = "$BaseUrl$Path"
        Method          = $Method
        UseBasicParsing = $true
        Headers         = $headers
        TimeoutSec      = 40
    }

    if (-not [string]::IsNullOrEmpty($Form)) {
        $reqArgs['ContentType'] = 'application/x-www-form-urlencoded; charset=utf-8'
        $reqArgs['Body'] = [System.Text.Encoding]::UTF8.GetBytes($Form)
    } elseif ($null -ne $Body) {
        $json = if ($Body -is [string]) { $Body } else { $Body | ConvertTo-Json -Depth 12 -Compress }
        $reqArgs['ContentType'] = 'application/json; charset=utf-8'
        $reqArgs['Body'] = [System.Text.Encoding]::UTF8.GetBytes($json)
    }

    $resp = Invoke-WebRequest @reqArgs
    $text = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
    return ($text | ConvertFrom-Json)
}

function Encode-Form {
    param([hashtable]$Fields)
    ($Fields.GetEnumerator() | ForEach-Object {
        "{0}={1}" -f [System.Web.HttpUtility]::UrlEncode($_.Key), [System.Web.HttpUtility]::UrlEncode([string]$_.Value)
    }) -join '&'
}

function Add-Result {
    param([string]$Buoc, [string]$KetQua, [string]$GhiChu = '')
    [void]$script:Results.Add([pscustomobject]@{ Buoc = $Buoc; KetQua = $KetQua; GhiChu = $GhiChu })
    Write-Host ("  [{0}] {1} {2}" -f $KetQua, $Buoc, $GhiChu)
}

Write-Host "== 0. Kiem tra server ==" -ForegroundColor Cyan
$health = Invoke-Api -Method GET -Path '/api/auth/truong'
if (-not $health.success) { throw "Backend chua san sang tai $BaseUrl" }
Add-Result 'Ket noi backend' 'OK'

Write-Host "== 1. QTHT cap lai link kich hoat + kich hoat admin truong ==" -ForegroundColor Cyan
$sys = Invoke-Api -Method POST -Path '/api/auth/login' -Body @{ vaiTro = 'QUAN_TRI_HE_THONG'; maTruong = $null; tenDangNhap = 'sysadmin'; matKhau = 'admin123' }
if (-not $sys.success) { throw "Dang nhap sysadmin that bai: $($sys.message)" }
$sysToken = $sys.data.token
Add-Result 'Dang nhap sysadmin' 'OK'

$reissue = Invoke-Api -Method POST -Path "/api/admin/cap-lai-quan-tri/$MaTruong" -Body @{} -Token $sysToken
if (-not $reissue.success) { throw "Cap lai lien ket that bai: $($reissue.message)" }
Add-Result 'Cap lai lien ket kich hoat' 'OK' $reissue.data.activationToken

$activate = Invoke-Api -Method POST -Path '/api/auth/activate-admin' -Body @{ token = $reissue.data.activationToken; newPassword = $AdminMatKhau }
if (-not $activate.success) { throw "Kich hoat admin that bai: $($activate.message)" }
Add-Result "Kich hoat admin $MaTruong" 'OK' "admin/$AdminMatKhau"

$admin = Invoke-Api -Method POST -Path '/api/auth/login' -Body @{ vaiTro = 'QUAN_TRI_VIEN'; maTruong = $MaTruong; tenDangNhap = 'admin'; matKhau = $AdminMatKhau }
if (-not $admin.success) { throw "Dang nhap admin truong that bai: $($admin.message)" }
$adminToken = $admin.data.token
Add-Result "Dang nhap admin $MaTruong" 'OK'

Write-Host "== 2. Cap tai khoan sinh vien hang loat ==" -ForegroundColor Cyan
$students = @(
    @{ mssv = '102210001'; hoTen = 'Nguyen Van An';  email = 'an.102210001@ued.udn.vn' },
    @{ mssv = '102210002'; hoTen = 'Tran Thi Binh';  email = 'binh.102210002@ued.udn.vn' },
    @{ mssv = '102210003'; hoTen = 'Le Hoang Cuong'; email = 'cuong.102210003@ued.udn.vn' },
    @{ mssv = '102210004'; hoTen = 'Pham My Duyen';  email = 'duyen.102210004@ued.udn.vn' },
    @{ mssv = '102210005'; hoTen = 'Hoang Van Em';   email = 'em.102210005@ued.udn.vn' }
)
$batch = Invoke-Api -Method POST -Path "/api/admin/cap-tai-khoan-json/$MaTruong" -Body $students -Token $adminToken
if (-not $batch.success) { throw "Cap tai khoan that bai: $($batch.message)" }
Add-Result 'Cap tai khoan SV' 'OK' ("tao moi {0}, bo qua {1}/{2}" -f $batch.data.thanhCong, $batch.data.boQua, $batch.data.tongCong)

Write-Host "== 3. Dang ky + kich hoat OTP giang vien ==" -ForegroundColor Cyan
$gvToken = $null
$gvLogin = Invoke-Api -Method POST -Path '/api/auth/login' -Body @{ vaiTro = 'GIANG_VIEN'; maTruong = $null; tenDangNhap = $GvEmail; matKhau = $GvMatKhau }
if ($gvLogin.success) {
    $gvToken = $gvLogin.data.token
    Add-Result 'Dang nhap giang vien (da co)' 'OK'
} else {
    $reg = Invoke-Api -Method POST -Path '/api/auth/register' -Body @{
        hoTen = 'Nguyen Anh Nhat Huy'; email = $GvEmail; matKhau = $GvMatKhau; gioiTinh = 'Nam'; ngaySinh = '1985-05-20'
    }
    if (-not $reg.success) { throw "Dang ky giang vien that bai: $($reg.message)" }
    $otp = ([regex]::Match($reg.message, 'OTP:\s*(\d{6})')).Groups[1].Value
    Add-Result 'Dang ky giang vien' 'OK' "OTP=$otp (tra ve trong API, khong gui mail that)"

    $verify = Invoke-Api -Method POST -Path '/api/auth/verify-otp' -Body @{ email = $GvEmail; otp = $otp }
    if (-not $verify.success) { throw "Xac thuc OTP that bai: $($verify.message)" }
    Add-Result 'Kich hoat OTP' 'OK'

    $gvLogin = Invoke-Api -Method POST -Path '/api/auth/login' -Body @{ vaiTro = 'GIANG_VIEN'; maTruong = $null; tenDangNhap = $GvEmail; matKhau = $GvMatKhau }
    if (-not $gvLogin.success) { throw "Dang nhap giang vien that bai: $($gvLogin.message)" }
    $gvToken = $gvLogin.data.token
    Add-Result 'Dang nhap giang vien' 'OK'
}

Write-Host "== 4. Tao lop hoc phan + whitelist ==" -ForegroundColor Cyan
$classes = Invoke-Api -Method GET -Path '/api/lop/danh-sach' -Token $gvToken
$lop = $classes.data | Where-Object { $_.maLop -eq $MaLop } | Select-Object -First 1
if (-not $lop) {
    $form = Encode-Form @{
        tenLop = 'Cong nghe Phan mem'; maLop = $MaLop; maTruong = $MaTruong
        hocKy = 'HK1'; nienKhoa = '2026-2027'
        mssvText = (($students | ForEach-Object { $_.mssv }) -join ',')
    }
    $created = Invoke-Api -Method POST -Path '/api/lop/tao' -Form $form -Token $gvToken
    if (-not $created.success) { throw "Tao lop that bai: $($created.message)" }
    $lop = $created.data.lop
    Add-Result 'Tao lop hoc phan' 'OK' "$($lop.maLop) - $($lop.tenLop)"
} else {
    Add-Result 'Tao lop hoc phan' 'SKIP' "Da ton tai lop $MaLop (id=$($lop.id))"
}

Write-Host "== 5. Sinh vien quet QR tinh vao lop ==" -ForegroundColor Cyan
$detail = Invoke-Api -Method GET -Path "/api/lop/$($lop.id)" -Token $gvToken
$qrTinh = $detail.data.lop.maQRTinh
$svTokens = @{}
foreach ($sv in $students) {
    $login = Invoke-Api -Method POST -Path '/api/auth/login' -Body @{ vaiTro = 'SINH_VIEN'; maTruong = $MaTruong; tenDangNhap = $sv.mssv; matKhau = '123456' }
    if (-not $login.success) { throw "Dang nhap SV $($sv.mssv) that bai: $($login.message)" }
    $svTokens[$sv.mssv] = $login.data.token
    $join = Invoke-Api -Method POST -Path '/api/lop/truy-cap-qr' -Body @{ maQRTinh = $qrTinh } -Token $login.data.token
    if (-not $join.success) { throw "SV $($sv.mssv) vao lop that bai: $($join.message)" }
}
Add-Result 'SV quet QR tinh vao lop' 'OK' ("{0}/{0} sinh vien" -f $students.Count)

Write-Host "== 6. Mo phien diem danh ==" -ForegroundColor Cyan
$session = Invoke-Api -Method POST -Path "/api/phien/mo/$($lop.id)" -Token $gvToken -Body @{
    thoiGianDemNguoc = 900
    tamDiemViDo      = $CenterLat
    tamDiemKinhDo    = $CenterLng
    nguonTamDiem     = 'BAN_DO_SO'
    banKinh          = 50
    nguongSaiSo      = 30
}
if (-not $session.success) { throw "Mo phien that bai: $($session.message)" }
$phien = $session.data.phien
$pin = $session.data.codes.pin
$qrDong = $session.data.codes.qrCode
Add-Result 'Mo phien' 'OK' "phien=$($phien.maPhien) pin=$pin"

Write-Host "== 7. Sinh vien diem danh (4 kich ban) ==" -ForegroundColor Cyan
function Check-In {
    param($Mssv, [hashtable]$Payload, [string]$Nhan)
    $r = Invoke-Api -Method POST -Path '/api/phien/diem-danh' -Body $Payload -Token $svTokens[$Mssv]
    if (-not $r.success) { Add-Result $Nhan 'FAIL' $r.message; return }
    $kq = if ($r.data.ketQua) { $r.data.ketQua } else { '(khong co ket qua)' }
    Add-Result $Nhan $kq ($r.data.canhBao + $r.data.lyDo)
}

$basePayload = @{
    loaiMa            = 'PIN'
    maXacThuc         = $pin
    deviceFingerprint = 'DEMO-DEV-A'
    saiSoDinhVi       = 15
    diaChiIP          = '127.0.0.1'
    tuChoiViTri       = $false
    matGPS            = $false
}

function New-CheckInBody {
    param([hashtable]$Overrides = @{})
    $body = @{}
    foreach ($k in $basePayload.Keys) { $body[$k] = $basePayload[$k] }
    foreach ($k in $Overrides.Keys) { $body[$k] = $Overrides[$k] }
    return $body
}

Check-In '102210001' (New-CheckInBody @{ viDo = $CenterLat + 0.00010; kinhDo = $CenterLng + 0.00010 }) 'SV1 PIN + trong ban kinh'
Check-In '102210002' (New-CheckInBody @{
    loaiMa            = 'QR_CODE'
    maXacThuc         = $qrDong
    deviceFingerprint = 'DEMO-DEV-B'
    viDo              = $CenterLat - 0.00012
    kinhDo            = $CenterLng + 0.00008
    saiSoDinhVi       = 12
}) 'SV2 QR dong + thiet bi khac'
Check-In '102210003' (New-CheckInBody @{ deviceFingerprint = 'DEMO-DEV-C'; viDo = $CenterLat + 0.00120; kinhDo = $CenterLng }) 'SV3 GPS lech ~130m (cho doi chieu)'
Check-In '102210004' (New-CheckInBody @{
    deviceFingerprint = 'DEMO-DEV-D'
    saiSoDinhVi       = $null
    matGPS            = $true
    viDo              = $null
    kinhDo            = $null
}) 'SV4 mat GPS (cho duyet)'
Check-In '102210005' (New-CheckInBody @{ deviceFingerprint = 'DEMO-DEV-A'; viDo = $CenterLat; kinhDo = $CenterLng }) 'SV5 trung thiet bi voi SV1 (gian lan)'

Write-Host "== 8. Dong phien + duyet + chot ==" -ForegroundColor Cyan
$close = Invoke-Api -Method POST -Path "/api/phien/dong/$($phien.id)" -Body @{} -Token $gvToken
if (-not $close.success) { throw "Dong phien that bai: $($close.message)" }
Add-Result 'Dong phien' 'OK'

$review = Invoke-Api -Method GET -Path "/api/phien/$($phien.id)/danh-sach-xu-ly" -Token $gvToken
foreach ($r in $review.data.choDuyet) {
    $approve = if ($r.loaiCanhBao -eq 'Mất GPS') { $true } else { $false }
    $res = Invoke-Api -Method POST -Path '/api/phien/duyet' -Body @{ banGhiId = $r.id; pheDuyet = $approve } -Token $gvToken
    $nhan = if ($approve) { 'Phe duyet' } else { 'Tu choi' }
    Add-Result ("Duyet ban ghi {0} ({1})" -f $r.sinhVien.maSoSinhVien, $r.loaiCanhBao) $nhan $res.message
}
$missing = $review.data.chuaCoBanGhi
if ($missing.Count -gt 0) { Add-Result 'Whitelist chua co ban ghi' 'INFO' ($missing | ForEach-Object { $_.mssv }) -join ',' }

$final = Invoke-Api -Method POST -Path "/api/phien/chot/$($phien.id)" -Body @{} -Token $gvToken
if (-not $final.success) { throw "Chot ket qua that bai: $($final.message)" }
Add-Result 'Chot ket qua' 'OK' ("co mat {0}, vang {1}" -f $final.data.coMat, $final.data.vangMat)

Write-Host "== 9. Xuat bao cao Excel ==" -ForegroundColor Cyan
$exportForm = Encode-Form @{
    tenMau = 'Mau diem danh chuan'; dongBatDauDuLieu = '2'; cotMSSV = 'A'; cotDiemDanhDauTien = 'C'; kyHieuCoMat = 'X'
}
$outDir = Join-Path (Split-Path $PSScriptRoot -Parent) 'demo-reports'
New-Item -ItemType Directory -Force -Path $outDir | Out-Null
$outFile = Join-Path $outDir ("BaoCaoDiemDanh_{0}.xlsx" -f $lop.id)
$resp = Invoke-WebRequest -Uri "$BaseUrl/api/lop/$($lop.id)/xuat-bao-cao" -Method POST -UseBasicParsing `
    -Headers @{ Authorization = "Bearer $gvToken" } -ContentType 'application/x-www-form-urlencoded; charset=utf-8' `
    -Body ([System.Text.Encoding]::UTF8.GetBytes($exportForm)) -TimeoutSec 60
[System.IO.File]::WriteAllBytes($outFile, $resp.RawContentStream.ToArray())
Add-Result 'Xuat bao cao' 'OK' $outFile

Write-Host "== 10. Bang tong hop ==" -ForegroundColor Cyan
$summary = Invoke-Api -Method GET -Path "/api/phien/$($phien.id)/ket-qua" -Token $gvToken
$summary.data | Select-Object @{n='MSSV';e={$_.sinhVien.maSoSinhVien}}, @{n='TrangThai';e={$_.trangThai}}, @{n='CanhBao';e={$_.loaiCanhBao}}, @{n='DauHieu';e={$_.dauHieu}} | Format-Table -AutoSize

Write-Host ""
Write-Host "Tai khoan demo:" -ForegroundColor Green
Write-Host "  QT he thong : sysadmin / admin123"
Write-Host "  Admin $MaTruong   : admin / $AdminMatKhau"
Write-Host "  Giang vien  : $GvEmail / $GvMatKhau"
Write-Host "  Sinh vien   : 102210001..102210005 / 123456 (truong $MaTruong)"
Write-Host "  Lop         : $($lop.maLop) | Phien: $($phien.maPhien) | Bao cao: $outFile"
Write-Host ""
$script:Results | Format-Table -AutoSize
