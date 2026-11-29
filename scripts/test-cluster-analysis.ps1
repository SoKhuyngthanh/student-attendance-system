<#
  Kiem thu nhanh nhanh "phan tich tuong quan Trung vi & MAD" (4 nhanh) bang API.
  Mo phien tai tam diem C, cho 3 sinh vien check-in lech ~130m (ngoai ban kinh 50m),
  dong phien => he thong phai gom cum va dich tam diem (nguon BAN_DO_SO).
#>
$ErrorActionPreference = 'Stop'
$Base = 'http://127.0.0.1:8080'

function Api($method, $path, $body, $token) {
    $a = @{ Uri = "$Base$path"; Method = $method; UseBasicParsing = $true; Headers = @{}; TimeoutSec = 30 }
    if ($token) { $a.Headers['Authorization'] = "Bearer $token" }
    if ($null -ne $body) {
        $a['ContentType'] = 'application/json; charset=utf-8'
        $a['Body'] = [System.Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Compress))
    }
    $r = Invoke-WebRequest @a
    return ([System.Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray()) | ConvertFrom-Json)
}

function Login($vaiTro, $maTruong, $u, $p) {
    $b = @{ vaiTro = $vaiTro; maTruong = $maTruong; tenDangNhap = $u; matKhau = $p } | ConvertTo-Json -Compress
    $r = Invoke-WebRequest -Uri "$Base/api/auth/login" -Method POST -ContentType 'application/json; charset=utf-8' `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($b)) -UseBasicParsing
    return ([System.Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray()) | ConvertFrom-Json)
}

$gv = Login 'GIANG_VIEN' $null 'gv.demo@ued.udn.vn' 'Demo@123'
$gvToken = $gv.data.token
$lop = (Api GET '/api/lop/danh-sach' $null $gvToken).data | Where-Object { $_.maLop -eq 'IT101_N1' } | Select-Object -First 1

$centerLat = 16.054407
$centerLng = 108.202167
$offLat = $centerLat + 0.00120      # ~133 m ve phia Bac
$offLng = $centerLng

$s = Api POST "/api/phien/mo/$($lop.id)" @{
    thoiGianDemNguoc = 600; tamDiemViDo = $centerLat; tamDiemKinhDo = $centerLng
    nguonTamDiem = 'BAN_DO_SO'; banKinh = 50; nguongSaiSo = 30
} $gvToken
$phienId = $s.data.phien.id
$pin = $s.data.codes.pin
Write-Host "Mo phien $($s.data.phien.maPhien) - PIN $pin - tam diem $centerLat,$centerLng - ban kinh 50m"

$deviceMap = @{
    '102210002' = 'DEMO-DEV-B'
    '102210003' = 'DEMO-DEV-C'
    '102210004' = 'DEMO-DEV-D'
}

foreach ($mssv in $deviceMap.Keys) {
    $sv = Login 'SINH_VIEN' 'UED' $mssv '123456'
    $res = Api POST '/api/phien/diem-danh' @{
        loaiMa = 'PIN'; maXacThuc = $pin; deviceFingerprint = $deviceMap[$mssv]
        viDo = $offLat; kinhDo = $offLng; saiSoDinhVi = 10; diaChiIP = '127.0.0.1'
        tuChoiViTri = $false; matGPS = $false
    } $sv.data.token
    Write-Host ("  {0}: {1} {2}" -f $mssv, $res.data.ketQua, $res.data.lyDo)
}

$closed = Api POST "/api/phien/dong/$phienId" @{} $gvToken
Write-Host "Dong phien -> so ban ghi cho duyet: $($closed.data.choDuyet.Count), chua co ban ghi: $($closed.data.chuaCoBanGhi.Count)"

$detail = Api GET "/api/phien/$phienId" $null $gvToken
Write-Host ("Tam diem sau doi soat: {0},{1}" -f $detail.data.tamDiemViDo, $detail.data.tamDiemKinhDo)

$final = Api POST "/api/phien/chot/$phienId" @{} $gvToken
Write-Host ("Chot: co mat {0}, vang {1}" -f $final.data.coMat, $final.data.vangMat)

$rows = (Api GET "/api/phien/$phienId/ket-qua" $null $gvToken).data
$rows | Select-Object @{n='MSSV';e={$_.sinhVien.maSoSinhVien}}, @{n='TrangThai';e={$_.trangThai}}, @{n='DauHieu';e={$_.dauHieu}} | Format-Table -AutoSize
Write-Host "Phien kiem thu: id=$phienId"
