package com.reelsedition;

import com.hbm.inventory.BlockMenuType;
import com.hbm.registration.Registrar;
import com.reelsedition.content.cyber.CyberStationBlockEntity;
import com.reelsedition.content.cyber.CyberStationMenu;
import com.reelsedition.content.machine.CrateAddonBlockEntity;
import com.reelsedition.content.machine.CrateAddonMenu;

public final class ReelsMenus {

    public static BlockMenuType<CrateAddonBlockEntity, CrateAddonMenu> CRATE_ADDON;
    public static BlockMenuType<CyberStationBlockEntity, CyberStationMenu> CYBER_STATION;

    private ReelsMenus() {}

    public static void register() {
        CRATE_ADDON =
                Registrar.registerBlockEntityMenu(
                        ReelsEdition.MOD_ID + ":crate_addon", CrateAddonBlockEntity.class);
        CYBER_STATION =
                Registrar.registerBlockEntityMenu(
                        ReelsEdition.MOD_ID + ":cyber_station", CyberStationBlockEntity.class);
    }
}
