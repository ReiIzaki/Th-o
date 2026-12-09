package com.example.data

import com.example.model.BodyType
import com.example.model.BrandSuggestion
import com.example.model.GarmentItem
import com.example.model.GarmentPattern
import com.example.model.GarmentSilhouette
import com.example.model.GarmentSlot
import com.example.model.OutfitLook
import com.example.model.StyleCategory

object FashionCatalog {

    val items: List<GarmentItem> = listOf(
        // ==================== TOPS ====================
        GarmentItem(
            id = "top_tee_ivory",
            name = "Áo Thun Compact Cotton Trắng Kem",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.CREW_TEE,
            primaryColorHex = 0xFFF4EFE6,
            secondaryColorHex = 0xFFE2D9CB,
            colorName = "Trắng Kem",
            pattern = GarmentPattern.SOLID,
            priceVnd = 189_000,
            material = "Cotton Compact 240gsm chống bai dão",
            fitNote = "Phom Regular-fit gọn vai, cổ bo dệt dày 2cm",
            stylingTip = "Màu trắng kem dịu mắt hơn trắng tinh, làm lớp nền hoàn hảo dưới blazer hoặc mặc riêng với quần jean.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate", "179.000đ – 249.000đ", "Tiết kiệm", "Cotton Compact mềm mịn, giữ phom cổ áo tốt sau nhiều lần giặt.", "Mua tại website Coolmate / Shopee Mall"),
                BrandSuggestion("Uniqlo U", "299.000đ – 399.000đ", "Chuẩn chất lượng", "Dòng Airism / Crew Neck đứng phom, độ dày vừa phải không lộ da.", "Cửa hàng Uniqlo tại TTTM"),
                BrandSuggestion("Routine", "290.000đ – 380.000đ", "Chuẩn chất lượng", "Nhiều bảng màu trung tính dễ phối, cắt may hợp vóc dáng người Việt.", "Hệ thống Routine toàn quốc")
            ),
            alternativeIds = listOf("top_tee_charcoal", "top_tee_stripe", "top_polo_knit", "top_oxford_white")
        ),
        GarmentItem(
            id = "top_tee_charcoal",
            name = "Áo Thun Heavyweight Đen Than",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.CREW_TEE,
            primaryColorHex = 0xFF262423,
            secondaryColorHex = 0xFF3E3A37,
            colorName = "Đen Than",
            pattern = GarmentPattern.SOLID,
            priceVnd = 199_000,
            material = "100% Cotton Heavyweight 260gsm",
            fitNote = "Phom hơi rộng vai (Boxy nhẹ) tạo cảm giác trẻ trung",
            stylingTip = "Tông đen than tạo hiệu ứng thon gọn phần thân trên và làm nổi bật phụ kiện kim loại hoặc túi sáng màu.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate", "189.000đ – 259.000đ", "Tiết kiệm", "Vải dày dặn, chống nhăn tốt và thấm hút mồ hôi.", "Shopee Mall / Website"),
                BrandSuggestion("Levents", "320.000đ – 390.000đ", "Streetwear", "Phom dáng streetwear chuẩn, chất vải Lì đứng dáng.", "Flagship & Mall chính hãng"),
                BrandSuggestion("COS", "890.000đ – 1.200.000đ", "Cao cấp", "Chất cotton dệt mật độ cao, bề mặt mượt sang trọng.", "COS Vincom Đồng Khởi / Online")
            ),
            alternativeIds = listOf("top_tee_ivory", "top_hoodie_olive", "top_polo_knit", "top_knit_cream")
        ),
        GarmentItem(
            id = "top_tee_stripe",
            name = "Áo Thun Kẻ Ngang Breton",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.CREW_TEE,
            primaryColorHex = 0xFFF2EDE4,
            secondaryColorHex = 0xFF223348,
            colorName = "Kem Kẻ Navy",
            pattern = GarmentPattern.BRETON_STRIPE,
            priceVnd = 249_000,
            material = "Cotton Jersey dệt sợi chải kỹ",
            fitNote = "Phom vừa vặn, đường kẻ ngang tinh tế phong cách Pháp",
            stylingTip = "Họa tiết kẻ Breton giúp tổng thể có điểm nhấn ngay cả khi bạn phối cùng quần trơn đơn giản.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Canifa", "229.000đ – 299.000đ", "Tiết kiệm", "Sợi cotton mềm thoáng, họa tiết kẻ dệt bền màu.", "Canifa Mall / Cửa hàng"),
                BrandSuggestion("Uniqlo", "349.000đ – 449.000đ", "Chuẩn chất lượng", "Phom Relaxed Boat Neck rất tôn xương quai xanh.", "Uniqlo Store / App"),
                BrandSuggestion("Zara", "599.000đ – 799.000đ", "Cao cấp", "Cập nhật nhanh phom dáng Parisian Chic thời thượng.", "Zara Vincom / Zara App")
            ),
            alternativeIds = listOf("top_tee_ivory", "top_crop_blouse", "top_oxford_white", "top_knit_cream")
        ),
        GarmentItem(
            id = "top_polo_knit",
            name = "Áo Polo Dệt Kim Cổ Mở Nâu Cà Phê",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.POLO,
            primaryColorHex = 0xFF5A4234,
            secondaryColorHex = 0xFFD9C7B2,
            colorName = "Nâu Espresso",
            pattern = GarmentPattern.RIBBED_KNIT,
            priceVnd = 390_000,
            material = "Len dệt kim sợi Viscose thoáng mát mùa hè",
            fitNote = "Phom Smart-fit ôm nhẹ vai, rủ tự nhiên ở eo",
            stylingTip = "Polo dệt kim nâng tầm diện mạo sang trọng hơn áo thun gấp nhiều lần nhưng vẫn giữ sự thoải mái.",
            bodyPreference = BodyType.MALE,
            recommendedBrands = listOf(
                BrandSuggestion("Routine", "390.000đ – 490.000đ", "Chuẩn chất lượng", "Các mẫu polo dệt kim cổ V không khuy rất lịch lãm.", "Routine Store / LazMall"),
                BrandSuggestion("Owen", "450.000đ – 580.000đ", "Chuẩn chất lượng", "Chất liệu sợi tre/viscose mát, phù hợp đi làm và gặp đối tác.", "Hệ thống Owen"),
                BrandSuggestion("Massimo Dutti", "1.490.000đ – 1.890.000đ", "Cao cấp", "Bề mặt dệt mịn như lụa, chuẩn phong cách Quiet Luxury.", "Massimo Dutti Store")
            ),
            alternativeIds = listOf("top_tee_ivory", "top_oxford_white", "top_knit_cream", "top_tee_charcoal")
        ),
        GarmentItem(
            id = "top_oxford_white",
            name = "Áo Sơ Mi Oxford Trắng Cổ Đức",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.DRESS_SHIRT,
            primaryColorHex = 0xFFF8F7F4,
            secondaryColorHex = 0xFFD6CEC2,
            colorName = "Trắng Sứ",
            pattern = GarmentPattern.SOLID,
            priceVnd = 420_000,
            material = "Vải Oxford Cotton dệt chéo ít nhăn",
            fitNote = "Phom Tailored vừa vặn, có thể sơ vin hoặc thả ngoài",
            stylingTip = "Món đồ trụ cột mọi tủ đồ: mặc đi làm cùng blazer hoặc xắn tay áo 2 gấu khi đi cà phê.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Yody / Coolmate", "329.000đ – 399.000đ", "Tiết kiệm", "Vải xử lý chống nhăn tiện lợi cho người bận rộn.", "Cửa hàng & Shopee Mall"),
                BrandSuggestion("Uniqlo", "599.000đ – 699.000đ", "Chuẩn chất lượng", "Dòng Oxford kinh điển, đứng cổ và bền bỉ theo năm tháng.", "Uniqlo Store"),
                BrandSuggestion("Aristino / Owen", "550.000đ – 750.000đ", "Chuẩn chất lượng", "Đường may sắc sảo, tôn dáng vai người Việt.", "Showroom chính hãng")
            ),
            alternativeIds = listOf("top_silk_black", "top_polo_knit", "top_tee_ivory", "top_crop_blouse")
        ),
        GarmentItem(
            id = "top_silk_black",
            name = "Áo Sơ Mi Lụa Tencel Đen Tuyền",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.DRESS_SHIRT,
            primaryColorHex = 0xFF1C1B1A,
            secondaryColorHex = 0xFF423D38,
            colorName = "Đen Đêm",
            pattern = GarmentPattern.SOLID,
            priceVnd = 590_000,
            material = "Sợi Tencel pha lụa mịn mát, độ rủ cao",
            fitNote = "Phom Relaxed rủ nhẹ, tạo hiệu ứng sang trọng khi di chuyển",
            stylingTip = "Phối cùng quần âu xám hoặc be tạo độ tương phản cao cấp cho buổi hẹn tối hay sự kiện.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Routine", "490.000đ – 590.000đ", "Tiết kiệm", "Chất vải bamboo/tencel rủ đẹp, ít nhăn.", "Routine Mall"),
                BrandSuggestion("Zara", "999.000đ – 1.290.000đ", "Cao cấp", "Phom dáng phóng khoáng, độ bóng nhẹ rất bắt ánh đèn.", "Zara Store"),
                BrandSuggestion("IVY moda", "850.000đ – 1.150.000đ", "Cao cấp", "Thiết kế công sở cao cấp dành riêng cho dáng Á Đông.", "IVY moda Showroom")
            ),
            alternativeIds = listOf("top_oxford_white", "top_tee_charcoal", "top_knit_cream", "top_polo_knit")
        ),
        GarmentItem(
            id = "top_crop_blouse",
            name = "Áo Kiểu Ribbed Cổ Vuông Thanh Lịch",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.CROP_BLOUSE,
            primaryColorHex = 0xFFE8D7CC,
            secondaryColorHex = 0xFFC59B82,
            colorName = "Hồng Đất Phấn",
            pattern = GarmentPattern.RIBBED_KNIT,
            priceVnd = 280_000,
            material = "Thun gân tăm co giãn 4 chiều mềm mịn",
            fitNote = "Dài ngang cạp quần giúp kéo dài tỷ lệ đôi chân",
            stylingTip = "Cổ vuông khéo léo tôn phần cổ thanh mảnh, kết hợp tuyệt vời với chân váy xếp ly hoặc quần cạp cao.",
            bodyPreference = BodyType.FEMALE,
            recommendedBrands = listOf(
                BrandSuggestion("Marc Fashion", "295.000đ – 395.000đ", "Tiết kiệm", "Phom áo nữ tính, bảng màu pastel ngọt ngào.", "Marc Store / Shopee Mall"),
                BrandSuggestion("H&M", "349.000đ – 499.000đ", "Chuẩn chất lượng", "Kiểu dáng basic dễ mặc, chất thun gân ôm nhẹ.", "H&M Vincom"),
                BrandSuggestion("Zara", "699.000đ – 899.000đ", "Cao cấp", "Đường cắt may tôn eo chuẩn editorial.", "Zara Store")
            ),
            alternativeIds = listOf("top_tee_ivory", "top_tee_stripe", "top_oxford_white", "top_knit_cream")
        ),
        GarmentItem(
            id = "top_hoodie_olive",
            name = "Áo Hoodie Nỉ Bông Xanh Rêu Đô Thị",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.HOODIE,
            primaryColorHex = 0xFF475443,
            secondaryColorHex = 0xFF2D352B,
            colorName = "Xanh Rêu",
            pattern = GarmentPattern.SOLID,
            priceVnd = 450_000,
            material = "Nỉ Cotton French Terry 360gsm dày dặn",
            fitNote = "Phom Oversize nhẹ, mũ 2 lớp đứng phom",
            stylingTip = "Sắc xanh rêu đất cực kỳ cá tính khi đi cùng quần kaki sáng màu hoặc jogger đen và sneaker chunky.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate / Yody", "399.000đ – 499.000đ", "Tiết kiệm", "Nỉ mềm không xù lông, giữ ấm tốt.", "Shopee Mall"),
                BrandSuggestion("Levents / DirtyCoins", "490.000đ – 650.000đ", "Streetwear", "Phom mũ 2 lớp đứng dáng đúng chuẩn local brand.", "Flagship Store"),
                BrandSuggestion("Nike Sportswear", "1.450.000đ – 1.850.000đ", "Cao cấp", "Chất nỉ Club Fleece bền đẹp qua nhiều mùa.", "Nike Store / Supersports")
            ),
            alternativeIds = listOf("top_tee_charcoal", "top_knit_cream", "top_tee_ivory", "top_polo_knit")
        ),
        GarmentItem(
            id = "top_knit_cream",
            name = "Áo Len Cổ Tròn Dệt Mịn Kem Yến Mạch",
            slot = GarmentSlot.TOP,
            silhouette = GarmentSilhouette.KNIT_SWEATER,
            primaryColorHex = 0xFFE6DEC9,
            secondaryColorHex = 0xFFCDBFA3,
            colorName = "Be Yến Mạch",
            pattern = GarmentPattern.RIBBED_KNIT,
            priceVnd = 680_000,
            material = "Len Merino pha Cotton không gây ngứa",
            fitNote = "Phom Regular sang trọng, bo gấu tay gọn gàng",
            stylingTip = "Tông màu yến mạch mang lại cảm giác ấm áp, tinh tế chuẩn phong cách Quiet Luxury khi phối cùng blazer hoặc quần tây.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Uniqlo", "699.000đ – 799.000đ", "Chuẩn chất lượng", "Len Extra Fine Merino siêu mịn, không xù.", "Uniqlo Store"),
                BrandSuggestion("Canifa", "499.000đ – 650.000đ", "Tiết kiệm", "Sợi len cotton nhẹ phù hợp khí hậu Việt Nam.", "Canifa Store"),
                BrandSuggestion("Massimo Dutti", "1.790.000đ – 2.290.000đ", "Cao cấp", "Sợi len cao cấp, tông màu be thời thượng.", "Massimo Dutti")
            ),
            alternativeIds = listOf("top_oxford_white", "top_polo_knit", "top_tee_ivory", "top_silk_black")
        ),

        // ==================== OUTERWEAR ====================
        GarmentItem(
            id = "outer_blazer_camel",
            name = "Áo Khoác Blazer Linen Nâu Lạc Đà",
            slot = GarmentSlot.OUTERWEAR,
            silhouette = GarmentSilhouette.BLAZER,
            primaryColorHex = 0xFFA67B5B,
            secondaryColorHex = 0xFF6E4E37,
            colorName = "Nâu Camel",
            pattern = GarmentPattern.SOLID,
            priceVnd = 890_000,
            material = "Linen pha Rayon mát nhẹ, có lớp lót lụa",
            fitNote = "Phom 1 khuy hiện đại, độn vai nhẹ tạo dáng chuẩn",
            stylingTip = "Khoác ngoài áo thun trắng hoặc sơ mi giúp bộ đồ tăng ngay 200% độ chỉn chu mà không bị cứng nhắc.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Routine", "790.000đ – 990.000đ", "Tiết kiệm", "Phom blazer casual dễ mặc đi làm lẫn đi chơi.", "Routine Store"),
                BrandSuggestion("Zara", "1.590.000đ – 2.190.000đ", "Chuẩn chất lượng", "Ve áo sắc nét, màu camel rất tôn da.", "Zara Store"),
                BrandSuggestion("Mango / IVY moda", "1.450.000đ – 2.300.000đ", "Cao cấp", "Đường cắt may tinh tế, chất vải đứng phom.", "Vincom / Estella")
            ),
            alternativeIds = listOf("outer_blazer_charcoal", "outer_cardigan_sage", "outer_denim_jacket", "outer_bomber_navy")
        ),
        GarmentItem(
            id = "outer_blazer_charcoal",
            name = "Áo Blazer Tailored Xám Than Chì",
            slot = GarmentSlot.OUTERWEAR,
            silhouette = GarmentSilhouette.BLAZER,
            primaryColorHex = 0xFF33363B,
            secondaryColorHex = 0xFF1E2024,
            colorName = "Xám Charcoal",
            pattern = GarmentPattern.PLAID_CHECK,
            priceVnd = 1_250_000,
            material = "Wool pha Poly cao cấp chống nhăn",
            fitNote = "Phom Structured vừa vặn, ve áo notch lapel cổ điển",
            stylingTip = "Lựa chọn số 1 cho buổi gặp gỡ quan trọng, tiệc tối hoặc môi trường công sở chuyên nghiệp.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Owen / Adam Store", "1.190.000đ – 1.690.000đ", "Chuẩn chất lượng", "May đo sẵn chuẩn phom nam giới Việt.", "Showroom toàn quốc"),
                BrandSuggestion("Zara Man / Woman", "1.790.000đ – 2.490.000đ", "Cao cấp", "Thiết kế hiện đại, dễ phối cùng áo thun lẫn sơ mi.", "Zara Store"),
                BrandSuggestion("Massimo Dutti", "3.500.000đ – 4.500.000đ", "Cao cấp", "Vải Ý cao cấp, đường kim mũi chỉ hoàn mỹ.", "Massimo Dutti")
            ),
            alternativeIds = listOf("outer_blazer_camel", "outer_bomber_navy", "outer_cardigan_sage", "outer_denim_jacket")
        ),
        GarmentItem(
            id = "outer_denim_jacket",
            name = "Áo Khoác Denim Wash Xanh Cổ Điển",
            slot = GarmentSlot.OUTERWEAR,
            silhouette = GarmentSilhouette.DENIM_JACKET,
            primaryColorHex = 0xFF426282,
            secondaryColorHex = 0xFF2B4158,
            colorName = "Xanh Denim",
            pattern = GarmentPattern.DENIM_WASH,
            priceVnd = 590_000,
            material = "Denim Cotton 12oz dệt bền chắc",
            fitNote = "Phom Trucker cổ điển ngang hông, tôn chân dài",
            stylingTip = "Tạo độ bụi bặm vừa phải khi khoác ngoài áo thun trắng hoặc hoodie mỏng.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Routine", "590.000đ – 750.000đ", "Tiết kiệm", "Màu wash tự nhiên, vải mềm không bị thô cứng.", "Routine Store"),
                BrandSuggestion("Levi's", "1.490.000đ – 2.190.000đ", "Cao cấp", "Biểu tượng Trucker Jacket bền đẹp hàng chục năm.", "Levi's Store"),
                BrandSuggestion("H&M", "699.000đ – 899.000đ", "Chuẩn chất lượng", "Nhiều phom dáng từ vừa vặn đến oversize.", "H&M Mall")
            ),
            alternativeIds = listOf("outer_bomber_navy", "outer_cardigan_sage", "outer_blazer_camel")
        ),
        GarmentItem(
            id = "outer_cardigan_sage",
            name = "Áo Khoác Cardigan Len Mỏng Xanh Bơ",
            slot = GarmentSlot.OUTERWEAR,
            silhouette = GarmentSilhouette.CARDIGAN,
            primaryColorHex = 0xFF8CA08A,
            secondaryColorHex = 0xFF637361,
            colorName = "Xanh Sage",
            pattern = GarmentPattern.RIBBED_KNIT,
            priceVnd = 420_000,
            material = "Len Cotton dệt thưa nhẹ thoáng",
            fitNote = "Phom dáng mềm mại, khuy gài ngọc trai/gỗ tự nhiên",
            stylingTip = "Khoác nhẹ bên ngoài áo thun hoặc cài 2 khuy giữa phối cùng chân váy midi cực kỳ thơ mộng.",
            bodyPreference = BodyType.FEMALE,
            recommendedBrands = listOf(
                BrandSuggestion("Marc / K&K", "390.000đ – 520.000đ", "Tiết kiệm", "Màu sắc dịu dàng, mỏng nhẹ phù hợp phòng điều hòa.", "Mall & Online"),
                BrandSuggestion("Uniqlo", "599.000đ – 699.000đ", "Chuẩn chất lượng", "Cardigan chống tia UV siêu nhẹ tiện dụng.", "Uniqlo Store"),
                BrandSuggestion("Mango", "899.000đ – 1.190.000đ", "Cao cấp", "Sợi dệt óng nhẹ, phom dáng nữ tính.", "Mango Store")
            ),
            alternativeIds = listOf("outer_blazer_camel", "outer_denim_jacket", "outer_blazer_charcoal")
        ),
        GarmentItem(
            id = "outer_bomber_navy",
            name = "Áo Khoác Bomber Dù Kháng Nước Navy",
            slot = GarmentSlot.OUTERWEAR,
            silhouette = GarmentSilhouette.BOMBER_JACKET,
            primaryColorHex = 0xFF222E42,
            secondaryColorHex = 0xFF151C29,
            colorName = "Xanh Navy Đậm",
            pattern = GarmentPattern.SOLID,
            priceVnd = 540_000,
            material = "Vải Poly Matte trượt nước nhẹ, lót lưới thoáng",
            fitNote = "Bo gấu tay và cổ gọn gàng, khỏe khoắn",
            stylingTip = "Dễ phối với quần jean, jogger hoặc chinos cho ngày thời tiết se lạnh hoặc chạy xe máy.",
            bodyPreference = BodyType.MALE,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate", "499.000đ – 599.000đ", "Tiết kiệm", "Trượt nước, cản gió nhẹ, túi khóa kéo an toàn.", "Coolmate.me"),
                BrandSuggestion("Uniqlo", "899.000đ – 1.190.000đ", "Chuẩn chất lượng", "Phom MA-1 tối giản chuẩn mực.", "Uniqlo Store"),
                BrandSuggestion("Pull&Bear / Zara", "1.190.000đ – 1.590.000đ", "Cao cấp", "Chất liệu dày dặn, khóa kéo kim loại sắc nét.", "Vincom / Online")
            ),
            alternativeIds = listOf("outer_denim_jacket", "outer_blazer_camel", "outer_blazer_charcoal")
        ),

        // ==================== BOTTOMS ====================
        GarmentItem(
            id = "bot_jeans_blue",
            name = "Quần Jean Ống Đứng Xanh Indigo",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.STRAIGHT_JEANS,
            primaryColorHex = 0xFF334E6D,
            secondaryColorHex = 0xFF22364D,
            colorName = "Xanh Indigo",
            pattern = GarmentPattern.DENIM_WASH,
            priceVnd = 350_000,
            material = "Denim Cotton pha 2% Spandex co giãn nhẹ",
            fitNote = "Ống đứng Straight-fit che khuyết điểm bắp chân",
            stylingTip = "Độ dài vừa chạm mắt cá hoặc gập gấu 1 nấc giúp khoe trọn đôi sneaker bên dưới.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Routine", "450.000đ – 550.000đ", "Tiết kiệm", "Phom ống đứng trẻ trung, ít phai màu.", "Routine Store"),
                BrandSuggestion("Coolmate", "349.000đ – 449.000đ", "Tiết kiệm", "Vải Denim co giãn thoải mái cả ngày dài.", "Coolmate Online"),
                BrandSuggestion("Levi's 501 / 505", "1.390.000đ – 1.890.000đ", "Cao cấp", "Kinh điển về độ bền và phom dáng.", "Levi's Store")
            ),
            alternativeIds = listOf("bot_chinos_khaki", "bot_trousers_charcoal", "bot_joggers_black", "bot_shorts_sand")
        ),
        GarmentItem(
            id = "bot_chinos_khaki",
            name = "Quần Kaki Chinos Màu Cát Vàng",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.CHINOS,
            primaryColorHex = 0xFFC8B294,
            secondaryColorHex = 0xFFA69072,
            colorName = "Be Cát",
            pattern = GarmentPattern.SOLID,
            priceVnd = 420_000,
            material = "Kaki Cotton Twill mềm mượt, thấm hút tốt",
            fitNote = "Phom Slim-straight gọn gàng, không bó sát",
            stylingTip = "Màu be cát dễ phối với hầu hết màu áo (trắng, đen, rêu, nâu, navy), tạo vẻ sáng sủa và lịch sự.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Yody / Coolmate", "359.000đ – 449.000đ", "Tiết kiệm", "Kaki co giãn nhẹ, đứng phom ống quần.", "Mall chính hãng"),
                BrandSuggestion("Uniqlo", "699.000đ – 799.000đ", "Chuẩn chất lượng", "Smart Ankle / Chino chất liệu mịn bền.", "Uniqlo Store"),
                BrandSuggestion("Dockers / Owen", "750.000đ – 1.150.000đ", "Cao cấp", "Chuẩn quần chinos công sở chống nhăn.", "TTTM / Showroom")
            ),
            alternativeIds = listOf("bot_trousers_charcoal", "bot_jeans_blue", "bot_shorts_sand", "bot_trousers_ivory")
        ),
        GarmentItem(
            id = "bot_trousers_charcoal",
            name = "Quần Âu Xếp Ly Ống Suông Xám Đậm",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.TROUSERS,
            primaryColorHex = 0xFF2D2F33,
            secondaryColorHex = 0xFF1D1E21,
            colorName = "Xám Than",
            pattern = GarmentPattern.SOLID,
            priceVnd = 520_000,
            material = "Vải Tuyết Mưa / Suiting Rayon đứng ly",
            fitNote = "Cạp cao tôn dáng, 1 ly trước tạo độ rộng rãi thanh lịch",
            stylingTip = "Phối cùng sơ mi hoặc áo polo dệt kim sẽ kéo dài tỷ lệ chân rõ rệt.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Routine", "490.000đ – 590.000đ", "Tiết kiệm", "Nhiều bản xếp ly ống suông chuẩn xu hướng Hàn Quốc.", "Routine Store"),
                BrandSuggestion("Owen / Aristino", "550.000đ – 750.000đ", "Chuẩn chất lượng", "Giữ ly thẳng sắc nét, thoáng khí.", "Showroom toàn quốc"),
                BrandSuggestion("Zara / Massimo Dutti", "1.190.000đ – 1.990.000đ", "Cao cấp", "Độ rủ vải xuất sắc, sang trọng.", "Zara / Massimo Dutti")
            ),
            alternativeIds = listOf("bot_trousers_ivory", "bot_chinos_khaki", "bot_jeans_blue", "bot_pleated_skirt")
        ),
        GarmentItem(
            id = "bot_trousers_ivory",
            name = "Quần Tây Ống Rộng Trắng Kem Sữa",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.TROUSERS,
            primaryColorHex = 0xFFEDE6D8,
            secondaryColorHex = 0xFFD4C9B6,
            colorName = "Kem Sữa",
            pattern = GarmentPattern.SOLID,
            priceVnd = 560_000,
            material = "Vải Vitex dày dặn không lộ nội y",
            fitNote = "Cạp cao trên rốn, ống suông dài thanh thoát",
            stylingTip = "Màu kem sữa tạo hiệu ứng tổng thể cực kỳ sang và 'nhiều tiền' khi kết hợp với blazer hoặc áo len.",
            bodyPreference = BodyType.FEMALE,
            recommendedBrands = listOf(
                BrandSuggestion("Marc / Elise", "490.000đ – 690.000đ", "Tiết kiệm", "Cạp cao ôm eo, tôn chiều cao cho nữ.", "Mall & Showroom"),
                BrandSuggestion("Zara", "999.000đ – 1.290.000đ", "Chuẩn chất lượng", "Quần ống suông Full-length chuẩn thời trang.", "Zara Store"),
                BrandSuggestion("IVY moda", "890.000đ – 1.190.000đ", "Cao cấp", "Chất liệu mềm mượt, ít nhăn khi ngồi làm việc.", "IVY moda")
            ),
            alternativeIds = listOf("bot_trousers_charcoal", "bot_pleated_skirt", "bot_midi_skirt", "bot_chinos_khaki")
        ),
        GarmentItem(
            id = "bot_pleated_skirt",
            name = "Chân Váy Xếp Ly Ngắn Chữ A Đen",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.PLEATED_SKIRT,
            primaryColorHex = 0xFF232224,
            secondaryColorHex = 0xFF3A383C,
            colorName = "Đen Classic",
            pattern = GarmentPattern.SOLID,
            priceVnd = 320_000,
            material = "Vải Kaki Tuyết có quần bảo hộ bên trong",
            fitNote = "Dáng chữ A xòe nhẹ giúp vòng eo trông nhỏ hơn",
            stylingTip = "Rất hợp khi diện cùng áo thun ôm, áo kiểu cổ vuông hoặc sneaker tạo nét trẻ trung năng động.",
            bodyPreference = BodyType.FEMALE,
            recommendedBrands = listOf(
                BrandSuggestion("Marc Fashion", "320.000đ – 420.000đ", "Tiết kiệm", "Nếp ly sắc nét, có lót an toàn tiện lợi.", "Marc Store"),
                BrandSuggestion("H&M", "399.000đ – 549.000đ", "Chuẩn chất lượng", "Kiểu dáng trẻ trung dễ phối quanh năm.", "H&M Mall"),
                BrandSuggestion("Zara", "799.000đ – 999.000đ", "Cao cấp", "Chất vải dày dặn, giữ nếp ly bền.", "Zara Store")
            ),
            alternativeIds = listOf("bot_midi_skirt", "bot_trousers_ivory", "bot_shorts_sand", "bot_jeans_blue")
        ),
        GarmentItem(
            id = "bot_midi_skirt",
            name = "Chân Váy Midi Lụa Xòe Nhẹ Nâu Nồng",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.MIDI_SKIRT,
            primaryColorHex = 0xFF7D5441,
            secondaryColorHex = 0xFF5D3C2D,
            colorName = "Nâu Terracotta",
            pattern = GarmentPattern.SOLID,
            priceVnd = 460_000,
            material = "Vải Satin Lụa mờ ít nhăn, độ rủ cao",
            fitNote = "Dài qua bắp chân, cạp chun giấu sau lưng thoải mái",
            stylingTip = "Phối cùng cardigan len mỏng hoặc sơ mi trắng để có ngay vẻ ngoài dịu dàng chuẩn nàng thơ.",
            bodyPreference = BodyType.FEMALE,
            recommendedBrands = listOf(
                BrandSuggestion("K&K / Marc", "420.000đ – 550.000đ", "Tiết kiệm", "Độ rủ tự nhiên, màu nâu đất tôn da.", "Shopee Mall"),
                BrandSuggestion("Mango", "899.000đ – 1.190.000đ", "Chuẩn chất lượng", "Cắt bias cut ôm nhẹ hông rất duyên dáng.", "Mango Store"),
                BrandSuggestion("Massimo Dutti", "1.890.000đ – 2.490.000đ", "Cao cấp", "Chất liệu cao cấp ít tĩnh điện.", "Massimo Dutti")
            ),
            alternativeIds = listOf("bot_pleated_skirt", "bot_trousers_ivory", "bot_trousers_charcoal")
        ),
        GarmentItem(
            id = "bot_shorts_sand",
            name = "Quần Short Kaki Cạp Cao Màu Kem Cát",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.TAILORED_SHORTS,
            primaryColorHex = 0xFFD2C0A4,
            secondaryColorHex = 0xFFB5A183,
            colorName = "Kem Cát",
            pattern = GarmentPattern.SOLID,
            priceVnd = 280_000,
            material = "Cotton Kaki thoáng mát",
            fitNote = "Ống rộng vừa, dài trên gối tạo cảm giác mát mẻ",
            stylingTip = "Hoàn hảo cho ngày cuối tuần năng động khi đi cùng áo thun/hoodie và sneaker trắng.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate / Yody", "249.000đ – 329.000đ", "Tiết kiệm", "Vải thoáng, đường may chắc chắn.", "Mall chính hãng"),
                BrandSuggestion("Routine", "350.000đ – 420.000đ", "Chuẩn chất lượng", "Phom short may ly lịch sự.", "Routine Store"),
                BrandSuggestion("Uniqlo", "499.000đ – 599.000đ", "Cao cấp", "Bền đẹp, giữ màu lâu.", "Uniqlo Store")
            ),
            alternativeIds = listOf("bot_jeans_blue", "bot_chinos_khaki", "bot_pleated_skirt")
        ),
        GarmentItem(
            id = "bot_joggers_black",
            name = "Quần Jogger Kaki Túi Hộp Đen",
            slot = GarmentSlot.BOTTOM,
            silhouette = GarmentSilhouette.JOGGERS,
            primaryColorHex = 0xFF202224,
            secondaryColorHex = 0xFF34373B,
            colorName = "Đen Carbon",
            pattern = GarmentPattern.SOLID,
            priceVnd = 390_000,
            material = "Kaki Cotton co giãn, bo gấu gọn",
            fitNote = "Phom Tapered rộng đùi thon dần về cổ chân",
            stylingTip = "Khoe trọn vẹn cổ giày sneaker, kết hợp cực ăn ý với áo hoodie hoặc bomber.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate", "349.000đ – 429.000đ", "Tiết kiệm", "Co giãn thoải mái khi vận động và đi phố.", "Coolmate.me"),
                BrandSuggestion("Routine / DirtyCoins", "450.000đ – 580.000đ", "Streetwear", "Chi tiết túi hộp cá tính, bo gấu chắc chắn.", "Flagship Store"),
                BrandSuggestion("Nike / Adidas", "1.190.000đ – 1.590.000đ", "Cao cấp", "Chất liệu thể thao thoáng khí chuyên nghiệp.", "Supersports")
            ),
            alternativeIds = listOf("bot_jeans_blue", "bot_shorts_sand", "bot_chinos_khaki")
        ),

        // ==================== FOOTWEAR ====================
        GarmentItem(
            id = "shoe_canvas_low",
            name = "Giày Canvas Cổ Thấp Kem Sữa",
            slot = GarmentSlot.FOOTWEAR,
            silhouette = GarmentSilhouette.SNEAKERS,
            primaryColorHex = 0xFFEFE9DC,
            secondaryColorHex = 0xFF3A3632,
            colorName = "Kem Đế Nâu",
            pattern = GarmentPattern.SOLID,
            priceVnd = 260_000,
            material = "Vải Canvas 12oz thoáng chân, đế cao su lưu hóa",
            fitNote = "Phom gọn cổ thấp, dễ phối cả quần dài lẫn chân váy",
            stylingTip = "Lựa chọn kinh tế và trẻ trung cho sinh viên, đi bộ hoặc dạo phố mỗi ngày.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Ananas Basas", "390.000đ – 490.000đ", "Chuẩn chất lượng", "Đế lưu hóa bền chắc, phong cách retro Việt.", "Ananas Store"),
                BrandSuggestion("Thượng Đình / Asia Sport", "180.000đ – 260.000đ", "Tiết kiệm", "Nhẹ chân, cực kỳ tiết kiệm ngân sách.", "Mall & Cửa hàng thể thao"),
                BrandSuggestion("Converse Chuck 70", "1.650.000đ – 2.100.000đ", "Cao cấp", "Biểu tượng giày canvas kinh điển.", "Converse Store")
            ),
            alternativeIds = listOf("shoe_sneaker_white", "shoe_sneaker_chunky", "shoe_loafer_suede")
        ),
        GarmentItem(
            id = "shoe_sneaker_white",
            name = "Giày Sneaker Da Trắng Tối Giản",
            slot = GarmentSlot.FOOTWEAR,
            silhouette = GarmentSilhouette.SNEAKERS,
            primaryColorHex = 0xFFF5F3EE,
            secondaryColorHex = 0xFFD9D1C3,
            colorName = "Trắng Kem",
            pattern = GarmentPattern.SOLID,
            priceVnd = 480_000,
            material = "Da PU Microfiber dễ lau chùi, đế cao su êm",
            fitNote = "Đế bằng 3cm hack dáng nhẹ, mũi tròn thanh thoát",
            stylingTip = "Đôi giày quốc dân: cân được từ quần jean, chân váy cho đến bộ suit smart-casual.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Ananas", "450.000đ – 620.000đ", "Tiết kiệm", "Thương hiệu Việt bền đẹp, kiểu dáng cổ điển dễ phối.", "Ananas Store / Web"),
                BrandSuggestion("Biti's Hunter", "599.000đ – 799.000đ", "Chuẩn chất lượng", "Đế êm nhẹ nổi tiếng, đi bộ cả ngày không mỏi.", "Biti's Mall"),
                BrandSuggestion("Adidas Stan Smith / Nike Air Force 1", "2.100.000đ – 2.900.000đ", "Cao cấp", "Biểu tượng sneaker trắng kinh điển mọi thời đại.", "Adidas / Nike Store")
            ),
            alternativeIds = listOf("shoe_canvas_low", "shoe_sneaker_chunky", "shoe_loafer_suede", "shoe_chelsea_boot")
        ),
        GarmentItem(
            id = "shoe_sneaker_chunky",
            name = "Giày Sneaker Chunky Phối Xám Kem",
            slot = GarmentSlot.FOOTWEAR,
            silhouette = GarmentSilhouette.CHUNKY_SNEAKERS,
            primaryColorHex = 0xFFE6E1D8,
            secondaryColorHex = 0xFF6B6E73,
            colorName = "Xám Bạc / Kem",
            pattern = GarmentPattern.COLOR_BLOCK,
            priceVnd = 690_000,
            material = "Vải lưới thoáng khí phối da lộn nhân tạo",
            fitNote = "Đế đúc tăng chiều cao 4.5cm, êm ái và cá tính",
            stylingTip = "Tạo sự cân bằng tỷ lệ tuyệt vời khi mặc quần jogger hoặc quần ống rộng.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Biti's Hunter Street", "650.000đ – 850.000đ", "Tiết kiệm", "Thiết kế đường phố khỏe khoắn, giá hợp lý.", "Biti's Store"),
                BrandSuggestion("MLB / Fila", "1.890.000đ – 2.590.000đ", "Chuẩn chất lượng", "Đế chunky nổi bật, rất được giới trẻ ưa chuộng.", "Maison / MLB Mall"),
                BrandSuggestion("New Balance 530 / 9060", "2.590.000đ – 3.900.000đ", "Cao cấp", "Độ êm và thẩm mỹ retro-runner hàng đầu.", "New Balance Store")
            ),
            alternativeIds = listOf("shoe_sneaker_white", "shoe_canvas_low", "shoe_loafer_suede")
        ),
        GarmentItem(
            id = "shoe_loafer_suede",
            name = "Giày Loafer Da Lộn Nâu Bò",
            slot = GarmentSlot.FOOTWEAR,
            silhouette = GarmentSilhouette.LOAFERS,
            primaryColorHex = 0xFF7B4F35,
            secondaryColorHex = 0xFF3E271A,
            colorName = "Nâu Cognac",
            pattern = GarmentPattern.SOLID,
            priceVnd = 780_000,
            material = "Da lộn xử lý chống bám bụi nhẹ, đế phíp êm",
            fitNote = "Mũi hạnh nhân thanh lịch, đi cùng tất tàng hình cực gọn",
            stylingTip = "Vũ khí nâng cấp set đồ chinos hoặc quần âu lập tức sang phong cách quý ông/quý cô Ý.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("BeClassy / LaForce", "790.000đ – 1.250.000đ", "Chuẩn chất lượng", "Gia công da thật tại Việt Nam với mức giá hợp lý.", "Showroom BeClassy"),
                BrandSuggestion("Pedro", "1.690.000đ – 2.290.000đ", "Cao cấp", "Thiết kế hiện đại, nhẹ chân và cực kỳ sang.", "Pedro Vincom"),
                BrandSuggestion("Charles & Keith (Nữ)", "1.390.000đ – 1.690.000đ", "Chuẩn chất lượng", "Nhiều mẫu loafer nữ mũi vuông/tròn rất đẹp.", "Charles & Keith")
            ),
            alternativeIds = listOf("shoe_sneaker_white", "shoe_canvas_low", "shoe_chelsea_boot", "shoe_heel_pointed")
        ),
        GarmentItem(
            id = "shoe_chelsea_boot",
            name = "Giày Chelsea Boots Da Đen Cổ Ngắn",
            slot = GarmentSlot.FOOTWEAR,
            silhouette = GarmentSilhouette.CHELSEA_BOOTS,
            primaryColorHex = 0xFF201E1D,
            secondaryColorHex = 0xFF3A3431,
            colorName = "Đen Bóng Mờ",
            pattern = GarmentPattern.SOLID,
            priceVnd = 950_000,
            material = "Da bò Nappa mềm, thun co giãn 2 bên cổ giày",
            fitNote = "Đế cao su 3.5cm tăng chiều cao kín đáo, ôm cổ chân",
            stylingTip = "Phối cùng quần âu hoặc blazer tạo phong thái tự tin, sắc sảo trong các buổi tối hoặc thời tiết mát.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("The Wolf / BeClassy", "890.000đ – 1.350.000đ", "Chuẩn chất lượng", "Phom mũi thon chuẩn, da thật bền bỉ.", "Store & Shopee Mall"),
                BrandSuggestion("Pedro / Aldo", "2.190.000đ – 2.890.000đ", "Cao cấp", "Thiết kế tối giản chuẩn thời trang quốc tế.", "TTTM Vincom"),
                BrandSuggestion("Dr. Martens", "3.900.000đ – 4.800.000đ", "Cao cấp", "Đế AirWair huyền thoại siêu bền.", "Hoàng Phúc / Dr.M")
            ),
            alternativeIds = listOf("shoe_loafer_suede", "shoe_sneaker_white", "shoe_heel_pointed")
        ),
        GarmentItem(
            id = "shoe_heel_pointed",
            name = "Giày Cao Gót Slingback Da Kem 5cm",
            slot = GarmentSlot.FOOTWEAR,
            silhouette = GarmentSilhouette.HEELS,
            primaryColorHex = 0xFFEADBC8,
            secondaryColorHex = 0xFF5A4234,
            colorName = "Kem Nude",
            pattern = GarmentPattern.SOLID,
            priceVnd = 650_000,
            material = "Da tổng hợp mềm lót đệm êm gót",
            fitNote = "Gót 5cm vững chãi, mũi nhọn kéo dài chân tối đa",
            stylingTip = "Tông màu nude đồng điệu với màu da giúp đôi chân trông dài hơn khi mặc váy midi hoặc quần tây.",
            bodyPreference = BodyType.FEMALE,
            recommendedBrands = listOf(
                BrandSuggestion("Juno / Vascara", "545.000đ – 695.000đ", "Tiết kiệm", "Đệm chân êm, dễ đi cả ngày ở văn phòng.", "Juno / Vascara"),
                BrandSuggestion("Charles & Keith", "1.190.000đ – 1.590.000đ", "Chuẩn chất lượng", "Phom mũi nhọn sang trọng, tinh tế.", "Charles & Keith"),
                BrandSuggestion("Pedro", "1.690.000đ – 2.190.000đ", "Cao cấp", "Hoàn thiện tỉ mỉ, quai hậu chắc chắn.", "Pedro Store")
            ),
            alternativeIds = listOf("shoe_loafer_suede", "shoe_sneaker_white", "shoe_chelsea_boot")
        ),

        // ==================== ACCESSORIES ====================
        GarmentItem(
            id = "acc_cap_navy",
            name = "Mũ Lưỡi Trai Cotton Twill Navy",
            slot = GarmentSlot.ACCESSORY,
            silhouette = GarmentSilhouette.BASEBALL_CAP,
            primaryColorHex = 0xFF233246,
            secondaryColorHex = 0xFFD8B37C,
            colorName = "Xanh Navy",
            pattern = GarmentPattern.SOLID,
            priceVnd = 120_000,
            material = "Cotton Twill dày thoáng khí, khóa đồng chỉnh size",
            fitNote = "Phom 6 múi mềm ôm đầu tự nhiên",
            stylingTip = "Thêm ngay chất trẻ trung năng động, cực hợp với áo thun/hoodie và sneaker.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Coolmate", "119.000đ – 169.000đ", "Tiết kiệm", "Chất cotton mát, không logo rườm rà.", "Coolmate.me"),
                BrandSuggestion("MLB / New Era", "690.000đ – 950.000đ", "Cao cấp", "Phom cứng cáp đứng dáng rất thời trang.", "MLB Store"),
                BrandSuggestion("Nike / Adidas", "450.000đ – 650.000đ", "Chuẩn chất lượng", "Thấm hút mồ hôi tốt khi đi nắng.", "Supersports")
            ),
            alternativeIds = listOf("acc_crossbody_black", "acc_tote_canvas", "acc_belt_leather")
        ),
        GarmentItem(
            id = "acc_tote_canvas",
            name = "Túi Tote Canvas Dày Phối Quai Nâu",
            slot = GarmentSlot.ACCESSORY,
            silhouette = GarmentSilhouette.TOTE_BAG,
            primaryColorHex = 0xFFEFE9DE,
            secondaryColorHex = 0xFF7B4F35,
            colorName = "Kem / Quai Da Nâu",
            pattern = GarmentPattern.SOLID,
            priceVnd = 190_000,
            material = "Vải bố Canvas 16oz đứng phom, đựng vừa laptop 14 inch",
            fitNote = "Kích thước vừa vặn không quá khổ, có khóa kéo miệng túi",
            stylingTip = "Món phụ kiện tiện dụng cho sinh viên, đi làm sáng tạo hoặc đi cà phê cuối tuần.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Sablanca / Local Brand", "180.000đ – 290.000đ", "Tiết kiệm", "Canvas dày có ngăn nhỏ bên trong tiện lợi.", "Shopee Mall"),
                BrandSuggestion("Uniqlo / Muji", "299.000đ – 499.000đ", "Chuẩn chất lượng", "Độ bền đường may cao, thiết kế tối giản.", "Uniqlo / Muji"),
                BrandSuggestion("Charles & Keith", "1.490.000đ – 1.890.000đ", "Cao cấp", "Tote phối da sang trọng cho nàng công sở.", "C&K Store")
            ),
            alternativeIds = listOf("acc_crossbody_black", "acc_cap_navy", "acc_sunglasses")
        ),
        GarmentItem(
            id = "acc_crossbody_black",
            name = "Túi Đeo Chéo Da Cấu Trúc Đen",
            slot = GarmentSlot.ACCESSORY,
            silhouette = GarmentSilhouette.CROSSBODY_BAG,
            primaryColorHex = 0xFF21201F,
            secondaryColorHex = 0xFFC59B5F,
            colorName = "Đen Khóa Vàng",
            pattern = GarmentPattern.SOLID,
            priceVnd = 390_000,
            material = "Da PU Saffiano chống xước, khóa kim loại mờ",
            fitNote = "Dây đeo điều chỉnh độ dài linh hoạt ngang hông",
            stylingTip = "Đường dây đeo chéo giúp chia tỷ lệ thân trên thú vị hơn, vừa gọn nhẹ vừa thời trang.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Juno / Vascara (Nữ)", "450.000đ – 650.000đ", "Tiết kiệm", "Kiểu dáng thanh lịch, nhiều ngăn gọn gàng.", "Juno / Vascara"),
                BrandSuggestion("Pedro", "1.390.000đ – 1.890.000đ", "Cao cấp", "Thiết kế unisex tối giản cực sang.", "Pedro Store"),
                BrandSuggestion("Routine / Lee&Tee", "350.000đ – 550.000đ", "Chuẩn chất lượng", "Phù hợp đi phố hàng ngày.", "Showroom / Mall")
            ),
            alternativeIds = listOf("acc_tote_canvas", "acc_belt_leather", "acc_sunglasses")
        ),
        GarmentItem(
            id = "acc_belt_leather",
            name = "Thắt Lưng Da Bò Khóa Vuông Tối Giản",
            slot = GarmentSlot.ACCESSORY,
            silhouette = GarmentSilhouette.LEATHER_BELT,
            primaryColorHex = 0xFF4A3122,
            secondaryColorHex = 0xFFC59B5F,
            colorName = "Nâu Đậm / Mặt Vàng",
            pattern = GarmentPattern.SOLID,
            priceVnd = 260_000,
            material = "Da bò nguyên tấm dập vân nhẹ, mặt hợp kim không gỉ",
            fitNote = "Bản 3.0cm thanh mảnh chuẩn Smart Casual & Công sở",
            stylingTip = "Quy tắc vàng: chọn màu thắt lưng đồng tông với màu giày da (nâu đi với nâu, đen đi với đen).",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Lata / Tâm Anh", "240.000đ – 380.000đ", "Tiết kiệm", "Da bò thật bền, mặt khóa thanh lịch.", "Tâm Anh / Mall"),
                BrandSuggestion("Owen / Routine", "350.000đ – 490.000đ", "Chuẩn chất lượng", "Thiết kế tối giản dễ phối quần âu & chinos.", "Showroom"),
                BrandSuggestion("Pedro", "990.000đ – 1.390.000đ", "Cao cấp", "Khóa tinh xảo, 2 mặt da đảo màu tiện dụng.", "Pedro Store")
            ),
            alternativeIds = listOf("acc_sunglasses", "acc_crossbody_black", "acc_tote_canvas")
        ),
        GarmentItem(
            id = "acc_sunglasses",
            name = "Kính Mát Gọng Đồi Mồi Chống UV400",
            slot = GarmentSlot.ACCESSORY,
            silhouette = GarmentSilhouette.SUNGLASSES,
            primaryColorHex = 0xFF3E291D,
            secondaryColorHex = 0xFF1A1715,
            colorName = "Nâu Đồi Mồi",
            pattern = GarmentPattern.SOLID,
            priceVnd = 350_000,
            material = "Gọng Acetate nhẹ bền, tròng Polarized chống lóa",
            fitNote = "Dáng mắt vuông bo tròn phù hợp đa số khuôn mặt Á Đông",
            stylingTip = "Hoàn thiện vẻ ngoài ngôi sao khi đi dạo phố nắng hoặc phối cùng blazer tối giản.",
            bodyPreference = null,
            recommendedBrands = listOf(
                BrandSuggestion("Anna / Lily Eyewear", "290.000đ – 450.000đ", "Tiết kiệm", "Nhiều dáng gọng thời thượng hợp mặt nhỏ.", "Kính mắt Anna"),
                BrandSuggestion("Owen / Aldo", "550.000đ – 850.000đ", "Chuẩn chất lượng", "Tròng chống tia UV chuẩn, gọng chắc chắn.", "Mall"),
                BrandSuggestion("Gentle Monster / Ray-Ban", "3.800.000đ – 6.200.000đ", "Cao cấp", "Đẳng cấp thời trang với thiết kế biểu tượng.", "Eyewear Boutique")
            ),
            alternativeIds = listOf("acc_belt_leather", "acc_crossbody_black", "acc_cap_navy")
        )
    )

    private val itemsById: Map<String, GarmentItem> = items.associateBy { it.id }

    fun getItem(id: String): GarmentItem = itemsById.getValue(id)

    fun getAllInSlot(slot: GarmentSlot): List<GarmentItem> = items.filter { it.slot == slot }

    val curatedLooks: List<OutfitLook> = listOf(
        OutfitLook(
            id = "look_student_fresh",
            title = "Phố Thị Năng Động",
            subtitle = "Gọn gàng, dễ mặc mỗi ngày với mức giá sinh viên",
            occasion = "Đi học • Đi chơi • Cà phê",
            styleCategory = StyleCategory.CASUAL,
            recommendedBodyType = BodyType.MALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_tee_ivory"),
                GarmentSlot.BOTTOM to getItem("bot_jeans_blue"),
                GarmentSlot.FOOTWEAR to getItem("shoe_sneaker_white"),
                GarmentSlot.ACCESSORY to getItem("acc_cap_navy")
            )
        ),
        OutfitLook(
            id = "look_weekend_female",
            title = "Nữ Tính Cuối Tuần",
            subtitle = "Tôn dáng chân dài, trẻ trung và ngọt ngào",
            occasion = "Dạo phố • Hẹn hò • Picnic",
            styleCategory = StyleCategory.CASUAL,
            recommendedBodyType = BodyType.FEMALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_crop_blouse"),
                GarmentSlot.BOTTOM to getItem("bot_pleated_skirt"),
                GarmentSlot.FOOTWEAR to getItem("shoe_sneaker_white"),
                GarmentSlot.ACCESSORY to getItem("acc_tote_canvas")
            )
        ),
        OutfitLook(
            id = "look_sport_chic",
            title = "Active Chic Hiện Đại",
            subtitle = "Thoải mái vận động nhưng vẫn giữ nét thời trang",
            occasion = "Cuối tuần • Du lịch • Mua sắm",
            styleCategory = StyleCategory.SPORT,
            recommendedBodyType = BodyType.FEMALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_tee_stripe"),
                GarmentSlot.OUTERWEAR to getItem("outer_denim_jacket"),
                GarmentSlot.BOTTOM to getItem("bot_shorts_sand"),
                GarmentSlot.FOOTWEAR to getItem("shoe_sneaker_white"),
                GarmentSlot.ACCESSORY to getItem("acc_cap_navy")
            )
        ),
        OutfitLook(
            id = "look_nang_tho",
            title = "Nàng Thơ Thanh Xuân",
            subtitle = "Layer cardigan mềm mại kết hợp chân váy lụa rủ",
            occasion = "Cà phê sách • Hẹn hò nhẹ nhàng",
            styleCategory = StyleCategory.MINIMAL,
            recommendedBodyType = BodyType.FEMALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_tee_ivory"),
                GarmentSlot.OUTERWEAR to getItem("outer_cardigan_sage"),
                GarmentSlot.BOTTOM to getItem("bot_midi_skirt"),
                GarmentSlot.FOOTWEAR to getItem("shoe_loafer_suede"),
                GarmentSlot.ACCESSORY to getItem("acc_crossbody_black")
            )
        ),
        OutfitLook(
            id = "look_smart_casual_male",
            title = "Smart Casual Quý Ông",
            subtitle = "Polo dệt kim phối chinos và loafer da lộn lịch lãm",
            occasion = "Đi làm • Gặp khách • Hẹn tối",
            styleCategory = StyleCategory.MINIMAL,
            recommendedBodyType = BodyType.MALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_polo_knit"),
                GarmentSlot.BOTTOM to getItem("bot_chinos_khaki"),
                GarmentSlot.FOOTWEAR to getItem("shoe_loafer_suede"),
                GarmentSlot.ACCESSORY to getItem("acc_belt_leather")
            )
        ),
        OutfitLook(
            id = "look_street_urban",
            title = "Streetwear Bụi Bặm",
            subtitle = "Phối màu xanh rêu & đen carbon cùng sneaker chunky",
            occasion = "Dạo phố tối • Concert • Studio",
            styleCategory = StyleCategory.STREET,
            recommendedBodyType = BodyType.MALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_hoodie_olive"),
                GarmentSlot.BOTTOM to getItem("bot_joggers_black"),
                GarmentSlot.FOOTWEAR to getItem("shoe_sneaker_chunky"),
                GarmentSlot.ACCESSORY to getItem("acc_crossbody_black")
            )
        ),
        OutfitLook(
            id = "look_office_female",
            title = "Chic Công Sở Hiện Đại",
            subtitle = "Blazer camel khoác ngoài sơ mi trắng và quần tây kem",
            occasion = "Văn phòng • Thuyết trình • Gặp đối tác",
            styleCategory = StyleCategory.OFFICE,
            recommendedBodyType = BodyType.FEMALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_oxford_white"),
                GarmentSlot.OUTERWEAR to getItem("outer_blazer_camel"),
                GarmentSlot.BOTTOM to getItem("bot_trousers_ivory"),
                GarmentSlot.FOOTWEAR to getItem("shoe_heel_pointed"),
                GarmentSlot.ACCESSORY to getItem("acc_crossbody_black")
            )
        ),
        OutfitLook(
            id = "look_minimal_office_male",
            title = "Atelier Minimal Công Sở",
            subtitle = "Layer blazer linen lịch thiệp nhưng vẫn thoáng nhẹ",
            occasion = "Công sở • Hội thảo • Tiệc nhẹ",
            styleCategory = StyleCategory.OFFICE,
            recommendedBodyType = BodyType.MALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_oxford_white"),
                GarmentSlot.OUTERWEAR to getItem("outer_blazer_camel"),
                GarmentSlot.BOTTOM to getItem("bot_trousers_charcoal"),
                GarmentSlot.FOOTWEAR to getItem("shoe_chelsea_boot"),
                GarmentSlot.ACCESSORY to getItem("acc_belt_leather")
            )
        ),
        OutfitLook(
            id = "look_evening_luxury_male",
            title = "Quiet Luxury Tiệc Tối",
            subtitle = "Sơ mi lụa đen phối blazer xám than và chelsea boots",
            occasion = "Sự kiện tối • Hẹn hò sang trọng",
            styleCategory = StyleCategory.OFFICE,
            recommendedBodyType = BodyType.MALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_silk_black"),
                GarmentSlot.OUTERWEAR to getItem("outer_blazer_charcoal"),
                GarmentSlot.BOTTOM to getItem("bot_trousers_charcoal"),
                GarmentSlot.FOOTWEAR to getItem("shoe_chelsea_boot"),
                GarmentSlot.ACCESSORY to getItem("acc_sunglasses")
            )
        ),
        OutfitLook(
            id = "look_bomber_weekend",
            title = "Weekend Bomber Khỏe Khoắn",
            subtitle = "Áo thun kẻ Breton khoác bomber navy trẻ trung",
            occasion = "Đi chơi xa • Cà phê cuối tuần",
            styleCategory = StyleCategory.STREET,
            recommendedBodyType = BodyType.MALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_tee_stripe"),
                GarmentSlot.OUTERWEAR to getItem("outer_bomber_navy"),
                GarmentSlot.BOTTOM to getItem("bot_jeans_blue"),
                GarmentSlot.FOOTWEAR to getItem("shoe_sneaker_white"),
                GarmentSlot.ACCESSORY to getItem("acc_sunglasses")
            )
        ),
        OutfitLook(
            id = "look_autumn_atelier_female",
            title = "Atelier Thu Đông Thanh Nhã",
            subtitle = "Áo len yến mạch phối blazer than và quần tây kem",
            occasion = "Công sở cao cấp • Du lịch Đà Lạt",
            styleCategory = StyleCategory.MINIMAL,
            recommendedBodyType = BodyType.FEMALE,
            items = mapOf(
                GarmentSlot.TOP to getItem("top_knit_cream"),
                GarmentSlot.OUTERWEAR to getItem("outer_blazer_charcoal"),
                GarmentSlot.BOTTOM to getItem("bot_trousers_ivory"),
                GarmentSlot.FOOTWEAR to getItem("shoe_chelsea_boot"),
                GarmentSlot.ACCESSORY to getItem("acc_crossbody_black")
            )
        )
    )
}
