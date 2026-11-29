package com.example.pocketpcworkshop.data.orders;

import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.orders.OrderTemplate;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.*;
/** Feasible catalog-specific reference configurations. Business rules remain in domain. */
public final class CatalogOrderTemplates {
    private CatalogOrderTemplates() { }
    private static final String[][] IDS = {
        {"amd-ryzen-3-4100","msi-gtx-1650-d6-ventus-xs-ocv1","kingston-valueram-8gb-3200","msi-a320m-a-pro","kingston-a400-240gb","deepcool-pf400","deepcool-matrexx-40","arctic-alpine-am4","arctic-p12-pwm"},
        {"amd-ryzen-5-5600","msi-geforce-rtx-3060","kingston-fury-beast","msi-b550m-pro-vdh","wd-blue-sn570","corsair-cx650","montech-air-100-lite","deepcool-ag400","bequiet-pure-wings-3-120-pwm"},
        {"amd-ryzen-7-5700x","msi-rtx-4060-ventus-2x-black-8g-oc","kingston-fury-beast-32gb-3600","asus-tuf-gaming-b550-plus","samsung-970-evo-plus-1tb","corsair-rm750e-2025","corsair-4000d-airflow","deepcool-ak400","noctua-nf-p12-redux-1700-pwm"},
        {"amd-ryzen-7-7800x3d","msi-rtx-4070-super-ventus-2x-oc","kingston-fury-beast-32gb-6000","msi-mag-b650-tomahawk-wifi","samsung-990-pro-1tb","corsair-rm850x-2024","fractal-meshify-2","noctua-nh-d15","noctua-nf-a12x25-pwm"},
        {"amd-ryzen-9-7950x3d","msi-rtx-4090-ventus-3x-24g-oc","kingston-fury-beast-64gb-6400","asus-rog-crosshair-x670e-hero","crucial-t700-1tb","corsair-hx1200i-2025","corsair-7000d-airflow","arctic-liquid-freezer-iii-360","noctua-nf-a12x25-g2-pwm"}
    };
    public static List<OrderTemplate> create(CatalogRepository catalog) {
        List<OrderTemplate> result=new ArrayList<>();
        for (Rank rank:Rank.values()) {
            Map<ComponentCategory,Component> parts=new EnumMap<>(ComponentCategory.class);
            for (String id:IDS[rank.ordinal()]) {
                Component part=catalog.findComponent(id);
                if(part==null) throw new IllegalArgumentException("Missing order reference component: "+id);
                parts.put(part.getCategory(),part);
            }
            result.add(new OrderTemplate(rank,parts));
        }
        return Collections.unmodifiableList(result);
    }
}
