package com.example.data

object MarketplaceCatalog {
    val coupons: List<PromoCoupon> = listOf(
        PromoCoupon(
            code = "SHOP10",
            title = "10% Off up to ₹1,500 on orders ₹1,999+",
            minCartInr = 1999L,
            discountInr = 0L,
            percentOff = 10,
            maxDiscountInr = 1500L
        ),
        PromoCoupon(
            code = "MEGA500",
            title = "Flat ₹500 Off on orders ₹4,999+",
            minCartInr = 4999L,
            discountInr = 500L
        ),
        PromoCoupon(
            code = "PLUS200",
            title = "Flat ₹200 Off on orders ₹999+",
            minCartInr = 999L,
            discountInr = 200L
        )
    )

    val curatedProducts: List<CatalogProduct> = listOf(
        CatalogProduct(
            id = "mob_nova_16_pro",
            title = "Nova Phone 16 Pro (Titanium Blue, 256 GB)",
            brand = "NovaTech",
            category = ProductCategory.MOBILES,
            priceInr = 74999L,
            mrpInr = 89999L,
            rating = 4.8,
            reviewCount = 4820,
            sellerName = "SuperComNet",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Pro-grade triple 48MP optical camera system, 120Hz LTPO OLED display, aerospace titanium frame, and all-day 4800mAh fast-charge battery.",
            highlights = listOf(
                "256 GB ROM | 6.3-inch Super Retina XDR Display",
                "48MP + 48MP + 12MP Triple Pro Camera",
                "A18 Pro Neural Chipset with 5G Ultra Wideband",
                "1 Year Manufacturer Warranty"
            ),
            variants = listOf("128 GB", "256 GB", "512 GB"),
            artworkKey = "phone_pro"
        ),
        CatalogProduct(
            id = "mob_pixelwave_9",
            title = "PixelWave 9 Ultra 5G (Obsidian, 128 GB)",
            brand = "PixelWave",
            category = ProductCategory.MOBILES,
            priceInr = 52999L,
            mrpInr = 69999L,
            rating = 4.6,
            reviewCount = 3190,
            sellerName = "RetailNet",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Computational photography powerhouse with 5x telephoto zoom, clean Android experience, and 7 years of OS & security updates.",
            highlights = listOf(
                "12 GB RAM | 128 GB Storage",
                "50MP Main + 48MP Ultrawide + 48MP Telephoto",
                "45W Turbo Wired & Wireless Charging",
                "IP68 Water & Dust Resistance"
            ),
            variants = listOf("128 GB", "256 GB"),
            artworkKey = "phone_pixel"
        ),
        CatalogProduct(
            id = "mob_thunder_x14",
            title = "Thunder X14 5G (Glacier Mint, 256 GB)",
            brand = "Thunder",
            category = ProductCategory.MOBILES,
            priceInr = 24999L,
            mrpInr = 32999L,
            rating = 4.4,
            reviewCount = 9240,
            sellerName = "FlashCart Retail",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "Ultra-smooth 144Hz AMOLED curved display paired with 100W FlashCharge that powers 0 to 100% in 24 minutes.",
            highlights = listOf(
                "8 GB RAM | 256 GB UFS 3.1 Storage",
                "50MP OIS Sony Sensor Camera",
                "5500mAh Battery with 100W Charger in Box"
            ),
            variants = listOf("128 GB", "256 GB"),
            artworkKey = "phone_mint"
        ),
        CatalogProduct(
            id = "elec_sonicpulse_wh",
            title = "SonicPulse WH-1000X Wireless ANC Headphones",
            brand = "SonicPulse",
            category = ProductCategory.ELECTRONICS,
            priceInr = 14990L,
            mrpInr = 24990L,
            rating = 4.7,
            reviewCount = 6150,
            sellerName = "AudioHub Official",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Industry-leading adaptive active noise cancellation with 40 hours of battery life, multipoint Bluetooth 5.3, and plush memory foam earcups.",
            highlights = listOf(
                "40 Hours Playback + 10 min Quick Charge for 5 hrs",
                "Dual-Chip Active Noise Cancellation",
                "Hi-Res LDAC Audio & Spatial Sound",
                "Foldable Travel Case Included"
            ),
            variants = listOf("Matte Black", "Silver Mist", "Midnight Blue"),
            artworkKey = "headphones"
        ),
        CatalogProduct(
            id = "elec_aerobook_14",
            title = "AeroBook Pro 14 OLED (16GB / 512GB SSD)",
            brand = "AeroCompute",
            category = ProductCategory.ELECTRONICS,
            priceInr = 68990L,
            mrpInr = 94990L,
            rating = 4.7,
            reviewCount = 1840,
            sellerName = "TrueCom India",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "Featherweight 1.18 kg anodized aluminum ultrabook with a 2.8K 120Hz OLED display, backlit keyboard, and Wi-Fi 6E.",
            highlights = listOf(
                "16 GB LPDDR5X RAM | 512 GB NVMe Gen4 SSD",
                "14-inch 2.8K OLED 100% DCI-P3 Display",
                "16-Hour Battery Life + 65W USB-C PD",
                "Fingerprint Power Button & FHD Webcam"
            ),
            variants = listOf("16GB / 512GB", "32GB / 1TB"),
            artworkKey = "laptop"
        ),
        CatalogProduct(
            id = "elec_pulsewatch_ultra",
            title = "PulseWatch Ultra AMOLED Smartwatch (46mm)",
            brand = "PulseWear",
            category = ProductCategory.ELECTRONICS,
            priceInr = 4999L,
            mrpInr = 9999L,
            rating = 4.5,
            reviewCount = 11420,
            sellerName = "GadgetZone",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Bright 1000-nit AMOLED sapphire glass smartwatch with dual-band GPS, Bluetooth calling, SpO2 & heart-rate monitoring, and 10-day battery.",
            highlights = listOf(
                "1.43-inch Always-On AMOLED Display",
                "Built-in GPS & 120+ Sports Modes",
                "5ATM Swimproof + Bluetooth Calling"
            ),
            variants = listOf("Graphite Black", "Titanium Orange"),
            artworkKey = "watch"
        ),
        CatalogProduct(
            id = "elec_vortex_monitor",
            title = "Vortex 27-inch 4K IPS Creator & Gaming Monitor",
            brand = "VortexDisplay",
            category = ProductCategory.ELECTRONICS,
            priceInr = 21999L,
            mrpInr = 34500L,
            rating = 4.6,
            reviewCount = 980,
            sellerName = "PixelTech Store",
            assured = true,
            deliveryText = "Free delivery in 3 days",
            description = "Color-calibrated 4K UHD IPS panel with 144Hz refresh rate, USB-C 65W display input, and ergonomic height-adjustable stand.",
            highlights = listOf(
                "3840 x 2160 4K UHD | 99% sRGB",
                "144Hz Refresh Rate & 1ms Response",
                "Dual HDMI 2.1 + DisplayPort + USB-C"
            ),
            variants = listOf("27 inch 4K", "32 inch 4K"),
            artworkKey = "monitor"
        ),
        CatalogProduct(
            id = "fash_strider_sneakers",
            title = "Strider AirMax Pulse Running Sneakers",
            brand = "Strider",
            category = ProductCategory.FASHION,
            priceInr = 3499L,
            mrpInr = 6999L,
            rating = 4.5,
            reviewCount = 7410,
            sellerName = "Strider Official",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Breathable engineered flyknit upper with responsive dual-density foam midsole and high-traction rubber outsole for road runs and daily wear.",
            highlights = listOf(
                "Ultra-Light 240g Responsive Cushioning",
                "Breathable Knit Mesh Upper",
                "10-Day Easy Size Exchange"
            ),
            variants = listOf("UK 7", "UK 8", "UK 9", "UK 10"),
            artworkKey = "sneakers"
        ),
        CatalogProduct(
            id = "fash_nomad_backpack",
            title = "Nomad 45L Weatherproof Tech & Travel Backpack",
            brand = "NomadGear",
            category = ProductCategory.FASHION,
            priceInr = 1899L,
            mrpInr = 3999L,
            rating = 4.6,
            reviewCount = 5320,
            sellerName = "UrbanCarry",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "Cabin-approved travel backpack with dedicated 16-inch padded laptop vault, external USB pass-through, and anti-theft hidden pocket.",
            highlights = listOf(
                "45L Expandable Capacity | Water Resistant",
                "Padded 16-inch Laptop Sleeve",
                "Ergonomic Air-Mesh Back Support"
            ),
            variants = listOf("Charcoal", "Navy Blue", "Olive"),
            artworkKey = "backpack"
        ),
        CatalogProduct(
            id = "fash_auradenim_jacket",
            title = "AuraDenim Vintage Washed Trucker Jacket",
            brand = "AuraDenim",
            category = ProductCategory.FASHION,
            priceInr = 1649L,
            mrpInr = 3499L,
            rating = 4.3,
            reviewCount = 2640,
            sellerName = "AuraApparel",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "100% organic cotton twill denim jacket with classic metal shank buttons, twin chest flap pockets, and relaxed everyday fit.",
            highlights = listOf(
                "100% Pure Cotton 12oz Denim",
                "Pre-Washed Soft Feel, No Shrinkage",
                "Machine Washable"
            ),
            variants = listOf("Size S", "Size M", "Size L", "Size XL"),
            artworkKey = "jacket"
        ),
        CatalogProduct(
            id = "fash_urbancraft_chrono",
            title = "UrbanCraft Classic Leather Chronograph Watch",
            brand = "UrbanCraft",
            category = ProductCategory.FASHION,
            priceInr = 2799L,
            mrpInr = 5995L,
            rating = 4.4,
            reviewCount = 3810,
            sellerName = "ChronoHouse",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Minimalist sunburst dial with Japanese quartz chronograph movement, sapphire-coated mineral glass, and quick-release genuine leather strap.",
            highlights = listOf(
                "42mm Brushed Stainless Steel Case",
                "50m Water Resistant",
                "2 Years International Warranty"
            ),
            variants = listOf("Tan Brown", "Classic Black"),
            artworkKey = "chrono"
        ),
        CatalogProduct(
            id = "home_baristapro_espresso",
            title = "BaristaPro 15-Bar Stainless Espresso Maker",
            brand = "BaristaPro",
            category = ProductCategory.HOME,
            priceInr = 11499L,
            mrpInr = 17999L,
            rating = 4.7,
            reviewCount = 1520,
            sellerName = "KitchenCraft Direct",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "Cafe-style espresso, cappuccino, and latte at home with 15-bar Italian pressure pump, PID temperature control, and steam milk frother wand.",
            highlights = listOf(
                "15-Bar High Pressure Extraction",
                "360° Swivel Stainless Steam Frother",
                "1.5L Removable Transparent Water Tank"
            ),
            variants = listOf("Brushed Steel", "Matte Black"),
            artworkKey = "espresso"
        ),
        CatalogProduct(
            id = "home_aerocrisp_airfryer",
            title = "AeroCrisp Digital Air Fryer 5.5L (1700W)",
            brand = "AeroHome",
            category = ProductCategory.HOME,
            priceInr = 4799L,
            mrpInr = 8999L,
            rating = 4.6,
            reviewCount = 8750,
            sellerName = "HomeNeeds Retail",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Rapid 360° hot-air circulation fries, roasts, bakes, and grills with up to 90% less oil. Features 8 one-touch digital presets and dishwasher-safe basket.",
            highlights = listOf(
                "5.5L Family-Size Non-Stick Basket",
                "LED Touch Display with 8 Presets",
                "Auto Shut-Off & Cool-Touch Handle"
            ),
            variants = listOf("5.5 Litre", "7.0 Litre"),
            artworkKey = "airfryer"
        ),
        CatalogProduct(
            id = "home_nordicloom_bedsheet",
            title = "NordicLoom 400TC Egyptian Cotton Bedsheet Set",
            brand = "NordicLoom",
            category = ProductCategory.HOME,
            priceInr = 1499L,
            mrpInr = 3299L,
            rating = 4.5,
            reviewCount = 4120,
            sellerName = "LoomStudio",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "Breathable sateen-weave 100% combed long-staple cotton king-size bedsheet with 2 matching pillow covers.",
            highlights = listOf(
                "King Size (108 x 108 inches) + 2 Pillow Covers",
                "400 Thread Count Ultra-Soft Sateen Weave",
                "Fade-Resistant Eco-Friendly Dyes"
            ),
            variants = listOf("Ivory Mist", "Sage Green", "Slate Blue"),
            artworkKey = "bedding"
        ),
        CatalogProduct(
            id = "appl_cyclone_vacuum",
            title = "CycloneV12 Cordless Stick Vacuum Cleaner",
            brand = "CycloneHome",
            category = ProductCategory.APPLIANCES,
            priceInr = 16999L,
            mrpInr = 26999L,
            rating = 4.6,
            reviewCount = 2110,
            sellerName = "ApplianceMart",
            assured = true,
            deliveryText = "Free delivery in 2 days",
            description = "28kPa brushless motor suction with HEPA H13 filtration, LED motorized floor brush, and 60-minute detachable battery runtime.",
            highlights = listOf(
                "28,000 Pa Hyper-Suction Brushless Motor",
                "5-Stage HEPA Filtration Captures 99.97% Dust",
                "Converts to Handheld Car & Sofa Vacuum"
            ),
            variants = listOf("Cobalt Silver", "Graphite"),
            artworkKey = "vacuum"
        ),
        CatalogProduct(
            id = "appl_frostcool_fridge",
            title = "FrostCool 320L 3-Star Convertible Smart Fridge",
            brand = "FrostCool",
            category = ProductCategory.APPLIANCES,
            priceInr = 28990L,
            mrpInr = 39990L,
            rating = 4.5,
            reviewCount = 1460,
            sellerName = "MegaAppliances",
            assured = true,
            deliveryText = "Free Scheduled Delivery",
            description = "5-in-1 convertible frost-free double-door refrigerator with twin-cooling inverter compressor and stabilizer-free operation.",
            highlights = listOf(
                "320L Capacity — Ideal for 3–5 Member Families",
                "Digital Inverter Compressor (10 Yr Warranty)",
                "Toughened Glass Shelves & Anti-Bacterial Gasket"
            ),
            variants = listOf("Brushed Inox", "Midnight Steel"),
            artworkKey = "fridge"
        ),
        CatalogProduct(
            id = "bty_glowbotanica_kit",
            title = "GlowBotanica 15% Vitamin C + Hyaluronic Glow Kit",
            brand = "GlowBotanica",
            category = ProductCategory.BEAUTY,
            priceInr = 899L,
            mrpInr = 1699L,
            rating = 4.5,
            reviewCount = 6340,
            sellerName = "PureSkin Official",
            assured = true,
            deliveryText = "Free delivery by Tomorrow",
            description = "Dermatologically tested daily radiance trio with 15% L-Ascorbic Acid serum, barrier-repair moisturizer, and SPF 50 matte sunscreen.",
            highlights = listOf(
                "Paraben-Free, Sulfate-Free & Fragrance-Free",
                "Brightens Dark Spots & Boosts Hydration",
                "Suitable for All Skin Types"
            ),
            variants = listOf("Complete 3-Step Kit", "Serum Only (30ml)"),
            artworkKey = "serum"
        ),
        CatalogProduct(
            id = "sprt_titanflex_dumbbells",
            title = "TitanFlex 24kg Adjustable Dial Dumbbell Pair",
            brand = "TitanFlex",
            category = ProductCategory.SPORTS,
            priceInr = 7999L,
            mrpInr = 13999L,
            rating = 4.7,
            reviewCount = 1930,
            sellerName = "FitGear Pro",
            assured = true,
            deliveryText = "Free delivery in 3 days",
            description = "Space-saving home gym dumbbells replacing 12 weight pairs. Rotate the dial to switch cleanly from 2.5 kg to 24 kg per hand in 1 second.",
            highlights = listOf(
                "12 Weight Increments (2.5 kg to 24 kg)",
                "Anti-Slip Knurled Steel Grip",
                "Includes Heavy-Duty Storage Trays"
            ),
            variants = listOf("Single (24 kg)", "Pair (2 x 24 kg)"),
            artworkKey = "dumbbells"
        )
    )
}
