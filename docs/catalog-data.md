# Данные каталога комплектующих

Каталог содержит 90 записей: по две детали каждого ранга в каждой из девяти категорий.
Файл приложения: `data/src/main/assets/catalog/components.json`. Версия схемы: 2.

Технические параметры приведены для конкретных исполнений и артикулов. Источники — страницы
производителей и их технические документы, проверенные 28 ноября 2026 года.
Ранги C/B/A/S/S+ и стоимость в монетах являются игровыми настройками, согласованными с пользователем.
Это не цены магазинов и не универсальный рейтинг производительности. Класс учитывает сегмент,
поколение и набор возможностей детали; более высокий ранг не означает превосходство каждого отдельного параметра.

| Категория | C | B | A | S | S+ | Всего |
|---|---:|---:|---:|---:|---:|---:|
| Процессоры | 2 | 2 | 2 | 2 | 2 | 10 |
| Видеокарты | 2 | 2 | 2 | 2 | 2 | 10 |
| Оперативная память | 2 | 2 | 2 | 2 | 2 | 10 |
| Материнские платы | 2 | 2 | 2 | 2 | 2 | 10 |
| Накопители SSD/HDD | 2 | 2 | 2 | 2 | 2 | 10 |
| Блоки питания | 2 | 2 | 2 | 2 | 2 | 10 |
| Корпуса | 2 | 2 | 2 | 2 | 2 | 10 |
| Охлаждение процессора | 2 | 2 | 2 | 2 | 2 | 10 |
| Корпусные вентиляторы | 2 | 2 | 2 | 2 | 2 | 10 |

Частоты памяти с XMP/EXPO являются значениями профилей, а не гарантированной скоростью любой сборки.
При сборке проверяются сокет и список CPU для актуальной BIOS. Частоты XMP/EXPO не считаются обязательным условием запуска.
Допуски корпусов зависят от положения радиаторов, вентиляторов и корзин; условия приведены в значениях.
Показатели шума в Sone и дБ(A) оставлены в исходных единицах и напрямую не сравниваются.
Поля specifications/compatibility предназначены для отображения. Для автоматической проверки добавлено поле hardware:
числа с единицами в названиях Metric, наборы признаков Feature и положения радиаторов. Русские строки интерфейса не разбираются.
Отсутствующие технические данные блокируют подтверждение совместимости. Правила описаны в [assembly.md](assembly.md).

Существующие 11 ID сохранены. Общий экран карточки отображает данные выбранного ID без отдельных макетов для моделей.

## Процессоры

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| amd-ryzen-3-4100 | AMD Ryzen 3 4100 | C | 4800 | [Документ 1](https://www.amd.com/en/newsroom/press-releases/2022-3-15-amd-launches-the-ultimate-gaming-processor-brings.html) |
| amd-ryzen-5-5500 | AMD Ryzen 5 5500 | C | 6400 | [Документ 1](https://www.amd.com/en/newsroom/press-releases/2022-3-15-amd-launches-the-ultimate-gaming-processor-brings.html) |
| amd-ryzen-5-5600 | AMD Ryzen 5 5600 | B | 8500 | [Документ 1](https://www.amd.com/en/newsroom/press-releases/2022-3-15-amd-launches-the-ultimate-gaming-processor-brings.html) |
| intel-core-i5-12400f | Intel Core i5-12400F | B | 9600 | [Документ 1](https://www.intel.com/content/www/us/en/products/sku/134587/intel-core-i512400f-processor-18m-cache-up-to-4-40-ghz/specifications.html) |
| amd-ryzen-7-5700x | AMD Ryzen 7 5700X | A | 15000 | [Документ 1](https://www.amd.com/en/newsroom/press-releases/2022-3-15-amd-launches-the-ultimate-gaming-processor-brings.html) |
| intel-core-i5-13400f | Intel Core i5-13400F | A | 18500 | [Документ 1](https://www.intel.com/content/www/us/en/products/sku/230501/intel-core-i513400f-processor-20m-cache-up-to-4-60-ghz/specifications.html) |
| amd-ryzen-7-7800x3d | AMD Ryzen 7 7800X3D | S | 37000 | [Документ 1](https://www.amd.com/en/products/processors/desktops/ryzen/7000-series/amd-ryzen-7-7800x3d.html) |
| intel-core-i7-14700k | Intel Core i7-14700K | S | 41000 | [Документ 1](https://www.intel.com/content/www/us/en/products/sku/236783/intel-core-i7-processor-14700k-33m-cache-up-to-5-60-ghz/specifications.html) |
| amd-ryzen-9-7950x3d | AMD Ryzen 9 7950X3D | S+ | 58000 | [Документ 1](https://shop-us-en.amd.com/amd-ryzen-9-7950x3d-processor/) |
| intel-core-i9-14900k | Intel Core i9-14900K | S+ | 55000 | [Документ 1](https://www.intel.com/content/www/us/en/products/sku/236773/intel-core-i9-processor-14900k-36m-cache-up-to-6-00-ghz/specifications.html) |

## Видеокарты

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| msi-gtx-1650-d6-ventus-xs-ocv1 | GeForce GTX 1650 D6 VENTUS XS OCV1 | C | 11000 | [Документ 1](https://us.msi.com/Graphics-Card/GeForce-GTX-1650-D6-VENTUS-XS-OCV1/Specification) |
| sapphire-pulse-rx-6400 | PULSE Radeon RX 6400 | C | 10500 | [Документ 1](https://www.sapphiretech.com/en/consumer/pulse-radeon-rx-6400-4g-gddr6) |
| msi-geforce-rtx-3060 | GeForce RTX 3060 VENTUS 2X 12G OC | B | 26000 | [Документ 1](https://us.msi.com/Graphics-Card/GeForce-RTX-3060-VENTUS-2X-12G-OC/Specification) |
| sapphire-pulse-rx-6600 | PULSE Radeon RX 6600 | B | 22500 | [Документ 1](https://www.sapphiretech.com/en/consumer/pulse-radeon-rx-6600-8g-gddr6) |
| msi-rtx-4060-ventus-2x-black-8g-oc | GeForce RTX 4060 VENTUS 2X BLACK 8G OC | A | 32000 | [Документ 1](https://storage-asset.msi.com/datasheet/vga/us/GeForce-RTX-4060-VENTUS-2X-BLACK-8G-OC.pdf) |
| sapphire-pulse-rx-7600 | PULSE Radeon RX 7600 | A | 28500 | [Документ 1](https://www.sapphiretech.com/en/consumer/pulse-radeon-rx-7600-8g-gddr6) |
| msi-rtx-4070-super-ventus-2x-oc | GeForce RTX 4070 SUPER 12G VENTUS 2X OC | S | 65000 | [Документ 1](https://www.msi.com/Graphics-Card/GeForce-RTX-4070-SUPER-12G-VENTUS-2X-OC/Specification) |
| sapphire-pulse-rx-7800-xt | PULSE Radeon RX 7800 XT | S | 57000 | [Документ 1](https://www.sapphiretech.com/en/consumer/pulse-radeon-rx-7800-xt-16g-gddr6) |
| msi-rtx-4090-ventus-3x-24g-oc | GeForce RTX 4090 VENTUS 3X 24G OC | S+ | 180000 | [Документ 1](https://de.msi.com/Graphics-Card/GeForce-RTX-4090-VENTUS-3X-24G-OC/Specification) |
| sapphire-pulse-rx-7900-xtx | PULSE Radeon RX 7900 XTX | S+ | 100000 | [Документ 1](https://www.sapphiretech.com/en/consumer/pulse-radeon-rx-7900-xtx-24g-gddr6) |

## Оперативная память

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| kingston-valueram-4gb-2666 | Kingston ValueRAM 4 ГБ DDR4-2666 | C | 1100 | [Документ 1](https://www.kingston.com/datasheets/KVR26N19S6_4.pdf) |
| kingston-valueram-8gb-3200 | Kingston ValueRAM 8 ГБ DDR4-3200 | C | 1800 | [Документ 1](https://www.kingston.com/datasheets/KVR32N22S6_8.pdf) |
| kingston-fury-beast | Kingston FURY Beast 16 ГБ (2×8) DDR4-3200 | B | 4200 | [Документ 1](https://www.kingston.com/datasheets/KF432C16BBK2_16.pdf) |
| kingston-fury-beast-16gb-single-3200 | Kingston FURY Beast 16 ГБ (1×16) DDR4-3200 | B | 3900 | [Документ 1](https://www.kingston.com/datasheets/KF432C16BB_16.pdf) |
| kingston-fury-beast-32gb-3600 | Kingston FURY Beast 32 ГБ DDR4-3600 | A | 7500 | [Документ 1](https://www.kingston.com/datasheets/KF436C18BBK2_32.pdf) |
| kingston-fury-beast-64gb-3600 | Kingston FURY Beast 64 ГБ DDR4-3600 | A | 14000 | [Документ 1](https://www.kingston.com/datasheets/KF436C18BBK2_64.pdf) |
| kingston-fury-beast-32gb-6000 | Kingston FURY Beast 32 ГБ DDR5-6000 | S | 11500 | [Документ 1](https://www.kingston.com/datasheets/KF560C36BBEK2-32.pdf) |
| kingston-fury-beast-64gb-6000 | Kingston FURY Beast 64 ГБ DDR5-6000 | S | 20500 | [Документ 1](https://www.kingston.com/datasheets/KF560C36BBEK2-64.pdf) |
| kingston-fury-beast-32gb-6400 | Kingston FURY Beast 32 ГБ DDR5-6400 | S+ | 15500 | [Документ 1](https://www.kingston.com/datasheets/KF564C32BBEK2-32.pdf) |
| kingston-fury-beast-64gb-6400 | Kingston FURY Beast 64 ГБ DDR5-6400 | S+ | 26000 | [Документ 1](https://www.kingston.com/datasheets/KF564C32BBEK2-64.pdf) |

## Материнские платы

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| msi-a320m-a-pro | MSI A320M-A PRO | C | 4800 | [Документ 1](https://www.msi.com/Motherboard/A320M-A-PRO/Specification) |
| msi-pro-h610m-g-ddr4 | MSI PRO H610M-G DDR4 | C | 6500 | [Документ 1](https://www.msi.com/Motherboard/PRO-H610M-G-DDR4/Specification) |
| msi-b550m-pro-vdh | MSI B550M PRO-VDH | B | 9000 | [Документ 1](https://www.msi.com/Motherboard/B550M-PRO-VDH/Specification) |
| asus-prime-b450m-a-ii | ASUS PRIME B450M-A II | B | 7500 | [Документ 1](https://www.asus.com/us/motherboards-components/motherboards/prime/prime-b450m-a-ii/techspec/) |
| msi-pro-b760m-a-wifi-ddr4 | MSI PRO B760M-A WIFI DDR4 | A | 14500 | [Документ 1](https://jp.msi.com/Motherboard/PRO-B760M-A-WIFI-DDR4/Specification) |
| asus-tuf-gaming-b550-plus | ASUS TUF GAMING B550-PLUS | A | 14000 | [Документ 1](https://www.asus.com/motherboards-components/motherboards/tuf-gaming/tuf-gaming-b550-plus/techspec/) |
| msi-mag-b650-tomahawk-wifi | MSI MAG B650 TOMAHAWK WIFI | S | 25000 | [Документ 1](https://www.msi.com/Motherboard/MAG-B650-TOMAHAWK-WIFI/Specification) |
| asus-tuf-gaming-z790-plus-wifi | ASUS TUF GAMING Z790-PLUS WIFI | S | 30000 | [Документ 1](https://www.asus.com/us/motherboards-components/motherboards/tuf-gaming/tuf-gaming-z790-plus-wifi/techspec/) |
| asus-rog-crosshair-x670e-hero | ASUS ROG CROSSHAIR X670E HERO | S+ | 60000 | [Документ 1](https://rog.asus.com/motherboards/rog-crosshair/rog-crosshair-x670e-hero-model/spec/) |
| asus-rog-maximus-z790-hero | ASUS ROG MAXIMUS Z790 HERO | S+ | 70000 | [Документ 1](https://rog.asus.com/motherboards/rog-maximus/rog-maximus-z790-hero-model/spec/) |

## Накопители SSD/HDD

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| kingston-a400-240gb | Kingston A400 240 ГБ | C | 1900 | [Документ 1](https://www.kingston.com/datasheets/SA400_en.pdf) |
| seagate-barracuda-1tb | Seagate BarraCuda 1 ТБ | C | 3900 | [Документ 1](https://www.seagate.com/www-content/datasheets/pdfs/3-5-barracudaDS1900-11-1806US-en_CA.pdf) |
| wd-blue-sn570-500gb | WD Blue SN570 500 ГБ | B | 4000 | [Документ 1](https://documents.sandisk.com/content/dam/asset-library/en_us/assets/public/western-digital/product/internal-drives/wd-blue-nvme-ssd/product-brief-wd-blue-sn570-nvme-ssd.pdf) |
| wd-blue-sn570 | WD Blue SN570 1 ТБ | B | 6500 | [Документ 1](https://documents.sandisk.com/content/dam/asset-library/en_us/assets/public/western-digital/product/internal-drives/wd-blue-nvme-ssd/product-brief-wd-blue-sn570-nvme-ssd.pdf) |
| samsung-970-evo-plus-1tb | Samsung 970 EVO Plus 1 ТБ | A | 8500 | [Документ 1](https://image.semiconductor.samsung.com/resources/data-sheet/Samsung_NVMe_SSD_970_EVO_Plus_Data_Sheet_Rev.3.0.pdf) |
| samsung-970-evo-plus-2tb | Samsung 970 EVO Plus 2 ТБ | A | 14500 | [Документ 1](https://image.semiconductor.samsung.com/resources/data-sheet/Samsung_NVMe_SSD_970_EVO_Plus_Data_Sheet_Rev.3.0.pdf) |
| samsung-990-pro-1tb | Samsung 990 PRO 1 ТБ | S | 11500 | [Документ 1](https://download.semiconductor.samsung.com/resources/brochure/990_PRO_Series_Brouchure_Web_Version_1.0_230509.pdf) |
| samsung-990-pro-2tb | Samsung 990 PRO 2 ТБ | S | 18500 | [Документ 1](https://download.semiconductor.samsung.com/resources/brochure/990_PRO_Series_Brouchure_Web_Version_1.0_230509.pdf) |
| crucial-t700-1tb | Crucial T700 1 ТБ | S+ | 18000 | [Документ 1](https://www.crucial.com/content/dam/crucial/ssd-products/t700/flyers/product/b2c/crucial-t700-b2c-product-flyer-en.pdf) |
| crucial-t700-2tb | Crucial T700 2 ТБ | S+ | 28000 | [Документ 1](https://www.crucial.com/content/dam/crucial/ssd-products/t700/flyers/product/b2c/crucial-t700-b2c-product-flyer-en.pdf) |

## Блоки питания

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| deepcool-pf400 | DeepCool PF400 | C | 2300 | [Документ 1](https://global.deepcool.com/products/PowerSupplyUnits/powersupplyunits/2021/15142.shtml) |
| msi-mag-a550bn | MSI MAG A550BN | C | 3800 | [Документ 1](https://www.msi.com/Power-Supply/MAG-A550BN/Specification) |
| corsair-cx650 | Corsair CX650 (CP-9020278) | B | 5400 | [Документ 1](https://www.corsair.com/ww/pl/p/psu/cp-9020278-ww/cx-series-cx650-650-watt-80-plus-bronze-atx-power-supply-ww-cp-9020278-ww) |
| corsair-cx750 | Corsair CX750 (CP-9020279) | B | 6500 | [Документ 1](https://www.corsair.com/pl/pl/p/psu/cp-9020279-eu/cx-series-cx750-750-watt-80-plus-bronze-atx-power-supply-eu-cp-9020279-eu) |
| corsair-rm750e-2025 | Corsair RM750e (2025) | A | 9500 | [Документ 1](https://www.corsair.com/us/en/explorer/diy-builder/power-supply-units/corsair-rme-series-2025/) |
| corsair-rm850e-2025 | Corsair RM850e (2025) | A | 11000 | [Документ 1](https://www.corsair.com/us/en/explorer/diy-builder/power-supply-units/corsair-rme-series-2025/) |
| corsair-rm850x-2024 | Corsair RM850x (2024) | S | 14500 | [Документ 1](https://www.corsair.com/newsroom/press-release/corsair-updates-popular-rmx-series-low-noise-power-supplies-with-atx-3-1-compliance-and-native-atx-12v-2x6-connector) |
| corsair-rm1000x-2024 | Corsair RM1000x (2024) | S | 17500 | [Документ 1](https://www.corsair.com/newsroom/press-release/corsair-updates-popular-rmx-series-low-noise-power-supplies-with-atx-3-1-compliance-and-native-atx-12v-2x6-connector) |
| corsair-hx1200i-2025 | Corsair HX1200i (2025) | S+ | 30000 | [Документ 1](https://www.corsair.com/us/en/explorer/diy-builder/power-supply-units/corsair-hxi-series-2025/), [Документ 2](https://www.corsair.com/newsroom/press-release/corsair-showcases-innovative-hardware-at-ces-2025-with-new-cases-psus-ram-and-more) |
| corsair-hx1500i-2025 | Corsair HX1500i (2025) | S+ | 39000 | [Документ 1](https://www.corsair.com/us/en/explorer/diy-builder/power-supply-units/corsair-hxi-series-2025/), [Документ 2](https://www.corsair.com/newsroom/press-release/corsair-showcases-innovative-hardware-at-ces-2025-with-new-cases-psus-ram-and-more) |

## Корпуса

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| deepcool-matrexx-40 | DeepCool MATREXX 40 | C | 3500 | [Документ 1](https://global.deepcool.com/products/Cases/fulltowercases/2021/11876.shtml) |
| zalman-t6 | Zalman T6 | C | 2900 | [Документ 1](https://www.zalman.com/EN/Product/ProductDetail.do?productSeq=133) |
| deepcool-cc560 | DeepCool CC560 | B | 5500 | [Документ 1](https://ru.deepcool.com/products/Cases/CC560-Mid-Tower-ATX-PC-Case/2021/15236.shtml) |
| montech-air-100-lite | Montech AIR 100 LITE | B | 5000 | [Документ 1](https://www.montechpc.com/air-100-lite) |
| corsair-4000d-airflow | Corsair 4000D AIRFLOW | A | 10000 | [Документ 1](https://assets.corsair.com/image/upload/v1684779868/corsairmedia/sys_master/productcontent/WW_4000D_4000D_Airflow_QSG_AB.pdf) |
| nzxt-h5-flow-2022 | NZXT H5 Flow (2022) | A | 9500 | [Документ 1](https://support.nzxt.com/hc/en-us/articles/37734705208347-H5-2022-Series-Specs) |
| fractal-meshify-2 | Fractal Design Meshify 2 | S | 17000 | [Документ 1](https://assets.fractal-design.com/files/uxzbxy2o/production/1b5e72d86317371ecfa754c2f99957b7ae3ce173.pdf) |
| lian-li-lancool-iii | Lian Li LANCOOL III | S | 18000 | [Документ 1](https://lian-li.com/product/lancool-iii/) |
| lian-li-o11-dynamic-evo-xl | Lian Li O11 Dynamic EVO XL | S+ | 27000 | [Документ 1](https://lian-li.com/pl/product/o11-dynamic-evo-xl/) |
| corsair-7000d-airflow | Corsair 7000D AIRFLOW | S+ | 30000 | [Документ 1](https://www.corsair.com/eu/en/p/pc-cases/CC-9011218-WW/7000d-airflow-full-tower-atx-pc-case-black-cc-9011218-ww) |

## Охлаждение процессора

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| arctic-alpine-am4 | ARCTIC Alpine AM4 | C | 900 | [Документ 1](https://www.arctic.de/media/5c/dc/84/1585032731/alpine_am4_spec_sheet_german.pdf) |
| arctic-alpine-17-co | ARCTIC Alpine 17 CO | C | 1100 | [Документ 1](https://www.arctic.de/en/Alpine-17-CO/ACALP00041A) |
| deepcool-ag400 | DeepCool AG400 | B | 2000 | [Документ 1](https://www.deepcool.com/products/Cooling/cpuaircoolers/GAMMAXX-AG400-Single-Tower-CPU-Cooler-1851-1700-AM5/2024/15898.shtml) |
| id-cooling-se-214-xt | ID-COOLING SE-214-XT | B | 1800 | [Документ 1](https://www.idcooling.com/product/detail?id=271&name=SE-214-XT) |
| deepcool-ak400 | DeepCool AK400 | A | 3200 | [Документ 1](https://www.deepcool.com/products/Cooling/cpuaircoolers/AK400-Performance-CPU-Cooler/2021/15222.shtml) |
| coolermaster-hyper-212-halo-black | Cooler Master Hyper 212 Halo Black | A | 4000 | [Документ 1](https://www.coolermaster.com/en-us/products/hyper-212-halo-black.html) |
| noctua-nh-d15 | Noctua NH-D15 | S | 11500 | [Документ 1](https://cdn.noctua.at/media/noctua_nh_d15_infosheet_en_web.pdf) |
| bequiet-dark-rock-pro-5 | be quiet! Dark Rock Pro 5 | S | 10000 | [Документ 1](https://www.bequiet.com/en-eur/products/dark-rock-pro-5) |
| arctic-liquid-freezer-iii-360 | ARCTIC Liquid Freezer III 360 | S+ | 14000 | [Документ 1](https://www.arctic.de/en/Liquid-Freezer-III-360/ACFRE00136A) |
| corsair-h150i-elite-capellix-xt | Corsair iCUE H150i ELITE CAPELLIX XT | S+ | 22000 | [Документ 1](https://www.corsair.com/us/en/p/cpu-coolers/cw-9060070-ww/icue-h150i-elite-capellix-xt-liquid-cpu-cooler) |

## Корпусные вентиляторы

| ID | Комплектующее | Ранг | Монеты | Источник |
|---|---|---|---:|---|
| arctic-p12-pwm | ARCTIC P12 PWM | C | 600 | [Документ 1](https://www.arctic.de/media/8c/5d/bd/1693305992/Spec_Sheet_P12_PWM_EN.pdf) |
| arctic-p14-pwm | ARCTIC P14 PWM | C | 750 | [Документ 1](https://www.arctic.de/en/P14-PWM/P14PWM) |
| bequiet-pure-wings-3-120-pwm | be quiet! Pure Wings 3 120mm PWM | B | 1100 | [Документ 1](https://www.bequiet.com/en-eur/products/pure-wings-3-120mm-pwm) |
| bequiet-pure-wings-3-140-pwm | be quiet! Pure Wings 3 140mm PWM | B | 1300 | [Документ 1](https://www.bequiet.com/en-row/products/pure-wings-3-140mm-pwm) |
| noctua-nf-p12-redux-1700-pwm | Noctua NF-P12 redux-1700 PWM | A | 1800 | [Документ 1](https://cdn.noctua.at/media/noctua_nf_p12_redux_1700_pwm_infosheet_en_web.pdf) |
| noctua-nf-p14s-redux-1500-pwm | Noctua NF-P14s redux-1500 PWM | A | 2000 | [Документ 1](https://www.noctua.at/en/products/nf-p14s-redux-1500-pwm/specifications) |
| noctua-nf-a12x25-pwm | Noctua NF-A12x25 PWM | S | 3200 | [Документ 1](https://cdn.noctua.at/media/noctua_nf_a12x25_pwm_infosheet_en_web.pdf) |
| noctua-nf-a14-pwm | Noctua NF-A14 PWM | S | 3000 | [Документ 1](https://www.noctua.at/en/products/nf-a14-pwm/specifications) |
| noctua-nf-a12x25-g2-pwm | Noctua NF-A12x25 G2 PWM | S+ | 4300 | [Документ 1](https://cdn.noctua.at/media/noctua_nf_a12x25_g2_pwm_infosheet_en_web.pdf) |
| noctua-nf-a14x25-g2-pwm | Noctua NF-A14x25 G2 PWM | S+ | 4500 | [Документ 1](https://www.noctua.at/en/products/nf-a14x25-g2-pwm/specifications) |

Для NH-D15 уточнена текущая высота с вентиляторами: 168 мм по [странице производителя](https://www.noctua.at/en/products/nh-d15/specifications).
Величины в hardware отделены от рангов и игровой стоимости. Внешний JSON-сервис пока не подключён.
