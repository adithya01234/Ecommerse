package com.auracart.config;

import com.auracart.model.Product;
import com.auracart.repository.OrderRepository;
import com.auracart.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds curated products segregated into 10 distinct Collections.
 * Each product uses a unique image (1 image = 1 product).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;

    public DataInitializer(ProductRepository productRepo, OrderRepository orderRepo) {
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
    }

    private record CollectionSpec(
            String collectionName,
            String category,
            String[] itemNames,
            String[] images,
            int basePrice,
            String summaryTemplate
    ) {}

    @Override
    public void run(String... args) {
        if (productRepo.count() > 0) {
            return;
        }

        // 1 product per unique image across 10 collections
        List<CollectionSpec> collections = List.of(
                new CollectionSpec(
                        "Audio Studio", "Audio",
                        new String[]{
                                "Studio Pro Over-Ear Headphones",
                                "On-Ear Wireless Studio Headphones",
                                "Pro ANC Wireless Earbuds",
                                "Open-Fit Wireless Earbuds",
                                "USB-C Acoustic Wired Earphones",
                                "Clip Portable Bluetooth Speaker",
                                "Studio Reference Bookshelf Speaker"
                        },
                        new String[]{
                                "/images/headphones.jpg",
                                "/images/gaming-headset.jpg",
                                "/images/earbuds.jpg",
                                "/images/airpods-open.jpg",
                                "/images/earpods-usbc.jpg",
                                "/images/speaker.jpg",
                                "/images/studio-monitor.jpg"
                        },
                        119, "Tuned acoustic hardware in the %s collection with crisp clarity and low distortion."
                ),
                new CollectionSpec(
                        "Smart Wearables", "Wearables",
                        new String[]{
                                "Series 12 GPS Smartwatch (42mm)",
                                "Sport Loop GPS Watch (40mm)",
                                "Pulse Screenless Fitness Band",
                                "Titanium Smart Health Ring"
                        },
                        new String[]{
                                "/images/smartwatch.jpg",
                                "/images/sport-watch.jpg",
                                "/images/fitness-band.png",
                                "/images/smart-ring.jpg"
                        },
                        149, "Lightweight wearable from %s featuring heart-rate telemetry and multi-day battery life."
                ),
                new CollectionSpec(
                        "Desk & Workspace", "Workspace",
                        new String[]{
                                "Compact Multi-Device Keyboard",
                                "27-Inch QHD 180Hz Monitor",
                                "Paperwhite 16GB E-Ink Reader",
                                "Ceramic Ambient Desk Lamp",
                                "Digital Precision Desk Scale"
                        },
                        new String[]{
                                "/images/keyboard.jpg",
                                "/images/gaming-monitor.jpg",
                                "/images/kindle-slate.jpg",
                                "/images/desk-lamp.jpg",
                                "/images/desk-scale.jpg"
                        },
                        69, "Minimalist workstation gear from %s crafted for quiet comfort and all-day focus."
                ),
                new CollectionSpec(
                        "Carry & Travel", "Accessories",
                        new String[]{
                                "Active Gear Gym & Commuter Pack",
                                "Structured Weekender Tote Bag",
                                "Tactical Utility Carry Vest",
                                "Portable Digital Tire & Gear Inflator"
                        },
                        new String[]{
                                "/images/carry-gear.jpg",
                                "/images/travel-bag.jpg",
                                "/images/utility-pack.jpg",
                                "/images/tire-inflator.jpg"
                        },
                        59, "Weather-resistant everyday carry piece in %s with padded tech compartments."
                ),
                new CollectionSpec(
                        "Charging & Power", "Accessories",
                        new String[]{
                                "Smart Trickle Power Charger",
                                "Boost 1000A Portable Power Pack",
                                "Dual Pocket Rechargeable Power Bank",
                                "Digital Benchtop Power Station",
                                "Digital Tire & Voltage Gauge"
                        },
                        new String[]{
                                "/images/smart-charger.jpg",
                                "/images/jump-starter.jpg",
                                "/images/power-bank.jpg",
                                "/images/power-station.jpg",
                                "/images/digital-gauge.jpg"
                        },
                        44, "High-efficiency power delivery gear from %s with thermal protection."
                ),
                new CollectionSpec(
                        "Smart Home", "Smart Home",
                        new String[]{
                                "Echo Dot Max Smart Speaker",
                                "Echo Spot Smart Alarm Clock",
                                "4K Streaming Media Stick",
                                "4K Smart OLED Living Room Display",
                                "Acoustic & Living Wall Frame"
                        },
                        new String[]{
                                "/images/smart-speaker.jpg",
                                "/images/smart-clock.jpg",
                                "/images/roku-stick.jpg",
                                "/images/smart-tv.jpg",
                                "/images/home-decor.jpg"
                        },
                        49, "Connected living upgrade from %s designed for calm, automated routines."
                ),
                new CollectionSpec(
                        "Gaming Gear", "Gaming",
                        new String[]{
                                "RGB Gaming Desktop & Peripheral Rig",
                                "DualSense Wireless Gaming Controller",
                                "Xbox Wireless Pro Gamepad",
                                "Portable Dual-Mode Gaming Handheld",
                                "Standalone Spatial VR Headset",
                                "RGB Precision Tower Cooling Fan"
                        },
                        new String[]{
                                "/images/pc-setup.jpg",
                                "/images/pro-controller.jpg",
                                "/images/xbox-controller.jpg",
                                "/images/handheld-console.jpg",
                                "/images/vr-headset.jpg",
                                "/images/air-purifier.jpg"
                        },
                        69, "Responsive esports-grade hardware in %s tuned for zero-lag precision."
                ),
                new CollectionSpec(
                        "Creator Studio", "Creator",
                        new String[]{
                                "4K Short-Throw Studio Projector",
                                "Studio Cinema Soundbar",
                                "Rugged Portable NVMe SSD",
                                "Creator Workstation Tower PC",
                                "Dual-Beam LED Studio Key Light"
                        },
                        new String[]{
                                "/images/projector-cam.jpg",
                                "/images/soundbar.jpg",
                                "/images/portable-ssd.jpg",
                                "/images/desktop-pc.jpg",
                                "/images/key-light.jpg"
                        },
                        89, "Studio-grade production tool from %s built for sharp video and crisp voice capture."
                ),
                new CollectionSpec(
                        "Mobile Essentials", "Accessories",
                        new String[]{
                                "Magnetic MagSafe Armor Case",
                                "MagSafe Magnetic Car Vent Mount",
                                "Bluetooth Item Tracker (4-Pack)",
                                "Slim Bluetooth Wallet Tracker",
                                "4K Streaming TV Stick Plus"
                        },
                        new String[]{
                                "/images/magsafe-case.jpg",
                                "/images/magsafe-mount.jpg",
                                "/images/airtag-pack.jpg",
                                "/images/tracker-wallet.jpg",
                                "/images/usb-hub.jpg"
                        },
                        29, "Everyday pocket companion from %s engineered for slim protection and magnetic snap."
                ),
                new CollectionSpec(
                        "Wellness & Recovery", "Wellness",
                        new String[]{
                                "FreeSip Insulated Bottle (24oz)",
                                "Sport Insulated Bottle (40oz)",
                                "Insulated Desk Tumbler (20oz)",
                                "Heated Pocket Recovery Pod",
                                "Blue-Light Eyewear & Accessories Kit",
                                "Neoprene Recovery Dumbbell Pair"
                        },
                        new String[]{
                                "/images/smart-bottle.jpg",
                                "/images/sport-bottle.jpg",
                                "/images/desk-tumbler.jpg",
                                "/images/pocket-recovery.jpg",
                                "/images/glasses-accessories.jpg",
                                "/images/dumbbells.jpg"
                        },
                        34, "Ergonomic recovery essential from %s supporting healthy daily work habits."
                )
        );

        List<Product> batch = new ArrayList<>(52);

        for (int c = 0; c < collections.size(); c++) {
            CollectionSpec spec = collections.get(c);
            for (int t = 0; t < spec.itemNames().length; t++) {
                String name = spec.itemNames()[t];
                String image = spec.images()[t];
                String description = String.format(spec.summaryTemplate(), spec.collectionName());

                int priceValue = spec.basePrice() + (t * 25);
                BigDecimal price = new BigDecimal(priceValue + ".00");
                int stock = 10 + ((c * 3 + t * 7) % 30);
                boolean featured = (t == 0);

                batch.add(new Product(
                        name,
                        spec.category(),
                        spec.collectionName(),
                        description,
                        price,
                        stock,
                        image,
                        featured
                ));
            }
        }

        productRepo.saveAll(batch);
    }
}
