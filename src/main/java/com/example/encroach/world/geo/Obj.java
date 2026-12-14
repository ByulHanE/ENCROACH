package com.example.encroach.world.geo;

import com.example.encroach.block.prop.PropShapes2;
import com.example.encroach.block.prop.PropShapes3;
import com.example.encroach.block.prop.PropShapes4;
import com.example.encroach.block.prop.PropShapes5;
import com.example.encroach.block.prop.PropShapes6;
import com.example.encroach.block.prop.PropShapes7;
import com.example.encroach.block.prop.PropShapes8;
import com.example.encroach.block.prop.PropShapes9;
import com.example.encroach.block.prop.PropShapes10;
import com.example.encroach.block.prop.PropShapes11;
import com.example.encroach.block.prop.PropShapes12;
import com.example.encroach.block.prop.PropShapes13;
import com.example.encroach.block.prop.PropShapes14;
import com.example.encroach.world.city.Pal;

/**
 * 여러 칸 오브젝트를 열(x, z) 단위 생성에 놓는 도우미.
 * 방향 0 북 1 동 2 남 3 서. 원점 = 부품 (0,0,0) 자리, 칸 (i, j, k) 를 방향대로 돌림 (MultiPropBlock.posOf 와 같음).
 */
public final class Obj {
    private Obj() {}

    public record Kind(short[] ids, int w, int h, int d, boolean[] valid) {
        public int n() { return w * h * d; }
    }
    static Kind k(short[] ids, int w, int h, int d, int[] parts) {
        boolean[] v = new boolean[w * h * d];
        for (int p : parts) v[p] = true;
        return new Kind(ids, w, h, d, v);
    }
    public static final Kind TRAFFIC_LIGHT = k(Pal.TRAFFIC_LIGHT, 1, 3, 1, PropShapes2.TRAFFIC_LIGHT_PARTS),
            STREET_LAMP = k(Pal.STREET_LAMP, 1, 8, 2, PropShapes2.STREET_LAMP_PARTS),
            BUS_STOP = k(Pal.BUS_STOP, 3, 2, 1, PropShapes2.BUS_STOP_PARTS),
            BENCH = k(Pal.PARK_BENCH, 2, 1, 1, PropShapes2.PARK_BENCH_PARTS),
            BARRIER = k(Pal.JERSEY_BARRIER, 2, 1, 1, PropShapes2.JERSEY_BARRIER_PARTS),
            POWER_POLE = k(Pal.POWER_POLE, 1, 5, 1, PropShapes2.POWER_POLE_PARTS),
            METER = k(Pal.PARKING_METER, 1, 2, 1, PropShapes2.PARKING_METER_PARTS),
            SEDAN = k(Pal.WRECKED_SEDAN, 3, 2, 6, PropShapes2.WRECKED_SEDAN_PARTS),
            POLICE_CAR = k(Pal.WRECKED_POLICE_CAR, 3, 2, 6, PropShapes2.WRECKED_POLICE_CAR_PARTS),
            AMBULANCE = k(Pal.WRECKED_AMBULANCE, 3, 3, 7, PropShapes2.WRECKED_AMBULANCE_PARTS),
            FIRE_TRUCK = k(Pal.WRECKED_FIRE_TRUCK, 4, 3, 12, PropShapes2.WRECKED_FIRE_TRUCK_PARTS),
            BUS = k(Pal.WRECKED_BUS, 4, 4, 13, PropShapes2.WRECKED_BUS_PARTS),
            CHALKBOARD = k(Pal.CHALKBOARD, 3, 2, 1, PropShapes2.CHALKBOARD_PARTS),
            HOSPITAL_BED = k(Pal.HOSPITAL_BED, 1, 1, 2, PropShapes2.HOSPITAL_BED_PARTS),
            IV_STAND = k(Pal.IV_STAND, 1, 2, 1, PropShapes2.IV_STAND_PARTS),
            STORE_SHELF = k(Pal.STORE_SHELF, 1, 2, 1, PropShapes2.STORE_SHELF_PARTS),
            CHECKOUT = k(Pal.CHECKOUT_COUNTER, 1, 2, 2, PropShapes2.CHECKOUT_COUNTER_PARTS),
            GAS_PUMP = k(Pal.GAS_PUMP, 1, 2, 1, PropShapes2.GAS_PUMP_PARTS),
            POLICE_SIGN = k(Pal.POLICE_SIGN, 3, 1, 1, PropShapes2.POLICE_SIGN_PARTS),
            FIRE_SIGN = k(Pal.FIRE_SIGN, 3, 1, 1, PropShapes2.FIRE_SIGN_PARTS),
            HOSPITAL_SIGN = k(Pal.HOSPITAL_SIGN, 3, 1, 1, PropShapes2.HOSPITAL_SIGN_PARTS),
            MARKET_SIGN = k(Pal.MARKET_SIGN, 3, 1, 1, PropShapes2.MARKET_SIGN_PARTS),
            HIGHWAY_SIGN = k(Pal.HIGHWAY_SIGN, 3, 3, 1, PropShapes2.HIGHWAY_SIGN_PARTS),
            ROUTE_MARKER = k(Pal.ROUTE_MARKER, 1, 2, 1, PropShapes2.ROUTE_MARKER_PARTS),
            ESCALATOR = k(Pal.ESCALATOR, 2, 7, 9, PropShapes2.ESCALATOR_PARTS),
            MANNEQUIN = k(Pal.MANNEQUIN, 1, 2, 1, PropShapes2.MANNEQUIN_PARTS),
            CLOTHES_RACK = k(Pal.CLOTHES_RACK, 2, 1, 1, PropShapes2.CLOTHES_RACK_PARTS),
            MALL_KIOSK = k(Pal.MALL_KIOSK, 2, 2, 2, PropShapes2.MALL_KIOSK_PARTS),
            MALL_DIRECTORY = k(Pal.MALL_DIRECTORY, 1, 2, 1, PropShapes2.MALL_DIRECTORY_PARTS),
            MALL_SIGN = k(Pal.MALL_SIGN, 3, 1, 1, PropShapes2.MALL_SIGN_PARTS),
            DRINK_COOLER = k(Pal.DRINK_COOLER, 1, 3, 1, PropShapes2.DRINK_COOLER_PARTS),
            SNACK_WALL_SHELF = k(Pal.SNACK_WALL_SHELF, 1, 3, 1, PropShapes2.SNACK_WALL_SHELF_PARTS),
            GONDOLA_SHELF = k(Pal.GONDOLA_SHELF, 1, 2, 1, PropShapes2.GONDOLA_SHELF_PARTS),
            GONDOLA_END = k(Pal.GONDOLA_END, 1, 2, 1, PropShapes2.GONDOLA_END_PARTS),
            OPEN_CASE = k(Pal.OPEN_CASE, 1, 2, 1, PropShapes2.OPEN_CASE_PARTS),
            ICE_FREEZER = k(Pal.ICE_FREEZER, 2, 1, 1, PropShapes2.ICE_FREEZER_PARTS),
            POS_COUNTER = k(Pal.POS_COUNTER, 1, 2, 1, PropShapes2.POS_COUNTER_PARTS),
            STORE_COUNTER = k(Pal.STORE_COUNTER, 1, 2, 1, PropShapes2.STORE_COUNTER_PARTS),
            CIGARETTE_CABINET = k(Pal.CIGARETTE_CABINET, 1, 2, 1, PropShapes2.CIGARETTE_CABINET_PARTS),
            MICROWAVE_STATION = k(Pal.MICROWAVE_STATION, 1, 2, 1, PropShapes2.MICROWAVE_STATION_PARTS),
            HOT_WATER_STATION = k(Pal.HOT_WATER_STATION, 1, 2, 1, PropShapes2.HOT_WATER_STATION_PARTS),
            TUNNEL_SIGN = k(Pal.TUNNEL_SIGN, 3, 1, 1, PropShapes2.TUNNEL_SIGN_PARTS),
            SUBWAY_SIGN = k(Pal.SUBWAY_SIGN, 1, 3, 1, PropShapes2.SUBWAY_SIGN_PARTS),
            TICKET_MACHINE = k(Pal.TICKET_MACHINE, 1, 2, 1, PropShapes2.TICKET_MACHINE_PARTS),
            ROUTE_MAP = k(Pal.ROUTE_MAP, 2, 2, 1, PropShapes2.ROUTE_MAP_PARTS),
            DEPARTURE_BOARD = k(Pal.DEPARTURE_BOARD, 2, 1, 1, PropShapes2.DEPARTURE_BOARD_PARTS);
    /** 실내 여러 칸 오브젝트 */
    public static final Kind
            TOILET = k(Pal.TOILET, 1, 2, 1, PropShapes2.TOILET_PARTS),
            BATHTUB = k(Pal.BATHTUB, 1, 1, 2, PropShapes2.BATHTUB_PARTS),
            VANITY_SINK = k(Pal.VANITY_SINK, 1, 2, 1, PropShapes2.VANITY_SINK_PARTS),
            RESTROOM_STALL = k(Pal.RESTROOM_STALL, 1, 2, 1, PropShapes2.RESTROOM_STALL_PARTS),
            URINAL = k(Pal.URINAL, 1, 2, 1, PropShapes2.URINAL_PARTS),
            KITCHEN_SINK = k(Pal.KITCHEN_SINK, 1, 2, 1, PropShapes2.KITCHEN_SINK_PARTS),
            COUCH = k(Pal.COUCH, 2, 1, 1, PropShapes2.SOFA_PARTS),
            FLAT_TV = k(Pal.FLAT_TV, 1, 2, 1, PropShapes2.FLAT_TV_PARTS),
            FLOOR_LAMP = k(Pal.FLOOR_LAMP, 1, 2, 1, PropShapes2.FLOOR_LAMP_PARTS),
            NIGHTSTAND = k(Pal.NIGHTSTAND, 1, 2, 1, PropShapes2.NIGHTSTAND_PARTS),
            WARDROBE = k(Pal.WARDROBE, 1, 2, 1, PropShapes2.WARDROBE_PARTS),
            COAT_RACK = k(Pal.COAT_RACK, 1, 2, 1, PropShapes2.COAT_RACK_PARTS),
            DINING_TABLE = k(Pal.DINING_TABLE, 2, 2, 1, PropShapes2.DINING_TABLE_PARTS),
            DINING_CHAIR = k(Pal.DINING_CHAIR, 1, 2, 1, PropShapes2.DINING_CHAIR_PARTS),
            CUBICLE_DESK = k(Pal.CUBICLE_DESK, 1, 2, 1, PropShapes2.CUBICLE_DESK_PARTS),
            OFFICE_DESK = k(Pal.OFFICE_DESK, 2, 2, 1, PropShapes2.OFFICE_DESK_PARTS),
            MEETING_TABLE = k(Pal.MEETING_TABLE, 2, 1, 2, PropShapes2.MEETING_TABLE_PARTS),
            WHITEBOARD = k(Pal.WHITEBOARD, 2, 2, 1, PropShapes2.WHITEBOARD_PARTS);
    /** 회사 로고 간판 (번호 = Brands 회사 번호) */
    public static final Kind[] LOGO = {
            k(Pal.LOGO_HALCYON, 5, 2, 1, PropShapes2.LOGO_HALCYON_PARTS),
            k(Pal.LOGO_NORTHRIVER, 3, 3, 1, PropShapes2.LOGO_NORTHRIVER_PARTS),
            k(Pal.LOGO_CORVANE, 3, 3, 1, PropShapes2.LOGO_CORVANE_PARTS),
            k(Pal.LOGO_PELLMARK, 3, 3, 1, PropShapes2.LOGO_PELLMARK_PARTS),
            k(Pal.LOGO_ORISON, 5, 1, 1, PropShapes2.LOGO_ORISON_PARTS),
            k(Pal.LOGO_MERIDIAN, 3, 3, 1, PropShapes2.LOGO_MERIDIAN_PARTS),
            k(Pal.LOGO_ARCHE, 3, 3, 1, PropShapes2.LOGO_ARCHE_PARTS),
            k(Pal.LOGO_KESTREL, 3, 3, 1, PropShapes2.LOGO_KESTREL_PARTS),
            k(Pal.LOGO_TALLIS, 5, 1, 1, PropShapes2.LOGO_TALLIS_PARTS),
            k(Pal.LOGO_IRONVALE, 3, 3, 1, PropShapes2.LOGO_IRONVALE_PARTS),
            k(Pal.LOGO_REDFORGE, 3, 3, 1, PropShapes2.LOGO_REDFORGE_PARTS),
            k(Pal.LOGO_BOREALIS, 4, 3, 1, PropShapes2.LOGO_BOREALIS_PARTS),
            k(Pal.LOGO_SOLENNE, 5, 2, 1, PropShapes2.LOGO_SOLENNE_PARTS),
            k(Pal.LOGO_GOLDFIELD, 6, 2, 1, PropShapes2.LOGO_GOLDFIELD_PARTS),
            k(Pal.LOGO_BRAMBLE, 4, 1, 1, PropShapes2.LOGO_BRAMBLE_PARTS),
            k(Pal.LOGO_LUMENTRA, 4, 3, 1, PropShapes2.LOGO_LUMENTRA_PARTS),
            k(Pal.LOGO_QUILLON, 3, 3, 1, PropShapes2.LOGO_QUILLON_PARTS),
            k(Pal.LOGO_TIDEWELL, 5, 2, 1, PropShapes2.LOGO_TIDEWELL_PARTS),
            k(Pal.LOGO_CROSSWIND, 5, 1, 1, PropShapes2.LOGO_CROSSWIND_PARTS),
            k(Pal.LOGO_VELAMED, 3, 3, 1, PropShapes2.LOGO_VELAMED_PARTS),
            k(Pal.LOGO_CORINTH, 3, 3, 1, PropShapes2.LOGO_CORINTH_PARTS)};
    public static final Kind[] STORE_SIGN = {k(Pal.STORE_SIGN_ZIPLO, 6, 1, 1, PropShapes2.STORE_SIGN_ZIPLO_PARTS), k(Pal.STORE_SIGN_MINUTEBOX, 6, 1, 1, PropShapes2.STORE_SIGN_MINUTEBOX_PARTS), k(Pal.STORE_SIGN_LUMO, 6, 1, 1, PropShapes2.STORE_SIGN_LUMO_PARTS), k(Pal.STORE_SIGN_CUBIQ, 6, 1, 1, PropShapes2.STORE_SIGN_CUBIQ_PARTS)};
    public static final Kind[] STORE_PYLON = {k(Pal.STORE_PYLON_ZIPLO, 2, 4, 1, PropShapes2.STORE_PYLON_ZIPLO_PARTS), k(Pal.STORE_PYLON_MINUTEBOX, 2, 4, 1, PropShapes2.STORE_PYLON_MINUTEBOX_PARTS), k(Pal.STORE_PYLON_LUMO, 2, 4, 1, PropShapes2.STORE_PYLON_LUMO_PARTS), k(Pal.STORE_PYLON_CUBIQ, 2, 4, 1, PropShapes2.STORE_PYLON_CUBIQ_PARTS)};
    /** 주유소 브랜드 기둥 간판 (Brands.ENERGY 순서) */
    // v3-8
    public static final Kind AIR_STATION = k(Pal.AIR_STATION, 1, 2, 1, PropShapes2.AIR_STATION_PARTS);
    public static final Kind PROPANE_CAGE = k(Pal.PROPANE_CAGE, 2, 2, 1, PropShapes2.PROPANE_CAGE_PARTS);
    public static final Kind ICE_CHEST = k(Pal.ICE_CHEST, 2, 2, 1, PropShapes2.ICE_CHEST_PARTS);
    public static final Kind AUTO_DOOR = k(Pal.AUTO_DOOR, 3, 3, 1, PropShapes2.AUTO_DOOR_PARTS);
    public static final Kind STORE_AWNING = k(Pal.STORE_AWNING, 3, 1, 2, PropShapes2.STORE_AWNING_PARTS);
    public static final Kind PATIO_SET = k(Pal.PATIO_SET, 3, 3, 1, PropShapes2.PATIO_SET_PARTS);
    public static final Kind MALL_CANOPY = k(Pal.MALL_CANOPY, 5, 1, 3, PropShapes2.MALL_CANOPY_PARTS);
    public static final Kind SHOP_COUNTER = k(Pal.SHOP_COUNTER, 1, 2, 1, PropShapes2.SHOP_COUNTER_PARTS);
    public static final Kind CLOTHES_WALL = k(Pal.CLOTHES_WALL, 1, 3, 1, PropShapes2.CLOTHES_WALL_PARTS);
    public static final Kind FITTING_ROOM = k(Pal.FITTING_ROOM, 1, 3, 1, PropShapes2.FITTING_ROOM_PARTS);
    public static final Kind SHOE_WALL = k(Pal.SHOE_WALL, 1, 3, 1, PropShapes2.SHOE_WALL_PARTS);
    public static final Kind SHOE_BENCH = k(Pal.SHOE_BENCH, 1, 2, 1, PropShapes2.SHOE_BENCH_PARTS);
    public static final Kind TV_WALL = k(Pal.TV_WALL, 1, 3, 1, PropShapes2.TV_WALL_PARTS);
    public static final Kind BOOK_SHELF = k(Pal.BOOK_SHELF, 1, 3, 1, PropShapes2.BOOK_SHELF_PARTS);
    public static final Kind CAFE_COUNTER = k(Pal.CAFE_COUNTER, 1, 2, 1, PropShapes2.CAFE_COUNTER_PARTS);
    public static final Kind PASTRY_CASE = k(Pal.PASTRY_CASE, 1, 2, 1, PropShapes2.PASTRY_CASE_PARTS);
    public static final Kind KITCHEN_PASS = k(Pal.KITCHEN_PASS, 1, 2, 1, PropShapes2.KITCHEN_PASS_PARTS);
    public static final Kind TOY_SHELF = k(Pal.TOY_SHELF, 1, 3, 1, PropShapes2.TOY_SHELF_PARTS);
    public static final Kind BEAUTY_SHELF = k(Pal.BEAUTY_SHELF, 1, 3, 1, PropShapes2.BEAUTY_SHELF_PARTS);
    public static final Kind BEAUTY_TABLE = k(Pal.BEAUTY_TABLE, 1, 2, 1, PropShapes2.BEAUTY_TABLE_PARTS);
    public static final Kind SPORT_RACK = k(Pal.SPORT_RACK, 1, 3, 1, PropShapes2.SPORT_RACK_PARTS);
    public static final Kind MALL_SIGN_VESTORA = k(Pal.MALL_SIGN_VESTORA, 5, 1, 1, PropShapes2.MALL_SIGN_VESTORA_PARTS);
    public static final Kind MALL_SIGN_KICKLANE = k(Pal.MALL_SIGN_KICKLANE, 5, 1, 1, PropShapes2.MALL_SIGN_KICKLANE_PARTS);
    public static final Kind MALL_SIGN_VOLTIQ = k(Pal.MALL_SIGN_VOLTIQ, 5, 1, 1, PropShapes2.MALL_SIGN_VOLTIQ_PARTS);
    public static final Kind MALL_SIGN_INKBERRY = k(Pal.MALL_SIGN_INKBERRY, 5, 1, 1, PropShapes2.MALL_SIGN_INKBERRY_PARTS);
    public static final Kind MALL_SIGN_MOKKALOOP = k(Pal.MALL_SIGN_MOKKALOOP, 5, 1, 1, PropShapes2.MALL_SIGN_MOKKALOOP_PARTS);
    public static final Kind MALL_SIGN_NOODLARK = k(Pal.MALL_SIGN_NOODLARK, 5, 1, 1, PropShapes2.MALL_SIGN_NOODLARK_PARTS);
    public static final Kind MALL_SIGN_TOYBLOOM = k(Pal.MALL_SIGN_TOYBLOOM, 5, 1, 1, PropShapes2.MALL_SIGN_TOYBLOOM_PARTS);
    public static final Kind MALL_SIGN_LUMIESSE = k(Pal.MALL_SIGN_LUMIESSE, 5, 1, 1, PropShapes2.MALL_SIGN_LUMIESSE_PARTS);
    public static final Kind MALL_SIGN_TRAILKNOT = k(Pal.MALL_SIGN_TRAILKNOT, 5, 1, 1, PropShapes2.MALL_SIGN_TRAILKNOT_PARTS);
    public static final Kind MALL_SIGN_NESTORIA = k(Pal.MALL_SIGN_NESTORIA, 5, 1, 1, PropShapes2.MALL_SIGN_NESTORIA_PARTS);
    public static final Kind MALL_SIGN_FOR_LEASE = k(Pal.MALL_SIGN_FOR_LEASE, 5, 1, 1, PropShapes2.MALL_SIGN_FOR_LEASE_PARTS);
    // v3-9
    public static final Kind SHIPPING_CONTAINER = k(Pal.SHIPPING_CONTAINER, 3, 3, 6, PropShapes2.SHIPPING_CONTAINER_PARTS);
    public static final Kind MAST_HEAD = k(Pal.MAST_HEAD, 3, 2, 3, PropShapes2.MAST_HEAD_PARTS);
    // v3-10
    public static final Kind PALLET_RACK = k(Pal.PALLET_RACK, 2, 4, 1, PropShapes2.PALLET_RACK_PARTS);
    public static final Kind FORKLIFT = k(Pal.FORKLIFT, 2, 3, 3, PropShapes2.FORKLIFT_PARTS);
    public static final Kind WORKBENCH = k(Pal.WORKBENCH, 2, 2, 1, PropShapes2.WORKBENCH_PARTS);
    public static final Kind CONTROL_CABINET = k(Pal.CONTROL_CABINET, 1, 2, 1, PropShapes2.CONTROL_CABINET_PARTS);
    public static final Kind HAND_TRUCK = k(Pal.HAND_TRUCK, 1, 2, 1, PropShapes2.HAND_TRUCK_PARTS);
    // v3-8
    public static final Kind MALL_SIGN_CORNERLY = k(Pal.MALL_SIGN_CORNERLY, 5, 1, 1, PropShapes2.MALL_SIGN_CORNERLY_PARTS);
    public static final Kind MALL_SIGN_DOUGHMERE = k(Pal.MALL_SIGN_DOUGHMERE, 5, 1, 1, PropShapes2.MALL_SIGN_DOUGHMERE_PARTS);
    public static final Kind MALL_SIGN_REMEDA = k(Pal.MALL_SIGN_REMEDA, 5, 1, 1, PropShapes2.MALL_SIGN_REMEDA_PARTS);
    public static final Kind MALL_SIGN_QUILLBANK = k(Pal.MALL_SIGN_QUILLBANK, 5, 1, 1, PropShapes2.MALL_SIGN_QUILLBANK_PARTS);
    public static final Kind MALL_SIGN_FERNLEAF = k(Pal.MALL_SIGN_FERNLEAF, 5, 1, 1, PropShapes2.MALL_SIGN_FERNLEAF_PARTS);
    // v3-11
    public static final Kind ORDER_KIOSK = k(Pal.ORDER_KIOSK, 1, 2, 1, PropShapes2.ORDER_KIOSK_PARTS);
    public static final Kind FULL_MIRROR = k(Pal.FULL_MIRROR, 1, 2, 1, PropShapes2.FULL_MIRROR_PARTS);
    public static final Kind ACCESSORY_STAND = k(Pal.ACCESSORY_STAND, 1, 2, 1, PropShapes2.ACCESSORY_STAND_PARTS);
    public static final Kind CUBE_SHELF = k(Pal.CUBE_SHELF, 1, 2, 1, PropShapes2.CUBE_SHELF_PARTS);
    public static final Kind RECEPTION_DESK = k(Pal.RECEPTION_DESK, 2, 2, 1, PropShapes2.RECEPTION_DESK_PARTS);
    public static final Kind LOUNGE_CHAIR = k(Pal.LOUNGE_CHAIR, 1, 2, 1, PropShapes2.LOUNGE_CHAIR_PARTS);
    // v4-12
    public static final Kind EMBLEM_HALCYON_M = k(Pal.EMBLEM_HALCYON_M, 3, 3, 1, PropShapes3.EMBLEM_HALCYON_M_PARTS);
    public static final Kind EMBLEM_HALCYON_L = k(Pal.EMBLEM_HALCYON_L, 7, 7, 1, PropShapes3.EMBLEM_HALCYON_L_PARTS);
    public static final Kind EMBLEM_NORTHRIVER_M = k(Pal.EMBLEM_NORTHRIVER_M, 3, 3, 1, PropShapes3.EMBLEM_NORTHRIVER_M_PARTS);
    public static final Kind EMBLEM_NORTHRIVER_L = k(Pal.EMBLEM_NORTHRIVER_L, 7, 7, 1, PropShapes3.EMBLEM_NORTHRIVER_L_PARTS);
    public static final Kind EMBLEM_CORVANE_M = k(Pal.EMBLEM_CORVANE_M, 3, 3, 1, PropShapes3.EMBLEM_CORVANE_M_PARTS);
    public static final Kind EMBLEM_CORVANE_L = k(Pal.EMBLEM_CORVANE_L, 7, 7, 1, PropShapes3.EMBLEM_CORVANE_L_PARTS);
    public static final Kind EMBLEM_PELLMARK_M = k(Pal.EMBLEM_PELLMARK_M, 3, 3, 1, PropShapes3.EMBLEM_PELLMARK_M_PARTS);
    public static final Kind EMBLEM_PELLMARK_L = k(Pal.EMBLEM_PELLMARK_L, 7, 7, 1, PropShapes3.EMBLEM_PELLMARK_L_PARTS);
    public static final Kind EMBLEM_ORISON_M = k(Pal.EMBLEM_ORISON_M, 3, 3, 1, PropShapes3.EMBLEM_ORISON_M_PARTS);
    public static final Kind EMBLEM_ORISON_L = k(Pal.EMBLEM_ORISON_L, 7, 7, 1, PropShapes3.EMBLEM_ORISON_L_PARTS);
    public static final Kind EMBLEM_MERIDIAN_M = k(Pal.EMBLEM_MERIDIAN_M, 3, 3, 1, PropShapes3.EMBLEM_MERIDIAN_M_PARTS);
    public static final Kind EMBLEM_MERIDIAN_L = k(Pal.EMBLEM_MERIDIAN_L, 7, 7, 1, PropShapes3.EMBLEM_MERIDIAN_L_PARTS);
    public static final Kind EMBLEM_ARCHE_M = k(Pal.EMBLEM_ARCHE_M, 3, 3, 1, PropShapes3.EMBLEM_ARCHE_M_PARTS);
    public static final Kind EMBLEM_ARCHE_L = k(Pal.EMBLEM_ARCHE_L, 7, 7, 1, PropShapes3.EMBLEM_ARCHE_L_PARTS);
    public static final Kind EMBLEM_KESTREL_M = k(Pal.EMBLEM_KESTREL_M, 3, 3, 1, PropShapes3.EMBLEM_KESTREL_M_PARTS);
    public static final Kind EMBLEM_KESTREL_L = k(Pal.EMBLEM_KESTREL_L, 7, 7, 1, PropShapes3.EMBLEM_KESTREL_L_PARTS);
    public static final Kind EMBLEM_TALLIS_M = k(Pal.EMBLEM_TALLIS_M, 3, 3, 1, PropShapes3.EMBLEM_TALLIS_M_PARTS);
    public static final Kind EMBLEM_TALLIS_L = k(Pal.EMBLEM_TALLIS_L, 7, 7, 1, PropShapes3.EMBLEM_TALLIS_L_PARTS);
    public static final Kind EMBLEM_IRONVALE_M = k(Pal.EMBLEM_IRONVALE_M, 3, 3, 1, PropShapes3.EMBLEM_IRONVALE_M_PARTS);
    public static final Kind EMBLEM_IRONVALE_L = k(Pal.EMBLEM_IRONVALE_L, 7, 7, 1, PropShapes3.EMBLEM_IRONVALE_L_PARTS);
    public static final Kind EMBLEM_REDFORGE_M = k(Pal.EMBLEM_REDFORGE_M, 3, 3, 1, PropShapes3.EMBLEM_REDFORGE_M_PARTS);
    public static final Kind EMBLEM_REDFORGE_L = k(Pal.EMBLEM_REDFORGE_L, 7, 7, 1, PropShapes3.EMBLEM_REDFORGE_L_PARTS);
    public static final Kind EMBLEM_BOREALIS_M = k(Pal.EMBLEM_BOREALIS_M, 3, 3, 1, PropShapes3.EMBLEM_BOREALIS_M_PARTS);
    public static final Kind EMBLEM_BOREALIS_L = k(Pal.EMBLEM_BOREALIS_L, 7, 7, 1, PropShapes3.EMBLEM_BOREALIS_L_PARTS);
    public static final Kind EMBLEM_SOLENNE_M = k(Pal.EMBLEM_SOLENNE_M, 3, 3, 1, PropShapes3.EMBLEM_SOLENNE_M_PARTS);
    public static final Kind EMBLEM_SOLENNE_L = k(Pal.EMBLEM_SOLENNE_L, 7, 7, 1, PropShapes3.EMBLEM_SOLENNE_L_PARTS);
    public static final Kind EMBLEM_GOLDFIELD_M = k(Pal.EMBLEM_GOLDFIELD_M, 3, 3, 1, PropShapes3.EMBLEM_GOLDFIELD_M_PARTS);
    public static final Kind EMBLEM_GOLDFIELD_L = k(Pal.EMBLEM_GOLDFIELD_L, 7, 7, 1, PropShapes3.EMBLEM_GOLDFIELD_L_PARTS);
    public static final Kind EMBLEM_BRAMBLE_M = k(Pal.EMBLEM_BRAMBLE_M, 3, 3, 1, PropShapes3.EMBLEM_BRAMBLE_M_PARTS);
    public static final Kind EMBLEM_BRAMBLE_L = k(Pal.EMBLEM_BRAMBLE_L, 7, 7, 1, PropShapes3.EMBLEM_BRAMBLE_L_PARTS);
    public static final Kind EMBLEM_LUMENTRA_M = k(Pal.EMBLEM_LUMENTRA_M, 3, 3, 1, PropShapes3.EMBLEM_LUMENTRA_M_PARTS);
    public static final Kind EMBLEM_LUMENTRA_L = k(Pal.EMBLEM_LUMENTRA_L, 7, 7, 1, PropShapes3.EMBLEM_LUMENTRA_L_PARTS);
    public static final Kind EMBLEM_QUILLON_M = k(Pal.EMBLEM_QUILLON_M, 3, 3, 1, PropShapes3.EMBLEM_QUILLON_M_PARTS);
    public static final Kind EMBLEM_QUILLON_L = k(Pal.EMBLEM_QUILLON_L, 7, 7, 1, PropShapes3.EMBLEM_QUILLON_L_PARTS);
    public static final Kind EMBLEM_TIDEWELL_M = k(Pal.EMBLEM_TIDEWELL_M, 3, 3, 1, PropShapes3.EMBLEM_TIDEWELL_M_PARTS);
    public static final Kind EMBLEM_TIDEWELL_L = k(Pal.EMBLEM_TIDEWELL_L, 7, 7, 1, PropShapes3.EMBLEM_TIDEWELL_L_PARTS);
    public static final Kind EMBLEM_CROSSWIND_M = k(Pal.EMBLEM_CROSSWIND_M, 3, 3, 1, PropShapes3.EMBLEM_CROSSWIND_M_PARTS);
    public static final Kind EMBLEM_CROSSWIND_L = k(Pal.EMBLEM_CROSSWIND_L, 7, 7, 1, PropShapes3.EMBLEM_CROSSWIND_L_PARTS);
    public static final Kind EMBLEM_VELAMED_M = k(Pal.EMBLEM_VELAMED_M, 3, 3, 1, PropShapes3.EMBLEM_VELAMED_M_PARTS);
    public static final Kind EMBLEM_VELAMED_L = k(Pal.EMBLEM_VELAMED_L, 7, 7, 1, PropShapes3.EMBLEM_VELAMED_L_PARTS);
    public static final Kind EMBLEM_CORINTH_M = k(Pal.EMBLEM_CORINTH_M, 3, 3, 1, PropShapes3.EMBLEM_CORINTH_M_PARTS);
    public static final Kind EMBLEM_CORINTH_L = k(Pal.EMBLEM_CORINTH_L, 7, 7, 1, PropShapes3.EMBLEM_CORINTH_L_PARTS);
    // v4-13
    public static final Kind MONUMENT_HALCYON = k(Pal.MONUMENT_HALCYON, 6, 3, 1, PropShapes4.MONUMENT_HALCYON_PARTS);
    public static final Kind DOOR_DECAL_HALCYON = k(Pal.DOOR_DECAL_HALCYON, 1, 1, 1, PropShapes4.DOOR_DECAL_HALCYON_PARTS);
    public static final Kind WORDMARK_NORTHRIVER_L = k(Pal.WORDMARK_NORTHRIVER_L, 18, 3, 1, PropShapes4.WORDMARK_NORTHRIVER_L_PARTS);
    public static final Kind WORDMARK_NORTHRIVER_S = k(Pal.WORDMARK_NORTHRIVER_S, 12, 2, 1, PropShapes4.WORDMARK_NORTHRIVER_S_PARTS);
    public static final Kind MONUMENT_NORTHRIVER = k(Pal.MONUMENT_NORTHRIVER, 6, 3, 1, PropShapes4.MONUMENT_NORTHRIVER_PARTS);
    public static final Kind DOOR_DECAL_NORTHRIVER = k(Pal.DOOR_DECAL_NORTHRIVER, 1, 1, 1, PropShapes4.DOOR_DECAL_NORTHRIVER_PARTS);
    public static final Kind MONUMENT_CORVANE = k(Pal.MONUMENT_CORVANE, 6, 3, 1, PropShapes4.MONUMENT_CORVANE_PARTS);
    public static final Kind DOOR_DECAL_CORVANE = k(Pal.DOOR_DECAL_CORVANE, 1, 1, 1, PropShapes4.DOOR_DECAL_CORVANE_PARTS);
    public static final Kind MONUMENT_PELLMARK = k(Pal.MONUMENT_PELLMARK, 6, 3, 1, PropShapes4.MONUMENT_PELLMARK_PARTS);
    public static final Kind DOOR_DECAL_PELLMARK = k(Pal.DOOR_DECAL_PELLMARK, 1, 1, 1, PropShapes4.DOOR_DECAL_PELLMARK_PARTS);
    public static final Kind MONUMENT_ORISON = k(Pal.MONUMENT_ORISON, 6, 3, 1, PropShapes4.MONUMENT_ORISON_PARTS);
    public static final Kind DOOR_DECAL_ORISON = k(Pal.DOOR_DECAL_ORISON, 1, 1, 1, PropShapes4.DOOR_DECAL_ORISON_PARTS);
    public static final Kind WORDMARK_MERIDIAN_L = k(Pal.WORDMARK_MERIDIAN_L, 19, 3, 1, PropShapes4.WORDMARK_MERIDIAN_L_PARTS);
    public static final Kind WORDMARK_MERIDIAN_S = k(Pal.WORDMARK_MERIDIAN_S, 13, 2, 1, PropShapes4.WORDMARK_MERIDIAN_S_PARTS);
    public static final Kind MONUMENT_MERIDIAN = k(Pal.MONUMENT_MERIDIAN, 6, 3, 1, PropShapes4.MONUMENT_MERIDIAN_PARTS);
    public static final Kind DOOR_DECAL_MERIDIAN = k(Pal.DOOR_DECAL_MERIDIAN, 1, 1, 1, PropShapes4.DOOR_DECAL_MERIDIAN_PARTS);
    public static final Kind MONUMENT_ARCHE = k(Pal.MONUMENT_ARCHE, 6, 3, 1, PropShapes4.MONUMENT_ARCHE_PARTS);
    public static final Kind DOOR_DECAL_ARCHE = k(Pal.DOOR_DECAL_ARCHE, 1, 1, 1, PropShapes4.DOOR_DECAL_ARCHE_PARTS);
    public static final Kind MONUMENT_KESTREL = k(Pal.MONUMENT_KESTREL, 6, 3, 1, PropShapes4.MONUMENT_KESTREL_PARTS);
    public static final Kind DOOR_DECAL_KESTREL = k(Pal.DOOR_DECAL_KESTREL, 1, 1, 1, PropShapes4.DOOR_DECAL_KESTREL_PARTS);
    public static final Kind MONUMENT_TALLIS = k(Pal.MONUMENT_TALLIS, 6, 3, 1, PropShapes4.MONUMENT_TALLIS_PARTS);
    public static final Kind DOOR_DECAL_TALLIS = k(Pal.DOOR_DECAL_TALLIS, 1, 1, 1, PropShapes4.DOOR_DECAL_TALLIS_PARTS);
    public static final Kind MONUMENT_IRONVALE = k(Pal.MONUMENT_IRONVALE, 6, 3, 1, PropShapes4.MONUMENT_IRONVALE_PARTS);
    public static final Kind DOOR_DECAL_IRONVALE = k(Pal.DOOR_DECAL_IRONVALE, 1, 1, 1, PropShapes4.DOOR_DECAL_IRONVALE_PARTS);
    public static final Kind WORDMARK_REDFORGE_L = k(Pal.WORDMARK_REDFORGE_L, 18, 3, 1, PropShapes4.WORDMARK_REDFORGE_L_PARTS);
    public static final Kind WORDMARK_REDFORGE_S = k(Pal.WORDMARK_REDFORGE_S, 12, 2, 1, PropShapes4.WORDMARK_REDFORGE_S_PARTS);
    public static final Kind MONUMENT_REDFORGE = k(Pal.MONUMENT_REDFORGE, 6, 3, 1, PropShapes4.MONUMENT_REDFORGE_PARTS);
    public static final Kind DOOR_DECAL_REDFORGE = k(Pal.DOOR_DECAL_REDFORGE, 1, 1, 1, PropShapes4.DOOR_DECAL_REDFORGE_PARTS);
    public static final Kind WORDMARK_BOREALIS_L = k(Pal.WORDMARK_BOREALIS_L, 14, 3, 1, PropShapes4.WORDMARK_BOREALIS_L_PARTS);
    public static final Kind WORDMARK_BOREALIS_S = k(Pal.WORDMARK_BOREALIS_S, 10, 2, 1, PropShapes4.WORDMARK_BOREALIS_S_PARTS);
    public static final Kind MONUMENT_BOREALIS = k(Pal.MONUMENT_BOREALIS, 6, 3, 1, PropShapes4.MONUMENT_BOREALIS_PARTS);
    public static final Kind DOOR_DECAL_BOREALIS = k(Pal.DOOR_DECAL_BOREALIS, 1, 1, 1, PropShapes4.DOOR_DECAL_BOREALIS_PARTS);
    public static final Kind MONUMENT_SOLENNE = k(Pal.MONUMENT_SOLENNE, 6, 3, 1, PropShapes4.MONUMENT_SOLENNE_PARTS);
    public static final Kind DOOR_DECAL_SOLENNE = k(Pal.DOOR_DECAL_SOLENNE, 1, 1, 1, PropShapes4.DOOR_DECAL_SOLENNE_PARTS);
    public static final Kind MONUMENT_GOLDFIELD = k(Pal.MONUMENT_GOLDFIELD, 6, 3, 1, PropShapes4.MONUMENT_GOLDFIELD_PARTS);
    public static final Kind DOOR_DECAL_GOLDFIELD = k(Pal.DOOR_DECAL_GOLDFIELD, 1, 1, 1, PropShapes4.DOOR_DECAL_GOLDFIELD_PARTS);
    public static final Kind MONUMENT_BRAMBLE = k(Pal.MONUMENT_BRAMBLE, 6, 3, 1, PropShapes4.MONUMENT_BRAMBLE_PARTS);
    public static final Kind DOOR_DECAL_BRAMBLE = k(Pal.DOOR_DECAL_BRAMBLE, 1, 1, 1, PropShapes4.DOOR_DECAL_BRAMBLE_PARTS);
    public static final Kind WORDMARK_LUMENTRA_L = k(Pal.WORDMARK_LUMENTRA_L, 22, 3, 1, PropShapes4.WORDMARK_LUMENTRA_L_PARTS);
    public static final Kind WORDMARK_LUMENTRA_S = k(Pal.WORDMARK_LUMENTRA_S, 15, 2, 1, PropShapes4.WORDMARK_LUMENTRA_S_PARTS);
    public static final Kind MONUMENT_LUMENTRA = k(Pal.MONUMENT_LUMENTRA, 6, 3, 1, PropShapes4.MONUMENT_LUMENTRA_PARTS);
    public static final Kind DOOR_DECAL_LUMENTRA = k(Pal.DOOR_DECAL_LUMENTRA, 1, 1, 1, PropShapes4.DOOR_DECAL_LUMENTRA_PARTS);
    public static final Kind WORDMARK_QUILLON_L = k(Pal.WORDMARK_QUILLON_L, 13, 3, 1, PropShapes4.WORDMARK_QUILLON_L_PARTS);
    public static final Kind WORDMARK_QUILLON_S = k(Pal.WORDMARK_QUILLON_S, 9, 2, 1, PropShapes4.WORDMARK_QUILLON_S_PARTS);
    public static final Kind MONUMENT_QUILLON = k(Pal.MONUMENT_QUILLON, 6, 3, 1, PropShapes4.MONUMENT_QUILLON_PARTS);
    public static final Kind DOOR_DECAL_QUILLON = k(Pal.DOOR_DECAL_QUILLON, 1, 1, 1, PropShapes4.DOOR_DECAL_QUILLON_PARTS);
    public static final Kind MONUMENT_TIDEWELL = k(Pal.MONUMENT_TIDEWELL, 6, 3, 1, PropShapes4.MONUMENT_TIDEWELL_PARTS);
    public static final Kind DOOR_DECAL_TIDEWELL = k(Pal.DOOR_DECAL_TIDEWELL, 1, 1, 1, PropShapes4.DOOR_DECAL_TIDEWELL_PARTS);
    public static final Kind WORDMARK_CROSSWIND_L = k(Pal.WORDMARK_CROSSWIND_L, 23, 3, 1, PropShapes4.WORDMARK_CROSSWIND_L_PARTS);
    public static final Kind WORDMARK_CROSSWIND_S = k(Pal.WORDMARK_CROSSWIND_S, 15, 2, 1, PropShapes4.WORDMARK_CROSSWIND_S_PARTS);
    public static final Kind MONUMENT_CROSSWIND = k(Pal.MONUMENT_CROSSWIND, 6, 3, 1, PropShapes4.MONUMENT_CROSSWIND_PARTS);
    public static final Kind DOOR_DECAL_CROSSWIND = k(Pal.DOOR_DECAL_CROSSWIND, 1, 1, 1, PropShapes4.DOOR_DECAL_CROSSWIND_PARTS);
    public static final Kind WORDMARK_VELAMED_L = k(Pal.WORDMARK_VELAMED_L, 14, 3, 1, PropShapes4.WORDMARK_VELAMED_L_PARTS);
    public static final Kind WORDMARK_VELAMED_S = k(Pal.WORDMARK_VELAMED_S, 10, 2, 1, PropShapes4.WORDMARK_VELAMED_S_PARTS);
    public static final Kind MONUMENT_VELAMED = k(Pal.MONUMENT_VELAMED, 6, 3, 1, PropShapes4.MONUMENT_VELAMED_PARTS);
    public static final Kind DOOR_DECAL_VELAMED = k(Pal.DOOR_DECAL_VELAMED, 1, 1, 1, PropShapes4.DOOR_DECAL_VELAMED_PARTS);
    public static final Kind MONUMENT_CORINTH = k(Pal.MONUMENT_CORINTH, 6, 3, 1, PropShapes4.MONUMENT_CORINTH_PARTS);
    public static final Kind DOOR_DECAL_CORINTH = k(Pal.DOOR_DECAL_CORINTH, 1, 1, 1, PropShapes4.DOOR_DECAL_CORINTH_PARTS);
    /** v4 회사 간판 (Brands 순서): 채널 글자(심볼만 있는 로고의 회사만, 나머지 null) 대형·소형, 정문 기념비, 유리문 문양 */
    public static final Kind[] WORDMARK_L = {null, WORDMARK_NORTHRIVER_L, null, null, null, WORDMARK_MERIDIAN_L, null, null, null, null, WORDMARK_REDFORGE_L, WORDMARK_BOREALIS_L, null, null, null, WORDMARK_LUMENTRA_L, WORDMARK_QUILLON_L, null, WORDMARK_CROSSWIND_L, WORDMARK_VELAMED_L, null};
    public static final Kind[] WORDMARK_S = {null, WORDMARK_NORTHRIVER_S, null, null, null, WORDMARK_MERIDIAN_S, null, null, null, null, WORDMARK_REDFORGE_S, WORDMARK_BOREALIS_S, null, null, null, WORDMARK_LUMENTRA_S, WORDMARK_QUILLON_S, null, WORDMARK_CROSSWIND_S, WORDMARK_VELAMED_S, null};
    public static final Kind[] MONUMENT = {MONUMENT_HALCYON, MONUMENT_NORTHRIVER, MONUMENT_CORVANE, MONUMENT_PELLMARK, MONUMENT_ORISON, MONUMENT_MERIDIAN, MONUMENT_ARCHE, MONUMENT_KESTREL, MONUMENT_TALLIS, MONUMENT_IRONVALE, MONUMENT_REDFORGE, MONUMENT_BOREALIS, MONUMENT_SOLENNE, MONUMENT_GOLDFIELD, MONUMENT_BRAMBLE, MONUMENT_LUMENTRA, MONUMENT_QUILLON, MONUMENT_TIDEWELL, MONUMENT_CROSSWIND, MONUMENT_VELAMED, MONUMENT_CORINTH};
    public static final Kind[] DOOR_DECAL = {DOOR_DECAL_HALCYON, DOOR_DECAL_NORTHRIVER, DOOR_DECAL_CORVANE, DOOR_DECAL_PELLMARK, DOOR_DECAL_ORISON, DOOR_DECAL_MERIDIAN, DOOR_DECAL_ARCHE, DOOR_DECAL_KESTREL, DOOR_DECAL_TALLIS, DOOR_DECAL_IRONVALE, DOOR_DECAL_REDFORGE, DOOR_DECAL_BOREALIS, DOOR_DECAL_SOLENNE, DOOR_DECAL_GOLDFIELD, DOOR_DECAL_BRAMBLE, DOOR_DECAL_LUMENTRA, DOOR_DECAL_QUILLON, DOOR_DECAL_TIDEWELL, DOOR_DECAL_CROSSWIND, DOOR_DECAL_VELAMED, DOOR_DECAL_CORINTH};
    // v4-12
    public static final Kind EMBLEM_HALCYON_X = k(Pal.EMBLEM_HALCYON_X, 11, 11, 1, PropShapes3.EMBLEM_HALCYON_X_PARTS);
    public static final Kind EMBLEM_NORTHRIVER_X = k(Pal.EMBLEM_NORTHRIVER_X, 11, 11, 1, PropShapes3.EMBLEM_NORTHRIVER_X_PARTS);
    public static final Kind EMBLEM_CORVANE_X = k(Pal.EMBLEM_CORVANE_X, 11, 11, 1, PropShapes3.EMBLEM_CORVANE_X_PARTS);
    public static final Kind EMBLEM_PELLMARK_X = k(Pal.EMBLEM_PELLMARK_X, 11, 11, 1, PropShapes3.EMBLEM_PELLMARK_X_PARTS);
    public static final Kind EMBLEM_ORISON_X = k(Pal.EMBLEM_ORISON_X, 11, 11, 1, PropShapes3.EMBLEM_ORISON_X_PARTS);
    public static final Kind EMBLEM_MERIDIAN_X = k(Pal.EMBLEM_MERIDIAN_X, 11, 11, 1, PropShapes3.EMBLEM_MERIDIAN_X_PARTS);
    public static final Kind EMBLEM_ARCHE_X = k(Pal.EMBLEM_ARCHE_X, 11, 11, 1, PropShapes3.EMBLEM_ARCHE_X_PARTS);
    public static final Kind EMBLEM_KESTREL_X = k(Pal.EMBLEM_KESTREL_X, 11, 11, 1, PropShapes3.EMBLEM_KESTREL_X_PARTS);
    public static final Kind EMBLEM_TALLIS_X = k(Pal.EMBLEM_TALLIS_X, 11, 11, 1, PropShapes3.EMBLEM_TALLIS_X_PARTS);
    public static final Kind EMBLEM_IRONVALE_X = k(Pal.EMBLEM_IRONVALE_X, 11, 11, 1, PropShapes3.EMBLEM_IRONVALE_X_PARTS);
    public static final Kind EMBLEM_REDFORGE_X = k(Pal.EMBLEM_REDFORGE_X, 11, 11, 1, PropShapes3.EMBLEM_REDFORGE_X_PARTS);
    public static final Kind EMBLEM_BOREALIS_X = k(Pal.EMBLEM_BOREALIS_X, 11, 11, 1, PropShapes3.EMBLEM_BOREALIS_X_PARTS);
    public static final Kind EMBLEM_SOLENNE_X = k(Pal.EMBLEM_SOLENNE_X, 11, 11, 1, PropShapes3.EMBLEM_SOLENNE_X_PARTS);
    public static final Kind EMBLEM_GOLDFIELD_X = k(Pal.EMBLEM_GOLDFIELD_X, 11, 11, 1, PropShapes3.EMBLEM_GOLDFIELD_X_PARTS);
    public static final Kind EMBLEM_BRAMBLE_X = k(Pal.EMBLEM_BRAMBLE_X, 11, 11, 1, PropShapes3.EMBLEM_BRAMBLE_X_PARTS);
    public static final Kind EMBLEM_LUMENTRA_X = k(Pal.EMBLEM_LUMENTRA_X, 11, 11, 1, PropShapes3.EMBLEM_LUMENTRA_X_PARTS);
    public static final Kind EMBLEM_QUILLON_X = k(Pal.EMBLEM_QUILLON_X, 11, 11, 1, PropShapes3.EMBLEM_QUILLON_X_PARTS);
    public static final Kind EMBLEM_TIDEWELL_X = k(Pal.EMBLEM_TIDEWELL_X, 11, 11, 1, PropShapes3.EMBLEM_TIDEWELL_X_PARTS);
    public static final Kind EMBLEM_CROSSWIND_X = k(Pal.EMBLEM_CROSSWIND_X, 11, 11, 1, PropShapes3.EMBLEM_CROSSWIND_X_PARTS);
    public static final Kind EMBLEM_VELAMED_X = k(Pal.EMBLEM_VELAMED_X, 11, 11, 1, PropShapes3.EMBLEM_VELAMED_X_PARTS);
    public static final Kind EMBLEM_CORINTH_X = k(Pal.EMBLEM_CORINTH_X, 11, 11, 1, PropShapes3.EMBLEM_CORINTH_X_PARTS);
    /** 초대형 로고 (11×11, 본사 꼭대기) */
    public static final Kind[] EMBLEM_XL = {EMBLEM_HALCYON_X, EMBLEM_NORTHRIVER_X, EMBLEM_CORVANE_X, EMBLEM_PELLMARK_X, EMBLEM_ORISON_X, EMBLEM_MERIDIAN_X, EMBLEM_ARCHE_X, EMBLEM_KESTREL_X, EMBLEM_TALLIS_X, EMBLEM_IRONVALE_X, EMBLEM_REDFORGE_X, EMBLEM_BOREALIS_X, EMBLEM_SOLENNE_X, EMBLEM_GOLDFIELD_X, EMBLEM_BRAMBLE_X, EMBLEM_LUMENTRA_X, EMBLEM_QUILLON_X, EMBLEM_TIDEWELL_X, EMBLEM_CROSSWIND_X, EMBLEM_VELAMED_X, EMBLEM_CORINTH_X};
    // v4-12
    public static final Kind EMBLEM_POLICE_M = k(Pal.EMBLEM_POLICE_M, 3, 3, 1, PropShapes3.EMBLEM_POLICE_M_PARTS);
    public static final Kind EMBLEM_FIRE_M = k(Pal.EMBLEM_FIRE_M, 3, 3, 1, PropShapes3.EMBLEM_FIRE_M_PARTS);
    public static final Kind EMBLEM_HOSPITAL_M = k(Pal.EMBLEM_HOSPITAL_M, 3, 3, 1, PropShapes3.EMBLEM_HOSPITAL_M_PARTS);
    public static final Kind EMBLEM_SCHOOL_M = k(Pal.EMBLEM_SCHOOL_M, 3, 3, 1, PropShapes3.EMBLEM_SCHOOL_M_PARTS);
    /** v4 문양 간판: [0..20] 회사(Brands 순서), [21..24] 편의점 체인, [25..28] 경찰·소방·병원·학교 — 중간(3×3) / 대형(7×7, 회사만) */
    public static final Kind[] EMBLEM_M = {EMBLEM_HALCYON_M, EMBLEM_NORTHRIVER_M, EMBLEM_CORVANE_M, EMBLEM_PELLMARK_M, EMBLEM_ORISON_M, EMBLEM_MERIDIAN_M, EMBLEM_ARCHE_M, EMBLEM_KESTREL_M, EMBLEM_TALLIS_M, EMBLEM_IRONVALE_M, EMBLEM_REDFORGE_M, EMBLEM_BOREALIS_M, EMBLEM_SOLENNE_M, EMBLEM_GOLDFIELD_M, EMBLEM_BRAMBLE_M, EMBLEM_LUMENTRA_M, EMBLEM_QUILLON_M, EMBLEM_TIDEWELL_M, EMBLEM_CROSSWIND_M, EMBLEM_VELAMED_M, EMBLEM_CORINTH_M, null, null, null, null, EMBLEM_POLICE_M, EMBLEM_FIRE_M, EMBLEM_HOSPITAL_M, EMBLEM_SCHOOL_M};
    public static final Kind[] EMBLEM_L = {EMBLEM_HALCYON_L, EMBLEM_NORTHRIVER_L, EMBLEM_CORVANE_L, EMBLEM_PELLMARK_L, EMBLEM_ORISON_L, EMBLEM_MERIDIAN_L, EMBLEM_ARCHE_L, EMBLEM_KESTREL_L, EMBLEM_TALLIS_L, EMBLEM_IRONVALE_L, EMBLEM_REDFORGE_L, EMBLEM_BOREALIS_L, EMBLEM_SOLENNE_L, EMBLEM_GOLDFIELD_L, EMBLEM_BRAMBLE_L, EMBLEM_LUMENTRA_L, EMBLEM_QUILLON_L, EMBLEM_TIDEWELL_L, EMBLEM_CROSSWIND_L, EMBLEM_VELAMED_L, EMBLEM_CORINTH_L};
    // v4-14
    public static final Kind AIRPORT_SEATS = k(Pal.AIRPORT_SEATS, 3, 1, 1, PropShapes5.AIRPORT_SEATS_PARTS);
    public static final Kind CHECKIN_COUNTER = k(Pal.CHECKIN_COUNTER, 2, 2, 1, PropShapes5.CHECKIN_COUNTER_PARTS);
    public static final Kind XRAY_SCANNER = k(Pal.XRAY_SCANNER, 1, 2, 3, PropShapes5.XRAY_SCANNER_PARTS);
    public static final Kind METAL_DETECTOR = k(Pal.METAL_DETECTOR, 1, 3, 1, PropShapes5.METAL_DETECTOR_PARTS);
    public static final Kind BAGGAGE_TUG = k(Pal.BAGGAGE_TUG, 2, 3, 3, PropShapes5.BAGGAGE_TUG_PARTS);
    public static final Kind BAGGAGE_CART = k(Pal.BAGGAGE_CART, 2, 2, 3, PropShapes5.BAGGAGE_CART_PARTS);
    public static final Kind AIRSTAIR_TRUCK = k(Pal.AIRSTAIR_TRUCK, 2, 5, 6, PropShapes5.AIRSTAIR_TRUCK_PARTS);
    public static final Kind FUEL_TRUCK = k(Pal.FUEL_TRUCK, 3, 4, 8, PropShapes5.FUEL_TRUCK_PARTS);
    public static final Kind WINDSOCK = k(Pal.WINDSOCK, 1, 6, 3, PropShapes5.WINDSOCK_PARTS);
    public static final Kind AIRPORT_SIGN = k(Pal.AIRPORT_SIGN, 6, 2, 1, PropShapes5.AIRPORT_SIGN_PARTS);
    public static final Kind TAXI_SIGN = k(Pal.TAXI_SIGN, 2, 1, 1, PropShapes5.TAXI_SIGN_PARTS);
    public static final Kind HOLD_SIGN = k(Pal.HOLD_SIGN, 2, 1, 1, PropShapes5.HOLD_SIGN_PARTS);
    public static final Kind GATE_SIGN_A1 = k(Pal.GATE_SIGN_A1, 2, 1, 1, PropShapes5.GATE_SIGN_A1_PARTS);
    public static final Kind GATE_SIGN_A2 = k(Pal.GATE_SIGN_A2, 2, 1, 1, PropShapes5.GATE_SIGN_A2_PARTS);
    public static final Kind GATE_SIGN_A3 = k(Pal.GATE_SIGN_A3, 2, 1, 1, PropShapes5.GATE_SIGN_A3_PARTS);
    public static final Kind GATE_SIGN_A4 = k(Pal.GATE_SIGN_A4, 2, 1, 1, PropShapes5.GATE_SIGN_A4_PARTS);
    public static final Kind GATE_SIGN_A5 = k(Pal.GATE_SIGN_A5, 2, 1, 1, PropShapes5.GATE_SIGN_A5_PARTS);
    public static final Kind GATE_SIGN_A6 = k(Pal.GATE_SIGN_A6, 2, 1, 1, PropShapes5.GATE_SIGN_A6_PARTS);
    public static final Kind GATE_SIGN_A7 = k(Pal.GATE_SIGN_A7, 2, 1, 1, PropShapes5.GATE_SIGN_A7_PARTS);
    public static final Kind GATE_SIGN_A8 = k(Pal.GATE_SIGN_A8, 2, 1, 1, PropShapes5.GATE_SIGN_A8_PARTS);
    // v4-15
    public static final Kind STORE_COUNTER_PLAIN = k(Pal.STORE_COUNTER_PLAIN, 1, 1, 1, PropShapes6.STORE_COUNTER_PLAIN_PARTS);
    // v4-16
    public static final Kind POLICE_FLAG = k(Pal.POLICE_FLAG, 1, 3, 1, PropShapes7.POLICE_FLAG_PARTS);
    public static final Kind CITY_FLAG = k(Pal.CITY_FLAG, 1, 3, 1, PropShapes7.CITY_FLAG_PARTS);
    public static final Kind CUSTODY_DESK = k(Pal.CUSTODY_DESK, 2, 2, 1, PropShapes7.CUSTODY_DESK_PARTS);
    public static final Kind CELL_BUNK = k(Pal.CELL_BUNK, 1, 1, 2, PropShapes7.CELL_BUNK_PARTS);
    public static final Kind CELL_TOILET = k(Pal.CELL_TOILET, 1, 2, 1, PropShapes7.CELL_TOILET_PARTS);
    public static final Kind VISIT_BOOTH = k(Pal.VISIT_BOOTH, 1, 3, 1, PropShapes7.VISIT_BOOTH_PARTS);
    public static final Kind EVIDENCE_LOCKER = k(Pal.EVIDENCE_LOCKER, 1, 3, 1, PropShapes7.EVIDENCE_LOCKER_PARTS);
    public static final Kind MORGUE_DRAWERS = k(Pal.MORGUE_DRAWERS, 1, 3, 1, PropShapes7.MORGUE_DRAWERS_PARTS);
    public static final Kind AUTOPSY_TABLE = k(Pal.AUTOPSY_TABLE, 1, 2, 2, PropShapes7.AUTOPSY_TABLE_PARTS);
    public static final Kind PRESS_PODIUM = k(Pal.PRESS_PODIUM, 1, 2, 1, PropShapes7.PRESS_PODIUM_PARTS);
    public static final Kind CAMERA_TRIPOD = k(Pal.CAMERA_TRIPOD, 1, 2, 1, PropShapes7.CAMERA_TRIPOD_PARTS);
    public static final Kind CHIEF_DESK = k(Pal.CHIEF_DESK, 2, 2, 1, PropShapes7.CHIEF_DESK_PARTS);
    public static final Kind CALLIGRAPHY_FRAME = k(Pal.CALLIGRAPHY_FRAME, 1, 2, 1, PropShapes7.CALLIGRAPHY_FRAME_PARTS);
    public static final Kind CONFERENCE_DESK = k(Pal.CONFERENCE_DESK, 1, 2, 1, PropShapes7.CONFERENCE_DESK_PARTS);
    public static final Kind PRESS_DESK = k(Pal.PRESS_DESK, 1, 2, 1, PropShapes7.PRESS_DESK_PARTS);
    public static final Kind OBSERVATION_DESK = k(Pal.OBSERVATION_DESK, 2, 2, 1, PropShapes7.OBSERVATION_DESK_PARTS);
    public static final Kind STUN_RACK = k(Pal.STUN_RACK, 1, 2, 1, PropShapes7.STUN_RACK_PARTS);
    public static final Kind GEAR_TABLE = k(Pal.GEAR_TABLE, 1, 1, 1, PropShapes7.GEAR_TABLE_PARTS);
    public static final Kind CASE_BOARD = k(Pal.CASE_BOARD, 2, 2, 1, PropShapes7.CASE_BOARD_PARTS);
    public static final Kind DEPT_SIGN_DETECTIVES = k(Pal.DEPT_SIGN_DETECTIVES, 2, 1, 1, PropShapes7.DEPT_SIGN_DETECTIVES_PARTS);
    public static final Kind DEPT_SIGN_MAJOR = k(Pal.DEPT_SIGN_MAJOR, 2, 1, 1, PropShapes7.DEPT_SIGN_MAJOR_PARTS);
    public static final Kind DEPT_SIGN_TASKFORCE = k(Pal.DEPT_SIGN_TASKFORCE, 2, 1, 1, PropShapes7.DEPT_SIGN_TASKFORCE_PARTS);
    public static final Kind DEPT_SIGN_EVIDENCE = k(Pal.DEPT_SIGN_EVIDENCE, 2, 1, 1, PropShapes7.DEPT_SIGN_EVIDENCE_PARTS);
    public static final Kind DEPT_SIGN_HOLDING = k(Pal.DEPT_SIGN_HOLDING, 2, 1, 1, PropShapes7.DEPT_SIGN_HOLDING_PARTS);
    public static final Kind DEPT_SIGN_PRESS = k(Pal.DEPT_SIGN_PRESS, 2, 1, 1, PropShapes7.DEPT_SIGN_PRESS_PARTS);
    public static final Kind GUARD_BOOTH = k(Pal.GUARD_BOOTH, 2, 3, 2, PropShapes7.GUARD_BOOTH_PARTS);
    public static final Kind ACCORDION_GATE = k(Pal.ACCORDION_GATE, 3, 2, 1, PropShapes7.ACCORDION_GATE_PARTS);
    // v4-17
    public static final Kind BUNSIK_SIGN_4 = k(Pal.BUNSIK_SIGN_4, 4, 1, 1, PropShapes8.BUNSIK_SIGN_4_PARTS);
    public static final Kind BUNSIK_SIGN_3 = k(Pal.BUNSIK_SIGN_3, 3, 1, 1, PropShapes8.BUNSIK_SIGN_3_PARTS);
    public static final Kind BUNSIK_SIGN_2 = k(Pal.BUNSIK_SIGN_2, 2, 1, 1, PropShapes8.BUNSIK_SIGN_2_PARTS);
    public static final Kind BUNSIK_MENU = k(Pal.BUNSIK_MENU, 2, 1, 1, PropShapes8.BUNSIK_MENU_PARTS);
    public static final Kind BUNSIK_ABOARD = k(Pal.BUNSIK_ABOARD, 1, 1, 1, PropShapes8.BUNSIK_ABOARD_PARTS);
    public static final Kind BUNSIK_GRIDDLE = k(Pal.BUNSIK_GRIDDLE, 2, 2, 1, PropShapes8.BUNSIK_GRIDDLE_PARTS);
    public static final Kind KIMBAP_STATION = k(Pal.KIMBAP_STATION, 1, 2, 1, PropShapes8.KIMBAP_STATION_PARTS);
    public static final Kind FRY_CASE = k(Pal.FRY_CASE, 1, 2, 1, PropShapes8.FRY_CASE_PARTS);
    // v4-18
    public static final Kind PHONE_SIGN_4 = k(Pal.PHONE_SIGN_4, 4, 1, 1, PropShapes9.PHONE_SIGN_4_PARTS);
    public static final Kind PHONE_SIGN_3 = k(Pal.PHONE_SIGN_3, 3, 1, 1, PropShapes9.PHONE_SIGN_3_PARTS);
    public static final Kind PHONE_SIGN_2 = k(Pal.PHONE_SIGN_2, 2, 1, 1, PropShapes9.PHONE_SIGN_2_PARTS);
    public static final Kind PHONE_SHOWCASE = k(Pal.PHONE_SHOWCASE, 1, 1, 1, PropShapes9.PHONE_SHOWCASE_PARTS);
    public static final Kind PHONE_KIOSK = k(Pal.PHONE_KIOSK, 1, 2, 1, PropShapes9.PHONE_KIOSK_PARTS);
    public static final Kind PHONE_STANDEE = k(Pal.PHONE_STANDEE, 1, 2, 1, PropShapes9.PHONE_STANDEE_PARTS);
    public static final Kind PHONE_WALL_NURI = k(Pal.PHONE_WALL_NURI, 1, 2, 1, PropShapes9.PHONE_WALL_NURI_PARTS);
    public static final Kind PHONE_WALL_ONSAE = k(Pal.PHONE_WALL_ONSAE, 1, 2, 1, PropShapes9.PHONE_WALL_ONSAE_PARTS);
    public static final Kind PHONE_WALL_DASOM = k(Pal.PHONE_WALL_DASOM, 1, 2, 1, PropShapes9.PHONE_WALL_DASOM_PARTS);
    public static final Kind PHONE_BUYBACK = k(Pal.PHONE_BUYBACK, 1, 1, 1, PropShapes9.PHONE_BUYBACK_PARTS);
    public static final Kind PHONE_DESK = k(Pal.PHONE_DESK, 1, 2, 1, PropShapes9.PHONE_DESK_PARTS);
    public static final Kind PHONE_HANGING = k(Pal.PHONE_HANGING, 1, 2, 1, PropShapes9.PHONE_HANGING_PARTS);
    // v4-19
    public static final Kind ROBOT_ARM_ORANGE = k(Pal.ROBOT_ARM_ORANGE, 1, 2, 1, PropShapes10.ROBOT_ARM_ORANGE_PARTS);
    public static final Kind ROBOT_ARM_YELLOW = k(Pal.ROBOT_ARM_YELLOW, 1, 2, 1, PropShapes10.ROBOT_ARM_YELLOW_PARTS);
    public static final Kind ROBOT_ARM_WHITE = k(Pal.ROBOT_ARM_WHITE, 1, 2, 1, PropShapes10.ROBOT_ARM_WHITE_PARTS);
    public static final Kind CAR_BODY_JIG = k(Pal.CAR_BODY_JIG, 2, 2, 4, PropShapes10.CAR_BODY_JIG_PARTS);
    public static final Kind CAR_HANGER_WHITE = k(Pal.CAR_HANGER_WHITE, 2, 3, 4, PropShapes10.CAR_HANGER_WHITE_PARTS);
    public static final Kind CAR_HANGER_SILVER = k(Pal.CAR_HANGER_SILVER, 2, 3, 4, PropShapes10.CAR_HANGER_SILVER_PARTS);
    public static final Kind CAR_HANGER_NAVY = k(Pal.CAR_HANGER_NAVY, 2, 3, 4, PropShapes10.CAR_HANGER_NAVY_PARTS);
    public static final Kind CAR_HANGER_RED = k(Pal.CAR_HANGER_RED, 2, 3, 4, PropShapes10.CAR_HANGER_RED_PARTS);
    public static final Kind SAFETY_FENCE = k(Pal.SAFETY_FENCE, 1, 2, 1, PropShapes10.SAFETY_FENCE_PARTS);
    public static final Kind ALU_WORKBENCH = k(Pal.ALU_WORKBENCH, 2, 2, 1, PropShapes10.ALU_WORKBENCH_PARTS);
    public static final Kind HMI_PANEL = k(Pal.HMI_PANEL, 1, 2, 1, PropShapes10.HMI_PANEL_PARTS);
    public static final Kind AGV_CART = k(Pal.AGV_CART, 1, 1, 1, PropShapes10.AGV_CART_PARTS);
    public static final Kind PIPE_RACK = k(Pal.PIPE_RACK, 1, 2, 1, PropShapes10.PIPE_RACK_PARTS);
    public static final Kind BOTTLE_CONVEYOR = k(Pal.BOTTLE_CONVEYOR, 1, 1, 1, PropShapes10.BOTTLE_CONVEYOR_PARTS);
    public static final Kind BOTTLE_CONVEYOR_HIGH = k(Pal.BOTTLE_CONVEYOR_HIGH, 1, 2, 1, PropShapes10.BOTTLE_CONVEYOR_HIGH_PARTS);
    public static final Kind MIXING_TANK = k(Pal.MIXING_TANK, 1, 2, 1, PropShapes10.MIXING_TANK_PARTS);
    public static final Kind ROLLER_CONVEYOR = k(Pal.ROLLER_CONVEYOR, 1, 1, 1, PropShapes10.ROLLER_CONVEYOR_PARTS);
    public static final Kind ROLLER_CONVEYOR_BEAM = k(Pal.ROLLER_CONVEYOR_BEAM, 1, 1, 1, PropShapes10.ROLLER_CONVEYOR_BEAM_PARTS);
    public static final Kind STEEL_COIL = k(Pal.STEEL_COIL, 1, 1, 1, PropShapes10.STEEL_COIL_PARTS);
    public static final Kind EXTRUDER = k(Pal.EXTRUDER, 1, 2, 2, PropShapes10.EXTRUDER_PARTS);
    public static final Kind COOLING_BATH = k(Pal.COOLING_BATH, 1, 1, 1, PropShapes10.COOLING_BATH_PARTS);
    public static final Kind HAUL_OFF = k(Pal.HAUL_OFF, 1, 2, 1, PropShapes10.HAUL_OFF_PARTS);
    public static final Kind SMT_MACHINE = k(Pal.SMT_MACHINE, 1, 2, 2, PropShapes10.SMT_MACHINE_PARTS);
    public static final Kind TABLET_PRESS = k(Pal.TABLET_PRESS, 1, 2, 1, PropShapes10.TABLET_PRESS_PARTS);
    public static final Kind BLISTER_PACKER = k(Pal.BLISTER_PACKER, 1, 2, 2, PropShapes10.BLISTER_PACKER_PARTS);
    public static final Kind BOX_TRUCK = k(Pal.BOX_TRUCK, 2, 2, 5, PropShapes10.BOX_TRUCK_PARTS);
    public static final Kind PARK_SIGN = k(Pal.PARK_SIGN, 5, 3, 1, PropShapes10.PARK_SIGN_PARTS);
    // v4-20
    public static final Kind SOBAN_TABLE = k(Pal.SOBAN_TABLE, 1, 1, 1, PropShapes11.SOBAN_TABLE_PARTS);
    public static final Kind BANGSEOK_RED = k(Pal.BANGSEOK_RED, 1, 1, 1, PropShapes11.BANGSEOK_RED_PARTS);
    public static final Kind BANGSEOK_NAVY = k(Pal.BANGSEOK_NAVY, 1, 1, 1, PropShapes11.BANGSEOK_NAVY_PARTS);
    public static final Kind BYEONGPUNG = k(Pal.BYEONGPUNG, 3, 2, 1, PropShapes11.BYEONGPUNG_PARTS);
    public static final Kind JANGDOK = k(Pal.JANGDOK, 1, 1, 1, PropShapes11.JANGDOK_PARTS);
    public static final Kind JANGDOK_SMALL = k(Pal.JANGDOK_SMALL, 1, 1, 1, PropShapes11.JANGDOK_SMALL_PARTS);
    public static final Kind STONE_LANTERN = k(Pal.STONE_LANTERN, 1, 2, 1, PropShapes11.STONE_LANTERN_PARTS);
    public static final Kind BANDAJI_CHEST = k(Pal.BANDAJI_CHEST, 1, 1, 1, PropShapes11.BANDAJI_CHEST_PARTS);
    // v4-20
    public static final Kind SOFA_THREE = k(Pal.SOFA_THREE, 3, 1, 1, PropShapes11.SOFA_THREE_PARTS);
    public static final Kind TV_CONSOLE = k(Pal.TV_CONSOLE, 3, 2, 1, PropShapes11.TV_CONSOLE_PARTS);
    public static final Kind TV_CONSOLE_SMALL = k(Pal.TV_CONSOLE_SMALL, 2, 2, 1, PropShapes11.TV_CONSOLE_SMALL_PARTS);
    public static final Kind BAR_STOOL = k(Pal.BAR_STOOL, 1, 1, 1, PropShapes11.BAR_STOOL_PARTS);
    public static final Kind SHOWER_BOOTH = k(Pal.SHOWER_BOOTH, 1, 2, 1, PropShapes11.SHOWER_BOOTH_PARTS);
    public static final Kind SHOE_CABINET = k(Pal.SHOE_CABINET, 1, 1, 1, PropShapes11.SHOE_CABINET_PARTS);
    public static final Kind CONSOLE_TABLE = k(Pal.CONSOLE_TABLE, 1, 1, 1, PropShapes11.CONSOLE_TABLE_PARTS);
    public static final Kind PENDANT_LAMP = k(Pal.PENDANT_LAMP, 1, 1, 1, PropShapes11.PENDANT_LAMP_PARTS);
    public static final Kind SUN_LOUNGER = k(Pal.SUN_LOUNGER, 1, 1, 2, PropShapes11.SUN_LOUNGER_PARTS);
    public static final Kind DINING_TABLE_LONG = k(Pal.DINING_TABLE_LONG, 3, 1, 1, PropShapes11.DINING_TABLE_LONG_PARTS);
    public static final Kind DRESSING_TABLE = k(Pal.DRESSING_TABLE, 1, 2, 1, PropShapes11.DRESSING_TABLE_PARTS);
    public static final Kind YO_BEDDING = k(Pal.YO_BEDDING, 1, 1, 2, PropShapes11.YO_BEDDING_PARTS);
    public static final Kind SEOAN_DESK = k(Pal.SEOAN_DESK, 1, 1, 1, PropShapes11.SEOAN_DESK_PARTS);
    public static final Kind LOW_TABLE_LONG = k(Pal.LOW_TABLE_LONG, 1, 1, 2, PropShapes11.LOW_TABLE_LONG_PARTS);
    // v4-21
    public static final Kind SAESOLBIT_EMBLEM = k(Pal.SAESOLBIT_EMBLEM, 3, 3, 1, PropShapes12.SAESOLBIT_EMBLEM_PARTS);
    public static final Kind SAESOLBIT_PLAQUE = k(Pal.SAESOLBIT_PLAQUE, 8, 2, 1, PropShapes12.SAESOLBIT_PLAQUE_PARTS);
    public static final Kind CLASS_BOARD = k(Pal.CLASS_BOARD, 4, 2, 1, PropShapes12.CLASS_BOARD_PARTS);
    public static final Kind SCHOOL_LOCKER = k(Pal.SCHOOL_LOCKER, 1, 2, 1, PropShapes12.SCHOOL_LOCKER_PARTS);
    public static final Kind GRAND_PIANO = k(Pal.GRAND_PIANO, 2, 1, 2, PropShapes12.GRAND_PIANO_PARTS);
    public static final Kind STAGE_SPEAKER = k(Pal.STAGE_SPEAKER, 1, 2, 1, PropShapes12.STAGE_SPEAKER_PARTS);
    public static final Kind MINTFOREST_SIGN = k(Pal.MINTFOREST_SIGN, 6, 1, 1, PropShapes12.MINTFOREST_SIGN_PARTS);
    public static final Kind MINTFOREST_EMBLEM = k(Pal.MINTFOREST_EMBLEM, 2, 2, 1, PropShapes12.MINTFOREST_EMBLEM_PARTS);
    public static final Kind YAK_SIGN = k(Pal.YAK_SIGN, 1, 1, 1, PropShapes12.YAK_SIGN_PARTS);
    public static final Kind MED_SHELF = k(Pal.MED_SHELF, 1, 3, 1, PropShapes12.MED_SHELF_PARTS);
    public static final Kind PROMO_CYLINDER_YELLOW = k(Pal.PROMO_CYLINDER_YELLOW, 1, 2, 1, PropShapes12.PROMO_CYLINDER_YELLOW_PARTS);
    public static final Kind PROMO_CYLINDER_PINK = k(Pal.PROMO_CYLINDER_PINK, 1, 2, 1, PropShapes12.PROMO_CYLINDER_PINK_PARTS);
    public static final Kind PILL_PACKAGER = k(Pal.PILL_PACKAGER, 1, 2, 1, PropShapes12.PILL_PACKAGER_PARTS);
    public static final Kind LICENSE_FRAMES = k(Pal.LICENSE_FRAMES, 2, 1, 1, PropShapes12.LICENSE_FRAMES_PARTS);
    // v4-21
    public static final Kind OTC_SHOWCASE = k(Pal.OTC_SHOWCASE, 1, 1, 1, PropShapes12.OTC_SHOWCASE_PARTS);
    // v4-21
    public static final Kind TEACHER_LECTERN = k(Pal.TEACHER_LECTERN, 2, 1, 1, PropShapes12.TEACHER_LECTERN_PARTS);
    public static final Kind BEANBAG_RED = k(Pal.BEANBAG_RED, 1, 1, 1, PropShapes12.BEANBAG_RED_PARTS);
    public static final Kind ROUND_CUSHION_RED = k(Pal.ROUND_CUSHION_RED, 1, 1, 1, PropShapes12.ROUND_CUSHION_RED_PARTS);
    // v4-22
    public static final Kind PHARM_WATER_PURIFIER = k(Pal.PHARM_WATER_PURIFIER, 1, 2, 1, PropShapes13.PHARM_WATER_PURIFIER_PARTS);
    public static final Kind PHARM_BROCHURE_RACK = k(Pal.PHARM_BROCHURE_RACK, 1, 2, 1, PropShapes13.PHARM_BROCHURE_RACK_PARTS);
    public static final Kind PHARM_WAIT_CHAIR = k(Pal.PHARM_WAIT_CHAIR, 1, 1, 1, PropShapes13.PHARM_WAIT_CHAIR_PARTS);
    public static final Kind PHARM_COUNTER = k(Pal.PHARM_COUNTER, 1, 1, 1, PropShapes13.PHARM_COUNTER_PARTS);
    public static final Kind PHARM_COUNTER_POS = k(Pal.PHARM_COUNTER_POS, 1, 1, 1, PropShapes13.PHARM_COUNTER_POS_PARTS);
    public static final Kind PHARM_POSTER_STAND = k(Pal.PHARM_POSTER_STAND, 2, 2, 1, PropShapes13.PHARM_POSTER_STAND_PARTS);
    public static final Kind PHARM_GONDOLA_LOW = k(Pal.PHARM_GONDOLA_LOW, 1, 1, 1, PropShapes13.PHARM_GONDOLA_LOW_PARTS);
    public static final Kind PHARM_DISPENSING_TABLE = k(Pal.PHARM_DISPENSING_TABLE, 2, 1, 1, PropShapes13.PHARM_DISPENSING_TABLE_PARTS);
    public static final Kind PHARM_DRAWER_CABINET = k(Pal.PHARM_DRAWER_CABINET, 1, 3, 1, PropShapes13.PHARM_DRAWER_CABINET_PARTS);
    public static final Kind PHARM_RECYCLE_BINS = k(Pal.PHARM_RECYCLE_BINS, 3, 1, 1, PropShapes13.PHARM_RECYCLE_BINS_PARTS);
    public static final Kind SOFA_GRAY_2 = k(Pal.SOFA_GRAY_2, 2, 1, 1, PropShapes13.SOFA_GRAY_2_PARTS);
    public static final Kind SOFA_GRAY_3 = k(Pal.SOFA_GRAY_3, 3, 1, 1, PropShapes13.SOFA_GRAY_3_PARTS);
    public static final Kind SOFA_GRAY_4 = k(Pal.SOFA_GRAY_4, 4, 1, 1, PropShapes13.SOFA_GRAY_4_PARTS);
    public static final Kind SOFA_CORNER_GRAY = k(Pal.SOFA_CORNER_GRAY, 1, 1, 1, PropShapes13.SOFA_CORNER_GRAY_PARTS);
    public static final Kind SOFA_BEIGE_3 = k(Pal.SOFA_BEIGE_3, 3, 1, 1, PropShapes13.SOFA_BEIGE_3_PARTS);
    public static final Kind SOFA_NAVY_2 = k(Pal.SOFA_NAVY_2, 2, 1, 1, PropShapes13.SOFA_NAVY_2_PARTS);
    public static final Kind ARMCHAIR_LOUNGE = k(Pal.ARMCHAIR_LOUNGE, 1, 1, 1, PropShapes13.ARMCHAIR_LOUNGE_PARTS);
    public static final Kind COFFEE_TABLE_2 = k(Pal.COFFEE_TABLE_2, 2, 1, 1, PropShapes13.COFFEE_TABLE_2_PARTS);
    public static final Kind COFFEE_TABLE_3 = k(Pal.COFFEE_TABLE_3, 3, 1, 1, PropShapes13.COFFEE_TABLE_3_PARTS);
    public static final Kind SOFA_TABLE_2 = k(Pal.SOFA_TABLE_2, 2, 1, 1, PropShapes13.SOFA_TABLE_2_PARTS);
    public static final Kind LOW_TABLE_SQUARE = k(Pal.LOW_TABLE_SQUARE, 2, 1, 2, PropShapes13.LOW_TABLE_SQUARE_PARTS);
    public static final Kind LOW_TABLE_SMALL = k(Pal.LOW_TABLE_SMALL, 1, 1, 1, PropShapes13.LOW_TABLE_SMALL_PARTS);
    public static final Kind SIDE_TABLE_ROUND = k(Pal.SIDE_TABLE_ROUND, 1, 1, 1, PropShapes13.SIDE_TABLE_ROUND_PARTS);
    public static final Kind CONSOLE_SLIM = k(Pal.CONSOLE_SLIM, 1, 1, 1, PropShapes13.CONSOLE_SLIM_PARTS);
    public static final Kind TV_UNIT_2 = k(Pal.TV_UNIT_2, 2, 2, 1, PropShapes13.TV_UNIT_2_PARTS);
    public static final Kind TV_UNIT_3 = k(Pal.TV_UNIT_3, 3, 2, 1, PropShapes13.TV_UNIT_3_PARTS);
    public static final Kind TV_WALL_1 = k(Pal.TV_WALL_1, 1, 2, 1, PropShapes13.TV_WALL_1_PARTS);
    public static final Kind BOOKCASE_TALL = k(Pal.BOOKCASE_TALL, 1, 3, 1, PropShapes13.BOOKCASE_TALL_PARTS);
    public static final Kind PLANT_TALL = k(Pal.PLANT_TALL, 1, 2, 1, PropShapes13.PLANT_TALL_PARTS);
    public static final Kind PENDANT_GLOBE = k(Pal.PENDANT_GLOBE, 1, 1, 1, PropShapes13.PENDANT_GLOBE_PARTS);
    public static final Kind CHANDELIER_RING = k(Pal.CHANDELIER_RING, 1, 1, 1, PropShapes13.CHANDELIER_RING_PARTS);
    public static final Kind CEILING_PANEL = k(Pal.CEILING_PANEL, 1, 1, 1, PropShapes13.CEILING_PANEL_PARTS);
    public static final Kind KITCHEN_BASE = k(Pal.KITCHEN_BASE, 1, 1, 1, PropShapes13.KITCHEN_BASE_PARTS);
    public static final Kind KITCHEN_SINK_UNIT = k(Pal.KITCHEN_SINK_UNIT, 1, 1, 1, PropShapes13.KITCHEN_SINK_UNIT_PARTS);
    public static final Kind KITCHEN_COOKTOP = k(Pal.KITCHEN_COOKTOP, 1, 1, 1, PropShapes13.KITCHEN_COOKTOP_PARTS);
    public static final Kind KITCHEN_UPPER = k(Pal.KITCHEN_UPPER, 1, 2, 1, PropShapes13.KITCHEN_UPPER_PARTS);
    public static final Kind KITCHEN_HOOD = k(Pal.KITCHEN_HOOD, 1, 2, 1, PropShapes13.KITCHEN_HOOD_PARTS);
    public static final Kind FRIDGE_SINGLE = k(Pal.FRIDGE_SINGLE, 1, 3, 1, PropShapes13.FRIDGE_SINGLE_PARTS);
    public static final Kind FRIDGE_DOUBLE = k(Pal.FRIDGE_DOUBLE, 2, 3, 1, PropShapes13.FRIDGE_DOUBLE_PARTS);
    public static final Kind TALL_PANTRY = k(Pal.TALL_PANTRY, 1, 3, 1, PropShapes13.TALL_PANTRY_PARTS);
    public static final Kind STORAGE_CABINET_TALL = k(Pal.STORAGE_CABINET_TALL, 1, 3, 1, PropShapes13.STORAGE_CABINET_TALL_PARTS);
    public static final Kind ISLAND_MARBLE_4 = k(Pal.ISLAND_MARBLE_4, 4, 1, 1, PropShapes13.ISLAND_MARBLE_4_PARTS);
    public static final Kind BAR_STOOL_WOOD = k(Pal.BAR_STOOL_WOOD, 1, 1, 1, PropShapes13.BAR_STOOL_WOOD_PARTS);
    public static final Kind HOME_BAR = k(Pal.HOME_BAR, 1, 1, 1, PropShapes13.HOME_BAR_PARTS);
    public static final Kind DINING_TABLE_6 = k(Pal.DINING_TABLE_6, 3, 1, 2, PropShapes13.DINING_TABLE_6_PARTS);
    public static final Kind DINING_TABLE_LONG3 = k(Pal.DINING_TABLE_LONG3, 3, 1, 1, PropShapes13.DINING_TABLE_LONG3_PARTS);
    public static final Kind DINING_TABLE_2 = k(Pal.DINING_TABLE_2, 2, 1, 1, PropShapes13.DINING_TABLE_2_PARTS);
    public static final Kind DINING_TABLE_SMALL = k(Pal.DINING_TABLE_SMALL, 1, 1, 1, PropShapes13.DINING_TABLE_SMALL_PARTS);
    public static final Kind DINING_CHAIR_WOOD = k(Pal.DINING_CHAIR_WOOD, 1, 1, 1, PropShapes13.DINING_CHAIR_WOOD_PARTS);
    public static final Kind DINING_CHAIR_FABRIC = k(Pal.DINING_CHAIR_FABRIC, 1, 1, 1, PropShapes13.DINING_CHAIR_FABRIC_PARTS);
    public static final Kind BED_DOUBLE = k(Pal.BED_DOUBLE, 2, 1, 2, PropShapes13.BED_DOUBLE_PARTS);
    public static final Kind BED_QUEEN = k(Pal.BED_QUEEN, 2, 1, 2, PropShapes13.BED_QUEEN_PARTS);
    public static final Kind BED_KING = k(Pal.BED_KING, 2, 1, 3, PropShapes13.BED_KING_PARTS);
    public static final Kind BED_LONG_DOUBLE = k(Pal.BED_LONG_DOUBLE, 2, 1, 3, PropShapes13.BED_LONG_DOUBLE_PARTS);
    public static final Kind BED_SINGLE = k(Pal.BED_SINGLE, 1, 1, 2, PropShapes13.BED_SINGLE_PARTS);
    public static final Kind NIGHTSTAND_LAMP = k(Pal.NIGHTSTAND_LAMP, 1, 1, 1, PropShapes13.NIGHTSTAND_LAMP_PARTS);
    public static final Kind WARDROBE_TALL = k(Pal.WARDROBE_TALL, 1, 3, 1, PropShapes13.WARDROBE_TALL_PARTS);
    public static final Kind VANITY_TABLE = k(Pal.VANITY_TABLE, 1, 1, 1, PropShapes13.VANITY_TABLE_PARTS);
    public static final Kind DESK_2 = k(Pal.DESK_2, 2, 1, 1, PropShapes13.DESK_2_PARTS);
    public static final Kind DESK_3 = k(Pal.DESK_3, 3, 1, 1, PropShapes13.DESK_3_PARTS);
    public static final Kind DESK_CHAIR = k(Pal.DESK_CHAIR, 1, 1, 1, PropShapes13.DESK_CHAIR_PARTS);
    public static final Kind YO_BEDDING_2 = k(Pal.YO_BEDDING_2, 2, 1, 2, PropShapes13.YO_BEDDING_2_PARTS);
    public static final Kind BANDAJI_TALL = k(Pal.BANDAJI_TALL, 1, 2, 1, PropShapes13.BANDAJI_TALL_PARTS);
    public static final Kind TOILET_MODERN = k(Pal.TOILET_MODERN, 1, 1, 1, PropShapes13.TOILET_MODERN_PARTS);
    public static final Kind WASHBASIN_VANITY = k(Pal.WASHBASIN_VANITY, 1, 1, 1, PropShapes13.WASHBASIN_VANITY_PARTS);
    public static final Kind BATH_MIRROR = k(Pal.BATH_MIRROR, 1, 1, 1, PropShapes13.BATH_MIRROR_PARTS);
    public static final Kind SHOWER_GLASS = k(Pal.SHOWER_GLASS, 1, 3, 1, PropShapes13.SHOWER_GLASS_PARTS);
    public static final Kind BATHTUB_LARGE = k(Pal.BATHTUB_LARGE, 3, 1, 2, PropShapes13.BATHTUB_LARGE_PARTS);
    public static final Kind BATHTUB_COMPACT = k(Pal.BATHTUB_COMPACT, 2, 1, 1, PropShapes13.BATHTUB_COMPACT_PARTS);
    public static final Kind WASHER_DRYER = k(Pal.WASHER_DRYER, 1, 2, 1, PropShapes13.WASHER_DRYER_PARTS);
    public static final Kind WASHER = k(Pal.WASHER, 1, 1, 1, PropShapes13.WASHER_PARTS);
    public static final Kind BOILER = k(Pal.BOILER, 1, 2, 1, PropShapes13.BOILER_PARTS);
    public static final Kind SHOE_CABINET_TALL = k(Pal.SHOE_CABINET_TALL, 1, 2, 1, PropShapes13.SHOE_CABINET_TALL_PARTS);
    public static final Kind STORAGE_RACK = k(Pal.STORAGE_RACK, 1, 3, 1, PropShapes13.STORAGE_RACK_PARTS);
    public static final Kind OUTDOOR_CHAIR = k(Pal.OUTDOOR_CHAIR, 1, 1, 1, PropShapes13.OUTDOOR_CHAIR_PARTS);
    public static final Kind OUTDOOR_TABLE_2 = k(Pal.OUTDOOR_TABLE_2, 2, 1, 1, PropShapes13.OUTDOOR_TABLE_2_PARTS);
    public static final Kind OUTDOOR_TABLE_SQUARE = k(Pal.OUTDOOR_TABLE_SQUARE, 2, 1, 2, PropShapes13.OUTDOOR_TABLE_SQUARE_PARTS);
    public static final Kind SUNBED = k(Pal.SUNBED, 1, 1, 2, PropShapes13.SUNBED_PARTS);
    public static final Kind SUNBED_DOUBLE = k(Pal.SUNBED_DOUBLE, 2, 1, 2, PropShapes13.SUNBED_DOUBLE_PARTS);
    public static final Kind CAFE_CHAIR = k(Pal.CAFE_CHAIR, 1, 1, 1, PropShapes13.CAFE_CHAIR_PARTS);
    public static final Kind CAFE_TABLE_ROUND = k(Pal.CAFE_TABLE_ROUND, 1, 1, 1, PropShapes13.CAFE_TABLE_ROUND_PARTS);
    public static final Kind BENCH_WOOD = k(Pal.BENCH_WOOD, 1, 1, 1, PropShapes13.BENCH_WOOD_PARTS);
    // v4-22
    public static final Kind PARKED_SEDAN = k(Pal.PARKED_SEDAN, 2, 2, 4, PropShapes13.PARKED_SEDAN_PARTS);
    // v4-23
    public static final Kind SCHOOL_TOILET_STALL = k(Pal.SCHOOL_TOILET_STALL, 1, 2, 1, PropShapes14.SCHOOL_TOILET_STALL_PARTS);
    public static final Kind SCHOOL_WASHBASIN = k(Pal.SCHOOL_WASHBASIN, 1, 2, 1, PropShapes14.SCHOOL_WASHBASIN_PARTS);
    public static final Kind SNACK_DRINK_FRIDGE = k(Pal.SNACK_DRINK_FRIDGE, 1, 3, 1, PropShapes14.SNACK_DRINK_FRIDGE_PARTS);
    public static final Kind SNACK_WALL_RACK = k(Pal.SNACK_WALL_RACK, 1, 2, 1, PropShapes14.SNACK_WALL_RACK_PARTS);
    public static final Kind SNACK_COUNTER = k(Pal.SNACK_COUNTER, 1, 1, 1, PropShapes14.SNACK_COUNTER_PARTS);
    public static final Kind SNACK_COUNTER_POS = k(Pal.SNACK_COUNTER_POS, 1, 1, 1, PropShapes14.SNACK_COUNTER_POS_PARTS);
    public static final Kind INFIRMARY_BED = k(Pal.INFIRMARY_BED, 1, 1, 2, PropShapes14.INFIRMARY_BED_PARTS);
    public static final Kind MEDICINE_CABINET_GLASS = k(Pal.MEDICINE_CABINET_GLASS, 1, 3, 1, PropShapes14.MEDICINE_CABINET_GLASS_PARTS);
    public static final Kind REAGENT_CABINET = k(Pal.REAGENT_CABINET, 1, 3, 1, PropShapes14.REAGENT_CABINET_PARTS);
    public static final Kind STAFF_DESK = k(Pal.STAFF_DESK, 2, 1, 1, PropShapes14.STAFF_DESK_PARTS);
    public static final Kind PRINCIPAL_DESK = k(Pal.PRINCIPAL_DESK, 3, 1, 1, PropShapes14.PRINCIPAL_DESK_PARTS);
    public static final Kind OFFICE_CHAIR_MESH = k(Pal.OFFICE_CHAIR_MESH, 1, 1, 1, PropShapes14.OFFICE_CHAIR_MESH_PARTS);
    public static final Kind PRINCIPAL_CHAIR = k(Pal.PRINCIPAL_CHAIR, 1, 1, 1, PropShapes14.PRINCIPAL_CHAIR_PARTS);
    public static final Kind MEETING_TABLE_SEG = k(Pal.MEETING_TABLE_SEG, 1, 1, 1, PropShapes14.MEETING_TABLE_SEG_PARTS);
    public static final Kind MEETING_CHAIR = k(Pal.MEETING_CHAIR, 1, 1, 1, PropShapes14.MEETING_CHAIR_PARTS);
    public static final Kind SCHOOL_SHOE_LOCKER = k(Pal.SCHOOL_SHOE_LOCKER, 1, 2, 1, PropShapes14.SCHOOL_SHOE_LOCKER_PARTS);
    public static final Kind LOBBY_INFO_DESK = k(Pal.LOBBY_INFO_DESK, 1, 1, 1, PropShapes14.LOBBY_INFO_DESK_PARTS);
    public static final Kind STEEL_FILE_CABINET = k(Pal.STEEL_FILE_CABINET, 1, 2, 1, PropShapes14.STEEL_FILE_CABINET_PARTS);
    public static final Kind SAFE_CABINET = k(Pal.SAFE_CABINET, 1, 3, 1, PropShapes14.SAFE_CABINET_PARTS);
    public static final Kind ADMIN_COUNTER = k(Pal.ADMIN_COUNTER, 1, 1, 1, PropShapes14.ADMIN_COUNTER_PARTS);
    public static final Kind SERVING_COUNTER = k(Pal.SERVING_COUNTER, 1, 1, 1, PropShapes14.SERVING_COUNTER_PARTS);
    public static final Kind CAFETERIA_TABLE = k(Pal.CAFETERIA_TABLE, 1, 1, 1, PropShapes14.CAFETERIA_TABLE_PARTS);
    public static final Kind CAFETERIA_STOOL = k(Pal.CAFETERIA_STOOL, 1, 1, 1, PropShapes14.CAFETERIA_STOOL_PARTS);
    public static final Kind BROADCAST_CONSOLE = k(Pal.BROADCAST_CONSOLE, 1, 1, 1, PropShapes14.BROADCAST_CONSOLE_PARTS);
    public static final Kind MIC_DESK = k(Pal.MIC_DESK, 2, 1, 1, PropShapes14.MIC_DESK_PARTS);
    public static final Kind EQUIPMENT_RACK = k(Pal.EQUIPMENT_RACK, 1, 3, 1, PropShapes14.EQUIPMENT_RACK_PARTS);
    public static final Kind RECEPTION_SOFA_3 = k(Pal.RECEPTION_SOFA_3, 3, 1, 1, PropShapes14.RECEPTION_SOFA_3_PARTS);
    public static final Kind RECEPTION_TABLE_3 = k(Pal.RECEPTION_TABLE_3, 3, 1, 1, PropShapes14.RECEPTION_TABLE_3_PARTS);
    public static final Kind LIBRARY_SHELF = k(Pal.LIBRARY_SHELF, 1, 3, 1, PropShapes14.LIBRARY_SHELF_PARTS);
    public static final Kind LIBRARY_SHELF_DOUBLE = k(Pal.LIBRARY_SHELF_DOUBLE, 1, 3, 1, PropShapes14.LIBRARY_SHELF_DOUBLE_PARTS);
    public static final Kind READING_TABLE_SEG = k(Pal.READING_TABLE_SEG, 1, 1, 1, PropShapes14.READING_TABLE_SEG_PARTS);
    public static final Kind LIBRARY_CHAIR = k(Pal.LIBRARY_CHAIR, 1, 1, 1, PropShapes14.LIBRARY_CHAIR_PARTS);
    public static final Kind STUDENT_DESK = k(Pal.STUDENT_DESK, 1, 1, 1, PropShapes14.STUDENT_DESK_PARTS);
    public static final Kind STUDENT_CHAIR = k(Pal.STUDENT_CHAIR, 1, 1, 1, PropShapes14.STUDENT_CHAIR_PARTS);
    public static final Kind STAFF_BOARD = k(Pal.STAFF_BOARD, 1, 2, 1, PropShapes14.STAFF_BOARD_PARTS);
    public static final Kind BULLETIN_BOARD = k(Pal.BULLETIN_BOARD, 1, 2, 1, PropShapes14.BULLETIN_BOARD_PARTS);
    public static final Kind INSTRUMENT_CABINET = k(Pal.INSTRUMENT_CABINET, 1, 3, 1, PropShapes14.INSTRUMENT_CABINET_PARTS);
    public static final Kind TEACHING_AID_SHELF = k(Pal.TEACHING_AID_SHELF, 1, 3, 1, PropShapes14.TEACHING_AID_SHELF_PARTS);
    public static final Kind WALL_SCREEN = k(Pal.WALL_SCREEN, 1, 2, 1, PropShapes14.WALL_SCREEN_PARTS);
    public static final Kind STAGE_SCREEN = k(Pal.STAGE_SCREEN, 1, 3, 1, PropShapes14.STAGE_SCREEN_PARTS);
    public static final Kind AUDITORIUM_SEAT = k(Pal.AUDITORIUM_SEAT, 1, 1, 1, PropShapes14.AUDITORIUM_SEAT_PARTS);
    public static final Kind COMMONS_TABLE = k(Pal.COMMONS_TABLE, 1, 1, 1, PropShapes14.COMMONS_TABLE_PARTS);
    public static final Kind COMMONS_CHAIR = k(Pal.COMMONS_CHAIR, 1, 1, 1, PropShapes14.COMMONS_CHAIR_PARTS);
    public static final Kind PC_DESK = k(Pal.PC_DESK, 1, 1, 1, PropShapes14.PC_DESK_PARTS);
    public static final Kind PC_CHAIR = k(Pal.PC_CHAIR, 1, 1, 1, PropShapes14.PC_CHAIR_PARTS);
    public static final Kind STUDY_CARREL = k(Pal.STUDY_CARREL, 1, 1, 1, PropShapes14.STUDY_CARREL_PARTS);
    public static final Kind BOOK_LOCKER = k(Pal.BOOK_LOCKER, 1, 2, 1, PropShapes14.BOOK_LOCKER_PARTS);
    public static final Kind LAB_COUNTER = k(Pal.LAB_COUNTER, 1, 1, 1, PropShapes14.LAB_COUNTER_PARTS);
    public static final Kind LAB_SINK_COUNTER = k(Pal.LAB_SINK_COUNTER, 1, 1, 1, PropShapes14.LAB_SINK_COUNTER_PARTS);
    public static final Kind LAB_BENCH = k(Pal.LAB_BENCH, 2, 1, 2, PropShapes14.LAB_BENCH_PARTS);
    public static final Kind LAB_STOOL = k(Pal.LAB_STOOL, 1, 1, 1, PropShapes14.LAB_STOOL_PARTS);
    public static final Kind[] GAS_PYLON = {k(Pal.GAS_PYLON_CORVANE, 2, 4, 1, PropShapes2.GAS_PYLON_CORVANE_PARTS), k(Pal.GAS_PYLON_BOREALIS, 2, 4, 1, PropShapes2.GAS_PYLON_BOREALIS_PARTS), k(Pal.GAS_PYLON_SOLENNE, 2, 4, 1, PropShapes2.GAS_PYLON_SOLENNE_PARTS)};
    public static final Kind[] SCHOOL_SIGN_T = {k(Pal.SCHOOL_SIGN_ELEMENTARY, 8, 3, 1, PropShapes2.SCHOOL_SIGN_ELEMENTARY_PARTS), k(Pal.SCHOOL_SIGN_MIDDLE, 8, 3, 1, PropShapes2.SCHOOL_SIGN_MIDDLE_PARTS), k(Pal.SCHOOL_SIGN_HIGH, 8, 3, 1, PropShapes2.SCHOOL_SIGN_HIGH_PARTS)};
    public static final Kind SCHOOL_MONUMENT = k(Pal.SCHOOL_MONUMENT, 4, 2, 1, PropShapes2.SCHOOL_MONUMENT_PARTS);

    /** (x, y, z) 가 원점 (ox, oy, oz) 방향 f 인 오브젝트의 몇 번 부품인지, 아니면 -1 */
    public static int partAt(Kind o, int f, int ox, int oy, int oz, int x, int y, int z) {
        int dx = x - ox, dy = y - oy, dz = z - oz;
        if (dy < 0 || dy >= o.h) return -1;
        int i, k;
        switch (f) {
            case 1 -> { k = -dx; i = dz; }
            case 2 -> { i = -dx; k = -dz; }
            case 3 -> { k = dx; i = -dz; }
            default -> { i = dx; k = dz; }
        }
        if (i < 0 || i >= o.w || k < 0 || k >= o.d) return -1;
        int p = i + o.w * (dy + o.h * k);
        return o.valid[p] ? p : -1;
    }

    /** 칸 하나의 블록: (x, y, z) 가 오브젝트 부품이면 그 id, 아니면 -1 (칸 단위로 돌려주는 생성기용) */
    public static short cell(Kind o, int f, int ox, int oy, int oz, int x, int y, int z) {
        int p = partAt(o, f, ox, oy, oz, x, y, z);
        return p < 0 ? -1 : o.ids[f * o.n() + p];
    }

    /** 열 하나에 해당 오브젝트의 부품들을 씀 (원점 높이 oy 부터). 하나라도 썼으면 true */
    public static boolean put(short[] col, int minY, Kind o, int f, int ox, int oy, int oz, int x, int z) {
        boolean any = false;
        for (int j = 0; j < o.h; j++) {
            int p = partAt(o, f, ox, oy, oz, x, oy + j, z);
            if (p < 0) continue;
            int idx = oy + j - minY;
            if (idx >= 0 && idx < col.length) { col[idx] = o.ids[f * o.n() + p]; any = true; }
        }
        return any;
    }

    /** 이 오브젝트가 (x, z) 열을 덮는지 */
    public static boolean covers(Kind o, int f, int ox, int oz, int x, int z) {
        for (int j = 0; j < o.h; j++) if (partAt(o, f, ox, 0, oz, x, j, z) >= 0) return true;
        return false;
    }

    /** 원점에서 칸 (i, k) 의 세계 위치 오프셋 */
    /** 여러 칸 오브젝트를 세계 사각형 [x0..x1]×[z0..z1] 에 꼭 맞게 (방향 f) — 원점 모서리를 찾아서 둠 */
    public static void putFit(short[] col, int minY, Kind k, int f, int x0, int z0, int x1, int z1, int y, int x, int z) {
        if (x < x0 || x > x1 || z < z0 || z > z1) return;
        int[][] cs = {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}};
        for (int[] c : cs) {
            boolean fits = true;
            for (int i = 0; i < k.w() && fits; i++) for (int kk = 0; kk < k.d() && fits; kk++) {
                int[] o = off(f, i, kk); int px = c[0] + o[0], pz = c[1] + o[1];
                if (px < x0 || px > x1 || pz < z0 || pz > z1) fits = false;
            }
            if (fits) { put(col, minY, k, f, c[0], y, c[1], x, z); return; }
        }
    }
    /** 해상 컨테이너 한 개 (세계 사각형 3×6 또는 6×3, 긴 쪽에 맞춰 방향, 문 쪽은 seed 로) */
    public static void container(short[] col, int minY, int x0, int z0, int x1, int z1, int y, int seed, int x, int z) {
        boolean longZ = z1 - z0 > x1 - x0;
        int f = (longZ ? 0 : 1) + ((seed & 1) == 0 ? 0 : 2);
        putFit(col, minY, SHIPPING_CONTAINER, f, x0, z0, x1, z1, y, x, z);
        // 모양 없는 안쪽 칸(가운데 줄 아래 두 단)은 막아 둠 — 빈 공기 칸에 몹이 생기지 않게
        if (x > x0 && x < x1 || z > z0 && z < z1)
            if (x >= x0 && x <= x1 && z >= z0 && z <= z1 && (longZ ? x == x0 + 1 : z == z0 + 1))
                for (int j = 0; j < 2; j++) if (col[y + j - minY] == com.example.encroach.world.city.Pal.AIR) col[y + j - minY] = com.example.encroach.world.city.Pal.CONC_G;
    }

    public static int[] off(int f, int i, int k) {
        return switch (f) { case 1 -> new int[]{-k, i}; case 2 -> new int[]{-i, -k}; case 3 -> new int[]{k, -i}; default -> new int[]{i, k}; };
    }
}
