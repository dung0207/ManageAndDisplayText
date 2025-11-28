create database QuanLyBaiHat
GO
use QuanLyBaiHat
GO
ALTER DATABASE QuanLyBaiHat SET MULTI_USER WITH ROLLBACK IMMEDIATE;
GO
create table LoiBaiHat(
    id_loi_bai_hat int identity primary key,
    diep_khuc nvarchar(max) not null,
    trang_thai bit
);
create table BaiHat(
    id_bai_hat int identity primary key,
    ten_bai_hat nvarchar(100) not null,
    tac_gia nvarchar(50) ,
    so_trang int check(so_trang > 0),
    so_sach int check(so_sach > 0),
    id_loi_bai_hat int unique,
    foreign key (id_loi_bai_hat) references LoiBaiHat(id_loi_bai_hat)
);
create table LoiBaiHatChiTiet(
    id_loi_bai_hat_chi_tiet int identity primary key,
    id_loi_bai_hat int ,
	thu_tu int not null,
    noi_dung nvarchar(max) not null,
    foreign key (id_loi_bai_hat) references LoiBaiHat(id_loi_bai_hat)
);
select * from BaiHat
GO
CREATE     procedure sp_insert_loi_bai_hat
    @p_diep_khuc nvarchar(max),
    @p_trang_thai bit
as
begin
    if @p_diep_khuc is null
    begin
        raiserror('Diep khuc khong duoc de trong', 16, 1)
        return
    end
    insert into LoiBaiHat(diep_khuc, trang_thai)
    values(@p_diep_khuc, @p_trang_thai)
end
EXEC sp_insert_loi_bai_hat
     N'Trong tim con tràn dâng khôn vơi Bao no say muôn lời ân phúc Ôi linh thiêng một trời cao vút. Khi con đã gặp Ngài (khi gặp Ngài) Con như rơi vào (con như rơi vào) Đại dương mênh mông (đại dương mênh mông) Con như chìm ngập (con như chìm ngập) Vào trong thinh không. Không còn con và Ngài nữa, Con chẳng là gì Chúa ơi Và Ngài là tất cả trong con, Cho con được chìm sâu trong Ngài. (chìm sâu trong Ngài, chìm sâu trong Ngài)', 0
GO
ALTER procedure sp_insert_bai_hat
    @p_ten_bai_hat nvarchar(100),
    @p_tac_gia nvarchar(50),
    @p_so_trang int,
    @p_so_sach int,
    @p_id_loi_bai_hat int
as
begin
    if @p_ten_bai_hat is null
    begin
        raiserror('Ten bai hat khong duoc de trong', 16, 1)
        return
    end
    if @p_id_loi_bai_hat is null
    begin
        raiserror('ID loi bai hat khong duoc de trong', 16, 1)
        return
    end
    if not exists (select 1 from LoiBaiHat where id_loi_bai_hat = @p_id_loi_bai_hat)
    begin
        raiserror('ID loi bai hat khong ton tai', 16, 1)
        return
    end
    insert into BaiHat(ten_bai_hat, tac_gia, so_trang, so_sach, id_loi_bai_hat)
    values(@p_ten_bai_hat, @p_tac_gia, @p_so_trang, @p_so_sach, @p_id_loi_bai_hat)
end
EXEC sp_insert_bai_hat
     N'Chùa trong lòng con', N'Lm. Thái Nguyên', null, null, 1

GO
CREATE     procedure sp_insert_loi_bai_hat_chi_tiet
    @p_id_loi_bai_hat int,
    @p_thu_tu int,
    @p_noi_dung nvarchar(max)
as
begin
    if @p_noi_dung is null
    begin
        raiserror('Noi dung khong duoc de trong', 16, 1)
        return
    end
    if @p_thu_tu is null
    begin
        raiserror('Thu tu khong duoc de trong', 16, 1)
        return
    end
    if not exists (select 1 from LoiBaiHat where id_loi_bai_hat = @p_id_loi_bai_hat)
    begin   
        raiserror('ID loi bai hat khong ton tai', 16, 1)
        return
    end
    insert into LoiBaiHatChiTiet(id_loi_bai_hat, thu_tu, noi_dung)
    values(@p_id_loi_bai_hat, @p_thu_tu, @p_noi_dung)
end

SELECT id_loi_bai_hat_chi_tiet, 
       noi_dung,
       LEN(noi_dung) as length,
       CHARINDEX(CHAR(10), noi_dung) as has_newline
FROM LoiBaiHatChiTiet
WHERE id_loi_bai_hat = 1

EXEC sp_insert_loi_bai_hat_chi_tiet
     1, 1, N'Chúa trong lòng con trong thâm sâu của cõi tâm hồn, Chúa hiện diện sâu lắng trong con. Chúa trong lòng con Ngài ẩn thân trong chính thâm tâm, Ngài gần con hơn trái tim con, Ngài cận kề hơn chính thân con. Chúa trong lòng con xin cho con bước xuống lòng mình, Xin cho con yêu mến hết tình. Chúa trong lòng con xin cho con giây phút lặng thinh, Để được nhìn bóng dáng Thần Linh, Trong ân tình chan chứa niềm tin.'
EXEC sp_insert_loi_bai_hat_chi_tiet
     1, 2, N'Chúa trong lòng con xin cho con qui hướng về Ngài, Trong tâm tình trìu mến không ngơi. Chúa trong lòng con Ngài đợi con giây phút tương giao, Ngài chờ con tha thiết dâng trao, Tình của Ngài như sóng dâng cao. Chúa trong lòng con xin cho con tiếp rước mình Ngài, Xin cho con ôm ấp riêng Ngài. Chúa trong lòng con xin cho con say đắm chìm sâu, Hòa nhập vào sức sống Thần Linh, Đang tuôn trào chan chứa dường bao.'